/*
 * Copyright (c) 2026 Hutool Team.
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

package cn.hutool.v7.json.issues;

import cn.hutool.v7.core.reflect.TypeReference;
import cn.hutool.v7.json.JSONUtil;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4383Test {
	@Test
	public void nestedGenericBeanTest() {
		final String json = "{\"groups\":{\"A\":[{\"name\":\"apple\"}]},\"rows\":[{\"name\":\"pear\"}]}";
		final Response<Item> response = JSONUtil.toBean(json, new TypeReference<Response<Item>>() {});

		assertEquals("pear", response.rows.get(0).name);
		assertEquals("apple", response.groups.get("A").get(0).name);
	}

	@Test
	public void nestedGenericBindingsTest() {
		final String json = "{\"groups\":{\"A\":[\"42\"]}}";
		final Response<String> strings = JSONUtil.toBean(json, new TypeReference<Response<String>>() {});
		final Response<Long> longs = JSONUtil.toBean(json, new TypeReference<Response<Long>>() {});

		assertEquals("42", strings.groups.get("A").get(0));
		assertEquals(Long.valueOf(42), longs.groups.get("A").get(0));
	}

	@Test
	public void nestedGenericMapTest() {
		final String json = "{\"groups\":{\"A\":[{\"RED\":\"42\"}]}}";
		final Response<EnumMap<Color, Long>> enumResponse = JSONUtil.toBean(json,
			new TypeReference<Response<EnumMap<Color, Long>>>() {});
		final Response<SortedMap<String, Long>> sortedResponse = JSONUtil.toBean(json,
			new TypeReference<Response<SortedMap<String, Long>>>() {});

		final EnumMap<Color, Long> enumMap = enumResponse.groups.get("A").get(0);
		final SortedMap<String, Long> sorted = sortedResponse.groups.get("A").get(0);

		assertEquals(Long.valueOf(42), enumMap.get(Color.RED));
		assertEquals("RED", sorted.firstKey());
	}

	@Test
	public void nestedGenericSubclassTest() {
		final String json = "{\"groups\":{\"A\":[{\"name\":\"apple\"}]}}";
		final ItemResponse response = JSONUtil.toBean(json, ItemResponse.class);

		assertEquals("apple", response.groups.get("A").get(0).name);
	}

	@Test
	public void directGenericArrayTest() {
		final String json = "{\"items\":[{\"name\":\"pear\"}]}";
		final Response<Item> response = JSONUtil.toBean(json, new TypeReference<Response<Item>>() {});
		assertEquals("pear", response.items[0].name);
	}

	@Test
	public void genericMatrixAfterVectorTest() {
		final String json = "{\"child\":{\"vector\":[\"1\"],\"matrix\":[[\"2\"]]}}";
		final MatrixResponse<Long> response = JSONUtil.toBean(json, new TypeReference<MatrixResponse<Long>>() {});

		assertEquals(Long.valueOf(2), response.child.matrix[0][0]);
	}

	public enum Color {
		RED
	}

	public static class CustomResponse<T> {
		public Map<String, List<T>> groups;
	}

	public static class Response<T> {
		public Map<String, List<T>> groups;
		public List<T> rows;
		public T[] items;
	}

	public static class ItemResponse extends Response<Item> {
		public void setGroups(final Map<String, List<Item>> groups) {
			this.groups = groups;
		}
	}

	public static class MatrixResponse<T> {
		public Matrix<List<T>, T> child;
	}

	public static class Matrix<K, U> {
		public U[] vector;
		public U[][] matrix;
	}

	public static class ArrayResponse<T> {
		public Box<T[]> box;
	}

	public static class Box<U> {
		public U value;
	}

	public static class CustomItem {
		public String name;
	}

	public static class Item {
		public String name;
	}
}
