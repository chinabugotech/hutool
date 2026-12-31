package cn.hutool.json;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.TypeUtil;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class Issue4383Test {

	@Test
	public void nestedGenericBeanTest() {
		final String json = "{\"groups\":{\"A\":[{\"name\":\"apple\"}]},\"rows\":[{\"name\":\"pear\"}]}";
		final Response<Item> response = JSONUtil.toBean(json, new TypeReference<Response<Item>>() {}, false);

		assertEquals("pear", response.rows.get(0).name);
		assertEquals("apple", response.groups.get("A").get(0).name);
	}

	@Test
	public void nestedGenericBindingsTest() {
		final String json = "{\"groups\":{\"A\":[\"42\"]}}";
		final Response<String> strings = JSONUtil.toBean(json, new TypeReference<Response<String>>() {}, false);
		final Response<Long> longs = JSONUtil.toBean(json, new TypeReference<Response<Long>>() {}, false);

		assertEquals("42", strings.groups.get("A").get(0));
		assertEquals(Long.valueOf(42), longs.groups.get("A").get(0));
	}

	@Test
	public void nestedGenericMapTest() {
		final String json = "{\"groups\":{\"A\":[{\"RED\":\"42\"}]}}";
		final EnumMap<Color, Long> enumMap = JSONUtil.toBean(json, new TypeReference<Response<EnumMap<Color, Long>>>() {}, false).groups.get("A").get(0);
		final SortedMap<String, Long> sorted = JSONUtil.toBean(json, new TypeReference<Response<SortedMap<String, Long>>>() {}, false).groups.get("A").get(0);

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
		final Response<Item> response = JSONUtil.toBean(json, new TypeReference<Response<Item>>() {}, false);
		assertEquals("pear", response.items[0].name);
	}

	@Test
	public void genericMatrixAfterVectorTest() {
		final String json = "{\"child\":{\"vector\":[\"1\"],\"matrix\":[[\"2\"]]}}";
		final MatrixResponse<Long> response = JSONUtil.toBean(json, new TypeReference<MatrixResponse<Long>>() {}, false);

		assertEquals(Long.valueOf(2), response.child.matrix[0][0]);
	}

	@Test
	public void declaredArrayDeserializerTest() throws NoSuchFieldException {
		final Long[] expected = {997L};
		JSONUtil.putDeserializer(TypeUtil.getTypeArgument(ArrayResponse.class.getField("box").getGenericType()), value -> expected);
		final String json = "{\"box\":{\"value\":[\"42\"]}}";

		assertSame(expected, JSONUtil.toBean(json, new TypeReference<ArrayResponse<Long>>() {}, false).box.value);
	}

	@Test
	public void nestedGenericDeserializerTest() throws NoSuchFieldException {
		final String json = "{\"groups\":{\"A\":[{\"name\":\"apple\"}]}}";
		final TypeReference<CustomResponse<CustomItem>> target = new TypeReference<CustomResponse<CustomItem>>() {};
		final CustomItem declared = new CustomItem();
		JSONUtil.putDeserializer(CustomResponse.class.getField("groups").getGenericType(),
				value -> Collections.singletonMap("A", Collections.singletonList(declared)));
		assertSame(declared, JSONUtil.toBean(json, target, false).groups.get("A").get(0));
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
		public void setGroups(Map<String, List<Item>> groups) {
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
