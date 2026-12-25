/*
 * Copyright (c) 2026 Hutool Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.hutool.v7.core.map.reference;

import cn.hutool.v7.core.lang.ref.Ref;
import cn.hutool.v7.core.lang.ref.SoftObj;
import cn.hutool.v7.core.lang.ref.WeakObj;
import org.junit.jupiter.api.Test;

import java.io.Serial;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class ReferenceConcurrentMapTest {
	/**
	 * issue#4425: 弱值已被 GC 回收但尚未进入 ReferenceQueue 时，computeIfAbsent 不应无限自旋，
	 * 而应原子替换死值并返回新计算结果。
	 */
	@Test
	public void computeIfAbsentReplacesDeadWeakValueTest() {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>(raw);

		final String key = "live-key";
		final WeakObj<Object> deadValue = new WeakObj<>(new Object(), null);
		deadValue.clear();
		raw.put(new WeakObj<>(key, null), deadValue);

		final AtomicInteger calls = new AtomicInteger();
		final Object result = assertTimeoutPreemptively(Duration.ofSeconds(2),
			() -> map.computeIfAbsent(key, k -> {
				calls.incrementAndGet();
				return "recomputed";
			}));

		assertEquals("recomputed", result);
		assertEquals(1, calls.get());
		assertEquals("recomputed", map.get(key));
	}

	/**
	 * SoftConcurrentMap 同样会在软值被回收且未入队时进入死值分支，验证其可正常替换。
	 */
	@Test
	public void computeIfAbsentReplacesDeadSoftValueTest() {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final SoftConcurrentMap<String, Object> map = new SoftConcurrentMap<>(raw);

		final String key = "live-soft-key";
		final SoftObj<Object> deadValue = new SoftObj<>(new Object(), null);
		deadValue.clear();
		raw.put(new SoftObj<>(key, null), deadValue);

		final AtomicInteger calls = new AtomicInteger();
		final Object result = assertTimeoutPreemptively(Duration.ofSeconds(2),
			() -> map.computeIfAbsent(key, k -> {
				calls.incrementAndGet();
				return "recomputed-soft";
			}));

		assertEquals("recomputed-soft", result);
		assertEquals(1, calls.get());
		assertEquals("recomputed-soft", map.get(key));
	}

	/**
	 * 验证 mappingFunction 返回 null 时保留 NullRef.NULL 缓存语义，
	 * 且原 entry 为死值时替换为 null 也不会自旋。
	 */
	@Test
	public void computeIfAbsentCachesNullAndReplacesDeadWithNullTest() {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>(raw);

		final AtomicInteger absentCalls = new AtomicInteger();
		assertNull(map.computeIfAbsent("null-key", k -> {
			absentCalls.incrementAndGet();
			return null;
		}));
		//noinspection DataFlowIssue
		assertNull(map.computeIfAbsent("null-key", k -> {
			absentCalls.incrementAndGet();
			return "should-not-compute";
		}));
		assertEquals(1, absentCalls.get());

		final String deadKey = "dead-to-null";
		final WeakObj<Object> deadValue = new WeakObj<>(new Object(), null);
		deadValue.clear();
		raw.put(new WeakObj<>(deadKey, null), deadValue);

		final AtomicInteger deadCalls = new AtomicInteger();
		final Object result = assertTimeoutPreemptively(Duration.ofSeconds(2),
			() -> map.computeIfAbsent(deadKey, k -> {
				deadCalls.incrementAndGet();
				return null;
			}));
		assertNull(result);
		assertNull(map.computeIfAbsent(deadKey, k -> {
			deadCalls.incrementAndGet();
			return "should-not-compute";
		}));
		assertEquals(1, deadCalls.get());
	}

	/**
	 * 验证 issue#IA5GMH: 若新计算的值在 wrapValue 之后、方法返回之前立即被 GC 回收，
	 * 仍应返回本次计算得到的强引用对象，且不重复计算或自旋。
	 */
	@Test
	public void computeIfAbsentSurvivesImmediateValueReclamationTest() {
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>() {
			@Serial
			private static final long serialVersionUID = 1L;

			@Override
			Ref<Object> wrapValue(final Object value, final ReferenceQueue<? super Object> queue) {
				final WeakObj<Object> ref = new WeakObj<>(value, queue);
				ref.clear();
				return ref;
			}
		};

		final Object expected = new Object();
		final AtomicInteger calls = new AtomicInteger();
		final Object actual = assertTimeoutPreemptively(Duration.ofSeconds(2),
			() -> map.computeIfAbsent("k", k -> {
				calls.incrementAndGet();
				return expected;
			}));

		assertSame(expected, actual);
		assertEquals(1, calls.get());
	}

	/**
	 * 多线程并发命中同一个死值 entry 时，应原子替换、仅计算一次并返回同一存活实例。
	 */
	@Test
	public void computeIfAbsentConcurrentDeadValueComputesOnceTest() throws Exception {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>(raw);

		final String key = "concurrent-key";
		final WeakObj<Object> deadValue = new WeakObj<>(new Object(), null);
		deadValue.clear();
		raw.put(new WeakObj<>(key, null), deadValue);

		final int threads = 8;
		final ExecutorService pool = Executors.newFixedThreadPool(threads, runnable -> {
			final Thread thread = new Thread(runnable);
			thread.setDaemon(true);
			return thread;
		});
		final CountDownLatch ready = new CountDownLatch(threads);
		final CountDownLatch start = new CountDownLatch(1);
		final AtomicInteger calls = new AtomicInteger();
		final Object expected = new Object();

		try {
			final List<Future<Object>> futures = new ArrayList<>(threads);
			for (int i = 0; i < threads; i++) {
				futures.add(pool.submit(() -> {
					ready.countDown();
					start.await();
					return map.computeIfAbsent(key, k -> {
						calls.incrementAndGet();
						try {
							Thread.sleep(20L);
						} catch (final InterruptedException e) {
							Thread.currentThread().interrupt();
						}
						return expected;
					});
				}));
			}

			assertTrue(ready.await(2, TimeUnit.SECONDS));
			start.countDown();

			for (final Future<Object> future : futures) {
				final Object actual = future.get(2, TimeUnit.SECONDS);
				assertSame(expected, actual);
			}
			assertEquals(1, calls.get());
		} finally {
			pool.shutdownNow();
		}
	}

	/**
	 * 验证 key 为 null 且存在死值时也能安全替换并返回，不抛 NPE 或自旋。
	 */
	@Test
	public void computeIfAbsentNullKeyWithDeadValueTest() {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>(raw);

		final WeakObj<Object> deadValue = new WeakObj<>(new Object(), null);
		deadValue.clear();
		raw.put(new WeakObj<>(null, null), deadValue);

		final Object result = assertTimeoutPreemptively(Duration.ofSeconds(2),
			() -> map.computeIfAbsent(null, k -> "null-key-value"));

		assertEquals("null-key-value", result);
		assertEquals("null-key-value", map.get(null));
	}

	/**
	 * 验证旧值引用在重算持有桶锁期间才延迟入队时，其他线程的 purgeStale 不应误删刚写入的新值（JDK 8 回归场景）。
	 */
	@Test
	public void computeIfAbsentDelayedStaleEnqueueDoesNotRemoveRecomputedValueTest() throws Exception {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>(raw);
		map.put("key", "old");
		final Reference<?> stale = (Reference<?>) raw.values().iterator().next();
		stale.clear();

		final AtomicInteger calls = new AtomicInteger();
		final FutureTask<Object> other = new FutureTask<>(() -> map.computeIfAbsent("key", k -> {
			calls.incrementAndGet();
			return "second";
		}));
		final Thread cleaner = new Thread(other, "stale-value-cleaner");
		cleaner.setDaemon(true);

		final Object first = map.computeIfAbsent("key", k -> {
			calls.incrementAndGet();
			// 线程 A 已在 raw.compute 中持有桶锁，此时旧引用才入队
			assertTrue(stale.enqueue());
			cleaner.start();
			awaitBlockedByCurrentThread(cleaner);
			return "first";
		});

		final Object second = other.get(5, TimeUnit.SECONDS);
		assertAll(
			() -> assertEquals(1, calls.get()),
			() -> assertEquals("first", first),
			() -> assertSame(first, second),
			() -> assertSame(first, map.get("key"))
		);
	}

	/**
	 * 验证旧值引用延迟入队时，若重算结果为 null（NullRef.NULL），purgeStale 同样不应误删该负缓存项。
	 */
	@Test
	public void computeIfAbsentDelayedStaleEnqueueDoesNotRemoveNullValueTest() throws Exception {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>(raw);
		map.put("key", "old");
		final Reference<?> stale = (Reference<?>) raw.values().iterator().next();
		stale.clear();

		final AtomicInteger calls = new AtomicInteger();
		final FutureTask<Object> other = new FutureTask<>(() -> map.computeIfAbsent("key", k -> {
			calls.incrementAndGet();
			return "should-not-compute";
		}));
		final Thread cleaner = new Thread(other, "stale-null-value-cleaner");
		cleaner.setDaemon(true);

		final Object first = map.computeIfAbsent("key", k -> {
			calls.incrementAndGet();
			assertTrue(stale.enqueue());
			cleaner.start();
			awaitBlockedByCurrentThread(cleaner);
			return null;
		});

		final Object second = other.get(5, TimeUnit.SECONDS);
		assertAll(
			() -> assertEquals(1, calls.get()),
			() -> assertNull(first),
			() -> assertNull(second),
			() -> assertTrue(map.containsKey("key"))
		);
	}

	/**
	 * 验证正常入队的失效 value 仍会被 purgeStale 清除并触发 purgeListener，同时不影响其他存活条目。
	 */
	@Test
	public void purgeStaleRemovesEnqueuedValueAndNotifiesListenerTest() {
		final ConcurrentMap<Ref<String>, Ref<Object>> raw = new ConcurrentHashMap<>();
		final WeakConcurrentMap<String, Object> map = new WeakConcurrentMap<>(raw);
		final AtomicReference<Ref<?>> purgedValue = new AtomicReference<>();
		final AtomicInteger purgeCount = new AtomicInteger();
		map.setPurgeListener((k, v) -> {
			purgeCount.incrementAndGet();
			purgedValue.set(v);
		});

		map.put("stale-key", "old");
		final Reference<?> stale = (Reference<?>) raw.values().iterator().next();
		map.put("live-key", "live");

		stale.clear();
		assertTrue(stale.enqueue());

		assertEquals(1, map.size());
		assertNull(map.get("stale-key"));
		assertEquals("live", map.get("live-key"));
		assertEquals(1, purgeCount.get());
		assertSame(stale, purgedValue.get());
	}

	private static void awaitBlockedByCurrentThread(final Thread thread) {
		final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
		final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
		while (System.nanoTime() < deadline) {
			final ThreadInfo info = threads.getThreadInfo(thread.getId());
			if (null != info
				&& info.getThreadState() == Thread.State.BLOCKED
				&& info.getLockOwnerId() == Thread.currentThread().getId()) {
				return;
			}
			Thread.yield();
		}
		fail("未形成等待桶锁的并发时序");
	}
}
