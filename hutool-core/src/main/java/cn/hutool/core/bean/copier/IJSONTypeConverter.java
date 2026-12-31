package cn.hutool.core.bean.copier;

import java.lang.reflect.Type;

/**
 * JSON自定义转换扩展接口,因core模块无法直接调用json模块而创建,
 * 使用此接口避免使用反射调用toBean方法而性能太差。
 *
 * @author mkeq
 * @since 5.8.22
 */
public interface IJSONTypeConverter {

	/**
	 * 转为实体类对象
	 *
	 * @param <T>  Bean类型
	 * @param type {@link Type}
	 * @return 实体类对象
	 * @since 3.0.8
	 */
	<T> T toBean(Type type);

	/**
	 * 使用原始类型调用自定义实现，内置JSON转换可使用泛型绑定
	 *
	 * @param <T>        Bean类型
	 * @param lookupType 原始查找类型
	 * @param targetType 带泛型绑定的转换类型
	 * @return 实体类对象
	 * @since 5.8.49
	 */
	default <T> T toBean(Type lookupType, Type targetType) {
		return toBean(lookupType);
	}

}
