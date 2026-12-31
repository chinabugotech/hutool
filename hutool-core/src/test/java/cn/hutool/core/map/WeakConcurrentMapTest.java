package cn.hutool.core.map;

import cn.hutool.core.map.reference.WeakKeyValueConcurrentMap;
import cn.hutool.core.map.reference.WeakKeyConcurrentMap;
import cn.hutool.core.thread.ConcurrencyTester;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WeakConcurrentMapTest {

	@Test
	public void putAndGetTest(){
		final WeakKeyValueConcurrentMap<Object, Object> map = new WeakKeyValueConcurrentMap<>();
		Object
				key1 = new Object(), value1 = new Object(),
				key2 = new Object(), value2 = new Object(),
				key3 = new Object(), value3 = new Object(),
				key4 = new Object(), value4 = new Object();
		map.put(key1, value1);
		map.put(key2, value2);
		map.put(key3, value3);
		map.put(key4, value4);

		assertEquals(value1, map.get(key1));
		assertEquals(value2, map.get(key2));
		assertEquals(value3, map.get(key3));
		assertEquals(value4, map.get(key4));

		// 清空引用
		//noinspection UnusedAssignment
		key1 = null;
		//noinspection UnusedAssignment
		key2 = null;

		System.gc();
		ThreadUtil.sleep(200L);

		assertEquals(2, map.size());
	}

	@Test
	public void getConcurrencyTest(){
		final WeakKeyValueConcurrentMap<String, String> cache = new WeakKeyValueConcurrentMap<>();
		final ConcurrencyTester tester = new ConcurrencyTester(9000);
		tester.test(()-> cache.computeIfAbsent("aaa" + RandomUtil.randomInt(2), (key)-> "aaaValue"));

		assertTrue(tester.getInterval() > 0);
		String value = ObjectUtil.defaultIfNull(cache.get("aaa0"), cache.get("aaa1"));
		assertEquals("aaaValue", value);
	}

	@Test
	public void removeByKeyAndValueTest(){
		final WeakKeyConcurrentMap<String, String> weakKeyMap = new WeakKeyConcurrentMap<>();
		weakKeyMap.put("key", "value");
		assertFalse(weakKeyMap.remove("key", "other"));
		assertEquals("value", weakKeyMap.get("key"));
		assertTrue(weakKeyMap.remove("key", "value"));
		assertTrue(weakKeyMap.isEmpty());

		final WeakKeyValueConcurrentMap<String, String> weakKeyValueMap = new WeakKeyValueConcurrentMap<>();
		weakKeyValueMap.put("key", "value");
		assertFalse(weakKeyValueMap.remove("key", "other"));
		assertEquals("value", weakKeyValueMap.get("key"));
		assertTrue(weakKeyValueMap.remove("key", "value"));
		assertTrue(weakKeyValueMap.isEmpty());

		weakKeyValueMap.put("null", null);
		assertTrue(weakKeyValueMap.remove("null", null));
		assertTrue(weakKeyValueMap.isEmpty());
	}
}
