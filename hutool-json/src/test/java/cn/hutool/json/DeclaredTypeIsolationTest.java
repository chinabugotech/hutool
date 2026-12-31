package cn.hutool.json;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.convert.ConverterRegistry;
import cn.hutool.core.lang.ParameterizedTypeImpl;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.TypeUtil;
import org.junit.jupiter.api.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DeclaredTypeIsolationTest {
	public static class Box<U> { public U value; }
	public static class A<T> { public Box<List<T>> box; }
	public static class B<T> { public Box<List<T>> box; }
	public static class Plain { public Box<List<Long>> box; }

	private static Type listType(Class<?> owner) throws NoSuchFieldException {
		return ((ParameterizedType) owner.getField("box").getGenericType()).getActualTypeArguments()[0];
	}

	@Test
	public void separateJsonDeserializers() throws Exception {
		JSONUtil.putDeserializer(listType(A.class), json -> Collections.singletonList(111L));
		JSONUtil.putDeserializer(listType(B.class), json -> Collections.singletonList(222L));
		final String json = "{\"box\":{\"value\":[42]}}";
		final A<Long> a = JSONUtil.toBean(json, new TypeReference<A<Long>>() {}, false);
		final B<Long> b = JSONUtil.toBean(json, new TypeReference<B<Long>>() {}, false);
		final Plain plain = JSONUtil.toBean(json, Plain.class);
		assertAll(
				() -> assertEquals(Collections.singletonList(111L), a.box.value),
				() -> assertEquals(Collections.singletonList(222L), b.box.value),
				() -> assertEquals(Collections.singletonList(42L), plain.box.value)
		);
	}

	public static class CoreBox<U> { public U value; }
	public static class X<T> { public CoreBox<List<T>> box; }
	public static class Y<T> { public CoreBox<List<T>> box; }

	@Test
	public void separateCoreConverters() throws Exception {
		final ConverterRegistry registry = ConverterRegistry.getInstance();
		registry.putCustom(listType(X.class), (value, fallback) -> Collections.singletonList(111L));
		registry.putCustom(listType(Y.class), (value, fallback) -> Collections.singletonList(222L));
		final Map<?, ?> source = Collections.singletonMap("box", Collections.singletonMap("value", Collections.singletonList(42L)));
		final X<Long> x = Convert.convert(new TypeReference<X<Long>>() {}, source);
		final Y<Long> y = Convert.convert(new TypeReference<Y<Long>>() {}, source);
		assertEquals(Collections.singletonList(111L), x.box.value);
		assertEquals(Collections.singletonList(222L), y.box.value);
	}

	@Test
	public void handlesTypeVariableArray() {
		final ParameterizedType field = new ParameterizedTypeImpl(A.class.getTypeParameters(), null, List.class);
		final Type owner = new TypeReference<A<Long>>() {}.getType();
		assertEquals(Long.class, TypeUtil.getTypeArgument(TypeUtil.getActualType(owner, field)));
	}

	@Test
	public void stableConverterKey() {
		final Type[] arguments = {Long.class};
		final ParameterizedType list = new ParameterizedTypeImpl(arguments, null, List.class);
		final ConverterRegistry registry = new ConverterRegistry();
		registry.putCustom(list, (value, fallback) -> Collections.singletonList(111L));
		assertNotNull(registry.getCustomConverter(list));
		arguments[0] = Integer.class;
		assertNotNull(registry.getCustomConverter(list));
		list.getActualTypeArguments()[0] = String.class;
		assertNotNull(registry.getCustomConverter(list));
	}
}
