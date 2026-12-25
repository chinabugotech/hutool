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

package cn.hutool.v7.core.io.unit;

import cn.hutool.v7.core.array.ArrayUtil;
import cn.hutool.v7.core.text.StrUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * 数据大小工具类
 *
 * @author Looly
 * @since 5.3.10
 */
public class DataSizeUtil {

	/**
	 * 解析数据大小字符串，转换为bytes大小
	 *
	 * @param text 数据大小字符串，类似于：12KB, 5MB等
	 * @return bytes大小
	 */
	public static long parse(final String text) {
		return DataSize.parse(text).toBytes();
	}

	/**
	 * 可读的文件大小<br>
	 * 参考 <a href="http://stackoverflow.com/questions/3263892/format-file-size-as-mb-gb-etc">http://stackoverflow.com/questions/3263892/format-file-size-as-mb-gb-etc</a>
	 *
	 * @param size Long类型大小
	 * @return 大小
	 */
	public static String format(final long size) {
		return format(size, false);
	}

	/**
	 * 可读的文件大小<br>
	 * 参考 <a href="http://stackoverflow.com/questions/3263892/format-file-size-as-mb-gb-etc">http://stackoverflow.com/questions/3263892/format-file-size-as-mb-gb-etc</a>
	 *
	 * @param size          Long类型大小
	 * @param useSimpleName 是否使用简写，例如：1KB 简写成 1K
	 * @return 大小
	 */
	public static String format(final long size, final boolean useSimpleName) {
		return format(size, 2, useSimpleName ? DataUnit.UNIT_NAMES_SIMPLE : DataUnit.UNIT_NAMES, StrUtil.SPACE);
	}

	/**
	 * 可读的文件大小<br>
	 * 参考 <a href="http://stackoverflow.com/questions/3263892/format-file-size-as-mb-gb-etc">http://stackoverflow.com/questions/3263892/format-file-size-as-mb-gb-etc</a>
	 *
	 * @param size      Long类型大小
	 * @param scale     小数点位数，四舍五入
	 * @param unitNames 单位数组
	 * @param delimiter 数字和单位的分隔符
	 * @return 大小
	 */
	public static String format(final long size, final int scale, final String[] unitNames, final String delimiter) {
		if (size <= 0) {
			return "0";
		}
		int digitGroups = Math.min(unitNames.length - 1, (int) (Math.log10(size) / Math.log10(1024)));
		double value = size / Math.pow(1024, digitGroups);
		// 保留两位小数后可能进位到1024（如1048575 B显示为1,024 KB），此时使用下一个单位
		if (digitGroups < DataUnit.UNIT_NAMES.length - 1
			&& new BigDecimal(value).setScale(2, RoundingMode.HALF_EVEN).compareTo(BigDecimal.valueOf(1024)) >= 0) {
			digitGroups++;
			value = size / Math.pow(1024, digitGroups);
		}

		return new DecimalFormat("#,##0." + StrUtil.repeat('#', scale))
			.format(value) + delimiter + unitNames[digitGroups];
	}

	/**
	 * 根据单位，将文件大小转换为对应单位的大小
	 *
	 * @param size 文件大小
	 * @param fileDataUnit 单位
	 * @return 大小
	 * @since 5.8.34
	 */
	public static String format(final Long size, final DataUnit fileDataUnit){
		if (size <= 0) {
			return "0";
		}
		final int digitGroups = ArrayUtil.indexOf(DataUnit.UNIT_NAMES,fileDataUnit.getSuffix());
		return new DecimalFormat("##0.##").format(size / Math.pow(1024, digitGroups)) + " " + DataUnit.UNIT_NAMES[digitGroups];
	}
}
