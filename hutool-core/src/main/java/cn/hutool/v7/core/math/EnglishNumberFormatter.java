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

package cn.hutool.v7.core.math;

import cn.hutool.v7.core.text.StrUtil;

import java.math.BigDecimal;

/**
 * 将浮点数类型的number转换成英语的表达方式 <br>
 * 参考博客：<a href="http://blog.csdn.net/eric_sunah/article/details/8713226">http://blog.csdn.net/eric_sunah/article/details/8713226</a>
 *
 * @author Looly, totalo
 * @since 3.0.9
 */
public class EnglishNumberFormatter {

	private static final String[] NUMBER = new String[]{"", "ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX", "SEVEN",
			"EIGHT", "NINE"};
	private static final String[] NUMBER_TEEN = new String[]{"TEN", "ELEVEN", "TWELVE", "THIRTEEN", "FOURTEEN",
			"FIFTEEN", "SIXTEEN", "SEVENTEEN", "EIGHTEEN", "NINETEEN"};
	private static final String[] NUMBER_TEN = new String[]{"TEN", "TWENTY", "THIRTY", "FORTY", "FIFTY", "SIXTY",
			"SEVENTY", "EIGHTY", "NINETY"};
	//private static final String[] NUMBER_MORE = new String[]{"", "THOUSAND", "MILLION", "BILLION", "TRILLION"};
	private static final String[] NUMBER_MORE = new String[] { "", "THOUSAND", "MILLION", "BILLION", "TRILLION", "QUADRILLION", "QUINTILLION" };

//	private static final String[] NUMBER_SUFFIX = new String[]{"k", "w", "", "m", "", "", "b", "", "", "t", "", "", "p", "", "", "e"};
	private static final String[] NUMBER_SUFFIX = new String[] { "k", "w", "m", "b", "t", "p", "e" };
	// 标准单位序列(k, m, b, t, p, e)在NUMBER_SUFFIX中的索引
	private static final int[] STANDARD_UNIT_INDICES = { 0, 2, 3, 4, 5, 6 };

	/**
	 * 将阿拉伯数字转为英文表达式
	 *
	 * @param x 阿拉伯数字，可以为{@link Number}对象，也可以是普通对象，最后会使用字符串方式处理
	 * @return 英文表达式
	 */
	public static String format(final Object x) {
		if (x instanceof Number) {
			// Double、Float和BigDecimal的toString可能返回科学计数法，例如1.23456789E7
			return format(new BigDecimal(x.toString()).toPlainString());
		} else if (x != null) {
			return format(x.toString());
		} else {
			return StrUtil.EMPTY;
		}
	}

	/**
	 * 将阿拉伯数字转化为简洁计数单位，例如 2100 =》 2.1k
	 * 范围默认只到w
	 *
	 * @param value 被格式化的数字
	 * @return 格式化后的数字
	 * @since 5.5.9
	 */
	public static String formatSimple(final long value) {
		return formatSimple(value, true);
	}

	/**
	 * 将数字转换为简写形式，格式单位简写为：k(千), m(百万), b(十亿), t(万亿)，如果中文单位，为w(万)
	 * <ul>
	 *     <li>1000 =》 1k</li>
	 *     <li>10000 =》 10k，如果是中文单位，则为1w</li>
	 *     <li>100000 =》 100k，如果是中文单位，则为10w</li>
	 * </ul>
	 *
	 * @param number 要转换的数字
	 * @param useChineseUnit 是否使用中文单位（w等）
	 * @return 简写形式的字符串
	 */
	public static String formatSimple(final long number, final boolean useChineseUnit) {
		if (number < 1_000) {
			return String.valueOf(number);
		}

		double value;
		String suffix;

		// 使用国际单位系统：k(千), m(百万), b(十亿), t(万亿)
		if (number < 1_000_000) {
			value = number / 1_000.0;
			suffix = "k";
		} else if (number < 1_000_000_000) {
			value = number / 1_000_000.0;
			suffix = "m";
		} else if (number < 1_000_000_000_000L) {
			value = number / 1_000_000_000.0;
			suffix = "b";
		} else {
			value = number / 1_000_000_000_000.0;
			suffix = "t";
		}

		// 兼容中文简写形式，如10k->1w
		if (useChineseUnit) {
			if("m".equals(suffix)){
				suffix = "w";
				value *= 100;
			} else if("k".equals(suffix) && value >= 10){
				suffix = "w";
				value /= 10;
			}
		}

		// 格式化数字，最多保留2位小数，去除尾部的0
		return NumberUtil.format("#.##", value) + suffix;
	}

