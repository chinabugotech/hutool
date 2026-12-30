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

package cn.hutool.v7.core.convert;

import cn.hutool.v7.core.reflect.ParameterizedTypeImpl;
import cn.hutool.v7.core.reflect.TypeReference;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

public class Issue4383ConverterTest {
	@Test
	public void enumMapTest() {
		final EnumMap<Color, Long> source = new EnumMap<>(Color.class);
		source.put(Color.RED, 42L);
		final EnumMap<Color, Long> target = ConvertUtil.convert(
				new TypeReference<Groups<EnumMap<Color, Long>>>() {}, groupsOf(source))
			.groups.get("A").get(0);
		assertEquals(source, target);
		assertNotSame(source, target);
	}

	@Test
	public void enumMapToStringKeyTest() {
		final EnumMap<Color, Long> source = new EnumMap<>(Color.class);
		source.put(Color.RED, 42L);
		assertEquals(Collections.singletonMap("RED", 42L), ConvertUtil.toMap(String.class, Long.class, source));
	}

	@Test
	public void enumMapWithoutKeyTypeTest() {
		assertEquals(Collections.singletonMap("RED", 42L),
			ConvertUtil.toMap(EnumMap.class, null, Long.class, Collections.singletonMap("RED", "42")));
	}

	@Test
	public void enumKeyHashMapTest() {
		final HashMap<Color, Long> target = ConvertUtil.convert(
			new TypeReference<HashMap<Color, Long>>() {}, Collections.singletonMap("RED", "42"));
		assertEquals(HashMap.class, target.getClass());
		assertEquals(Long.valueOf(42), target.get(Color.RED));
	}

	@Test
	public void missingKeyBoundTest() {
		final Type keyType = (Type) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{TypeVariable.class},
			(proxy, method, args) -> {
				throw new TypeNotPresentException("Plugin", null);
			});
		final Type targetType = new ParameterizedTypeImpl(new Type[]{keyType, Long.class}, null, HashMap.class);
		assertEquals(Collections.singletonMap("a", 42L),
			ConvertUtil.convert(targetType, Collections.singletonMap("a", "42")));
	}

	@Test
	public void sortedMapTest() {
		final SortedMap<String, Long> source = new TreeMap<>(Comparator.reverseOrder());
		source.put("a", 1L);
		source.put("b", 2L);
		final SortedMap<String, Long> target = ConvertUtil.convert(
				new TypeReference<Groups<SortedMap<String, Long>>>() {}, groupsOf(source))
			.groups.get("A").get(0);
		assertEquals(TreeMap.class, target.getClass());
		assertEquals(source, target);
	}

	@Test
	public void sortedMapValueTest() {
		final Map<String, Long> map = ConvertUtil.convert(
			new TypeReference<Map<String, SortedMap<String, Long>>>() {},
			Collections.singletonMap("A", new TreeMap<>(Collections.singletonMap("a", "42")))).get("A");
		assertEquals(Long.valueOf(42), map.get("a"));
	}

	@Test
	public void blockingQueueTest() {
		final BlockingQueue<Long> source = new LinkedBlockingQueue<>(Arrays.asList(42L, 43L));
		final BlockingQueue<Long> target = ConvertUtil.convert(
				new TypeReference<Groups<BlockingQueue<Long>>>() {}, groupsOf(source))
			.groups.get("A").get(0);
		assertEquals(Long.valueOf(42), target.poll());
	}

	private static Map<String, Object> groupsOf(final Object item) {
		return Collections.singletonMap("groups", Collections.singletonMap("A", Collections.singletonList(item)));
	}

	public enum Color {
		RED
	}

	public static class Groups<T> {
		public Map<String, List<T>> groups;
	}
}
