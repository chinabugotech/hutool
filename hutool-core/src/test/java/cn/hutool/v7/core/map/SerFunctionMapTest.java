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

import java.util.HashMap;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

public class SerFunctionMapTest {

	@Test
	public void putGetTest(){
		final FuncMap<Object, Object> map = new FuncMap<>(HashMap::new,
				(key)->key.toString().toLowerCase(Locale.ROOT),
				(value)->value.toString().toUpperCase(Locale.ROOT));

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

		assertEquals("value-merged", map.merge("key", "merged", (oldValue, newValue) -> {
			assertEquals("VALUE", oldValue);
			assertEquals("MERGED", newValue);
			return "value-merged";
		}));
		assertEquals("value-merged", map.get("key"));
	}

	private static FuncMap<String, String> createStringFuncMap() {
		return new FuncMap<>(HashMap::new,
			key -> key.toString().toLowerCase(),
			value -> null == value ? null : value.toString().toUpperCase());
	}
}
