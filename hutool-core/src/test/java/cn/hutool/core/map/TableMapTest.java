package cn.hutool.core.map;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class TableMapTest {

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

	@Test
	public void getTest(){
		final TableMap<String, Integer> tableMap = new TableMap<>(16);
		tableMap.put("aaa", 111);
		tableMap.put("bbb", 222);

		assertEquals(new Integer(111), tableMap.get("aaa"));
		assertEquals(new Integer(222), tableMap.get("bbb"));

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
}
