package cn.hutool.json;

import cn.hutool.core.lang.TypeReference;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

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
	public void nestedGenericArrayTest() {
		final String json = "{\"arrays\":{\"A\":[{\"name\":\"apple\"}]},\"items\":[{\"name\":\"pear\"}]}";
		final Response<Item> response = JSONUtil.toBean(json, new TypeReference<Response<Item>>() {}, false);
		assertEquals("pear", response.items[0].name);
		assertEquals("apple", response.arrays.get("A")[0].name);
	}

	@Test
	public void nestedGenericDeserializerTest() throws NoSuchFieldException {
		final String json = "{\"groups\":{\"A\":[{\"name\":\"apple\"}]}}";
		final TypeReference<CustomResponse<CustomItem>> target = new TypeReference<CustomResponse<CustomItem>>() {};
		final CustomItem resolved = new CustomItem();
		final CustomItem declared = new CustomItem();
		JSONUtil.putDeserializer(new TypeReference<Map<String, List<CustomItem>>>() {}.getType(),
				value -> Collections.singletonMap("A", Collections.singletonList(resolved)));
		assertSame(resolved, JSONUtil.toBean(json, target, false).groups.get("A").get(0));

		JSONUtil.putDeserializer(CustomResponse.class.getField("groups").getGenericType(),
				value -> Collections.singletonMap("A", Collections.singletonList(declared)));
		assertSame(declared, JSONUtil.toBean(json, target, false).groups.get("A").get(0));
	}

	public static class CustomResponse<T> {
		public Map<String, List<T>> groups;
	}

	public static class Response<T> {
		public Map<String, List<T>> groups;
		public List<T> rows;
		public Map<String, T[]> arrays;
		public T[] items;
	}

	public static class CustomItem {
		public String name;
	}

	public static class Item {
		public String name;
	}
}
