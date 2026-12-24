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

package cn.hutool.v7.core.text.escape;

import cn.hutool.v7.core.text.replacer.StrReplacer;
import cn.hutool.v7.core.text.CharUtil;

import java.io.Serial;

/**
 * 形如&#39;的反转义器
 *
 * @author Looly
 *
 */
public class NumericEntityUnescaper extends StrReplacer {
	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 替换单个数值字符引用（形如{@code &#39;}或{@code &#x1F600;}）为对应字符。<br>
	 * 码点大于0xFFFF的补充平面字符（如emoji）使用{@link Character#toChars(int)}转换为代理对后追加；
	 * 成对出现的代理项引用（如{@code &#xD83D;&#xDE00;}）合并为一个码点后追加；
	 * 单独出现的代理项及非法码点（超出Unicode范围或位于代理区）不替换，保留原文。
	 *
	 * @param str 原始字符串
	 * @param pos 当前处理位置
	 * @param out 替换结果输出
	 * @return 本次替换消耗的字符数，0表示不替换
	 */
	@Override
	protected int replace(final CharSequence str, final int pos, final StringBuilder out) {
		final int[] entity = parseEntity(str, pos);
		if (null == entity) {
			return 0;
		}

		int entityValue = entity[0];
		int consumed = entity[1];
		if (entityValue >= Character.MIN_HIGH_SURROGATE && entityValue <= Character.MAX_HIGH_SURROGATE) {
			// 成对代理项引用：高代理项后紧跟低代理项时合并为一个码点，避免输出半个字符
			final int[] lowEntity = parseEntity(str, pos + consumed);
			if (null != lowEntity && lowEntity[0] >= Character.MIN_LOW_SURROGATE
				&& lowEntity[0] <= Character.MAX_LOW_SURROGATE) {
				entityValue = Character.toCodePoint((char) entityValue, (char) lowEntity[0]);
				consumed += lowEntity[1];
			}
		}

		if (!Character.isValidCodePoint(entityValue)
			|| (entityValue >= Character.MIN_SURROGATE && entityValue <= Character.MAX_SURROGATE)) {
			// 非法码点（超出Unicode范围或单独出现的代理项），保留原文
			return 0;
		}
		if (entityValue > 0xFFFF) {
			// 补充平面字符需要两个char（代理对）表示，直接强转为char会丢失高位
			out.append(Character.toChars(entityValue));
		} else {
			out.append((char) entityValue);
		}
		return consumed;
	}

	/**
	 * 解析指定位置上的数字字符引用。
	 *
	 * @param str 原始字符串
	 * @param pos 起始位置
	 * @return 长度2的数组，元素0为码点、元素1为该引用消耗的字符数；当前位置不是以分号结尾的合法数字字符引用时返回{@code null}
	 */
	private static int[] parseEntity(final CharSequence str, final int pos) {
		final int len = str.length();
		// 检查以确保以&#开头
		if (pos >= len - 2 || str.charAt(pos) != '&' || str.charAt(pos + 1) != '#') {
			return null;
		}

		int start = pos + 2;
		boolean isHex = false;
		final char firstChar = str.charAt(start);
		if (firstChar == 'x' || firstChar == 'X') {
			start++;
			isHex = true;
		}

		// 确保&#后还有数字
		if (start == len) {
			return null;
		}

		int end = start;
		while (end < len && CharUtil.isHexChar(str.charAt(end))) {
			end++;
		}
		if (end == len || str.charAt(end) != ';') {
			return null;
		}

		final int entityValue;
		try {
			entityValue = Integer.parseInt(str.subSequence(start, end).toString(), isHex ? 16 : 10);
		} catch (final NumberFormatException nfe) {
			return null;
		}
		return new int[]{entityValue, 2 + end - start + (isHex ? 1 : 0) + 1};
	}
}
