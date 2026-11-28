package cn.hutool.core.convert;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.TypeReference;
import org.junit.jupiter.api.Test;

import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;

public class Issue4383ConverterTest {

	@Test
	public void declaredTypeConverterTest() throws NoSuchFieldException {
		final Item groupItem = new Item();
		final Item arrayItem = new Item();
		final ConverterRegistry registry = ConverterRegistry.getInstance();
		registry.putCustom(Response.class.getField("groups").getGenericType(),
				(value, fallback) -> Collections.singletonMap("A", Collections.singletonList(groupItem)));
		final ParameterizedType arraysType = (ParameterizedType) Response.class.getField("arrays").getGenericType();
		registry.putCustom(arraysType.getActualTypeArguments()[1], (value, fallback) -> new Item[]{arrayItem});

		final Map<String, List<Item>> values = Collections.singletonMap("A", Collections.singletonList(new Item()));
		final Map<String, Map<String, List<Item>>> source = new HashMap<>();
		source.put("groups", values);
		source.put("arrays", values);

		final Response<Item> fromTypeReference = Convert.convert(new TypeReference<Response<Item>>() {}, source);
		for (final Response<Item> response : Arrays.asList(fromTypeReference, BeanUtil.toBean(source, ItemResponse.class))) {
			assertSame(groupItem, response.groups.get("A").get(0));
			assertSame(arrayItem, response.arrays.get("A")[0]);
		}
	}

	public static class Response<T> {
		public Map<String, List<T>> groups;
		public Map<String, T[]> arrays;
	}

	public static class ItemResponse extends Response<Item> {
	}

	public static class Item {
	}
}
