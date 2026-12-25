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

import cn.hutool.v7.core.collection.CollUtil;
import cn.hutool.v7.core.collection.ListWrapper;
import cn.hutool.v7.core.lang.Validator;
import cn.hutool.v7.core.lang.mutable.MutableEntry;
import cn.hutool.v7.json.serializer.impl.ArrayTypeAdapter;
import cn.hutool.v7.json.serializer.impl.IterTypeAdapter;
import cn.hutool.v7.json.support.InternalJSONUtil;
import cn.hutool.v7.json.writer.JSONWriter;

import java.io.Serial;
import java.util.*;

/**
 * JSON数组<br>
 * JSON数组是表示中括号括住的数据表现形式<br>
 * 对应的JSON字符串格格式例如:
 *
 * <pre>
 * ["a", "b", "c", 12]
 * </pre>
 *
 * @author Looly
 */
public class JSONArray extends ListWrapper<JSON> implements JSON, JSONGetter<Integer>, RandomAccess {
	@Serial
	private static final long serialVersionUID = 2664900568717612292L;

	/**
	 * 默认初始大小
	 */
	public static final int DEFAULT_CAPACITY = 10;
	/**
	 * JSON工厂
	 */
	private final JSONFactory factory;

	// region ----- Constructors

	/**
	 * 构造<br>
	 * 默认使用{@link ArrayList} 实现
	 */
	public JSONArray() {
		this(DEFAULT_CAPACITY);
	}

	/**
	 * 构造<br>
	 * 默认使用{@link ArrayList} 实现
	 *
	 * @param initialCapacity 初始大小
	 */
	public JSONArray(final int initialCapacity) {
		this(initialCapacity, JSONFactory.getInstance());
	}

	/**
	 * 构造<br>
	 * 默认使用{@link ArrayList} 实现
	 *
	 * @param config JSON配置项
	 * @since 4.6.5
	 */
	public JSONArray(final JSONConfig config) {
		this(DEFAULT_CAPACITY, config);
	}

	/**
	 * 构造<br>
	 * 默认使用{@link ArrayList} 实现
	 *
	 * @param initialCapacity 初始大小
	 * @param config          JSON配置项
	 */
	public JSONArray(final int initialCapacity, final JSONConfig config) {
		this(initialCapacity, JSONFactory.of(config, null));
	}

	/**
	 * 构造<br>
	 * 默认使用{@link ArrayList} 实现
	 *
	 * @param initialCapacity 初始大小
	 * @param factory         JSON工厂
	 */
	public JSONArray(final int initialCapacity, final JSONFactory factory) {
		super(new ArrayList<>(initialCapacity));
		this.factory = factory;
	}
	// endregion

	@Override
	public JSONFactory factory() {
		return this.factory;
	}

	@Override
	public JSON getJSON(final Integer key) {
		if(key == null || key < 0 || key >= this.size()){
			return null;
		}
		return this.raw.get(key);
	}

	// region ----- addValue

	/**
	 * 加入{@code null}元素，如果设置中忽略null值，则忽略
	 *
	 * @return this.
	 */
	public JSONArray addNull() {
		this.add(null);
		return this;
	}

	/**
	 * 加入元素，数组长度+1，等同于 {@link JSONArray#add(Object)}
	 *
	 * @param value Number值
	 * @return this.
	 */
	public JSONArray addValue(final Boolean value) {
		// add时，不解析字符串，而是作为JSONPrimitive对待
		this.add(this.factory.ofPrimitive(value));
		return this;
	}

	/**
	 * 加入元素，数组长度+1，等同于 {@link JSONArray#add(Object)}
	 *
	 * @param value Number值
	 * @return this.
	 */
	public JSONArray addValue(final Number value) {
		// add时，不解析字符串，而是作为JSONPrimitive对待
		this.add(this.factory.ofPrimitive(value));
		return this;
	}

	/**
	 * 加入元素，数组长度+1，等同于 {@link JSONArray#add(Object)}
	 *
	 * @param value Character值
	 * @return this.
	 */
	public JSONArray addValue(final Character value) {
		// add时，不解析字符串，而是作为JSONPrimitive对待
		this.add(this.factory.ofPrimitive(value));
		return this;
	}

	/**
	 * 加入元素，数组长度+1，等同于 {@link JSONArray#add(Object)}
	 *
	 * @param value String值
	 * @return this.
	 */
	public JSONArray addValue(final String value) {
		// add时，不解析字符串，而是作为JSONPrimitive对待
		this.add(this.factory.ofPrimitive(value));
		return this;
	}

	/**
	 * 加入元素，数组长度+1，等同于 {@link JSONArray#add(Object)}
	 *
	 * @param value 值，可以是： Boolean, Double, Integer, JSONArray, JSONObject, Long, or String, or the {@code null}。
	 * @return this.
	 */
	public JSONArray addValue(final Object value) {
		// add时，如果value为字符串，不解析，而是作为JSONPrimitive对待
		this.add(this.factory.getMapper().toJSON(value, false));
		return this;
	}
	// endregion

