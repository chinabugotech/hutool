package cn.hutool.core.convert;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.BeanCopier;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.bean.copier.IJSONTypeConverter;
import cn.hutool.core.convert.impl.BeanConverter;
import cn.hutool.core.convert.impl.MapConverter;
import cn.hutool.core.lang.ParameterizedTypeImpl;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.lang.reflect.ActualTypeMapperPool;
import cn.hutool.core.util.TypeUtil;
import org.junit.jupiter.api.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

	@Test
	public void nestedGenericSubclassTest() {
		final Map<?, ?> source = Collections.singletonMap("groups", Collections.singletonMap("A", Collections.singletonList("42")));
		final LongGroups result = new BeanConverter<>(LongGroups.class).convert(source, null);
		assertEquals(Long.valueOf(42), result.groups.get("A").get(0));
	}

	@Test
	public void wrappedDeclarationTest() throws NoSuchFieldException {
		final ConverterRegistry registry = ConverterRegistry.getInstance();
		final Map<?, ?> source = Collections.singletonMap("value", Collections.singletonMap("data", Collections.singletonList(42L)));
		final Object[] expected = {111L, 222L};
		final Class<?>[] owners = {FirstPair.class, SecondPair.class};
		final Type[] targets = {new TypeReference<FirstPair<Long>>() {}.getType(), new TypeReference<SecondPair<Long>>() {}.getType()};
		for (int i = 0; i < owners.length; i++) {
			final Object value = expected[i];
			registry.putCustom(TypeUtil.getTypeArgument(owners[i].getField("pair").getGenericType(), 1),
					(input, fallback) -> Collections.singletonList(value));
		}
		for (int i = 0; i < owners.length; i++) {
			final Type pair = TypeUtil.getActualType(targets[i], owners[i].getField("pair"));
			final Type box = new ParameterizedTypeImpl(new Type[]{pair}, Issue4383ConverterTest.class, Box.class);
			final Box<Pair<Long, List<Long>>> result = Convert.convert(box, source);
			assertEquals(Collections.singletonList(expected[i]), result.value.data);
		}
	}

	@Test
	public void declaredArrayConverterTest() throws NoSuchFieldException {
		final Long[] expected = {998L};
		final Type mapType = ArrayFields.class.getField("map").getGenericType();
		ConverterRegistry.getInstance().putCustom(TypeUtil.getTypeArgument(mapType, 1), (value, fallback) -> expected);
		final TypeReference<ArrayFields<Long>> target = new TypeReference<ArrayFields<Long>>() {};

		final Map<?, ?> many = Collections.singletonMap("values", Collections.singletonList(new String[]{"42"}));
		final ArrayFields<Long> bean = Convert.convert(target, Collections.singletonMap("many", many));
		assertSame(expected, bean.many.values.get(0));

		final Type actualMapType = TypeUtil.getActualType(target.getType(), mapType);
		for (final Object source : new Object[]{Collections.singletonMap("value", new String[]{"42"}), new ArraySource()}) {
			final Map<String, Long[]> result = new HashMap<>();
			BeanCopier.create(source, result, actualMapType, CopyOptions.create()).copy();
			assertSame(expected, result.get("value"));
		}
	}

	@Test
	public void nullTypeArgumentsTest() {
		final Type owner = new TypeReference<Outer<String>>() {}.getType();
		assertTrue(ActualTypeMapperPool.get(new ParameterizedTypeImpl(null, owner, Outer.Member.class)).isEmpty());
	}

	@Test
	public void callbackReceivesDeclaredTypeTest() throws NoSuchFieldException {
		final Type declared = Groups.class.getField("groups").getGenericType();
		final TypeReference<Groups<Long>> target = new TypeReference<Groups<Long>>() {};
		final List<Type> types = new ArrayList<>();

		final CopyOptions options = CopyOptions.create().setConverter((type, value) -> {
			types.add(type);
			return value;
		});
		BeanCopier.create(Collections.singletonMap("groups", new HashMap<>()), new Groups<Long>(), target.getType(), options).copy();

		final IJSONTypeConverter json = new IJSONTypeConverter() {
			@Override
			public <T> T toBean(Type type) {
				types.add(type);
				return null;
			}
		};
		Convert.convert(target, Collections.singletonMap("groups", json));

		final TypeConverter converter = (type, value) -> {
			types.add(type);
			return null;
		};
		Convert.convert(target, Collections.singletonMap("groups", converter));
		assertArrayEquals(new Type[]{declared, declared, declared}, types.toArray());
	}

	@Test
	public void enumMapTest() {
		final EnumMap<Color, Long> source = new EnumMap<>(Color.class);
		source.put(Color.RED, 42L);
		final EnumMap<Color, Long> target = Convert.convert(new TypeReference<Groups<EnumMap<Color, Long>>>() {}, groupsOf(source)).groups.get("A").get(0);
		assertEquals(source, target);
		assertNotSame(source, target);
	}

	@Test
	public void enumMapToStringKeyTest() {
		final EnumMap<Color, Long> source = new EnumMap<>(Color.class);
		source.put(Color.RED, 42L);
		assertEquals(Collections.singletonMap("RED", 42L), Convert.toMap(String.class, Long.class, source));
	}

	@Test
	public void enumMapWithoutKeyTypeTest() {
		assertEquals(Collections.singletonMap("RED", 42L),
				Convert.toMap(EnumMap.class, null, Long.class, Collections.singletonMap("RED", "42")));
	}

	@Test
	public void enumKeyHashMapTest() {
		final HashMap<Color, Long> target = Convert.convert(new TypeReference<HashMap<Color, Long>>() {}, Collections.singletonMap("RED", "42"));
		assertEquals(HashMap.class, target.getClass());
		assertEquals(Long.valueOf(42), target.get(Color.RED));
	}

	@Test
	public void missingKeyBoundTest() {
		final Type keyType = (Type) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{TypeVariable.class}, (proxy, method, args) -> {
			throw new TypeNotPresentException("Plugin", null);
		});
		assertEquals(Collections.singletonMap("a", 42L),
				new MapConverter(HashMap.class, keyType, Long.class).convert(Collections.singletonMap("a", "42"), null));
	}

	@Test
	public void sortedMapTest() {
		final SortedMap<String, Long> source = new TreeMap<>(Comparator.reverseOrder());
		source.put("a", 1L);
		source.put("b", 2L);
		final SortedMap<String, Long> target = Convert.convert(new TypeReference<Groups<SortedMap<String, Long>>>() {}, groupsOf(source)).groups.get("A").get(0);
		assertEquals(TreeMap.class, target.getClass());
		assertEquals(source, target);
	}

	@Test
	public void sortedMapValueTest() {
		final Map<String, Long> map = Convert.convert(new TypeReference<Map<String, SortedMap<String, Long>>>() {},
				Collections.singletonMap("A", new TreeMap<>(Collections.singletonMap("a", "42")))).get("A");
		assertEquals(Long.valueOf(42), map.get("a"));
	}

	@Test
	public void blockingQueueTest() {
		final BlockingQueue<Long> source = new LinkedBlockingQueue<>(Arrays.asList(42L, 43L));
		final BlockingQueue<Long> target = Convert.convert(new TypeReference<Groups<BlockingQueue<Long>>>() {}, groupsOf(source)).groups.get("A").get(0);
		assertEquals(Long.valueOf(42), target.poll());
	}

	private static Map<String, Object> groupsOf(Object item) {
		return Collections.singletonMap("groups", Collections.singletonMap("A", Collections.singletonList(item)));
	}

	public enum Color {
		RED
	}

	public static class Box<U> {
		public U value;
	}

	public static class Pair<K, V> {
		public V data;
	}

	public static class FirstPair<T> {
		public Pair<T, List<T>> pair;
	}

	public static class SecondPair<T> {
		public Pair<T, List<T>> pair;
	}

	public static class Many<U> {
		public List<U> values;
	}

	public static class ArrayFields<T> {
		public Many<T[]> many;
		public Map<String, T[]> map;
	}

	public static class ArraySource {
		public String[] value = {"42"};
	}

	public static class Outer<T> {
		public class Member {
		}
	}

	public static class Groups<T> {
		public Map<String, List<T>> groups;
	}

	public static class LongGroups extends Groups<Long> {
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
