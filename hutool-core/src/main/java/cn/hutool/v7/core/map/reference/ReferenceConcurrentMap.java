/*
 * Copyright (c) 2013-2026 Hutool Team.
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

import cn.hutool.v7.core.lang.mutable.MutableObj;
import cn.hutool.v7.core.lang.ref.Ref;
import cn.hutool.v7.core.lang.ref.ReferenceUtil;

import java.io.Serial;
import java.io.Serializable;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * 线程安全的ReferenceMap实现
 *
 * @param <K> 键类型
 * @param <V> 值类型
 * @author Looly
 */
public abstract class ReferenceConcurrentMap<K, V> implements ConcurrentMap<K, V>, Iterable<Map.Entry<K, V>>, Serializable {
	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 键值对引用
	 */
	final ConcurrentMap<Ref<K>, Ref<V>> raw;
	/**
	 * 因无强链接而清除的键队列
	 */
	private final ReferenceQueue<K> lastKeyQueue;
	/**
	 * 因无强链接而清除的值队列
	 */
	private final ReferenceQueue<V> lastValueQueue;
	/**
	 * 回收监听
	 */
	private BiConsumer<Ref<? extends K>, Ref<? extends V>> purgeListener;

	// region 构造

	/**
	 * 构造
	 *
	 * @param raw {@link ConcurrentMap}实现
	 */
	public ReferenceConcurrentMap(final ConcurrentMap<Ref<K>, Ref<V>> raw) {
		this.raw = raw;
		lastKeyQueue = new ReferenceQueue<>();
		lastValueQueue = new ReferenceQueue<>();
	}
	// endregion

	/**
	 * 设置对象回收清除监听
	 *
	 * @param purgeListener 监听函数
	 */
	public void setPurgeListener(final BiConsumer<Ref<? extends K>, Ref<? extends V>> purgeListener) {
		this.purgeListener = purgeListener;
	}

	@Override
	public int size() {
		this.purgeStale();
		return this.raw.size();
	}

	@Override
	public boolean isEmpty() {
		this.purgeStale();
		return this.raw.isEmpty();
	}

	@Override
	public V get(final Object key) {
		this.purgeStale();
		return unwrap(this.raw.get(wrapKey(key)));
	}

	@Override
	public boolean containsKey(final Object key) {
		this.purgeStale();
		return this.raw.containsKey(wrapKey(key));
	}

	@Override
	public boolean containsValue(final Object value) {
		this.purgeStale();
		return this.raw.containsValue(wrapValue(value));
	}

	@Override
	public V put(final K key, final V value) {
		this.purgeStale();
		final Ref<V> vReference = this.raw.put(wrapKey(key), wrapValue(value));
		return unwrap(vReference);
	}

	@Override
	public V putIfAbsent(final K key, final V value) {
		this.purgeStale();
		final Ref<V> vReference = this.raw.putIfAbsent(wrapKey(key), wrapValue(value));
		return unwrap(vReference);
	}

	@Override
	public void putAll(final Map<? extends K, ? extends V> m) {
		m.forEach(this::put);
	}

	@Override
	public V replace(final K key, final V value) {
		this.purgeStale();
		final Ref<V> vReference = this.raw.replace(wrapKey(key), wrapValue(value));
		return unwrap(vReference);
	}

	@Override
	public boolean replace(final K key, final V oldValue, final V newValue) {
		this.purgeStale();
		return this.raw.replace(wrapKey(key), wrapValue(oldValue), wrapValue(newValue));
	}

	@Override
	public void replaceAll(final BiFunction<? super K, ? super V, ? extends V> function) {
		this.purgeStale();
		this.raw.replaceAll((rKey, rValue) -> wrapValue(function.apply(unwrap(rKey), unwrap(rValue))));
	}

