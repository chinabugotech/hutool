package cn.hutool.core.lang;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Objects;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;

/**
 * {@link ParameterizedType} 接口实现，用于重新定义泛型类型
 *
 * @author looly
 * @since 4.5.7
 */
public class ParameterizedTypeImpl implements ParameterizedType, Serializable {
	private static final long serialVersionUID = 1L;

	private final Type[] actualTypeArguments;
	private final Type ownerType;
	private final Type rawType;
	private final transient ParameterizedType declaredType;
	private final transient boolean useDeclaredType;

	/**
	 * 构造
	 *
	 * @param actualTypeArguments 实际的泛型参数类型
	 * @param ownerType 拥有者类型
	 * @param rawType 原始类型
	 */
	public ParameterizedTypeImpl(Type[] actualTypeArguments, Type ownerType, Type rawType) {
		this(actualTypeArguments, ownerType, rawType, null, false);
	}

	/**
	 * 构造并保留解析前用于查找自定义转换器的类型
	 *
	 * @param actualTypeArguments 实际的泛型参数类型
	 * @param ownerType 拥有者类型
	 * @param rawType 原始类型
	 * @param declaredType 解析前的声明类型
	 * @param useDeclaredType 是否按声明类型查找转换器
	 */
	public ParameterizedTypeImpl(Type[] actualTypeArguments, Type ownerType, Type rawType, ParameterizedType declaredType, boolean useDeclaredType) {
		this.actualTypeArguments = actualTypeArguments;
		this.ownerType = ownerType;
		this.rawType = rawType;
		this.declaredType = declaredType;
		this.useDeclaredType = useDeclaredType;
	}

	/**
	 * 获取解析前用于查找自定义转换器的声明类型
	 *
	 * @return 声明类型，未保留时返回 {@code null}
	 */
	public ParameterizedType getDeclaredType() {
		return useDeclaredType ? declaredType : null;
	}

	/**
	 * 获取解析前的泛型实参
	 *
	 * @param index 泛型实参位置
	 * @return 声明时的泛型实参，未保留时返回 {@code null}
	 */
	public Type getDeclaredArgument(int index) {
		return null == declaredType ? null : declaredType.getActualTypeArguments()[index];
	}

	@Override
	public Type[] getActualTypeArguments() {
		return actualTypeArguments;
	}

	@Override
	public Type getOwnerType() {
		return ownerType;
	}

	@Override
	public Type getRawType() {
		return rawType;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof ParameterizedType)) {
			return false;
		}
		final ParameterizedType other = (ParameterizedType) obj;
		return Objects.equals(ownerType, other.getOwnerType())
				&& Objects.equals(rawType, other.getRawType())
				&& Arrays.equals(actualTypeArguments, other.getActualTypeArguments());
	}

	@Override
	public int hashCode() {
		return Arrays.hashCode(actualTypeArguments) ^ Objects.hashCode(ownerType) ^ Objects.hashCode(rawType);
	}

	@Override
	public String toString() {
		final StringBuilder buf = new StringBuilder();

		final Type useOwner = this.ownerType;
		final Class<?> raw = (Class<?>) this.rawType;
		if (useOwner == null) {
			buf.append(raw.getName());
		} else {
			if (useOwner instanceof Class<?>) {
				buf.append(((Class<?>) useOwner).getName());
			} else {
				buf.append(useOwner.toString());
			}
			buf.append('.').append(raw.getSimpleName());
		}

		appendAllTo(buf.append('<'), ", ", this.actualTypeArguments).append('>');
		return buf.toString();
	}

	/**
	 * 追加 {@code types} 到 {@code buf}，使用 {@code sep} 分隔
	 *
	 * @param buf 目标
	 * @param sep 分隔符
	 * @param types 加入的类型
	 * @return {@code buf}
	 */
	private static StringBuilder appendAllTo(final StringBuilder buf, final String sep, final Type... types) {
		if (ArrayUtil.isNotEmpty(types)) {
			boolean isFirst = true;
			for (Type type : types) {
				if (isFirst) {
					isFirst = false;
				} else {
					buf.append(sep);
				}

				String typeStr;
				if(type instanceof Class) {
					typeStr = ((Class<?>)type).getName();
				}else {
					typeStr = StrUtil.toString(type);
				}

				buf.append(typeStr);
			}
		}
		return buf;
	}
}
