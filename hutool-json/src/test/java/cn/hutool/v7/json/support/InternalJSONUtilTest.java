/*
 * Copyright (c) 2026 Hutool Team.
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

package cn.hutool.v7.json.support;

import cn.hutool.v7.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InternalJSONUtilTest {
	@Test
	public void quoteTest() {
		// 无需转义
		assertEquals("\"中文abc\"", quote("中文abc"));
		assertEquals("中文abc", quote("中文abc", false));
		// 需转义的字符位于开头、中间（含连续）和末尾
		assertEquals("\"\\\"a\\\\b\\n\\tc\\u2028\\\"\"", quote("\"a\\b\n\tc\u2028\""));
		assertEquals("\\\\\\\"", quote("\\\"", false));
		assertEquals("a\\tb\\u0001", InternalJSONUtil.escape("a\tb\u0001"));
		// 键名同样转义
		assertEquals("{\"k\\\"ey\":\"v\\\\\"}", new JSONObject().putValue("k\"ey", "v\\").toString());
	}

	@Test
	public void quoteEmptyTest() {
		// 空串包装双引号
		assertEquals("\"\"", quote(""));
		// 空串不包装
		assertEquals("", quote("", false));
		assertEquals("", InternalJSONUtil.escape(""));
	}

	/**
	 * 转义并包装双引号
	 *
	 * @param str 字符串
	 * @return 转义后的字符串
	 */
	private static String quote(final String str) {
		return quote(str, true);
	}

	/**
	 * 转义字符串
	 *
	 * @param str    字符串
	 * @param isWrap 是否使用双引号包装字符串
	 * @return 转义后的字符串
	 */
	private static String quote(final String str, final boolean isWrap) {
		final StringBuilder writer = new StringBuilder();
		InternalJSONUtil.quote(str, writer, isWrap);
		return writer.toString();
	}
}