	/**
	 * 将阿拉伯数字转为英文表达式
	 *
	 * @param x 阿拉伯数字字符串
	 * @return 英文表达式
	 */
	private static String format(String x) {
		final boolean negative = x.length() > 1 && x.charAt(0) == '-';
		if (negative) {
			x = x.substring(1);
		}
		final int z = x.indexOf(StrUtil.DOT); // 取小数点位置
		final String lstr;
		String rstr = StrUtil.EMPTY;
		if (z > -1) { // 看是否有小数，如果有，则分别取左边和右边
			lstr = x.substring(0, z);
			rstr = x.substring(z + 1);
		} else {
			// 否则就是全部
			lstr = x;
		}

		String lstrrev = StrUtil.reverse(lstr); // 对左边的字串取反

		switch (lstrrev.length() % 3) {
			case 1:
				lstrrev += "00";
				break;
			case 2:
				lstrrev += "0";
				break;
		}
		StringBuilder lm = new StringBuilder(); // 用来存放转换后的整数部分
		for (int i = 0; i < lstrrev.length() / 3; i++) {
			final String three = StrUtil.reverse(lstrrev.substring(3 * i, 3 * i + 3)); // 截取第一个三位
			if (!"000".equals(three)) { // 用来避免这种情况：1000000 = one million
				// thousand only
				if (i != 0) {
					lm.insert(0, transThree(three) + StrUtil.SPACE + parseMore(i) + StrUtil.SPACE); // 加:
					// thousand、million、billion
				} else {
					// 防止i=0时， 在多加两个空格.
					lm = new StringBuilder(transThree(three));
				}
			} else {
				lm.append(transThree(three));
			}
		}

		String xs = lm.isEmpty() ? "ZERO " : StrUtil.SPACE; // 用来存放转换后小数部分
		if (z > -1) {
			xs += "AND CENTS " + transTwo(rstr) + StrUtil.SPACE; // 小数部分存在时转换小数
		}

		// return lm.toString().trim() + xs + "ONLY";
		return (negative ? "MINUS " : StrUtil.EMPTY) + lm.toString().trim() + xs + "ONLY";
	}

	private static String parseTeen(final String s) {
		return NUMBER_TEEN[Integer.parseInt(s) - 10];
	}

	private static String parseTen(final String s) {
		return NUMBER_TEN[Integer.parseInt(s.substring(0, 1)) - 1];
	}

	private static String parseMore(final int i) {
		return NUMBER_MORE[i];
	}

	// 两位
	private static String transTwo(String s) {
		final String value;
		// 判断位数
		if (s.length() > 2) {
			s = s.substring(0, 2);
		} else if (s.length() < 2) {
			// 单位数出现于小数部分，按照分对待
			s = s + "0";
		}

		if (s.startsWith("0")) {// 07 - seven 是否小於10
			value = parseLast(s);
		} else if (s.startsWith("1")) {// 17 seventeen 是否在10和20之间
			value = parseTeen(s);
		} else if (s.endsWith("0")) {// 是否在10与100之间的能被10整除的数
			value = parseTen(s);
		} else {
			value = parseTen(s) + " " + parseLast(s);
		}
		return value;
	}

	// 制作叁位的数
	// s.length = 3
	private static String transThree(final String s) {
		final String value;
		if (s.startsWith("0")) {// 是否小於100
			value = transTwo(s.substring(1));
		} else if ("00".equals(s.substring(1))) {// 是否被100整除
			value = parseLast(s.substring(0, 1)) + " HUNDRED";
		} else {
			value = parseLast(s.substring(0, 1)) + " HUNDRED AND " + transTwo(s.substring(1));
		}
		return value;
	}

	private static String parseLast(final String s) {
		return NUMBER[Integer.parseInt(s.substring(s.length() - 1))];
	}
}