	@Override
	public V computeIfAbsent(final K key, final Function<? super K, ? extends V> mappingFunction) {
		this.purgeStale();
		final Ref<V> existingRef = this.raw.get(wrapKey(key, null));
		if (NullRef.NULL == existingRef) {
			return null;
		}
		final V existingVal = unwrap(existingRef);
		if (null != existingVal) {
			return existingVal;
		}

		// issue#4425 / issue#IA5GMH:
		// 1. 已有 entry 的值被 GC 回收但尚未入队时，直接通过 raw.compute 原子替换死值，避免 while 自旋
		// 2. 使用局部强引用持有计算结果，避免在 wrapValue 与返回之间被 GC 回收导致返回 null
		final MutableObj<V> resultHolder = new MutableObj<>();
		this.raw.compute(wrapKey(key), (kReference, vReference) -> {
			if (NullRef.NULL == vReference) {
				// 用户提供的值本身为null
				resultHolder.set(null);
				return vReference;
			}
			final V current = unwrap(vReference);
			if (null != current) {
				resultHolder.set(current);
				return vReference;
			}
			final V computed = mappingFunction.apply(key);
			resultHolder.set(computed);
			return wrapValue(computed);
		});
		return resultHolder.get();
	}

	@Override
	public V computeIfPresent(final K key, final BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
		V result = null;
		while (null == result) {
			this.purgeStale();
			final Ref<V> vReference = this.raw.computeIfPresent(wrapKey(key),
				(kReference, vReference1) -> wrapValue(remappingFunction.apply(unwrap(kReference), unwrap(vReference1))));

			// issue#IA5GMH 如果vReference在此时被GC回收，则unwrap后为null，需要循环计算
			// 但是当用户提供的值本身为null，则直接返回之
			if (NullRef.NULL == vReference) {
				// 用户提供的值本身为null
				return null;
			}
			result = unwrap(vReference);
		}
		return result;
	}