	/**
	 * 根据给定名列表，与其位置对应的值组成JSONObject
	 *
	 * @param names 名列表，位置与JSONArray中的值位置对应
	 * @return A JSONObject，无名或值返回null
	 * @throws JSONException 如果任何一个名为null
	 */
	public JSONObject toJSONObject(final JSONArray names) throws JSONException {
		if (names == null || names.size() == 0 || this.size() == 0) {
			return null;
		}
		final JSONObject jo = this.factory.ofObj();
		final int size = Math.min(names.size(), this.size());
		for (int i = 0; i < size; i += 1) {
			jo.putValue(names.getStr(i), this.getObj(i));
		}
		return jo;
	}


	@Override
	public Iterator<JSON> iterator() {
		return raw.iterator();
	}

	@Override
	public boolean addAll(final int index, final Collection<? extends JSON> c) {
		if (CollUtil.isEmpty(c)) {
			return false;
		}
		final List<JSON> list = new ArrayList<>(c.size());
		for (final JSON json : c) {
			if (null == json && config().isIgnoreNullElement()) {
				continue;
			}
			list.add(json);
		}
		return raw.addAll(index, list);
	}

	/**
	 * 加入或者替换JSONArray中指定Index的值，如果index大于JSONArray的长度，将在指定index设置值，之前的位置填充JSONNull.Null
	 *
	 * @param index   位置
	 * @param element 值对象. 可以是以下类型: Boolean, Double, Integer, JSONArray, JSONObject, Long, String, or the JSONNull.NULL.
	 * @return this
	 */
	public JSONArray setValue(final int index, final Object element) {
		// set时，如果value为字符串，不解析，而是作为JSONPrimitive对待
		set(index, this.factory.getMapper().toJSON(element, false));
		return this;
	}

	/**
	 * 加入或者替换JSONArray中指定Index的值，如果index大于JSONArray的长度，将在指定index设置值，之前的位置填充JSONNull.Null
	 *
	 * @param index   位置
	 * @param element 值对象. 可以是以下类型: Boolean, Double, Integer, JSONArray, JSONObject, Long, String, or the JSONNull.NULL.
	 * @return 替换的值，即之前的值
	 */
	@Override
	public JSON set(final int index, final JSON element) {
		if (null == element && config().isIgnoreNullElement()) {
			return null;
		}

		// 越界则追加到指定位置
		final int size = size();
		if (index == size) {
			add(element);
			return null;
		}
		if (index > size) {
			add(index, element);
			return null;
		}

		return this.raw.set(index, element);
	}

	// region ----- add
	@Override
	public boolean add(final JSON element) {
		if (null == element && config().isIgnoreNullElement()) {
			return false;
		}
		return super.add(element);
	}

	@Override
	public void add(int index, final JSON element) {
		final boolean ignoreNullValue = config().isIgnoreNullElement();
		if (null == element && ignoreNullValue) {
			return;
		}
		if (index < this.size()) {
			if (index < 0) {
				index = 0;
			}
			this.raw.add(index, element);
		} else {
			// issue#3286, 如果用户指定的index太大，容易造成Java heap space错误。
			if (!ignoreNullValue) {
				// issue#3286, 增加安全检查，最多增加10倍
				Validator.checkIndexLimit(index, (this.size() + 1) * 10);
				while (index != this.size()) {
					// 非末尾，则填充null
					this.add(null);
				}
			}
			this.add(element);
		}
	}
	// endregion

	@Override
	@SuppressWarnings({"unchecked"})
	public <T> T[] toArray(final T[] a) {
		return (T[]) ArrayTypeAdapter.INSTANCE.deserialize(this, a.getClass().getComponentType());
	}

	/**
	 * 转为Bean数组
	 *
	 * @param arrayClass 数组元素类型
	 * @return 实体类对象
	 */
	public Object toArray(final Class<?> arrayClass) {
		return ArrayTypeAdapter.INSTANCE.deserialize(this, arrayClass.getComponentType());
	}

	/**
	 * 转为{@link ArrayList}
	 *
	 * @param <T>         元素类型
	 * @param elementType 元素类型
	 * @return {@link ArrayList}
	 * @since 3.0.8
	 */
	@SuppressWarnings("unchecked")
	public <T> List<T> toList(final Class<T> elementType) {
		return (List<T>) IterTypeAdapter.INSTANCE.deserialize(this, ArrayList.class, elementType);
	}

	/**
	 * 截取子JSONArray，不修改原JSONArray，生成新的JSONArray
	 *
	 * @param startInclude 起始位置，包含此位置
	 * @param endExclude   结束位置，不包含此位置
	 * @param step         步长，默认为1
	 * @return 截取后的JSONArray对象，如果原始数组为空则返回一个空的JSONArray
	 */
	public JSONArray sub(final int startInclude, final int endExclude, final int step) {
		return InternalJSONUtil.sub(this, startInclude, endExclude, step);
	}

	/**
	 * 转为JSON字符串，无缩进
	 *
	 * @return JSONArray字符串
	 */
	@Override
	public String toString() {
		return this.toJSONString(0);
	}

	@Override
	public void write(final JSONWriter writer) throws JSONException {
		writer.beginArray();
		CollUtil.forEach(this, (index, value) -> writer.writeField(new MutableEntry<>(index, value)));
		writer.endArray();
	}
}
