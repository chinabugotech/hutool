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

package cn.hutool.v7.core.net;

import cn.hutool.v7.core.net.url.UrlDecoder;
import cn.hutool.v7.core.net.url.UrlEncoder;
import cn.hutool.v7.core.util.CharsetUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UrlDecoderTest {

	@Test
	void decodeForPathTest() {
		assertEquals("+", UrlDecoder.decodeForPath("+", CharsetUtil.UTF_8));
	}

	@Test
	public void decodePlusTest() {
		final String decode = UrlDecoder.decode("+", CharsetUtil.UTF_8);
		assertEquals(" ", decode);
	}

	@Test
	void issue3063Test() throws UnsupportedEncodingException {
		// https://github.com/chinabugotech/hutool/issues/3063

		final String s = "测试";
		final String expectedDecode = "%FE%FF%6D%4B%8B%D5";

		final String s1 = UrlEncoder.encodeAll(s, StandardCharsets.UTF_16);
		assertEquals(expectedDecode, s1);
		final String s2 = java.net.URLEncoder.encode(s, StandardCharsets.UTF_16);
		assertEquals(expectedDecode, s2);

		final String decode = UrlDecoder.decode(s1, StandardCharsets.UTF_16);
		assertEquals(s, decode);

		// 测试编码字符串和非编码字符串混合
		final String mixDecoded = expectedDecode + "你好";
		final String decode2 = UrlDecoder.decode(mixDecoded, StandardCharsets.UTF_16);
		assertEquals("测试你好", decode2);

		assertEquals(
			java.net.URLDecoder.decode(mixDecoded, StandardCharsets.UTF_16),
			UrlDecoder.decode(mixDecoded, StandardCharsets.UTF_16)
		);
	}

	@Test
	void decodeCharSetIsNullToStrTest() {
		final String hello = "你好";
		final String decode = UrlDecoder.decode(hello, null, true);
		assertEquals(hello, decode);
	}

	@Test
	void decodeStrIsEmptyToStrTest() {
		final String strEmpty = "";
		final String decode = UrlDecoder.decode(strEmpty, StandardCharsets.UTF_8, true);
		assertEquals(strEmpty, decode);
	}

	@Test
	void decodeStrWithUTF8ToStrTest() {
		final String exceptedDecode = "你好";
		final String encode = "%E4%BD%A0%E5%A5%BD";
		final String s1 = UrlDecoder.decode(encode);
		assertEquals(exceptedDecode, s1);

		final String s2 = UrlDecoder.decode(encode, StandardCharsets.UTF_8);
		assertEquals(exceptedDecode, s2);

		final String s3 = UrlDecoder.decode(encode, true);
		assertEquals(exceptedDecode, s3);

		final String s4 = UrlDecoder.decode(encode + "+", false);
		assertEquals(exceptedDecode + "+", s4);

		final String s5 = UrlDecoder.decode(encode, StandardCharsets.UTF_8, false);
		assertEquals(exceptedDecode, s5);
	}

	@Test
	void decodeStrWithUTF8ToByteTest(){
		final String exceptedDecode = "你好";
		final String encode = "%E4%BD%A0%E5%A5%BD";
		final byte[] decode = UrlDecoder.decode(encode.getBytes(StandardCharsets.UTF_8));
		assertEquals(exceptedDecode, new String(decode,StandardCharsets.UTF_8));

		final byte[] decode1 = UrlDecoder.decode((encode + "+").getBytes(StandardCharsets.UTF_8));
		assertEquals(exceptedDecode+" ",new String(decode1,StandardCharsets.UTF_8));
	}

	@ParameterizedTest
	@ValueSource(strings = {"UTF-16", "UTF-16BE", "UTF-16LE"})
	public void decodeLiteralCharactersTest(final String charsetName) {
		final String value = "abcABC0123456789-xyz";
		assertEquals(value, UrlDecoder.decode(value, Charset.forName(charsetName)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"UTF-8", "UTF-16", "UTF-16BE", "UTF-16LE", "GBK"})
	public void decodeMixedCharactersTest(final String charsetName) throws UnsupportedEncodingException {
		final Charset charset = Charset.forName(charsetName);
		final String value = "abc\u6D4B\u8BD5def 123\u4F60\u597DABC";
		final String encoded = java.net.URLEncoder.encode(value, charsetName);
		assertEquals(value, UrlDecoder.decode(encoded, charset));
	}

	@Test
	public void decodePercentRunsSeparatelyTest() {
		assertEquals("abcAdefB123", UrlDecoder.decode("abc%00%41def%00%42123", StandardCharsets.UTF_16BE));
		assertEquals("\u4F60\u597DabcAdef", UrlDecoder.decode("\u4F60\u597Dabc%00%41def", StandardCharsets.UTF_16BE));
	}

	@Test
	public void decodeMalformedEscapesTest() {
		final String[] values = {"%", "%2", "%XZ", "%A!", "abc%4Zdef", "abc%"};
		for (final String value : values) {
			assertEquals(value, UrlDecoder.decode(value, StandardCharsets.UTF_16BE));
		}
		assertEquals("A%2B", UrlDecoder.decode("%00%41%2%00%42", StandardCharsets.UTF_16BE));
		assertEquals("%A", UrlDecoder.decode("%%00%41", StandardCharsets.UTF_16BE));
	}

	@Test
	public void decodePlusWithMultibyteCharsetTest() {
		final String encoded = "abc+%00%2B+def";
		assertEquals("abc + def", UrlDecoder.decode(encoded, StandardCharsets.UTF_16BE));
		assertEquals("abc+++def", UrlDecoder.decodeForPath(encoded, StandardCharsets.UTF_16BE));
	}
}
