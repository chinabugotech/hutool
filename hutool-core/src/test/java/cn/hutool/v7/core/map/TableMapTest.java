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

import static org.junit.jupiter.api.Assertions.*;

public class TableMapTest {

	@Test
	public void getTest(){
		final TableMap<String, Integer> tableMap = new TableMap<>(16);
		tableMap.put("aaa", 111);
		tableMap.put("bbb", 222);

		assertEquals(Integer.valueOf(111), tableMap.get("aaa"));
		assertEquals(Integer.valueOf(222), tableMap.get("bbb"));

		assertEquals("aaa", tableMap.getKey(111));
		assertEquals("bbb", tableMap.getKey(222));
	}

	@SuppressWarnings("OverwrittenKey")
	@Test
	public void removeTest() {
		final TableMap<String, Integer> tableMap = new TableMap<>(16);
		tableMap.put("a", 111);
		tableMap.put("a", 222);
		tableMap.put("a", 222);

		tableMap.remove("a");

		assertEquals(0, tableMap.size());
	}

	@SuppressWarnings("OverwrittenKey")
	@Test
	public void removeTest2() {
		final TableMap<String, Integer> tableMap = new TableMap<>(16);
		tableMap.put("a", 111);
		tableMap.put("a", 222);
		tableMap.put("a", 222);

		tableMap.remove("a", 222);

		assertEquals(1, tableMap.size());
	}

	@Test
	public void computeIfPresentReturnsUpdatedValueTest() {
		final TableMap<String, Integer> tableMap = new TableMap<>();
		tableMap.put("a", 1);

		assertEquals(Integer.valueOf(2), tableMap.computeIfPresent("a", (key, value) -> value + 1));
		assertEquals(Integer.valueOf(2), tableMap.get("a"));
		assertNull(tableMap.computeIfPresent("a", (key, value) -> null));
		assertFalse(tableMap.containsKey("a"));
	}

	@Test
	public void computeIfPresentReturnsLastUpdatedValueForDuplicateKeysTest() {
		final TableMap<String, Integer> tableMap = new TableMap<>();
		tableMap.put("a", 1);
		tableMap.put("a", 3);

		assertEquals(Integer.valueOf(4), tableMap.computeIfPresent("a", (key, value) -> value == 1 ? null : value + 1));
		assertEquals(Integer.valueOf(4), tableMap.get("a"));
		assertEquals(1, tableMap.size());
	}
}
