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

package cn.hutool.v7.core.map;

import org.junit.jupiter.api.Test;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MapUtilGroupingTest {

	@Test
	void nullIterableReturnsEmptyMutableMap() {
		final Map<String, List<Integer>> result = MapUtil.<String, Integer>grouping(null);

		assertNotNull(result);
		assertTrue(result.isEmpty());
		assertInstanceOf(HashMap.class, result);
		// zero() 返回的是可修改的 Map
		result.put("a", new ArrayList<>());
		assertEquals(1, result.size());
	}

	@Test
	void emptyIterableReturnsEmptyMutableMap() {
		final Map<String, List<Integer>> result = MapUtil.grouping(Collections.<Entry<String, Integer>>emptyList());

		assertNotNull(result);
		assertTrue(result.isEmpty());
		assertInstanceOf(HashMap.class, result);
		result.put("a", new ArrayList<>());
		assertEquals(1, result.size());
	}

	@Test
	void emptyIteratorReturnsEmptyMap() {
		final List<Entry<String, Integer>> entries = new ArrayList<>();
		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void nullIteratorReturnsEmptyMap() {
		final Iterable<Entry<String, Integer>> entries = () -> null;
		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertNotNull(result);
		assertTrue(result.isEmpty());
		assertInstanceOf(HashMap.class, result);
	}

	@Test
	void singleEntryIsGrouped() {
		final List<Entry<String, Integer>> entries = Collections.singletonList(new SimpleEntry<>("a", 1));

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertEquals(1, result.size());
		assertEquals(Collections.singletonList(1), result.get("a"));
	}

	@Test
	void uniqueKeysAreGroupedSeparately() {
		final List<Entry<String, Integer>> entries = Arrays.asList(
			new SimpleEntry<>("a", 1),
			new SimpleEntry<>("b", 2),
			new SimpleEntry<>("c", 3)
		);

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertEquals(3, result.size());
		assertEquals(Collections.singletonList(1), result.get("a"));
		assertEquals(Collections.singletonList(2), result.get("b"));
		assertEquals(Collections.singletonList(3), result.get("c"));
	}

	@Test
	void duplicateKeysAreGroupedInOrder() {
		final List<Entry<String, Integer>> entries = Arrays.asList(
			new SimpleEntry<>("a", 1),
			new SimpleEntry<>("b", 2),
			new SimpleEntry<>("a", 3),
			new SimpleEntry<>("b", 4),
			new SimpleEntry<>("a", 5)
		);

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertEquals(2, result.size());
		assertEquals(Arrays.asList(1, 3, 5), result.get("a"));
		assertEquals(Arrays.asList(2, 4), result.get("b"));
	}

	@Test
	void nullKeyAndNullValueAreSupported() {
		final List<Entry<String, Integer>> entries = Arrays.asList(
			new SimpleEntry<>(null, 1),
			new SimpleEntry<>("a", null),
			new SimpleEntry<>(null, 2),
			new SimpleEntry<>("a", null)
		);

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertEquals(2, result.size());
		assertEquals(Arrays.asList(1, 2), result.get(null));
		assertEquals(Arrays.<Integer>asList(null, null), result.get("a"));
	}

	@Test
	void mapEntrySetIsGrouped() {
		final Map<String, Integer> source = new LinkedHashMap<>();
		source.put("a", 1);
		source.put("b", 2);

		final Map<String, List<Integer>> result = MapUtil.grouping(source.entrySet());

		assertEquals(2, result.size());
		assertEquals(Collections.singletonList(1), result.get("a"));
		assertEquals(Collections.singletonList(2), result.get("b"));
	}

	@Test
	void customIterableIsConsumedOnce() {
		final List<Entry<String, Integer>> data = Arrays.asList(
			new SimpleEntry<>("a", 1),
			new SimpleEntry<>("a", 2)
		);
		final int[] iteratorCallCount = {0};
		final Iterable<Entry<String, Integer>> entries = () -> {
			iteratorCallCount[0]++;
			return data.iterator();
		};

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertEquals(1, iteratorCallCount[0]);
		assertEquals(Arrays.asList(1, 2), result.get("a"));
	}

	@Test
	void sourceEntriesAreNotModified() {
		final List<Entry<String, Integer>> entries = new ArrayList<>();
		entries.add(new SimpleEntry<>("a", 1));
		entries.add(new SimpleEntry<>("a", 2));

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertEquals(2, entries.size());
		assertEquals(1, result.size());
		assertEquals(Arrays.asList(1, 2), result.get("a"));
	}

	@Test
	void nullEntryThrowsNullPointerException() {
		final List<Entry<String, Integer>> entries = new ArrayList<>();
		entries.add(new SimpleEntry<>("a", 1));
		entries.add(null);

		assertThrows(NullPointerException.class, () -> MapUtil.grouping(entries));
	}

	@Test
	void groupingProducesMutableLists() {
		final List<Entry<String, Integer>> entries = Collections.singletonList(new SimpleEntry<>("a", 1));

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);
		final List<Integer> values = result.get("a");
		values.add(2);

		assertEquals(Arrays.asList(1, 2), result.get("a"));
	}

	@Test
	void iteratorWithoutRemainingElementsIsHandledByIteratorBranch() {
		final Iterator<Entry<String, Integer>> iterator = new Iterator<>() {
			@Override
			public boolean hasNext() {
				return false;
			}

			@Override
			public Entry<String, Integer> next() {
				throw new IllegalStateException("should not be called");
			}
		};
		final Iterable<Entry<String, Integer>> entries = () -> iterator;

		final Map<String, List<Integer>> result = MapUtil.grouping(entries);

		assertNotNull(result);
		assertTrue(result.isEmpty());
	}
}
