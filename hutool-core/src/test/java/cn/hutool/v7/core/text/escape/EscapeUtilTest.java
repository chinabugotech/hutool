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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EscapeUtilTest {

	@Test
	public void escapeHtml4Test() {
		final String escapeHtml4 = EscapeUtil.escapeHtml4("<a>你好</a>");
		assertEquals("&lt;a&gt;你好&lt;/a&gt;", escapeHtml4);

		final String result = EscapeUtil.unescapeHtml4("&#25391;&#33633;&#22120;&#31867;&#22411;");
		assertEquals("振荡器类型", result);

		final String escape = EscapeUtil.escapeHtml4("*@-_+./(123你好)");
		assertEquals("*@-_+./(123你好)", escape);
	}

	@Test
	public void escapeTest(){
		final String str = "*@-_+./(123你好)ABCabc";
		final String escape = EscapeUtil.escape(str);
		assertEquals("*@-_+./%28123%u4f60%u597d%29ABCabc", escape);

		final String unescape = EscapeUtil.unescape(escape);
		assertEquals(str, unescape);
	}

	@Test
	public void escapeAllTest(){
		final String str = "*@-_+./(123你好)ABCabc";

		final String escape = EscapeUtil.escapeAll(str);
		assertEquals("%2a%40%2d%5f%2b%2e%2f%28%31%32%33%u4f60%u597d%29%41%42%43%61%62%63", escape);

		final String unescape = EscapeUtil.unescape(escape);
		assertEquals(str, unescape);
	}

	/**
	 * <a href="https://gitee.com/chinabugotech/hutool/issues/I49JU8">issue#I49JU8</a>
	 */
	@Test
	public void escapeAllTest2(){
		final String str = "٩";

		final String escape = EscapeUtil.escapeAll(str);
		assertEquals("%u0669", escape);

		final String unescape = EscapeUtil.unescape(escape);
		assertEquals(str, unescape);
	}

	@Test
	public void escapeSingleQuotesTest(){
		// 单引号不做转义
		final String str = "'some text with single quotes'";
		final String s = EscapeUtil.escapeHtml4(str);
		assertEquals("'some text with single quotes'", s);
	}

	@Test
	public void unescapeSingleQuotesTest(){
		final String str = "&apos;some text with single quotes&apos;";
		final String s = EscapeUtil.unescapeHtml4(str);
		assertEquals("'some text with single quotes'", s);
	}

	@Test
	public void escapeXmlTest(){
		final String a = "<>";
		final String escape = EscapeUtil.escapeXml(a);
		assertEquals("&lt;&gt;", escape);
		assertEquals("中文“双引号”", EscapeUtil.escapeXml("中文“双引号”"));
	}

	@Test
	void testUnescapeNull() {
		assertNull(EscapeUtil.unescape(null));
	}

	@Test
	void testUnescapeEmpty() {
		assertEquals("", EscapeUtil.unescape(""));
	}

	@Test
	void testUnescapeBlank() {
		assertEquals("   ", EscapeUtil.unescape("   "));
	}

	@Test
	void testUnescapeAsciiCharacters() {
		// 测试ASCII字符转义
		assertEquals("hello", EscapeUtil.unescape("hello"));
		assertEquals("test space", EscapeUtil.unescape("test%20space"));
		assertEquals("A", EscapeUtil.unescape("%41"));
		assertEquals("a", EscapeUtil.unescape("%61"));
		assertEquals("0", EscapeUtil.unescape("%30"));
		assertEquals("!", EscapeUtil.unescape("%21"));
		assertEquals("@", EscapeUtil.unescape("%40"));
		assertEquals("#", EscapeUtil.unescape("%23"));
	}

	@Test
	void testUnescapeUnicodeCharacters() {
		// 测试Unicode字符转义
		assertEquals("中", EscapeUtil.unescape("%u4E2D"));
		assertEquals("文", EscapeUtil.unescape("%u6587"));
		assertEquals("测", EscapeUtil.unescape("%u6D4B"));
		assertEquals("试", EscapeUtil.unescape("%u8BD5"));
		assertEquals("😊", EscapeUtil.unescape("%uD83D%uDE0A")); // 笑脸表情
	}

	@Test
	void testUnescapeMixedContent() {
		// 测试混合内容
		assertEquals("Hello 世界!", EscapeUtil.unescape("Hello%20%u4E16%u754C%21"));
		assertEquals("测试: 100%", EscapeUtil.unescape("%u6D4B%u8BD5%3A%20100%25"));
		assertEquals("a+b=c", EscapeUtil.unescape("a%2Bb%3Dc"));
	}

	@Test
	void testUnescapeIncompleteEscapeSequences() {
		// 测试不完整的转义序列
		assertEquals("test%", EscapeUtil.unescape("test%"));
		assertEquals("test%u", EscapeUtil.unescape("test%u"));
		assertEquals("test%u1", EscapeUtil.unescape("test%u1"));
		assertEquals("test%u12", EscapeUtil.unescape("test%u12"));
		assertEquals("test%u123", EscapeUtil.unescape("test%u123"));
		assertEquals("test%1", EscapeUtil.unescape("test%1"));
		assertEquals("test%2", EscapeUtil.unescape("test%2"));
	}

	@Test
	void testUnescapeEdgeCases() {
		// 测试边界情况
		assertEquals("%", EscapeUtil.unescape("%"));
		assertEquals("%u", EscapeUtil.unescape("%u"));
		assertEquals("%%", EscapeUtil.unescape("%%"));
		assertEquals("%u%", EscapeUtil.unescape("%u%"));
		assertEquals("100% complete", EscapeUtil.unescape("100%25%20complete"));
	}

	@Test
	void testUnescapeMultipleEscapeSequences() {
		// 测试多个连续的转义序列
		assertEquals("ABC", EscapeUtil.unescape("%41%42%43"));
		assertEquals("中文测试", EscapeUtil.unescape("%u4E2D%u6587%u6D4B%u8BD5"));
		assertEquals("A 中 B", EscapeUtil.unescape("%41%20%u4E2D%20%42"));
	}

	@Test
	void testUnescapeSpecialCharacters() {
		// 测试特殊字符
		assertEquals("\n", EscapeUtil.unescape("%0A"));
		assertEquals("\r", EscapeUtil.unescape("%0D"));
		assertEquals("\t", EscapeUtil.unescape("%09"));
		assertEquals(" ", EscapeUtil.unescape("%20"));
		assertEquals("<", EscapeUtil.unescape("%3C"));
		assertEquals(">", EscapeUtil.unescape("%3E"));
		assertEquals("&", EscapeUtil.unescape("%26"));
	}

	@Test
	void testUnescapeComplexScenario() {
		// 测试复杂场景
		final String original = "Hello 世界! 这是测试。Email: test@example.com";
		final String escaped = "Hello%20%u4E16%u754C%21%20%u8FD9%u662F%u6D4B%u8BD5%u3002Email%3A%20test%40example.com";
		assertEquals(original, EscapeUtil.unescape(escaped));
	}

	@Test
	void testUnescapeWithIncompleteAtEnd() {
		// 测试末尾有不完整转义序列
		assertEquals("normal%", EscapeUtil.unescape("normal%"));
		assertEquals("normal%u", EscapeUtil.unescape("normal%u"));
		assertEquals("normal%u1", EscapeUtil.unescape("normal%u1"));
		assertEquals("normal%1", EscapeUtil.unescape("normal%1"));
	}

	@Test
	void testUnescapeUppercaseHex() {
		// 测试大写十六进制
		assertEquals("A", EscapeUtil.unescape("%41"));
		assertEquals("A", EscapeUtil.unescape("%41"));
		assertEquals("中", EscapeUtil.unescape("%u4E2D"));
		assertEquals("中", EscapeUtil.unescape("%u4E2D"));
	}

	/**
	 * 补充平面字符（如 emoji）的数值字符引用应解码为代理对，而非截断为单个char。
	 * 例如 emoji 😀 的码点为 U+1F600，`&#x1F600;` 应解码为两个char。
	 */
	@Test
	void testUnescapeNumericEntitySupplementaryCharacter() {
		assertEquals("😀", EscapeUtil.unescapeHtml4("&#x1F600;"));
		assertEquals("😀", EscapeUtil.unescapeHtml4("&#128512;"));
		assertEquals("😀", EscapeUtil.unescapeXml("&#x1F600;"));

		assertEquals("家🦖", EscapeUtil.unescapeHtml4("家&#x1f996;"));
		assertEquals(new String(Character.toChars(0x10000)), EscapeUtil.unescapeHtml4("&#x10000;"));
		assertEquals(new String(Character.toChars(Character.MAX_CODE_POINT)), EscapeUtil.unescapeHtml4("&#x10FFFF;"));

		// 超出Unicode最大码点的非法引用应原样保留，而非截断
		assertEquals("&#x110000;", EscapeUtil.unescapeHtml4("&#x110000;"));
		assertEquals("&#1114112;", EscapeUtil.unescapeHtml4("&#1114112;"));
	}

	/**
	 * 代理区码点（U+D800~U+DFFF）属于非法独立码点，应保留原文不替换；
	 * 紧邻代理区两侧的合法BMP码点应正常解码。
	 */
	@Test
	void testUnescapeNumericEntitySurrogateCodePoint() {
		// 代理区边界及内部（十六进制与十进制）均保留原文
		assertEquals("&#xD800;", EscapeUtil.unescapeHtml4("&#xD800;"));
		assertEquals("&#xD83D;", EscapeUtil.unescapeHtml4("&#xD83D;"));
		assertEquals("&#xDFFF;", EscapeUtil.unescapeHtml4("&#xDFFF;"));
		assertEquals("&#55296;", EscapeUtil.unescapeHtml4("&#55296;"));
		assertEquals("&#57343;", EscapeUtil.unescapeHtml4("&#57343;"));
		assertEquals("&#xD800;", EscapeUtil.unescapeXml("&#xD800;"));
		// 紧邻代理区两侧的合法码点应正常解码
		assertEquals("\uD7FF", EscapeUtil.unescapeHtml4("&#xD7FF;"));
		assertEquals("\uE000", EscapeUtil.unescapeHtml4("&#xE000;"));
		assertEquals("\uFFFF", EscapeUtil.unescapeHtml4("&#xFFFF;"));
	}

	/**
	 * 成对代理项实体（如 &#xD83D;&#xDE00;）应合并解码为一个补充平面字符；
	 * 单独出现的代理项实体仍保留原文，见 {@link #testUnescapeNumericEntitySurrogateCodePoint()}。
	 *
	 * @see <a href="https://github.com/chinabugotech/hutool/issues/4416">issue#4416</a>
	 */
	@Test
	void testUnescapePairedSurrogateEntity() {
		// 高代理项 + 紧随的低代理项实体合并为一个码点
		assertEquals("😀", EscapeUtil.unescapeHtml4("&#xD83D;&#xDE00;"));
		assertEquals("😀", EscapeUtil.unescapeXml("&#xD83D;&#xDE00;"));
		assertEquals("😀", EscapeUtil.unescapeHtml4("&#55357;&#56832;"));
		assertEquals("家🦖", EscapeUtil.unescapeHtml4("家&#xD83E;&#xDD96;"));
		// 未成对出现时保持原文，不解出半个字符
		assertEquals("&#xD83D;x&#xDE00;", EscapeUtil.unescapeHtml4("&#xD83D;x&#xDE00;"));
		assertEquals("&#xD83D;A", EscapeUtil.unescapeHtml4("&#xD83D;&#65;"));
		// 补充平面码点与非法码点行为不受影响
		assertEquals("🦖", EscapeUtil.unescapeHtml4("&#x1f996;"));
		assertEquals("🐶", EscapeUtil.unescapeHtml4("&#128054;"));
		assertEquals("&#x110000;", EscapeUtil.unescapeHtml4("&#x110000;"));
	}
}
