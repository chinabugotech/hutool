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

package cn.hutool.v7.core.collection;

import cn.hutool.v7.core.array.ArrayUtil;
import cn.hutool.v7.core.bean.BeanUtil;
import cn.hutool.v7.core.codec.hash.Hash32;
import cn.hutool.v7.core.collection.iter.ArrayIter;
import cn.hutool.v7.core.collection.iter.IterUtil;
import cn.hutool.v7.core.collection.iter.IteratorEnumeration;
import cn.hutool.v7.core.collection.set.SetUtil;
import cn.hutool.v7.core.collection.set.UniqueKeySet;
import cn.hutool.v7.core.comparator.CompareUtil;
import cn.hutool.v7.core.comparator.PinyinComparator;
import cn.hutool.v7.core.comparator.PropertyComparator;
import cn.hutool.v7.core.convert.CompositeConverter;
import cn.hutool.v7.core.convert.ConvertUtil;
import cn.hutool.v7.core.convert.Converter;
import cn.hutool.v7.core.exception.ExceptionUtil;
import cn.hutool.v7.core.func.SerBiConsumer;
import cn.hutool.v7.core.func.SerConsumer3;
import cn.hutool.v7.core.lang.Assert;
import cn.hutool.v7.core.map.MapUtil;
import cn.hutool.v7.core.reflect.ConstructorUtil;
import cn.hutool.v7.core.reflect.FieldUtil;
import cn.hutool.v7.core.reflect.TypeUtil;
import cn.hutool.v7.core.stream.StreamUtil;
import cn.hutool.v7.core.text.StrUtil;
import cn.hutool.v7.core.text.split.SplitUtil;
import cn.hutool.v7.core.util.ObjUtil;

import java.lang.reflect.Type;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * 集合相关工具类
 * <p>
 * 此工具方法针对{@link Collection}或{@link Iterable}及其实现类封装的工具。
 *
 * @author Looly
 * @see IterUtil
 * @since 3.1.1
 */
public class CollUtil {

	// region ----- isEmpty

	/**
	 * 集合是否为空
	 *
	 * @param collection 集合
	 * @return 是否为空
	 */
	public static boolean isEmpty(final Collection<?> collection) {
		return collection == null || collection.isEmpty();
	}

	/**
	 * Iterable是否为空
	 *
	 * @param iterable Iterable对象
	 * @return 是否为空
	 * @see IterUtil#isEmpty(Iterable)
	 */
	public static boolean isEmpty(final Iterable<?> iterable) {
		return IterUtil.isEmpty(iterable);
	}

	/**
	 * Iterator是否为空
	 *
	 * @param iterator Iterator对象
	 * @return 是否为空
	 * @see IterUtil#isEmpty(Iterator)
	 */
	public static boolean isEmpty(final Iterator<?> iterator) {
		return IterUtil.isEmpty(iterator);
	}

	/**
	 * Enumeration是否为空
	 *
	 * @param enumeration {@link Enumeration}
	 * @return 是否为空
	 */
	public static boolean isEmpty(final Enumeration<?> enumeration) {
		return null == enumeration || !enumeration.hasMoreElements();
	}

	/**
	 * Map是否为空
	 *
	 * @param map 集合
	 * @return 是否为空
	 * @see MapUtil#isEmpty(Map)
	 * @since 5.7.4
	 */
	public static boolean isEmpty(final Map<?, ?> map) {
		return MapUtil.isEmpty(map);
	}

	/**
	 * 如果给定集合为空，返回默认集合
	 *
	 * @param <T>               集合类型
	 * @param <E>               集合元素类型
	 * @param collection        集合
	 * @param defaultCollection 默认数组
	 * @return 非空（empty）的原集合或默认集合
	 * @since 4.6.9
	 */
	public static <T extends Collection<E>, E> T defaultIfEmpty(final T collection, final T defaultCollection) {
		return isEmpty(collection) ? defaultCollection : collection;
	}

	/**
	 * 如果给定集合为空，返回默认集合
	 *
	 * @param <T>             集合类型
	 * @param <E>             集合元素类型
	 * @param collection      集合
	 * @param handler         非空的处理函数
	 * @param defaultSupplier 默认值懒加载函数
	 * @return 非空（empty）的原集合或默认集合
	 * @since 5.7.15
	 */
	public static <T extends Collection<E>, E> T defaultIfEmpty(final T collection, final Function<T, T> handler, final Supplier<? extends T> defaultSupplier) {
		return isEmpty(collection) ? defaultSupplier.get() : handler.apply(collection);
	}

	/**
	 * 如果提供的集合为{@code null}，返回一个不可变的默认空集合，否则返回原集合<br>
	 * 空集合使用{@link Collections#emptySet()}
	 *
	 * @param <T> 集合元素类型
	 * @param set 提供的集合，可能为null
	 * @return 原集合，若为null返回空集合
	 * @since 4.6.3
	 */
	public static <T> Set<T> emptyIfNull(final Set<T> set) {
		return ObjUtil.defaultIfNull(set, Collections.emptySet());
	}

	/**
	 * 如果提供的集合为{@code null}，返回一个不可变的默认空集合，否则返回原集合<br>
	 * 空集合使用{@link Collections#emptyList()}
	 *
	 * @param <T>  集合元素类型
	 * @param list 提供的集合，可能为null
	 * @return 原集合，若为null返回空集合
	 * @since 4.6.3
	 */
	public static <T> List<T> emptyIfNull(final List<T> list) {
		return ObjUtil.defaultIfNull(list, Collections.emptyList());
	}
	// endregion

	// region ----- isNotEmpty

	/**
	 * 集合是否为非空
	 *
	 * @param collection 集合
	 * @return 是否为非空
	 */
	public static boolean isNotEmpty(final Collection<?> collection) {
		return !isEmpty(collection);
	}

	/**
	 * Iterable是否为空
	 *
	 * @param iterable Iterable对象
	 * @return 是否为空
	 * @see IterUtil#isNotEmpty(Iterable)
	 */
	public static boolean isNotEmpty(final Iterable<?> iterable) {
		return IterUtil.isNotEmpty(iterable);
	}

	/**
	 * Iterator是否为空
	 *
	 * @param iterator Iterator对象
	 * @return 是否为空
	 * @see IterUtil#isNotEmpty(Iterator)
	 */
	public static boolean isNotEmpty(final Iterator<?> iterator) {
		return IterUtil.isNotEmpty(iterator);
	}

	/**
	 * Enumeration是否为空
	 *
	 * @param enumeration {@link Enumeration}
	 * @return 是否为空
	 */
	public static boolean isNotEmpty(final Enumeration<?> enumeration) {
		return null != enumeration && enumeration.hasMoreElements();
	}

	/**
	 * 是否包含{@code null}元素<br>
	 * <ul>
	 *     <li>集合为{@code null}，返回{@code true}</li>
	 *     <li>集合为空集合，即元素个数为0，返回{@code false}</li>
	 *     <li>集合中元素为""，返回{@code false}</li>
	 * </ul>
	 *
	 * @param iterable 被检查的Iterable对象，如果为{@code null} 返回true
	 * @return 是否包含{@code null}元素
	 * @see IterUtil#hasNull(Iterator)
	 * @since 3.0.7
	 */
	public static boolean hasNull(final Iterable<?> iterable) {
		return IterUtil.hasNull(IterUtil.getIter(iterable));
	}

	/**
	 * Map是否为非空
	 *
	 * @param map 集合
	 * @return 是否为非空
	 * @see MapUtil#isNotEmpty(Map)
	 * @since 5.7.4
	 */
	public static boolean isNotEmpty(final Map<?, ?> map) {
		return MapUtil.isNotEmpty(map);
	}
	// endregion

	/**
	 * 去重集合
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @return {@link ArrayList}
	 */
	public static <T> ArrayList<T> distinct(final Collection<T> collection) {
		if (isEmpty(collection)) {
			return new ArrayList<>();
		} else if (collection instanceof Set) {
			return new ArrayList<>(collection);
		} else {
			return new ArrayList<>(new LinkedHashSet<>(collection));
		}
	}

	/**
	 * 根据函数生成的KEY去重集合，如根据Bean的某个或者某些字段完成去重。<br>
	 * 去重可选是保留最先加入的值还是后加入的值
	 *
	 * @param <T>             集合元素类型
	 * @param <K>             唯一键类型
	 * @param collection      集合
	 * @param uniqueGenerator 唯一键生成器
	 * @param override        是否覆盖模式，如果为{@code true}，加入的新值会覆盖相同key的旧值，否则会忽略新加值
	 * @return {@link ArrayList}
	 * @since 5.8.0
	 */
	public static <T, K> List<T> distinct(final Collection<T> collection, final Function<T, K> uniqueGenerator, final boolean override) {
		if (isEmpty(collection)) {
			return new ArrayList<>();
		}

		final UniqueKeySet<K, T> set = new UniqueKeySet<>(true, uniqueGenerator);
		if (override) {
			set.addAll(collection);
		} else {
			set.addAllIfAbsent(collection);
		}
		return new ArrayList<>(set);
	}

	/**
	 * 多个集合的并集<br>
	 * 针对一个集合中存在多个相同元素的情况，计算两个集合中此元素的个数，保留最多的个数<br>
	 * 例如：集合1：[a, b, c, c, c]，集合2：[a, b, c, c]<br>
	 * 结果：[a, b, c, c, c]，此结果中只保留了三个c
	 *
	 * @param <T>   集合元素类型
	 * @param colls 集合数组
	 * @return 并集的集合，返回 {@link ArrayList}
	 */
	@SafeVarargs
	public static <T> Collection<T> union(final Collection<? extends T>... colls) {
		return CollectionOperation.of(colls).union();
	}

	/**
	 * 多个集合的非重复并集，类似于SQL中的“UNION DISTINCT”<br>
	 * 针对一个集合中存在多个相同元素的情况，只保留一个<br>
	 * 例如：集合1：[a, b, c, c, c]，集合2：[a, b, c, c]<br>
	 * 结果：[a, b, c]，此结果中只保留了一个c
	 *
	 * @param <T>   集合元素类型
	 * @param colls 列表集合
	 * @return 并集的集合，返回 {@link LinkedHashSet}
	 */
	@SafeVarargs
	public static <T> Set<T> unionDistinct(final Collection<? extends T>... colls) {
		return CollectionOperation.of(colls).unionDistinct();
	}

	/**
	 * 多个集合的完全并集，类似于SQL中的“UNION ALL”<br>
	 * 针对一个集合中存在多个相同元素的情况，保留全部元素<br>
	 * 例如：集合1：[a, b, c, c, c]，集合2：[a, b, c, c]<br>
	 * 结果：[a, b, c, c, c, a, b, c, c]
	 *
	 * @param <T>   集合元素类型
	 * @param colls 集合数组
	 * @return 并集的集合，返回 {@link ArrayList}
	 */
	@SafeVarargs
	public static <T> List<T> unionAll(final Collection<? extends T>... colls) {
		return CollectionOperation.of(colls).unionAll();
	}

