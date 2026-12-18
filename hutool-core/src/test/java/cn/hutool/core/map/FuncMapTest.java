package cn.hutool.core.map;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

public class FuncMapTest {

	@Test
	public void putGetTest(){
		final FuncMap<Object, Object> map = new FuncMap<>(HashMap::new,
				(key)->key.toString().toLowerCase(),
				(value)->value.toString().toUpperCase());

		map.put("aaa", "b");
		map.put("BBB", "c");

		assertEquals("B", map.get("aaa"));
		assertEquals("C", map.get("bbb"));
	}

	@Test
	public void computeMethodsShouldTransformValuesTest(){
		final FuncMap<String, String> map = createStringFuncMap();

		assertEquals("VALUE", map.compute("KEY", (key, value) -> {
			assertEquals("KEY", key);
			assertNull(value);
			return "value";
		}));
		assertEquals("VALUE", map.get("key"));

		assertEquals("VALUE2", map.computeIfPresent("KEY", (key, value) -> {
			assertEquals("KEY", key);
			assertEquals("VALUE", value);
			return "value2";
		}));
		assertEquals("VALUE2", map.get("key"));

		assertNull(map.compute("key", (key, value) -> null));
		assertFalse(map.containsKey("key"));

		assertEquals("VALUE3", map.computeIfAbsent("KEY", key -> {
			assertEquals("KEY", key);
			return "value3";
		}));
		assertEquals("VALUE3", map.get("key"));
	}

	@Test
	public void computeIfAbsentShouldAllowNullResultTest(){
		final FuncMap<String, String> map = createStringFuncMap();
		assertNull(map.computeIfAbsent("key", key -> null));
		assertFalse(map.containsKey("key"));
	}

	@Test
	public void mergeShouldTransformValuesTest(){
		final FuncMap<String, String> map = createStringFuncMap();
		map.put("KEY", "value");

		assertEquals("VALUE-MERGED", map.merge("key", "merged", (oldValue, newValue) -> {
			assertEquals("VALUE", oldValue);
			assertEquals("MERGED", newValue);
			return "value-merged";
		}));
		assertEquals("VALUE-MERGED", map.get("key"));
	}

	private static FuncMap<String, String> createStringFuncMap() {
		return new FuncMap<>(HashMap::new,
				key -> key.toString().toLowerCase(),
				value -> value.toString().toUpperCase());
	}
}
