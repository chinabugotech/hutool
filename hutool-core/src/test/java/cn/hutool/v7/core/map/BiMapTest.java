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

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.*;

public class BiMapTest {

	@Test
	public void getTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		biMap.put("bbb", 222);

		Assertions.assertEquals(Integer.valueOf(111), biMap.get("aaa"));
		Assertions.assertEquals(Integer.valueOf(222), biMap.get("bbb"));

		Assertions.assertEquals("aaa", biMap.getKey(111));
		Assertions.assertEquals("bbb", biMap.getKey(222));
	}

	@Test
	public void computeIfAbsentTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		biMap.put("bbb", 222);

		biMap.computeIfAbsent("ccc", s -> 333);
		Assertions.assertEquals(Integer.valueOf(333), biMap.get("ccc"));
		Assertions.assertEquals("ccc", biMap.getKey(333));
	}

	@Test
	public void putIfAbsentTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		biMap.put("bbb", 222);

		biMap.putIfAbsent("ccc", 333);
		Assertions.assertEquals(Integer.valueOf(333), biMap.get("ccc"));
		Assertions.assertEquals("ccc", biMap.getKey(333));
	}

	@Test
	public void conditionalRemoveBeforeInverseLookupTest() {
		final BiMap<String, Integer> map = new BiMap<>(new HashMap<>());
		map.put("a", 1);

		assertFalse(map.remove("a", 2));
		assertTrue(map.remove("a", 1));
		assertFalse(map.containsKey("a"));
		assertNull(map.getKey(1));
	}

	@Test
	public void conditionalRemovePreservesLookupForOtherKeyTest() {
		final BiMap<String, Integer> map = new BiMap<>(new LinkedHashMap<>());
		map.put("first", 1);
		map.put("second", 1);
		assertEquals("second", map.getKey(1));

		assertTrue(map.remove("second", 1));
		assertEquals("first", map.getKey(1));
	}

	@Test
	public void replaceTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		assertEquals("aaa", biMap.getKey(111));

		assertEquals(Integer.valueOf(111), biMap.replace("aaa", 222));
		assertNull(biMap.getKey(111));
		assertEquals("aaa", biMap.getKey(222));
	}

	@Test
	public void conditionalReplaceTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		assertEquals("aaa", biMap.getKey(111));

		assertFalse(biMap.replace("aaa", 333, 222));
		assertEquals("aaa", biMap.getKey(111));
		assertTrue(biMap.replace("aaa", 111, 222));
		assertNull(biMap.getKey(111));
		assertEquals("aaa", biMap.getKey(222));
	}

	@Test
	public void replaceAllTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		biMap.put("bbb", 222);
		assertEquals("aaa", biMap.getKey(111));

		biMap.replaceAll((key, value) -> value + 1);
		assertNull(biMap.getKey(111));
		assertEquals("aaa", biMap.getKey(112));
		assertEquals("bbb", biMap.getKey(223));
	}

	@Test
	public void putAllOverwriteTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		assertEquals("aaa", biMap.getKey(111));

		//noinspection RedundantCollectionOperation
		biMap.putAll(Collections.singletonMap("aaa", 222));
		assertNull(biMap.getKey(111));
		assertEquals("aaa", biMap.getKey(222));
	}

	@Test
	public void removePreservesLookupForOtherKeyTest() {
		final BiMap<String, Integer> map = new BiMap<>(new LinkedHashMap<>());
		map.put("first", 1);
		map.put("second", 1);
		assertEquals("second", map.getKey(1));

		assertEquals(Integer.valueOf(1), map.remove("second"));
		assertEquals("first", map.getKey(1));
		assertEquals(Integer.valueOf(1), map.remove("first"));
		assertNull(map.getKey(1));
	}

	@Test
	public void removeNullValueTest() {
		final BiMap<String, Integer> map = new BiMap<>(new HashMap<>());
		map.put("a", null);
		assertEquals("a", map.getKey(null));

		map.remove("a");
		assertFalse(map.getInverse().containsKey(null));
	}

	@Test
	public void cloneTest() throws CloneNotSupportedException {
		final BiMap<String, Integer> map = new BiMap<>(new HashMap<>());
		map.put("a", 1);
		assertEquals("a", map.getKey(1));

		final BiMap<String, Integer> copy = map.clone();
		assertEquals("a", copy.getKey(1));
		copy.put("b", 2);
		assertEquals("b", copy.getKey(2));
		assertFalse(map.containsKey("b"));
		assertNull(map.getKey(2));

		map.put("c", 3);
		assertNull(copy.getKey(3));
	}
}