	/**
	 * 多个集合的交集<br>
	 * 针对一个集合中存在多个相同元素的情况，计算两个集合中此元素的个数，保留最少的个数<br>
	 * 例如：集合1：[a, b, c, c, c]，集合2：[a, b, c, c]<br>
	 * 结果：[a, b, c, c]，此结果中只保留了两个c
	 *
	 * @param <T>   集合元素类型
	 * @param colls 集合列表
	 * @return 交集的集合，返回 {@link ArrayList}
	 */
	@SafeVarargs
	public static <T> Collection<T> intersection(final Collection<T>... colls) {
		return CollectionOperation.of(colls).intersection();
	}

	/**
	 * 多个集合的交集<br>
	 * 针对一个集合中存在多个相同元素的情况，只保留一个<br>
	 * 例如：集合1：[a, b, c, c, c]，集合2：[a, b, c, c]<br>
	 * 结果：[a, b, c]，此结果中只保留了一个c
	 *
	 * @param <T>   集合元素类型
	 * @param colls 集合列表
	 * @return 交集的集合，返回 {@link LinkedHashSet}
	 * @since 5.3.9
	 */
	@SafeVarargs
	public static <T> Set<T> intersectionDistinct(final Collection<T>... colls) {
		return CollectionOperation.of(colls).intersectionDistinct();
	}

	/**
	 * 两个集合的对称差集 (A-B)∪(B-A)<br>
	 * 针对一个集合中存在多个相同元素的情况，计算两个集合中此元素的个数，保留两个集合中此元素个数差的个数<br>
	 * 例如：
	 *
	 * <pre>
	 *     disjunction([a, b, c, c, c], [a, b, c, c]) -》 [c]
	 *     disjunction([a, b], [])                    -》 [a, b]
	 *     disjunction([a, b, c], [b, c, d])          -》 [a, d]
	 * </pre>
	 * 任意一个集合为空，返回另一个集合<br>
	 * 两个集合无差集则返回空集合
	 *
	 * @param <T>   集合元素类型
	 * @param coll1 集合1
	 * @param coll2 集合2
	 * @return 差集的集合，返回 {@link ArrayList}
	 */
	public static <T> Collection<T> disjunction(final Collection<T> coll1, final Collection<T> coll2) {
		return CollectionOperation.of(coll1, coll2).disjunction();
	}

	/**
	 * 计算集合的单差集，即只返回【集合1】中有，但是【集合2】中没有的元素，例如：
	 *
	 * <pre>
	 *     subtract([1,2,3,4],[2,3,4,5]) -》 [1]
	 * </pre>
	 *
	 * @param coll1 集合1
	 * @param coll2 集合2
	 * @param <T>   元素类型
	 * @return 单差集
	 */
	public static <T> Collection<T> subtract(final Collection<T> coll1, final Collection<T> coll2) {
		if (isEmpty(coll1) || isEmpty(coll2)) {
			return coll1;
		}

		// 不能使用流式克隆：元素可能不可序列化，且克隆会改变元素引用，导致removeAll删不掉
		Collection<T> result = coll1 instanceof Cloneable ? ObjUtil.clone(coll1) : null;
		if (null == result) {
			// Arrays.asList、synchronizedList等不可Cloneable的集合，浅拷贝以保留元素引用
			result = coll1 instanceof Set ? new LinkedHashSet<>(coll1) : new ArrayList<>(coll1);
		}

		try {
			result.removeAll(coll2);
		} catch (final UnsupportedOperationException e) {
			// 针对 coll1 为只读集合的补偿
			result = new ArrayList<>(coll1);
			result.removeAll(coll2);
		}
		return result;
	}

	/**
	 * 计算集合的单差集，即只返回【集合1】中有，但是【集合2】中没有的元素，例如：
	 *
	 * <pre>
	 *     subtractToList([1,2,3,4],[2,3,4,5]) -》 [1]
	 * </pre>
	 *
	 * @param coll1 集合1
	 * @param coll2 集合2
	 * @param <T>   元素类型
	 * @return 单差集
	 * @since 5.3.5
	 */
	public static <T> List<T> subtractToList(final Collection<T> coll1, final Collection<T> coll2) {
		return CollectionOperation.of(coll1, coll2).subtract();
	}

	// region ----- contains
	/**
	 * 判断指定集合是否包含指定值，如果集合为空（null或者空），返回{@code false}，否则找到元素返回{@code true}
	 *
	 * @param collection 集合
	 * @param value      需要查找的值
	 * @return 如果集合为空（null或者空），返回{@code false}，否则找到元素返回{@code true}
	 * @throws ClassCastException   如果类型不一致会抛出转换异常
	 * @throws NullPointerException 当指定的元素 值为 null ,或集合类不支持null 时抛出该异常
	 * @see Collection#contains(Object)
	 * @since 4.1.10
	 */
	public static boolean contains(final Collection<?> collection, final Object value) {
		return isNotEmpty(collection) && collection.contains(value);
	}

	/**
	 * 判断指定集合是否包含指定值，如果集合为空（null或者空），返回{@code false}，否则找到元素返回{@code true}
	 *
	 * @param collection 集合
	 * @param value      需要查找的值
	 * @return 果集合为空（null或者空），返回{@code false}，否则找到元素返回{@code true}
	 * @since 5.7.16
	 */
	public static boolean safeContains(final Collection<?> collection, final Object value) {
		try {
			return contains(collection, value);
		} catch (final ClassCastException | NullPointerException e) {
			return false;
		}
	}


