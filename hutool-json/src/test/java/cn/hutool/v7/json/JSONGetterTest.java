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

package cn.hutool.v7.json;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link JSONGetter#getJSONArray(Object)}单元测试
 */
public class JSONGetterTest {

	/**
	 * 简单JSONGetter实现，用于直接测试接口的default方法逻辑
	 */
	private static final class MapJSONGetter implements JSONGetter<String> {
		private final Map<String, JSON> map = new LinkedHashMap<>();

		public void put(final String key, final JSON value) {
			this.map.put(key, value);
		}

		@Override
		public JSON getJSON(final String key) {
			return this.map.get(key);
		}
	}

	/**
	 * key不存在或key对应值为null时，返回null
	 */
	@Test
	public void getJSONArrayNullTest() {
		// key不存在
		final JSONObject json = JSONUtil.ofObj().putValue("name", "hutool");
		assertNull(json.getJSONArray("list"));

		// key存在，值为null
		final JSONObject nullValueJson = JSONUtil.ofObj(JSONConfig.of().setIgnoreNullValue(false)).putNull("list");
		assertNull(nullValueJson.getJSONArray("list"));

		// 空JSONObject上取值
		assertNull(JSONUtil.ofObj().getJSONArray("list"));
	}

	/**
	 * 值为JSONObject时，转为[{k1:v1},{k2:v2},...]形式的JSONArray
	 */
	@Test
	public void getJSONArrayFromJSONObjectTest() {
		final JSONObject json = JSONUtil.parseObj("{\"list\":{\"a\":1,\"b\":2}}");
		final JSONArray array = json.getJSONArray("list");

		assertEquals(2, array.size());
		assertTrue(array.get(0) instanceof JSONObject);
		assertTrue(array.get(1) instanceof JSONObject);
		assertEquals("{\"a\":1}", array.get(0).toString());
		assertEquals("{\"b\":2}", array.get(1).toString());

		// 单键值对的对象
		final JSONObject singleJson = JSONUtil.parseObj("{\"list\":{\"key\":\"value\"}}");
		final JSONArray singleArray = singleJson.getJSONArray("list");
		assertEquals(1, singleArray.size());
		assertEquals("{\"key\":\"value\"}", singleArray.get(0).toString());
	}

	/**
	 * 值为空JSONObject时，返回空的JSONArray
	 */
	@Test
	public void getJSONArrayFromEmptyJSONObjectTest() {
		final JSONObject json = JSONUtil.parseObj("{\"list\":{}}");
		final JSONArray array = json.getJSONArray("list");

		assertEquals(0, array.size());
		assertTrue(array.isEmpty());
	}

	/**
	 * 值为JSONArray时，直接返回此对象本身
	 */
	@Test
	public void getJSONArrayFromJSONArrayTest() {
		final JSONObject json = JSONUtil.parseObj("{\"list\":[1,\"a\",true,null]}");
		final JSONArray raw = (JSONArray) json.get("list");
		final JSONArray array = json.getJSONArray("list");

		// 值本身为JSONArray，返回同一实例
		assertSame(raw, array);
		assertEquals(4, array.size());
		assertEquals("[1,\"a\",true,null]", array.toString());
	}

	/**
	 * 值为嵌套JSONArray时，通过JSONArray的索引key获取，返回嵌套数组本身
	 */
	@Test
	public void getJSONArrayFromNestedArrayTest() {
		// JSONArray本身实现了JSONGetter<Integer>
		final JSONArray json = JSONUtil.parseArray("[[1,2],[3]]");
		final JSONArray nested = (JSONArray) json.get(0);

		assertSame(nested, json.getJSONArray(0));
		assertNull(json.getJSONArray(2));
		assertEquals("[1,2]", nested.toString());
	}

	/**
	 * 值为JSONPrimitive时，无法转换为JSONArray，抛出{@link ClassCastException}
	 */
	@Test
	public void getJSONArrayFromPrimitiveTest() {
		// 字符串类型值
		final JSONObject json = JSONUtil.parseObj("{\"list\":\"abc\"}");
		assertThrows(ClassCastException.class, () -> json.getJSONArray("list"));

		// 数字类型值
		final JSONObject numberJson = JSONUtil.parseObj("{\"list\":123}");
		assertThrows(ClassCastException.class, () -> numberJson.getJSONArray("list"));

		// 数组中的原始类型值
		final JSONArray arrayJson = JSONUtil.parseArray("[123]");
		assertThrows(ClassCastException.class, () -> arrayJson.getJSONArray(0));
	}

	/**
	 * 通过自定义JSONGetter实现，直接测试接口default方法的各分支逻辑
	 */
	@Test
	public void getJSONArrayByCustomGetterTest() {
		final MapJSONGetter getter = new MapJSONGetter();

		// key不存在，返回null
		assertNull(getter.getJSONArray("list"));

		// key对应值为null，返回null
		getter.put("list", null);
		assertNull(getter.getJSONArray("list"));

		// 值为JSONObject，转为JSONArray
		final JSONObject obj = JSONUtil.parseObj("{\"a\":1,\"b\":2}");
		getter.put("obj", obj);
		final JSONArray array = getter.getJSONArray("obj");
		assertEquals(2, array.size());
		assertEquals("{\"a\":1}", array.get(0).toString());
		assertEquals("{\"b\":2}", array.get(1).toString());

		// 值为JSONArray，返回同一实例
		final JSONArray raw = JSONUtil.parseArray("[1,2,3]");
		getter.put("array", raw);
		assertSame(raw, getter.getJSONArray("array"));

		// 值为JSONPrimitive，抛出ClassCastException
		getter.put("primitive", JSONFactory.getInstance().ofPrimitive("abc"));
		assertThrows(ClassCastException.class, () -> getter.getJSONArray("primitive"));
	}
}
