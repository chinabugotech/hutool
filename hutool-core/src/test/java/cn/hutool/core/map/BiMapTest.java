package cn.hutool.core.map;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class BiMapTest {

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

	@Test
	public void getTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		biMap.put("bbb", 222);

		assertEquals(new Integer(111), biMap.get("aaa"));
		assertEquals(new Integer(222), biMap.get("bbb"));

		assertEquals("aaa", biMap.getKey(111));
		assertEquals("bbb", biMap.getKey(222));
	}

	@Test
	public void computeIfAbsentTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		biMap.put("bbb", 222);

		biMap.computeIfAbsent("ccc", s -> 333);
		assertEquals(new Integer(333), biMap.get("ccc"));
		assertEquals("ccc", biMap.getKey(333));
	}

	@Test
	public void putIfAbsentTest(){
		final BiMap<String, Integer> biMap = new BiMap<>(new HashMap<>());
		biMap.put("aaa", 111);
		biMap.put("bbb", 222);

		biMap.putIfAbsent("ccc", 333);
		assertEquals(new Integer(333), biMap.get("ccc"));
		assertEquals("ccc", biMap.getKey(333));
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

		biMap.putAll(Collections.singletonMap("aaa", 222));
		assertNull(biMap.getKey(111));
		assertEquals("aaa", biMap.getKey(222));
	}
}