	@Override
	public V remove(final Object key) {
		this.purgeStale();
		return unwrap(this.raw.remove(wrapKey(key)));
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean remove(final Object key, final Object value) {
		this.purgeStale();
		return this.raw.remove(wrapKey((K) key, null), wrapValue(value));
	}

	@SuppressWarnings("StatementWithEmptyBody")
	@Override
	public void clear() {
		this.raw.clear();
		while (lastKeyQueue.poll() != null) ;
		while (lastValueQueue.poll() != null) ;
	}

	@Override
	public Set<K> keySet() {
		this.purgeStale();
		final Set<Ref<K>> referenceSet = this.raw.keySet();
		return new AbstractSet<>() {
			@Override
			public Iterator<K> iterator() {
				final Iterator<Ref<K>> referenceIter = referenceSet.iterator();
				return new Iterator<>() {
					@Override
					public boolean hasNext() {
						return referenceIter.hasNext();
					}

					@Override
					public K next() {
						return unwrap(referenceIter.next());
					}
				};
			}

			@Override
			public int size() {
				return referenceSet.size();
			}
		};
	}

	@Override
	public Collection<V> values() {
		this.purgeStale();
		final Collection<Ref<V>> referenceValues = this.raw.values();
		return new AbstractCollection<>() {
			@Override
			public Iterator<V> iterator() {
				final Iterator<Ref<V>> referenceIter = referenceValues.iterator();
				return new Iterator<>() {
					@Override
					public boolean hasNext() {
						return referenceIter.hasNext();
					}

					@Override
					public V next() {
						return unwrap(referenceIter.next());
					}
				};
			}

			@Override
			public int size() {
				return referenceValues.size();
			}
		};
	}

	@Override
	public Set<Entry<K, V>> entrySet() {
		this.purgeStale();
		final Set<Entry<Ref<K>, Ref<V>>> referenceEntrySet = this.raw.entrySet();
		return new AbstractSet<>() {
			@Override
			public Iterator<Entry<K, V>> iterator() {
				final Iterator<Entry<Ref<K>, Ref<V>>> referenceIter = referenceEntrySet.iterator();
				return new Iterator<>() {
					@Override
					public boolean hasNext() {
						return referenceIter.hasNext();
					}

					@Override
					public Entry<K, V> next() {
						final Entry<Ref<K>, Ref<V>> next = referenceIter.next();
						return new Entry<>() {
							@Override
							public K getKey() {
								return unwrap(next.getKey());
							}

							@Override
							public V getValue() {
								return unwrap(next.getValue());
							}

							@Override
							public V setValue(final V value) {
								return unwrap(next.setValue(wrapValue(value)));
							}
						};
					}
				};
			}

			@Override
			public int size() {
				return referenceEntrySet.size();
			}
		};
	}

	@Override
	public void forEach(final BiConsumer<? super K, ? super V> action) {
		this.purgeStale();
		this.raw.forEach((key, rValue) -> action.accept(key.get(), unwrap(rValue)));
	}

	@Override
	public Iterator<Entry<K, V>> iterator() {
		return entrySet().iterator();
	}

	@Override
	public V compute(final K key, final BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
		this.purgeStale();
		return unwrap(this.raw.compute(wrapKey(key),
			(kReference, vReference) -> wrapValue(remappingFunction.apply(unwrap(kReference), unwrap(vReference)))));
	}

	@Override
	public V merge(final K key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
		this.purgeStale();
		return unwrap(this.raw.merge(wrapKey(key), wrapValue(value),
			(vReference, vReference2) -> wrapValue(remappingFunction.apply(unwrap(vReference), unwrap(vReference2)))));
	}

	/**
	 * 清理中的标记，防止并发清理
	 */
	private final AtomicBoolean purgeState = new AtomicBoolean(false);

	/**
	 * 清除被回收的键和值
	 */
	@SuppressWarnings("unchecked")
	private void purgeStale() {
		if (!purgeState.compareAndSet(false, true)) {
			// issue#4236@Github 在高并发状态下，缓存对象可能被多个线程同时调用，导致多个线程同时执行清理，可能导致ReferenceQueue竞争死锁，
			// 此处设置开关，并发调用时，如果有一个线程正在清理中，则其他线程调用此方法时，直接返回，不进行清理
			return;
		}

		Ref<? extends K> key;
		Ref<? extends V> value;

		try {
			// 清除无效key对应键值对
			while ((key = (Ref<? extends K>) this.lastKeyQueue.poll()) != null) {
				value = this.raw.remove(key);
				if (null != purgeListener) {
					purgeListener.accept(key, value);
				}
			}

			// 清除无效value对应的键值对
			// 按引用身份匹配并条件删除，避免 JDK 8 下 entrySet().removeIf 无条件按 key 删除导致误删刚重算的新值
			while ((value = (Ref<? extends V>) this.lastValueQueue.poll()) != null) {
				final Ref<? extends V> stale = value;
				this.raw.forEach((k, v) -> {
					if (v == stale) {
						this.raw.remove(k, v);
					}
				});
				if (null != purgeListener) {
					purgeListener.accept(null, value);
				}
			}
		} finally {
			purgeState.set(false);
		}
	}

	/**
	 * 根据Reference类型构建key对应的{@link Reference}
	 *
	 * @param key   键
	 * @param queue {@link ReferenceQueue}
	 * @return {@link Reference}
	 */
	abstract Ref<K> wrapKey(final K key, final ReferenceQueue<? super K> queue);

	/**
	 * 根据Reference类型构建value对应的{@link Reference}
	 *
	 * @param value 值
	 * @param queue {@link ReferenceQueue}
	 * @return {@link Reference}
	 */
	abstract Ref<V> wrapValue(final V value, final ReferenceQueue<? super V> queue);

	/**
	 * 根据Reference类型构建key对应的{@link Reference}
	 *
	 * @param key 键
	 * @return {@link Reference}
	 */
	@SuppressWarnings("unchecked")
	private Ref<K> wrapKey(final Object key) {
		return wrapKey((K) key, this.lastKeyQueue);
	}

	/**
	 * 根据Reference类型构建value对应的{@link Reference}
	 *
	 * @param value 键
	 * @return {@link Reference}
	 */
	@SuppressWarnings("unchecked")
	private Ref<V> wrapValue(final Object value) {
		if (null == value) {
			return (Ref<V>) NullRef.NULL;
		}
		return wrapValue((V) value, this.lastValueQueue);
	}

	/**
	 * 去包装对象
	 *
	 * @param <T> 对象类型
	 * @param obj 对象
	 * @return 值
	 */
	private static <T> T unwrap(final Ref<T> obj) {
		return ReferenceUtil.get(obj);
	}

	@SuppressWarnings("rawtypes")
	private static class NullRef implements Ref {
		public static final Object NULL = new NullRef();

		@Override
		public Object get() {
			return null;
		}
	}
}
