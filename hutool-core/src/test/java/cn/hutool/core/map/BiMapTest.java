package cn.hutool.core.map;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;

public class BiMapTest {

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