	/**
	 * 自定义函数判断集合是否包含某类值
	 *
	 * @param collection  集合
	 * @param containFunc 自定义判断函数
	 * @param <T>         值类型
	 * @return 是否包含自定义规则的值
	 */
	public static <T> boolean contains(final Collection<T> collection, final Predicate<? super T> containFunc) {
		Assert.notNull(containFunc, "containFunc can not be null");
		if (isEmpty(collection)) {
			return false;
		}
		for (final T t : collection) {
			if (containFunc.test(t)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 其中一个集合在另一个集合中是否至少包含一个元素，即是两个集合是否至少有一个共同的元素
	 *
	 * @param coll1 集合1
	 * @param coll2 集合2
	 * @return 两个集合是否至少有一个共同的元素
	 * @see #intersection
	 * @since 2.1
	 */
	public static boolean containsAny(final Collection<?> coll1, final Collection<?> coll2) {
		if (isEmpty(coll1) || isEmpty(coll2)) {
			return false;
		}
		final boolean firstIsSmaller = coll1.size() <= coll2.size();
		final Collection<?> probes = firstIsSmaller ? coll1 : coll2;
		final Collection<?> lookup = firstIsSmaller ? coll2 : coll1;
		final Iterator<?> it = probes.iterator();
		final Class<?> type = lookup.getClass();
		final boolean linearList = type == ArrayList.class || type == LinkedList.class;
		Collection<?> membership = lookup;
		if (linearList && probes.size() >= 16) {
			// 先探测前几项，保留常见的提前命中。
			for (int i = 0; i < 4 && it.hasNext(); i++) {
				if (lookup.contains(it.next())) {
					return true;
				}
			}
			membership = new HashSet<>(lookup);
		} else if (!linearList && type != HashSet.class && type != LinkedHashSet.class) {
			// 自定义集合仍使用原有的 HashSet 相等规则。
			membership = new HashSet<>(lookup);
		}
		while (it.hasNext()) {
			final Object probe = it.next();
			if (membership.contains(probe)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 集合1中是否包含集合2中所有的元素。<br>
	 * 当集合1和集合2都为空时，返回{@code true}
	 * 当集合2为空时，返回{@code true}
	 *
	 * @param coll1 集合1
	 * @param coll2 集合2
	 * @return 集合1中是否包含集合2中所有的元素
	 * @since 4.5.12
	 */
	@SuppressWarnings("SuspiciousMethodCalls")
	public static boolean containsAll(final Collection<?> coll1, final Collection<?> coll2) {
		if (isEmpty(coll1)) {
			return isEmpty(coll2);
		}

		if (isEmpty(coll2)) {
			return true;
		}

		// Set直接判定
		if (coll1 instanceof Set) {
			return coll1.containsAll(coll2);
		}

		// 参考Apache commons collection4
		// 将时间复杂度降低到O(n + m)
		final Iterator<?> it = coll1.iterator();
		final Set<Object> elementsAlreadySeen = new HashSet<>(coll1.size(), 1);
		for (final Object nextElement : coll2) {
			if (elementsAlreadySeen.contains(nextElement)) {
				continue;
			}

			boolean foundCurrentElement = false;
			while (it.hasNext()) {
				final Object p = it.next();
				elementsAlreadySeen.add(p);
				if (Objects.equals(nextElement, p)) {
					foundCurrentElement = true;
					break;
				}
			}

			if (!foundCurrentElement) {
				return false;
			}
		}
		return true;
	}
	// endregion

	/**
	 * 根据集合返回一个元素计数的 {@link Map}<br>
	 * 所谓元素计数就是假如这个集合中某个元素出现了n次，那将这个元素做为key，n做为value<br>
	 * 例如：[a,b,c,c,c] 得到：<br>
	 * a: 1<br>
	 * b: 1<br>
	 * c: 3<br>
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @return {@link Map}
	 * @see IterUtil#countMap(Iterator)
	 */
	public static <T> Map<T, Integer> countMap(final Iterable<T> collection) {
		return IterUtil.countMap(IterUtil.getIter(collection));
	}

	// region ----- join

	/**
	 * 以 conjunction 为分隔符将集合转换为字符串
	 *
	 * @param <T>         集合元素类型
	 * @param iterable    {@link Iterable}
	 * @param conjunction 分隔符
	 * @param func        集合元素转换器，将元素转换为字符串
	 * @return 连接后的字符串
	 * @see IterUtil#join(Iterator, CharSequence, Function)
	 * @since 5.6.7
	 */
	public static <T> String join(final Iterable<T> iterable, final CharSequence conjunction, final Function<T, ? extends CharSequence> func) {
		return IterUtil.join(IterUtil.getIter(iterable), conjunction, func);
	}

	/**
	 * 以 conjunction 为分隔符将集合转换为字符串<br>
	 * 如果集合元素为数组、{@link Iterable}或{@link Iterator}，则递归组合其为字符串
	 *
	 * @param <T>         集合元素类型
	 * @param iterable    {@link Iterable}
	 * @param conjunction 分隔符
	 * @return 连接后的字符串
	 * @see IterUtil#join(Iterator, CharSequence)
	 */
	public static <T> String join(final Iterable<T> iterable, final CharSequence conjunction) {
		if (null == iterable) {
			return null;
		}
		return IterUtil.join(iterable.iterator(), conjunction);
	}

	/**
	 * 以 conjunction 为分隔符将集合转换为字符串
	 *
	 * @param <T>         集合元素类型
	 * @param iterable    {@link Iterable}
	 * @param conjunction 分隔符
	 * @param prefix      每个元素添加的前缀，null表示不添加
	 * @param suffix      每个元素添加的后缀，null表示不添加
	 * @return 连接后的字符串
	 * @since 5.3.0
	 */
	public static <T> String join(final Iterable<T> iterable, final CharSequence conjunction, final String prefix, final String suffix) {
		if (null == iterable) {
			return null;
		}
		return IterUtil.join(iterable.iterator(), conjunction, prefix, suffix);
	}
	// endregion

	/**
	 * 切取部分数据<br>
	 * 切取后的栈将减少这些元素
	 *
	 * @param <T>             集合元素类型
	 * @param surplusAlaDatas 原数据
	 * @param partSize        每部分数据的长度
	 * @return 切取出的数据或null
	 */
	public static <T> List<T> popPart(final Stack<T> surplusAlaDatas, final int partSize) {
		if (isEmpty(surplusAlaDatas)) {
			return ListUtil.empty();
		}

		final int size = surplusAlaDatas.size();
		// 需要切割的数量
		final int popSize = Math.min(partSize, size);
		final List<T> resultList = new ArrayList<>(popSize);
		// 切割
		for (int i = 0; i < popSize; i++) {
			resultList.add(surplusAlaDatas.pop());
		}
		return resultList;
	}

	/**
	 * 切取部分数据<br>
	 * 切取后的栈将减少这些元素
	 *
	 * @param <T>             集合元素类型
	 * @param surplusAlaDatas 原数据
	 * @param partSize        每部分数据的长度
	 * @return 切取出的数据或null
	 */
	public static <T> List<T> popPart(final Deque<T> surplusAlaDatas, final int partSize) {
		if (isEmpty(surplusAlaDatas)) {
			return ListUtil.empty();
		}

		final int size = surplusAlaDatas.size();
		// 需要切割的数量
		final int popSize = Math.min(partSize, size);
		final List<T> resultList = new ArrayList<>(popSize);
		// 切割
		for (int i = 0; i < popSize; i++) {
			resultList.add(surplusAlaDatas.pop());
		}
		return resultList;
	}

	/**
	 * 新建{@link BlockingQueue}<br>
	 * 在队列为空时，获取元素的线程会等待队列变为非空。当队列满时，存储元素的线程会等待队列可用。
	 *
	 * @param <T>      集合类型
	 * @param capacity 容量
	 * @param isLinked 是否为链表形式
	 * @return {@link BlockingQueue}
	 * @since 3.3.0
	 */
	public static <T> BlockingQueue<T> newBlockingQueue(final int capacity, final boolean isLinked) {
		final BlockingQueue<T> queue;
		if (isLinked) {
			queue = new LinkedBlockingDeque<>(capacity);
		} else {
			queue = new ArrayBlockingQueue<>(capacity);
		}
		return queue;
	}

	/**
	 * 根据给定的集合类型，返回对应的空集合，支持类型包括：
	 * <pre>
	 *     1. NavigableSet
	 *     2. SortedSet
	 *     3. Set
	 *     4. List
	 * </pre>
	 *
	 * @param <E>             元素类型
	 * @param <T>             集合类型
	 * @param collectionClass 集合类型
	 * @return 空集合
	 * @since 5.3.1
	 */
	@SuppressWarnings("unchecked")
	public static <E, T extends Collection<E>> T empty(final Class<?> collectionClass) {
		if (null == collectionClass) {
			return (T) Collections.emptyList();
		}

		if (Set.class.isAssignableFrom(collectionClass)) {
			if (NavigableSet.class == collectionClass) {
				return (T) Collections.emptyNavigableSet();
			} else if (SortedSet.class == collectionClass) {
				return (T) Collections.emptySortedSet();
			} else {
				return (T) Collections.emptySet();
			}
		} else if (List.class.isAssignableFrom(collectionClass)) {
			return (T) Collections.emptyList();
		}

		// 不支持空集合的集合类型
		throw new IllegalArgumentException(StrUtil.format("[{}] is not support to get empty!", collectionClass));
	}

	/**
	 * 创建新的集合对象，返回具体的泛型集合
	 *
	 * @param <T>            集合元素类型，rawtype 如 ArrayList.class, EnumSet.class ...
	 * @param collectionType 集合类型
	 * @param elementType    集合元素类，只用于EnumSet创建，如果创建EnumSet，则此参数必须非空
	 * @return 集合类型对应的实例
	 * @since 3.0.8
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static <T> Collection<T> create(final Class<?> collectionType, final Class<T> elementType) {
		if (EnumSet.class.isAssignableFrom(collectionType)) {
			return (Collection<T>) EnumSet.noneOf((Class<Enum>) Assert.notNull(elementType));
		}

		return create(collectionType);
	}

	/**
	 * 创建新的集合对象，返回具体的泛型集合
	 *
	 * @param <T>            集合元素类型，rawtype 如 ArrayList.class, EnumSet.class ...
	 * @param collectionType 集合类型
	 * @return 集合类型对应的实例
	 * @since 3.0.8
	 */
	@SuppressWarnings({"unchecked"})
	public static <T> Collection<T> create(final Class<?> collectionType) {
		final Collection<T> list;
		if (collectionType.isAssignableFrom(AbstractCollection.class)) {
			// 抽象集合默认使用ArrayList
			list = new ArrayList<>();
		}

		// Set
		else if (collectionType.isAssignableFrom(HashSet.class)) {
			list = new HashSet<>();
		} else if (collectionType.isAssignableFrom(LinkedHashSet.class)) {
			list = new LinkedHashSet<>();
		} else if (collectionType.isAssignableFrom(TreeSet.class)) {
			list = new TreeSet<>((o1, o2) -> {
				// 优先按照对象本身比较，如果没有实现比较接口，默认按照toString内容比较
				if (o1 instanceof Comparable) {
					return ((Comparable<T>) o1).compareTo(o2);
				}
				return CompareUtil.compare(o1.toString(), o2.toString());
			});
		}

		// List
		else if (collectionType.isAssignableFrom(ArrayList.class)) {
			list = new ArrayList<>();
		} else if (collectionType.isAssignableFrom(LinkedList.class)) {
			list = new LinkedList<>();
		}

		// Others，直接实例化
		else {
			try {
				list = (Collection<T>) ConstructorUtil.newInstance(collectionType);
			} catch (final Exception e) {
				// 无法创建当前类型的对象，尝试创建父类型对象
				final Class<?> superclass = collectionType.getSuperclass();
				if (null != superclass && collectionType != superclass) {
					return create(superclass);
				}
				throw ExceptionUtil.wrapRuntime(e);
			}
		}
		return list;
	}

	// region ----- sub

	/**
	 * 截取列表的部分
	 *
	 * @param <T>   集合元素类型
	 * @param list  被截取的数组
	 * @param start 开始位置（包含）
	 * @param end   结束位置（不包含）
	 * @return 截取后的数组，当开始位置超过最大时，返回空的List
	 * @see ListUtil#sub(List, int, int)
	 */
	public static <T> List<T> sub(final List<T> list, final int start, final int end) {
		return ListUtil.sub(list, start, end);
	}

	/**
	 * 截取列表的部分
	 *
	 * @param <T>          集合元素类型
	 * @param list         被截取的数组
	 * @param startInclude 开始位置（包含）
	 * @param endExclude   结束位置（不包含）
	 * @param step         步进
	 * @return 截取后的数组，当开始位置超过最大时，返回空的List
	 * @see ListUtil#sub(List, int, int, int)
	 * @since 4.0.6
	 */
	public static <T> List<T> sub(final List<T> list, final int startInclude, final int endExclude, final int step) {
		return ListUtil.sub(list, startInclude, endExclude, step);
	}

	/**
	 * 截取集合的部分
	 *
	 * @param <T>          集合元素类型
	 * @param collection   被截取的数组
	 * @param startInclude 开始位置（包含）
	 * @param endExclude   结束位置（不包含）
	 * @return 截取后的数组，当开始位置超过最大时，返回null
	 */
	public static <T> List<T> sub(final Collection<T> collection, final int startInclude, final int endExclude) {
		return sub(collection, startInclude, endExclude, 1);
	}

	/**
	 * 截取集合的部分
	 *
	 * @param <T>        集合元素类型
	 * @param collection 被截取的数组
	 * @param startInclude      开始位置（包含）
	 * @param endExclude        结束位置（不包含）
	 * @param step       步进
	 * @return 截取后的数组，当开始位置超过最大时，返回空集合
	 * @since 4.0.6
	 */
	public static <T> List<T> sub(final Collection<T> collection, final int startInclude, final int endExclude, final int step) {
		if (isEmpty(collection)) {
			return ListUtil.empty();
		}

		final List<T> list = collection instanceof List ? (List<T>) collection : ListUtil.of(collection);
		return sub(list, startInclude, endExclude, step);
	}
	// endregion

	/**
	 * 对集合按照指定长度分段，每一个段为单独的集合，返回这个集合的列表
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @param size       每个段的长度
	 * @return 分段列表
	 */
	public static <T> List<List<T>> partition(final Collection<T> collection, final int size) {
		final List<List<T>> result = new ArrayList<>();
		if (CollUtil.isEmpty(collection)) {
			return result;
		}

		final int initSize = Math.min(collection.size(), size);
		ArrayList<T> subList = new ArrayList<>(initSize);
		for (final T t : collection) {
			if (subList.size() >= size) {
				result.add(subList);
				subList = new ArrayList<>(initSize);
			}
			subList.add(t);
		}
		result.add(subList);
		return result;
	}

	/**
	 * 编辑，此方法产生一个新集合<br>
	 * 编辑过程通过传入的Editor实现来返回需要的元素内容，这个Editor实现可以实现以下功能：
	 *
	 * <pre>
	 * 1、过滤出需要的对象，如果返回null表示这个元素对象抛弃
	 * 2、修改元素对象，返回集合中为修改后的对象
	 * </pre>
	 *
	 * @param <T>        集合类型
	 * @param <E>        集合元素类型
	 * @param collection 集合
	 * @param editor     编辑器接口，{@code null}返回原集合
	 * @return 过滤后的集合
	 */
	@SuppressWarnings("unchecked")
	public static <T extends Collection<E>, E> T edit(final T collection, final UnaryOperator<E> editor) {
		if (null == collection || null == editor) {
			return collection;
		}

		final T collection2 = (T) create(collection.getClass());
		if (isEmpty(collection)) {
			return collection2;
		}

		E modified;
		for (final E t : collection) {
			modified = editor.apply(t);
			if (null != modified) {
				collection2.add(modified);
			}
		}
		return collection2;
	}

	/**
	 * 过滤<br>
	 * 过滤过程通过传入的{@link Predicate}实现来过滤返回需要的元素内容，可以实现以下功能：
	 *
	 * <pre>
	 * 1、过滤出需要的对象，{@link Predicate#test(Object)}方法返回true的对象将被加入结果集合中
	 * </pre>
	 *
	 * @param <T>        集合类型
	 * @param <E>        集合元素类型
	 * @param collection 集合
	 * @param predicate  过滤器，{@code null}返回原集合
	 * @return 过滤后的数组
	 * @since 7.0.0
	 */
	public static <T extends Collection<E>, E> T filter(final T collection, final Predicate<E> predicate) {
		if (null == collection || null == predicate) {
			return collection;
		}
		return edit(collection, t -> predicate.test(t) ? t : null);
	}

	// region ----- remove

	/**
	 * 去掉集合中的多个元素，此方法直接修改原集合
	 *
	 * @param <T>         集合类型
	 * @param <E>         集合元素类型
	 * @param collection  集合
	 * @param elesRemoved 需要删除的元素
	 * @return 原集合
	 * @since 4.1.0
	 */
	@SuppressWarnings("unchecked")
	public static <T extends Collection<E>, E> T removeAny(final T collection, final E... elesRemoved) {
		collection.removeAll(SetUtil.of(elesRemoved));
		return collection;
	}

	/**
	 * 移除集合中满足条件的所有元素，此方法在原集合上直接修改<br>
	 * 通过实现{@link Predicate}接口，完成元素的移除，可以实现以下功能：
	 *
	 * <pre>
	 * 1、移除指定对象，{@link Predicate#test(Object)}方法返回{@code true}的对象将被使用{@link Iterator#remove()}方法移除。
	 * </pre>
	 *
	 * @param <T>       集合类型
	 * @param <E>       集合元素类型
	 * @param iter      集合
	 * @param predicate 过滤器接口
	 * @return 编辑后的集合
	 * @since 4.6.5
	 */
	public static <T extends Iterable<E>, E> T remove(final T iter, final Predicate<E> predicate) {
		if (null == iter) {
			return null;
		}
		IterUtil.remove(iter.iterator(), predicate);
		return iter;
	}

	/**
	 * 去除{@code null} 元素，此方法直接修改原集合
	 *
	 * @param <T>        集合类型
	 * @param <E>        集合元素类型
	 * @param collection 集合
	 * @return 处理后的集合
	 * @since 3.2.2
	 */
	public static <T extends Collection<E>, E> T removeNull(final T collection) {
		return remove(collection, Objects::isNull);
	}

	/**
	 * 去除{@code null}或者"" 元素，此方法直接修改原集合
	 *
	 * @param <T>        集合类型
	 * @param <E>        集合元素类型
	 * @param collection 集合
	 * @return 处理后的集合
	 * @since 3.2.2
	 */
	public static <T extends Collection<E>, E extends CharSequence> T removeEmpty(final T collection) {
		return remove(collection, StrUtil::isEmpty);
	}

	/**
	 * 去除{@code null}或者""或者空白字符串 元素，此方法直接修改原集合
	 *
	 * @param <T>        集合类型
	 * @param <E>        集合元素类型
	 * @param collection 集合
	 * @return 处理后的集合
	 * @since 3.2.2
	 */
	public static <T extends Collection<E>, E extends CharSequence> T removeBlank(final T collection) {
		return remove(collection, StrUtil::isBlank);
	}

	/**
	 * 移除集合中的多个元素，并将结果存放到指定的集合
	 * 此方法直接修改原集合
	 *
	 * @param <T>              集合类型
	 * @param <E>              集合元素类型
	 * @param resultCollection 存放移除结果的集合
	 * @param targetCollection 被操作移除元素的集合
	 * @param predicate        用于是否移除判断的过滤器
	 * @return 移除结果的集合
	 * @since 5.7.17
	 */
	public static <T extends Collection<E>, E> T removeWithAddIf(final T targetCollection, final T resultCollection, final Predicate<? super E> predicate) {
		Objects.requireNonNull(predicate);
		final Iterator<E> each = targetCollection.iterator();
		while (each.hasNext()) {
			final E next = each.next();
			if (predicate.test(next)) {
				resultCollection.add(next);
				each.remove();
			}
		}
		return resultCollection;
	}

	/**
	 * 移除集合中的多个元素，并将结果存放到生成的新集合中后返回<br>
	 * 此方法直接修改原集合
	 *
	 * @param <T>              集合类型
	 * @param <E>              集合元素类型
	 * @param targetCollection 被操作移除元素的集合
	 * @param predicate        用于是否移除判断的过滤器
	 * @return 移除结果的集合
	 * @since 5.7.17
	 */
	public static <T extends Collection<E>, E> List<E> removeWithAddIf(final T targetCollection, final Predicate<? super E> predicate) {
		final List<E> removed = new ArrayList<>();
		removeWithAddIf(targetCollection, removed, predicate);
		return removed;
	}
	// endregion

	/**
	 * 通过func自定义一个规则，此规则将原集合中的元素转换成新的元素，生成新的列表返回<br>
	 * 例如提供的是一个Bean列表，通过Function接口实现获取某个字段值，返回这个字段值组成的新列表<br>
	 * 默认忽略映射后{@code null}的情况
	 *
	 * @param <T>        集合元素类型
	 * @param <R>        返回集合元素类型
	 * @param collection 原集合
	 * @param func       编辑函数
	 * @return 抽取后的新列表
	 * @since 5.3.5
	 */
	public static <T, R> List<R> map(final Iterable<T> collection, final Function<? super T, ? extends R> func) {
		return map(collection, func, true);
	}

	/**
	 * 通过func自定义一个规则，此规则将原集合中的元素转换成新的元素，生成新的列表返回<br>
	 * 例如提供的是一个Bean列表，通过Function接口实现获取某个字段值，返回这个字段值组成的新列表
	 *
	 * @param <T>        集合元素类型
	 * @param <R>        返回集合元素类型
	 * @param collection 原集合
	 * @param mapper     编辑函数
	 * @param ignoreNull 是否忽略空值，这里的空值包括函数处理前和处理后的null值
	 * @return 抽取后的新列表
	 * @see java.util.stream.Stream#map(Function)
	 * @since 5.3.5
	 */
	public static <T, R> List<R> map(final Iterable<T> collection, final Function<? super T, ? extends R> mapper, final boolean ignoreNull) {
		if (ignoreNull) {
			return StreamUtil.of(collection)
				// 检查映射前的结果
				.filter(Objects::nonNull)
				.map(mapper)
				// 检查映射后的结果
				.filter(Objects::nonNull)
				.collect(Collectors.toList());
		}
		return StreamUtil.of(collection).map(mapper).collect(Collectors.toList());
	}

	// region ----- getFieldValues

	/**
	 * 获取给定Bean列表中指定字段名对应字段值的列表<br>
	 * 列表元素支持Bean与Map
	 *
	 * @param collection Bean集合或Map集合
	 * @param fieldName  字段名或map的键
	 * @return 字段值列表
	 * @since 3.1.0
	 */
	public static Collection<Object> getFieldValues(final Iterable<?> collection, final String fieldName) {
		return getFieldValues(collection, fieldName, false);
	}

	/**
	 * 获取给定Bean列表中指定字段名对应字段值的列表<br>
	 * 列表元素支持Bean与Map
	 *
	 * @param collection Bean集合或Map集合
	 * @param fieldName  字段名或map的键
	 * @param ignoreNull 是否忽略值为{@code null}的字段
	 * @return 字段值列表
	 * @since 4.5.7
	 */
	public static List<Object> getFieldValues(final Iterable<?> collection, final String fieldName, final boolean ignoreNull) {
		return map(collection, bean -> {
			if (bean instanceof Map) {
				return ((Map<?, ?>) bean).get(fieldName);
			} else {
				return FieldUtil.getFieldValue(bean, fieldName);
			}
		}, ignoreNull);
	}

	/**
	 * 获取给定Bean列表中指定字段名对应字段值的列表<br>
	 * 列表元素支持Bean与Map
	 *
	 * @param <T>         元素类型
	 * @param collection  Bean集合或Map集合
	 * @param fieldName   字段名或map的键
	 * @param elementType 元素类型类
	 * @return 字段值列表
	 * @since 4.5.6
	 */
	public static <T> List<T> getFieldValues(final Iterable<?> collection, final String fieldName, final Class<T> elementType) {
		final Collection<Object> fieldValues = getFieldValues(collection, fieldName);
		return ConvertUtil.toList(elementType, fieldValues);
	}
	// endregion

	/**
	 * 字段值与列表值对应的Map，常用于元素对象中有唯一ID时需要按照这个ID查找对象的情况<br>
	 * 例如：车牌号 =》车
	 *
	 * @param <K>       字段名对应值得类型，不确定请使用Object
	 * @param <V>       对象类型
	 * @param iterable  对象列表
	 * @param fieldName 字段名（会通过反射获取其值）
	 * @return 某个字段值与对象对应Map
	 * @since 5.0.6
	 */
	public static <K, V> Map<K, V> fieldValueMap(final Iterable<V> iterable, final String fieldName) {
		return IterUtil.fieldValueMap(IterUtil.getIter(iterable), fieldName);
	}

	/**
	 * 两个字段值组成新的Map
	 *
	 * @param <K>               字段名对应值得类型，不确定请使用Object
	 * @param <V>               值类型，不确定使用Object
	 * @param iterable          对象列表
	 * @param fieldNameForKey   做为键的字段名（会通过反射获取其值）
	 * @param fieldNameForValue 做为值的字段名（会通过反射获取其值）
	 * @return 某个字段值与对象对应Map
	 * @since 5.0.6
	 */
	public static <K, V> Map<K, V> fieldValueAsMap(final Iterable<?> iterable, final String fieldNameForKey, final String fieldNameForValue) {
		return IterUtil.fieldValueAsMap(IterUtil.getIter(iterable), fieldNameForKey, fieldNameForValue);
	}

	/**
	 * 集合中匹配规则的数量
	 *
	 * @param <T>       集合元素类型
	 * @param iterable  {@link Iterable}
	 * @param predicate 匹配器，为空则全部匹配
	 * @return 匹配数量
	 */
	public static <T> int count(final Iterable<T> iterable, final Predicate<T> predicate) {
		int count = 0;
		if (null != iterable) {
			for (final T t : iterable) {
				if (null == predicate || predicate.test(t)) {
					count++;
				}
			}
		}
		return count;
	}

	/**
	 * 获取匹配规则定义中匹配到元素的第一个位置<br>
	 * 此方法对于某些无序集合的位置信息，以转换为数组后的位置为准。
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param predicate  匹配器，为空则全部匹配
	 * @return 第一个位置
	 * @since 5.6.6
	 */
	public static <T> int indexOf(final Collection<T> collection, final Predicate<T> predicate) {
		if (isNotEmpty(collection)) {
			int index = 0;
			for (final T t : collection) {
				if (null == predicate || predicate.test(t)) {
					return index;
				}
				index++;
			}
		}
		return -1;
	}

	/**
	 * 获取匹配规则定义中匹配到元素的最后位置<br>
	 * 此方法对于某些无序集合的位置信息，以转换为数组后的位置为准。
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param predicate  匹配器，为空则全部匹配
	 * @return 最后一个位置
	 * @since 5.6.6
	 */
	public static <T> int lastIndexOf(final Collection<T> collection, final Predicate<? super T> predicate) {
		if (collection instanceof List) {
			// List的查找最后一个有优化算法
			return ListUtil.lastIndexOf((List<T>) collection, predicate);
		}
		int matchIndex = -1;
		if (isNotEmpty(collection)) {
			int index = 0;
			for (final T t : collection) {
				if (null == predicate || predicate.test(t)) {
					matchIndex = index;
				}
				index++;
			}
		}
		return matchIndex;
	}

	/**
	 * 获取匹配规则定义中匹配到元素的所有位置<br>
	 * 此方法对于某些无序集合的位置信息，以转换为数组后的位置为准。
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param predicate  匹配器，为空则全部匹配
	 * @return 位置数组
	 * @since 5.2.5
	 */
	public static <T> int[] indexOfAll(final Collection<T> collection, final Predicate<T> predicate) {
		return ConvertUtil.convert(int[].class, indexListOfAll(collection, predicate));
	}

	/**
	 * 获取匹配规则定义中匹配到元素的所有位置<br>
	 * 此方法对于某些无序集合的位置信息，以转换为数组后的位置为准。
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param predicate  匹配器，为空则全部匹配
	 * @return 位置数组
	 */
	public static <T> List<Integer> indexListOfAll(final Collection<T> collection, final Predicate<T> predicate) {
		final List<Integer> indexList = new ArrayList<>();
		if (null != collection) {
			int index = 0;
			for (final T t : collection) {
				if (null == predicate || predicate.test(t)) {
					indexList.add(index);
				}
				index++;
			}
		}

		return indexList;
	}

	// region ----- zip

	/**
	 * 映射键值（参考Python的zip()函数）<br>
	 * 例如：<br>
	 * keys = a,b,c,d<br>
	 * values = 1,2,3,4<br>
	 * delimiter = , 则得到的Map是 {a=1, b=2, c=3, d=4}<br>
	 * 如果两个数组长度不同，则只对应最短部分
	 *
	 * @param keys      键列表
	 * @param values    值列表
	 * @param delimiter 分隔符
	 * @param isOrder   是否有序
	 * @return Map
	 * @since 3.0.4
	 */
	public static Map<String, String> zip(final String keys, final String values, final String delimiter, final boolean isOrder) {
		return ArrayUtil.zip(SplitUtil.splitToArray(keys, delimiter), SplitUtil.splitToArray(values, delimiter), isOrder);
	}

	/**
	 * 映射键值（参考Python的zip()函数），返回Map无序<br>
	 * 例如：<br>
	 * keys = a,b,c,d<br>
	 * values = 1,2,3,4<br>
	 * delimiter = , 则得到的Map是 {a=1, b=2, c=3, d=4}<br>
	 * 如果两个数组长度不同，则只对应最短部分
	 *
	 * @param keys      键列表
	 * @param values    值列表
	 * @param delimiter 分隔符
	 * @return Map
	 */
	public static Map<String, String> zip(final String keys, final String values, final String delimiter) {
		return zip(keys, values, delimiter, false);
	}

	/**
	 * 映射键值（参考Python的zip()函数）<br>
	 * 例如：<br>
	 * keys = [a,b,c,d]<br>
	 * values = [1,2,3,4]<br>
	 * 则得到的Map是 {a=1, b=2, c=3, d=4}<br>
	 * 如果两个数组长度不同，则只对应最短部分
	 *
	 * @param <K>    键类型
	 * @param <V>    值类型
	 * @param keys   键列表
	 * @param values 值列表
	 * @return Map
	 */
	public static <K, V> Map<K, V> zip(final Collection<K> keys, final Collection<V> values) {
		if (isEmpty(keys) || isEmpty(values)) {
			return MapUtil.empty();
		}

		int entryCount = Math.min(keys.size(), values.size());
		final Map<K, V> map = MapUtil.newHashMap(entryCount);

		final Iterator<K> keyIterator = keys.iterator();
		final Iterator<V> valueIterator = values.iterator();
		while (entryCount-- > 0) {
			map.put(keyIterator.next(), valueIterator.next());
		}

		return map;
	}

	/**
	 * 将两个列表的元素按照索引一一配对，通过指定的函数进行合并，返回一个新的结果列表。
	 * 新列表的长度将以两个输入列表中较短的那个为准。
	 *
	 * @param <A>         第一个列表的元素类型
	 * @param <B>         第二个列表的元素类型
	 * @param <R>         结果列表的元素类型
	 * @param collectionA 第一个列表
	 * @param collectionB 第二个列表
	 * @param zipper      合并函数，接收来自listA和listB的两个元素，返回一个结果元素
	 * @return 合并后的新列表
	 * @since 5.8.42
	 */
	public static <A, B, R> List<R> zip(final Collection<A> collectionA, final Collection<B> collectionB, final BiFunction<A, B, R> zipper) {
		if (CollUtil.isEmpty(collectionA) || CollUtil.isEmpty(collectionB)) {
			return new ArrayList<>();
		}
		Assert.notNull(zipper, "Zipper function must not be null");

		int size = Math.min(collectionA.size(), collectionB.size());
		final List<R> result = new ArrayList<>(size);
		final Iterator<A> aIterator = collectionA.iterator();
		final Iterator<B> bIterator = collectionB.iterator();

		while (size-- > 0) {
			result.add(zipper.apply(aIterator.next(), bIterator.next()));
		}
		return result;
	}
	// endregion

	/**
	 * 将集合转换为排序后的TreeSet
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @param comparator 比较器
	 * @return treeSet
	 */
	public static <T> TreeSet<T> toTreeSet(final Collection<T> collection, final Comparator<T> comparator) {
		final TreeSet<T> treeSet = new TreeSet<>(comparator);
		treeSet.addAll(collection);
		return treeSet;
	}

	/**
	 * Iterator转换为Enumeration
	 * <p>
	 * Adapt the specified {@link Iterator} to the {@link Enumeration} interface.
	 *
	 * @param <E>  集合元素类型
	 * @param iter {@link Iterator}
	 * @return {@link Enumeration}
	 */
	public static <E> Enumeration<E> asEnumeration(final Iterator<E> iter) {
		return new IteratorEnumeration<>(Objects.requireNonNull(iter));
	}

	/**
	 * {@link Iterable}转为{@link Collection}<br>
	 * 首先尝试强转，强转失败则构建一个新的{@link ArrayList}
	 *
	 * @param <E>      集合元素类型
	 * @param iterable {@link Iterable}
	 * @return {@link Collection} 或者 {@link ArrayList}
	 * @since 3.0.9
	 */
	public static <E> Collection<E> toCollection(final Iterable<E> iterable) {
		return (iterable instanceof Collection) ? (Collection<E>) iterable : ListUtil.of(IterUtil.getIter(iterable));
	}

	/**
	 * 行转列，合并相同的键，值合并为列表<br>
	 * 将Map列表中相同key的值组成列表做为Map的value<br>
	 * 是{@link #toMapList(Map)}的逆方法<br>
	 * 比如传入数据：
	 *
	 * <pre>
	 * [
	 *  {a: 1, b: 1, c: 1}
	 *  {a: 2, b: 2}
	 *  {a: 3, b: 3}
	 *  {a: 4}
	 * ]
	 * </pre>
	 * <p>
	 * 结果是：
	 *
	 * <pre>
	 * {
	 *   a: [1,2,3,4]
	 *   b: [1,2,3,]
	 *   c: [1]
	 * }
	 * </pre>
	 *
	 * @param <K>     键类型
	 * @param <V>     值类型
	 * @param mapList Map列表
	 * @return Map
	 * @see MapUtil#toListMap(Iterable)
	 */
	public static <K, V> Map<K, List<V>> toListMap(final Iterable<? extends Map<K, V>> mapList) {
		return MapUtil.toListMap(mapList);
	}

	/**
	 * 列转行。将Map中值列表分别按照其位置与key组成新的map。<br>
	 * 是{@link #toListMap(Iterable)}的逆方法<br>
	 * 比如传入数据：
	 *
	 * <pre>
	 * {
	 *   a: [1,2,3,4]
	 *   b: [1,2,3,]
	 *   c: [1]
	 * }
	 * </pre>
	 * <p>
	 * 结果是：
	 *
	 * <pre>
	 * [
	 *  {a: 1, b: 1, c: 1}
	 *  {a: 2, b: 2}
	 *  {a: 3, b: 3}
	 *  {a: 4}
	 * ]
	 * </pre>
	 *
	 * @param <K>     键类型
	 * @param <V>     值类型
	 * @param listMap 列表Map
	 * @return Map列表
	 * @see MapUtil#toMapList(Map)
	 */
	public static <K, V> List<Map<K, V>> toMapList(final Map<K, ? extends Iterable<V>> listMap) {
		return MapUtil.toMapList(listMap);
	}

	// region ----- addAll

	/**
	 * 将指定对象全部加入到集合中<br>
	 * 提供的对象如果为集合类型，会自动转换为目标元素类型<br>
	 *
	 * @param <T>        元素类型
	 * @param collection 被加入的集合
	 * @param value      对象，可能为Iterator、Iterable、Enumeration、Array
	 * @return 被加入集合
	 */
	public static <T> Collection<T> addAll(final Collection<T> collection, final Object value) {
		return addAll(collection, value, TypeUtil.getTypeArgument(collection.getClass()));
	}

	/**
	 * 将指定对象全部加入到集合中<br>
	 * 提供的对象如果为集合类型，会自动转换为目标元素类型<br>
	 * 如果为String，支持类似于[1,2,3,4] 或者 1,2,3,4 这种格式
	 *
	 * @param <T>         元素类型
	 * @param collection  被加入的集合
	 * @param value       对象，可能为Iterator、Iterable、Enumeration、Array，或者与集合元素类型一致
	 * @param elementType 元素类型，为空时，使用Object类型来接纳所有类型
	 * @return 被加入集合
	 */
	public static <T> Collection<T> addAll(final Collection<T> collection, final Object value, final Type elementType) {
		return addAll(collection, value, elementType, null);
	}

	/**
	 * 将指定对象全部加入到集合中<br>
	 * 提供的对象如果为集合类型，会自动转换为目标元素类型<br>
	 * 如果为String，支持类似于[1,2,3,4] 或者 1,2,3,4 这种格式
	 *
	 * @param <T>         元素类型
	 * @param collection  被加入的集合
	 * @param value       对象，可能为Iterator、Iterable、Enumeration、Array，或者与集合元素类型一致
	 * @param elementType 元素类型，为空时，使用Object类型来接纳所有类型
	 * @param converter   自定义元素类型转换器，{@code null}表示使用默认转换器
	 * @return 被加入集合
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static <T> Collection<T> addAll(final Collection<T> collection, final Object value, Type elementType, final Converter converter) {
		if (null == collection || null == value) {
			return collection;
		}
		if (TypeUtil.isUnknown(elementType)) {
			// 元素类型为空时，使用Object类型来接纳所有类型
			elementType = Object.class;
		}

		final Iterator iter;
		// 对字符串的特殊处理
		if (value instanceof CharSequence) {
			// String按照逗号分隔的列表对待
			final String arrayStr = StrUtil.unWrap((CharSequence) value, '[', ']');
			iter = SplitUtil.splitTrim(arrayStr, StrUtil.COMMA).iterator();
		} else if (value instanceof Map && BeanUtil.isWritableBean(TypeUtil.getClass(elementType))) {
			//https://github.com/chinabugotech/hutool/issues/3139
			// 如果值为Map，而目标为一个Bean，则Map应整体转换为Bean，而非拆分成Entry转换
			iter = new ArrayIter<>(new Object[]{value});
		} else {
			iter = IterUtil.getIter(value);
		}

		final Converter convert = ObjUtil.defaultIfNull(converter, CompositeConverter::getInstance);
		while (iter.hasNext()) {
			collection.add((T) convert.convert(elementType, iter.next()));
		}

		return collection;
	}

	/**
	 * 加入全部
	 *
	 * @param <T>        集合元素类型
	 * @param collection 被加入的集合 {@link Collection}
	 * @param iterator   要加入的{@link Iterator}
	 * @return 原集合
	 */
	public static <T> Collection<T> addAll(final Collection<T> collection, final Iterator<T> iterator) {
		if (null != collection && null != iterator) {
			while (iterator.hasNext()) {
				collection.add(iterator.next());
			}
		}
		return collection;
	}

	/**
	 * 加入全部
	 *
	 * @param <T>        集合元素类型
	 * @param collection 被加入的集合 {@link Collection}
	 * @param iterable   要加入的内容{@link Iterable}
	 * @return 原集合
	 */
	public static <T> Collection<T> addAll(final Collection<T> collection, final Iterable<T> iterable) {
		if (iterable == null) {
			return collection;
		}
		return addAll(collection, iterable.iterator());
	}

	/**
	 * 加入全部
	 *
	 * @param <T>         集合元素类型
	 * @param collection  被加入的集合 {@link Collection}
	 * @param enumeration 要加入的内容{@link Enumeration}
	 * @return 原集合
	 */
	public static <T> Collection<T> addAll(final Collection<T> collection, final Enumeration<T> enumeration) {
		if (null != collection && null != enumeration) {
			while (enumeration.hasMoreElements()) {
				collection.add(enumeration.nextElement());
			}
		}
		return collection;
	}

	/**
	 * 加入全部
	 *
	 * @param <T>        集合元素类型
	 * @param collection 被加入的集合 {@link Collection}
	 * @param values     要加入的内容数组
	 * @return 原集合
	 * @since 3.0.8
	 */
	public static <T> Collection<T> addAll(final Collection<T> collection, final T[] values) {
		if (null != collection && null != values) {
			Collections.addAll(collection, values);
		}
		return collection;
	}
	// endregion

	// region ----- get

	/**
	 * 获取集合的第一个元素，如果集合为空（null或者空集合），返回{@code null}
	 *
	 * @param <T>      集合元素类型
	 * @param iterable {@link Iterable}
	 * @return 第一个元素，为空返回{@code null}
	 */
	public static <T> T getFirst(final Iterable<T> iterable) {
		if (iterable instanceof final List<T> list) {
			return CollUtil.isEmpty(list) ? null : list.get(0);
		}
		return IterUtil.getFirst(IterUtil.getIter(iterable));
	}

	/**
	 * 获取集合的第一个非空元素
	 *
	 * @param <T>      集合元素类型
	 * @param iterable {@link Iterable}
	 * @return 第一个元素
	 * @since 5.7.2
	 */
	public static <T> T getFirstNoneNull(final Iterable<T> iterable) {
		return IterUtil.getFirstNoneNull(IterUtil.getIter(iterable));
	}

	/**
	 * 查找第一个匹配元素对象
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @param predicate  过滤器，满足过滤条件的第一个元素将被返回
	 * @return 满足过滤条件的第一个元素
	 * @since 3.1.0
	 */
	public static <T> T getFirst(final Iterable<T> collection, final Predicate<T> predicate) {
		return IterUtil.getFirst(IterUtil.getIter(collection), predicate);
	}

	/**
	 * 查找第一个匹配元素对象<br>
	 * 如果集合元素是Map，则比对键和值是否相同，相同则返回<br>
	 * 如果为普通Bean，则通过反射比对元素字段名对应的字段值是否相同，相同则返回<br>
	 * 如果给定字段值参数是{@code null} 且元素对象中的字段值也为{@code null}则认为相同
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合，集合元素可以是Bean或者Map
	 * @param fieldName  集合元素对象的字段名或map的键
	 * @param fieldValue 集合元素对象的字段值或map的值
	 * @return 满足条件的第一个元素
	 * @since 3.1.0
	 */
	public static <T> T getFirstByField(final Iterable<T> collection, final String fieldName, final Object fieldValue) {
		return getFirst(collection, t -> {
			if (t instanceof final Map<?, ?> map) {
				final Object value = map.get(fieldName);
				return ObjUtil.equals(value, fieldValue);
			}

			// 普通Bean
			final Object value = FieldUtil.getFieldValue(t, fieldName);
			return ObjUtil.equals(value, fieldValue);
		});
	}

	/**
	 * 获取集合的最后一个元素
	 *
	 * @param <T>        集合元素类型
	 * @param collection {@link Collection}
	 * @return 最后一个元素
	 * @since 4.1.10
	 */
	public static <T> T getLast(final Collection<T> collection) {
		return get(collection, -1);
	}

	/**
	 * 获取集合中指定下标的元素值，下标可以为负数，例如-1表示最后一个元素<br>
	 * 如果元素越界，返回null
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param index      下标，支持负数
	 * @return 元素值
	 * @since 4.0.6
	 */
	public static <T> T get(final Collection<T> collection, int index) {
		if (null == collection) {
			return null;
		}

		final int size = collection.size();
		if (0 == size) {
			return null;
		}
		if (index < 0) {
			index += size;
		}

		// 检查越界
		if (index >= size || index < 0) {
			return null;
		}

		if (collection instanceof final List<T> list) {
			return list.get(index);
		} else {
			return IterUtil.get(collection.iterator(), index);
		}
	}

	/**
	 * 获取集合中指定多个下标的元素值，下标可以为负数，例如-1表示最后一个元素<br>
	 * 如果下标越界（转换负数索引后仍然越界），则抛出异常
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param indexes    下标列表，支持负数（负数表示从末尾倒数，-1为最后一个元素，-2为倒数第二个，以此类推）
	 * @return 元素值列表，返回 {@link ArrayList}，只包含有效下标对应的元素
	 * @since 4.0.6
	 */
	@SuppressWarnings("unchecked")
	public static <T> List<T> getAny(final Collection<T> collection, final int... indexes) {
		if (isEmpty(collection) || ArrayUtil.isEmpty(indexes)) {
			return ListUtil.zero();
		}
		final int size = collection.size();
		final List<T> result = new ArrayList<>(indexes.length);
		if (collection instanceof final List<T> list) {
			for (int index : indexes) {
				if (index < 0) {
					index += size;
				}
				result.add(list.get(index));
			}
		} else {
			final Object[] array = collection.toArray();
			for (int index : indexes) {
				if (index < 0) {
					index += size;
				}
				result.add((T) array[index]);
			}
		}
		return result;
	}
	// endregion

	// region ----- sort

	/**
	 * 将多个集合排序并显示不同的段落（分页）<br>
	 * 浅分页时分批保留排序前缀
	 *
	 * @param <T>        集合元素类型
	 * @param pageNo     页码，从0开始计数，0表示第一页
	 * @param pageSize   每页的条目数
	 * @param comparator 比较器
	 * @param colls      集合数组
	 * @return 分页后的段落内容
	 */
	@SafeVarargs
	public static <T> List<T> sortPageAll(final int pageNo, final int pageSize, final Comparator<T> comparator, final Collection<T>... colls) {
		// 页码乘积可能溢出 int，只按实际数据量选择排序策略。
		long total = 0;
		for (final Collection<T> coll : colls) {
			total += coll.size();
		}
		final long start = Math.max(0L, (long) pageNo) * pageSize;
		final long end = start + pageSize;
		if (pageSize > 0 && start >= total) {
			return new ArrayList<>();
		}
		// 浅分页最多保留两倍前缀。深分页直接利用 List 的稳定排序。
		if (pageSize > 0 && comparator != null && end <= total / 4 && end <= Integer.MAX_VALUE / 2) {
			return sortedPrefixPage((int) start, (int) end, comparator, colls);
		}
		final List<T> list = new ArrayList<>();
		for (final Collection<T> coll : colls) {
			list.addAll(coll);
		}
		if (null != comparator) {
			list.sort(comparator);
		}
		return ListUtil.page(list, pageNo, pageSize);
	}

	/**
	 * 分批稳定排序，仅保留排在请求页末尾之前的元素。
	 *
	 * @param start 页起始下标（含）
	 * @param end 页结束下标（不含）
	 * @param comparator 排序规则
	 * @param colls 按遇到顺序遍历的源集合
	 * @param <T> 元素类型
	 * @return 指定页
	 */
	private static <T> List<T> sortedPrefixPage(final int start, final int end,
												final Comparator<T> comparator, final Collection<T>[] colls) {
		final List<T> prefix = new ArrayList<>(end);
		for (final Collection<T> coll : colls) {
			for (final T value : coll) {
				if (prefix.size() >= end && comparator.compare(value, prefix.get(end - 1)) >= 0) {
					continue;
				}
				prefix.add(value);
				if (prefix.size() == end || prefix.size() == 2 * end) {
					prefix.sort(comparator);
					prefix.subList(end, prefix.size()).clear();
				}
			}
		}
		if (prefix.size() != end) {
			prefix.sort(comparator);
		}
		return new ArrayList<>(prefix.subList(Math.min(start, prefix.size()), Math.min(end, prefix.size())));
	}

	/**
	 * 排序集合，排序不会修改原集合
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @param comparator 比较器
	 * @return treeSet
	 */
	public static <T> List<T> sort(final Collection<T> collection, final Comparator<? super T> comparator) {
		final List<T> list = new ArrayList<>(collection);
		list.sort(comparator);
		return list;
	}

	/**
	 * 针对List排序，排序会修改原List
	 *
	 * @param <T>  元素类型
	 * @param list 被排序的List
	 * @param c    {@link Comparator}
	 * @return 原list
	 * @see Collections#sort(List, Comparator)
	 */
	public static <T> List<T> sort(final List<T> list, final Comparator<? super T> c) {
		return ListUtil.sort(list, c);
	}

	/**
	 * 根据Bean的属性排序
	 *
	 * @param <T>        元素类型
	 * @param collection 集合，会被转换为List
	 * @param property   属性名
	 * @return 排序后的List
	 * @since 4.0.6
	 */
	public static <T> List<T> sortByProperty(final Collection<T> collection, final String property) {
		return sort(collection, new PropertyComparator<>(property));
	}

	/**
	 * 根据Bean的属性排序
	 *
	 * @param <T>      元素类型
	 * @param list     List
	 * @param property 属性名
	 * @return 排序后的List
	 * @since 4.0.6
	 */
	public static <T> List<T> sortByProperty(final List<T> list, final String property) {
		return ListUtil.sortByProperty(list, property);
	}

	/**
	 * 根据汉字的拼音顺序排序
	 *
	 * @param collection 集合，会被转换为List
	 * @return 排序后的List
	 * @since 4.0.8
	 */
	public static List<String> sortByPinyin(final Collection<String> collection) {
		return sort(collection, new PinyinComparator());
	}

	/**
	 * 根据汉字的拼音顺序排序
	 *
	 * @param list List
	 * @return 排序后的List
	 * @since 4.0.8
	 */
	public static List<String> sortByPinyin(final List<String> list) {
		return ListUtil.sortByPinyin(list);
	}

	/**
	 * 排序Map
	 *
	 * @param <K>        键类型
	 * @param <V>        值类型
	 * @param map        Map
	 * @param comparator Entry比较器
	 * @return {@link TreeMap}
	 * @since 3.0.9
	 */
	public static <K, V> TreeMap<K, V> sort(final Map<K, V> map, final Comparator<? super K> comparator) {
		final TreeMap<K, V> result = new TreeMap<>(comparator);
		result.putAll(map);
		return result;
	}

	/**
	 * 通过Entry排序，可以按照键排序，也可以按照值排序，亦或者两者综合排序
	 *
	 * @param <K>             键类型
	 * @param <V>             值类型
	 * @param entryCollection Entry集合
	 * @param comparator      {@link Comparator}
	 * @return {@link LinkedList}
	 * @since 3.0.9
	 */
	public static <K, V> LinkedHashMap<K, V> sortToMap(final Collection<Map.Entry<K, V>> entryCollection, final Comparator<Map.Entry<K, V>> comparator) {
		final List<Map.Entry<K, V>> list = new LinkedList<>(entryCollection);
		list.sort(comparator);

		final LinkedHashMap<K, V> result = new LinkedHashMap<>();
		for (final Map.Entry<K, V> entry : list) {
			result.put(entry.getKey(), entry.getValue());
		}
		return result;
	}

	/**
	 * 通过Entry排序，可以按照键排序，也可以按照值排序，亦或者两者综合排序
	 *
	 * @param <K>        键类型
	 * @param <V>        值类型
	 * @param map        被排序的Map
	 * @param comparator {@link Comparator}
	 * @return {@link LinkedList}
	 * @since 3.0.9
	 */
	public static <K, V> LinkedHashMap<K, V> sortByEntry(final Map<K, V> map, final Comparator<Map.Entry<K, V>> comparator) {
		return sortToMap(map.entrySet(), comparator);
	}

	/**
	 * 将Set排序（根据Entry的值）
	 *
	 * @param <K>        键类型
	 * @param <V>        值类型
	 * @param collection 被排序的{@link Collection}
	 * @return 排序后的Set
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static <K, V> List<Entry<K, V>> sortEntryToList(final Collection<Entry<K, V>> collection) {
		final List<Entry<K, V>> list = new LinkedList<>(collection);
		list.sort((o1, o2) -> {
			final V v1 = o1.getValue();
			final V v2 = o2.getValue();

			if (v1 instanceof Comparable) {
				return ((Comparable) v1).compareTo(v2);
			} else {
				return v1.toString().compareTo(v2.toString());
			}
		});
		return list;
	}
	// endregion

	// region ----- forEach

	/**
	 * 循环遍历 {@link Iterable}，使用{@link SerBiConsumer} 接受遍历的每条数据，并针对每条数据做处理
	 *
	 * @param <T>      集合元素类型
	 * @param iterable {@link Iterable}
	 * @param consumer {@link SerBiConsumer} 遍历的每条数据处理器
	 * @since 5.4.7
	 */
	public static <T> void forEach(final Iterable<T> iterable, final SerBiConsumer<Integer, T> consumer) {
		if (iterable == null) {
			return;
		}
		forEach(iterable.iterator(), consumer);
	}

	/**
	 * 循环遍历 {@link Iterator}，使用{@link SerBiConsumer} 接受遍历的每条数据，并针对每条数据做处理
	 *
	 * @param <T>      集合元素类型
	 * @param iterator {@link Iterator}
	 * @param consumer {@link SerBiConsumer} 遍历的每条数据处理器
	 */
	public static <T> void forEach(final Iterator<T> iterator, final SerBiConsumer<Integer, T> consumer) {
		IterUtil.indexForEach(iterator, consumer);
	}

	/**
	 * 循环遍历 {@link Enumeration}，使用{@link SerBiConsumer} 接受遍历的每条数据，并针对每条数据做处理
	 *
	 * @param <T>         集合元素类型
	 * @param enumeration {@link Enumeration}
	 * @param consumer    {@link SerBiConsumer} 遍历的每条数据处理器
	 */
	public static <T> void forEach(final Enumeration<T> enumeration, final SerBiConsumer<Integer, T> consumer) {
		if (enumeration == null) {
			return;
		}
		int index = 0;
		while (enumeration.hasMoreElements()) {
			consumer.accept(index, enumeration.nextElement());
			index++;
		}
	}

	/**
	 * 循环遍历Map，使用{@link SerConsumer3} 接受遍历的每条数据，并针对每条数据做处理<br>
	 * 和JDK8中的map.forEach不同的是，此方法支持index
	 *
	 * @param <K>        Key类型
	 * @param <V>        Value类型
	 * @param map        {@link Map}
	 * @param kvConsumer {@link SerConsumer3} 遍历的每条数据处理器
	 * @see MapUtil#forEach(Map, SerConsumer3)
	 */
	public static <K, V> void forEach(final Map<K, V> map, final SerConsumer3<Integer, K, V> kvConsumer) {
		MapUtil.forEach(map, kvConsumer);
	}
	// endregion

	// region ----- group

	/**
	 * 分组，按照{@link Hash32}接口定义的hash算法，集合中的元素放入hash值对应的子列表中
	 *
	 * @param <T>        元素类型
	 * @param collection 被分组的集合
	 * @param hash       Hash值算法，决定元素放在第几个分组的规则
	 * @return 分组后的集合
	 */
	public static <T> List<List<T>> group(final Collection<T> collection, Hash32<T> hash) {
		final List<List<T>> result = new ArrayList<>();
		if (isEmpty(collection)) {
			return result;
		}
		if (null == hash) {
			// 默认hash算法，按照元素的hashCode分组
			hash = t -> (null == t) ? 0 : t.hashCode();
		}

		int index;
		List<T> subList;
		for (final T t : collection) {
			index = hash.hash32(t);
			if (result.size() - 1 < index) {
				while (result.size() - 1 < index) {
					result.add(null);
				}
				result.set(index, ListUtil.of(t));
			} else {
				subList = result.get(index);
				if (null == subList) {
					result.set(index, ListUtil.of(t));
				} else {
					subList.add(t);
				}
			}
		}
		return result;
	}

	/**
	 * 根据元素的指定字段值分组，非Bean都放在第一个分组中
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param fieldName  元素Bean中的字段名，非Bean都放在第一个分组中
	 * @return 分组列表
	 */
	public static <T> List<List<T>> groupByField(final Collection<T> collection, final String fieldName) {
		return groupByFunc(collection, t -> BeanUtil.getProperty(t, fieldName));
	}

	/**
	 * 根据元素的指定字段值分组，非Bean都放在第一个分组中<br>
	 * 例如：{@code
	 * CollUtil.groupByFunc(list, TestBean::getAge)
	 * }
	 *
	 * @param <T>        元素类型
	 * @param collection 集合
	 * @param getter     getter方法引用
	 * @return 分组列表
	 * @since 7.0.0
	 */
	public static <T> List<List<T>> groupByFunc(final Collection<T> collection, final Function<T, ?> getter) {
		final List<Object> keys = new ArrayList<>();
		final Map<Object, Integer> stableIndexes = new HashMap<>();
		return group(collection, t -> {
			if (t == null || !BeanUtil.isWritableBean(t.getClass())) {
				return 0;
			}
			final Object value = getter.apply(t);
			// 任意对象都能作为分组值；可变对象仍按首次出现时的顺序匹配。
			if (isStableHashKey(value)) {
				return stableIndexes.computeIfAbsent(value, key -> {
					keys.add(key);
					return keys.size() - 1;
				});
			}
			final int index = keys.indexOf(value);
			if (index >= 0) {
				return index;
			}
			keys.add(value);
			return keys.size() - 1;
		});
	}

	/** 判断是否可以在批量操作中复用此键的散列索引。 */
	private static boolean isStableHashKey(final Object key) {
		return key == null || key instanceof String || key instanceof Enum<?> || key instanceof UUID
			|| ObjUtil.isBasicType(key);
	}
	// endregion

	/**
	 * 获取指定Map列表中所有的Key
	 *
	 * @param <K>           键类型
	 * @param mapCollection Map列表
	 * @return key集合
	 * @since 4.5.12
	 */
	public static <K> Set<K> keySet(final Collection<Map<K, ?>> mapCollection) {
		if (isEmpty(mapCollection)) {
			return new HashSet<>();
		}
		final HashSet<K> set = new HashSet<>(mapCollection.size() * 16);
		for (final Map<K, ?> map : mapCollection) {
			set.addAll(map.keySet());
		}

		return set;
	}

	/**
	 * 获取指定Map列表中所有的Value
	 *
	 * @param <V>           值类型
	 * @param mapCollection Map列表
	 * @return Value集合
	 * @since 4.5.12
	 */
	public static <V> List<V> values(final Collection<Map<?, V>> mapCollection) {
		if (isEmpty(mapCollection)) {
			return ListUtil.zero();
		}
		// 统计每个map的大小总和
		int size = 0;
		for (final Map<?, V> map : mapCollection) {
			size += map.size();
		}
		if (size == 0) {
			return ListUtil.zero();
		}
		final List<V> values = new ArrayList<>(size);
		for (final Map<?, V> map : mapCollection) {
			values.addAll(map.values());
		}

		return values;
	}

	/**
	 * 取最大值，情况如下：
	 * <ul>
	 *     <li>集合为空，返回null</li>
	 *     <li>集合元素全部为null，返回null</li>
	 *     <li>集合中如果有非null元素，始终返回非null</li>
	 * </ul>
	 *
	 * @param <T>  元素类型
	 * @param coll 集合
	 * @return 最大值，如果集合为空或者元素全部为null，返回null，否则始终返回非null元素
	 * @see Collections#max(Collection)
	 * @since 4.6.5
	 */
	public static <T extends Comparable<? super T>> T max(final Collection<T> coll) {
		if (isEmpty(coll)) {
			return null;
		}

		final Iterator<? extends T> i = coll.iterator();
		T candidate = i.next();

		while (i.hasNext()) {
			candidate = CompareUtil.max(candidate, i.next());
		}
		return candidate;
	}

	/**
	 * 取最小值，情况如下：
	 * <ul>
	 *     <li>集合为空，返回null</li>
	 *     <li>集合元素全部为null，返回null</li>
	 *     <li>集合中如果有非null元素，始终返回非null</li>
	 * </ul>
	 *
	 * @param <T>  元素类型
	 * @param coll 集合
	 * @return 最小值，如果集合为空或者元素全部为null，返回null，否则始终返回非null元素
	 * @see Collections#min(Collection)
	 * @since 4.6.5
	 */
	public static <T extends Comparable<? super T>> T min(final Collection<T> coll) {
		if (isEmpty(coll)) {
			return null;
		}

		final Iterator<? extends T> i = coll.iterator();
		T candidate = i.next();

		T next;
		while (i.hasNext()) {
			next = i.next();
			candidate = CompareUtil.compare(candidate, next, true) < 0 ? candidate : next;
		}
		return candidate;
	}

	/**
	 * 转为只读集合
	 *
	 * @param <T> 元素类型
	 * @param c   集合
	 * @return 只读集合
	 * @since 5.2.6
	 */
	public static <T> Collection<T> view(final Collection<? extends T> c) {
		if (null == c) {
			return null;
		}
		return Collections.unmodifiableCollection(c);
	}

	/**
	 * 清除一个或多个集合内的元素，每个集合调用clear()方法
	 *
	 * @param collections 一个或多个集合
	 * @since 5.3.6
	 */
	public static void clear(final Collection<?>... collections) {
		for (final Collection<?> collection : collections) {
			if (isNotEmpty(collection)) {
				collection.clear();
			}
		}
	}

	/**
	 * 填充List，以达到最小长度
	 *
	 * @param <T>    集合元素类型
	 * @param list   列表
	 * @param minLen 最小长度
	 * @param padObj 填充的对象
	 * @since 5.3.10
	 */
	public static <T> void padLeft(final List<T> list, final int minLen, final T padObj) {
		Objects.requireNonNull(list);
		if (list.isEmpty()) {
			padRight(list, minLen, padObj);
			return;
		}
		// 已达到最小长度, 不需要填充
		if (list.size() >= minLen) {
			return;
		}
		if (list instanceof ArrayList) {
			// 避免频繁移动元素
			list.addAll(0, Collections.nCopies(minLen - list.size(), padObj));
		} else {
			for (int i = list.size(); i < minLen; i++) {
				list.add(0, padObj);
			}
		}
	}

	/**
	 * 填充List，以达到最小长度
	 *
	 * @param <T>    集合元素类型
	 * @param list   列表
	 * @param minLen 最小长度
	 * @param padObj 填充的对象
	 * @since 5.3.10
	 */
	public static <T> void padRight(final Collection<T> list, final int minLen, final T padObj) {
		Objects.requireNonNull(list);
		for (int i = list.size(); i < minLen; i++) {
			list.add(padObj);
		}
	}

	/**
	 * 使用给定的转换函数，转换源集合为新类型的集合
	 *
	 * @param <F>        源元素类型
	 * @param <T>        目标元素类型
	 * @param collection 集合
	 * @param function   转换函数
	 * @return 新类型的集合
	 * @since 5.4.3
	 */
	public static <F, T> Collection<T> trans(final Collection<F> collection, final Function<? super F, ? extends T> function) {
		return new TransCollection<>(collection, function);
	}

	/**
	 * 使用给定的map将集合中的元素进行属性或者值的重新设定
	 *
	 * @param <E>         元素类型
	 * @param <K>         替换的键
	 * @param <V>         替换的值
	 * @param iterable    集合
	 * @param map         映射集
	 * @param keyGenerate 映射键生成函数
	 * @param biConsumer  封装映射到的值函数
	 * @author nick_wys
	 * @since 5.7.18
	 */
	public static <E, K, V> void setValueByMap(final Iterable<E> iterable, final Map<K, V> map, final Function<E, K> keyGenerate, final BiConsumer<E, V> biConsumer) {
		iterable.forEach(x -> Optional.ofNullable(map.get(keyGenerate.apply(x))).ifPresent(y -> biConsumer.accept(x, y)));
	}

	/**
	 * 获取Collection或者iterator的大小，此方法可以处理的对象类型如下：
	 * <ul>
	 *   <li>Collection - the collection size</li>
	 *   <li>Map - the map size</li>
	 *   <li>Array - the array size</li>
	 *   <li>Iterator - the number of elements remaining in the iterator</li>
	 *   <li>Enumeration - the number of elements remaining in the enumeration</li>
	 * </ul>
	 *
	 * @param object 可以为空的对象
	 * @return 如果object为空则返回0
	 * @throws IllegalArgumentException 参数object不是Collection或者iterator
	 * @since 5.5.0
	 */
	public static int size(final Object object) {
		if (object == null) {
			return 0;
		}

		// 优先判断使用频率较高的类型
		if (object instanceof Collection<?>) {
			return ((Collection<?>) object).size();
		} else if (object instanceof Map<?, ?>) {
			return ((Map<?, ?>) object).size();
		} else if (object instanceof Iterable<?>) {
			return IterUtil.size((Iterable<?>) object);
		} else if (object instanceof Iterator<?>) {
			return IterUtil.size((Iterator<?>) object);
		} else if (object instanceof final Enumeration<?> it) {
			int total = 0;
			while (it.hasMoreElements()) {
				total++;
				it.nextElement();
			}
			return total;
		} else if (ArrayUtil.isArray(object)) {
			return ArrayUtil.length(object);
		} else {
			throw new IllegalArgumentException("Unsupported object type: " + object.getClass().getName());
		}
	}

	/**
	 * 判断subCollection是否为collection的子集合，不考虑顺序，只考虑元素数量。
	 * <ul>
	 *     <li>如果两个集合为同一集合或，则返回true</li>
	 *     <li>如果两个集合元素都相同，则返回true（无论顺序相同与否）</li>
	 * </ul>
	 *
	 * @param subCollection 第一个Iterable对象，即子集合。
	 * @param collection    第二个Iterable对象，可以为任何实现了Iterable接口的集合。
	 * @return 如果subCollection是collection的子集合，则返回true；否则返回false。
	 * @since 7.0.0
	 */
	public static boolean isSub(final Collection<?> subCollection, final Collection<?> collection) {
		if (size(subCollection) > size(collection)) {
			return false;
		}
		return IterUtil.isSub(subCollection, collection);
	}

	/**
	 * 判断两个{@link Collection} 是否元素和顺序相同，返回{@code true}的条件是：
	 * <ul>
	 *     <li>两个{@link Collection}必须长度相同</li>
	 *     <li>两个{@link Collection}元素相同index的对象必须equals，满足{@link Objects#equals(Object, Object)}</li>
	 * </ul>
	 * 此方法来自Apache-Commons-Collections4。
	 *
	 * @param list1 列表1
	 * @param list2 列表2
	 * @return 是否相同
	 * @since 5.6.0
	 */
	public static boolean isEqualList(final Collection<?> list1, final Collection<?> list2) {
		return equals(list1, list2, false);
	}

	/**
	 * 判断两个{@link Iterable}中的元素是否相同，可选是否判断顺序
	 * 当满足下列情况时返回{@code true}：
	 * <ul>
	 *     <li>两个{@link Iterable}都为{@code null}；</li>
	 *     <li>两个{@link Iterable}满足{@code coll1 == coll2}；</li>
	 *     <li>如果忽略顺序，则计算两个集合中元素和数量是否相同</li>
	 *     <li>如果不忽略顺序，两个{@link Iterable}所有具有相同下标的元素皆满足{@link Objects#equals(Object, Object)}；</li>
	 * </ul>
	 *
	 * @param coll1       集合1
	 * @param coll2       集合2
	 * @param ignoreOrder 是否忽略顺序
	 * @return 是否相同
	 */
	public static boolean equals(final Collection<?> coll1, final Collection<?> coll2, final boolean ignoreOrder) {
		if (size(coll1) != size(coll2)) {
			return false;
		}

		return IterUtil.equals(coll1, coll2, ignoreOrder);
	}

	/**
	 * 一个对象不为空且不存在于该集合中时，加入到该集合中<br>
	 * <pre>
	 *     null, null -&gt; false
	 *     [], null -&gt; false
	 *     null, "123" -&gt; false
	 *     ["123"], "123" -&gt; false
	 *     [], "123" -&gt; true
	 *     ["456"], "123" -&gt; true
	 *     [Animal{"name": "jack"}], Dog{"name": "jack"} -&gt; true
	 * </pre>
	 *
	 * @param collection 被加入的集合
	 * @param object     要添加到集合的对象
	 * @param <T>        集合元素类型
	 * @param <S>        要添加的元素类型【为集合元素类型的类型或子类型】
	 * @return 是否添加成功
	 * @author Cloud-Style
	 */
	public static <T, S extends T> boolean addIfAbsent(final Collection<T> collection, final S object) {
		if (object == null || collection == null || collection.contains(object)) {
			return false;
		}
		return collection.add(object);
	}

	/**
	 * 是否至少有一个符合判断条件
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @param predicate  自定义判断函数
	 * @return 是否有一个值匹配 布尔值
	 */
	public static <T> boolean anyMatch(final Collection<T> collection, final Predicate<T> predicate) {
		if (isEmpty(collection)) {
			return Boolean.FALSE;
		}
		return collection.stream().anyMatch(predicate);
	}

	/**
	 * 是否全部匹配判断条件
	 *
	 * @param <T>        集合元素类型
	 * @param collection 集合
	 * @param predicate  自定义判断函数
	 * @return 是否全部匹配 布尔值
	 */
	public static <T> boolean allMatch(final Collection<T> collection, final Predicate<T> predicate) {
		if (isEmpty(collection)) {
			return Boolean.FALSE;
		}
		return collection.stream().allMatch(predicate);
	}

	/**
	 * 解构多层集合
	 * 例如：{@code List<List<List<String>>> 解构成 List<String>}
	 *
	 * @param <T>        元素类型
	 * @param collection 需要解构的集合
	 * @return 解构后的集合
	 */
	public static <T> List<T> flat(final Collection<?> collection) {
		return flat(collection, true);
	}

	/**
	 * 解构多层集合
	 * 例如：{@code List<List<List<String>>> 解构成 List<String>}
	 * <p>
	 * skipNull如果为true, 则解构后的集合里不包含null值，为false则会包含null值。
	 *
	 * @param <T>        元素类型
	 * @param collection 需要结构的集合
	 * @param skipNull   是否跳过空的值
	 * @return 解构后的集合
	 */
	@SuppressWarnings({"unchecked"})
	public static <T> List<T> flat(final Collection<?> collection, final boolean skipNull) {
		final LinkedList<Object> queue = new LinkedList<>(collection);

		final List<Object> result = new ArrayList<>();

		while (isNotEmpty(queue)) {
			final Object t = queue.removeFirst();

			if (skipNull && t == null) {
				continue;
			}

			if (t instanceof Collection) {
				queue.addAll((Collection<?>) t);
			} else {
				result.add(t);
			}
		}
		return (List<T>) result;
	}
}
