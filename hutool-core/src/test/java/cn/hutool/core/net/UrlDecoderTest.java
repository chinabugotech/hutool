package cn.hutool.core.net;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.URLUtil;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class UrlDecoderTest {
	@Test
	public void decodeForPathTest(){
		assertEquals("+", URLDecoder.decodeForPath("+", CharsetUtil.CHARSET_UTF_8));
	}

	@Test
	public void decodePlusTest() {
		final String decode = URLDecoder.decode("+", CharsetUtil.CHARSET_UTF_8);
		assertEquals(" ", decode);
	}

	@ParameterizedTest
	@ValueSource(strings = {"UTF-16", "UTF-16BE", "UTF-16LE"})
	public void decodeLiteralCharactersTest(final String charsetName) {
		final String value = "abcABC0123456789-xyz";
		assertEquals(value, URLDecoder.decode(value, Charset.forName(charsetName)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"UTF-8", "UTF-16", "UTF-16BE", "UTF-16LE", "GBK"})
	public void decodeMixedCharactersTest(final String charsetName) throws UnsupportedEncodingException {
		final Charset charset = Charset.forName(charsetName);
		final String value = "abc\u6D4B\u8BD5def 123\u4F60\u597DABC";
		final String encoded = java.net.URLEncoder.encode(value, charsetName);
		assertEquals(value, URLDecoder.decode(encoded, charset));
		assertEquals(value, URLUtil.decode(encoded, charset));
	}

	@Test
	public void decodePercentRunsSeparatelyTest() {
		assertEquals("abcAdefB123", URLDecoder.decode("abc%00%41def%00%42123", StandardCharsets.UTF_16BE));
		assertEquals("\u4F60\u597DabcAdef", URLDecoder.decode("\u4F60\u597Dabc%00%41def", StandardCharsets.UTF_16BE));
	}

	@Test
	public void decodeMalformedEscapesTest() {
		final String[] values = {"%", "%2", "%XZ", "%A!", "abc%4Zdef", "abc%"};
		for (final String value : values) {
			assertEquals(value, URLDecoder.decode(value, StandardCharsets.UTF_16BE));
		}
		assertEquals("A%2B", URLDecoder.decode("%00%41%2%00%42", StandardCharsets.UTF_16BE));
		assertEquals("%A", URLDecoder.decode("%%00%41", StandardCharsets.UTF_16BE));
	}

	@Test
	public void decodePlusWithMultibyteCharsetTest() {
		final String encoded = "abc+%00%2B+def";
		assertEquals("abc + def", URLDecoder.decode(encoded, StandardCharsets.UTF_16BE));
		assertEquals("abc+++def", URLDecoder.decodeForPath(encoded, StandardCharsets.UTF_16BE));
	}

	@Test
	public void issue3063Test() throws UnsupportedEncodingException {
		// https://github.com/chinabugotech/hutool/issues/3063

		final String s = "测试";
		final String expectedDecode = "%FE%FF%6D%4B%8B%D5";

		final String s1 = URLUtil.encode(s, StandardCharsets.UTF_16);
		assertEquals(expectedDecode, s1);
		final String s2 = java.net.URLEncoder.encode(s, "UTF-16");
		assertEquals(expectedDecode, s2);

		final String decode = URLDecoder.decode(s1, StandardCharsets.UTF_16);
		assertEquals(s, decode);

		// 测试编码字符串和非编码字符串混合
		final String mixDecoded = expectedDecode + "你好";
		final String decode2 = URLDecoder.decode(mixDecoded, StandardCharsets.UTF_16);
		assertEquals("测试你好", decode2);

		assertEquals(
			java.net.URLDecoder.decode(mixDecoded, "UTF-16"),
			URLDecoder.decode(mixDecoded, StandardCharsets.UTF_16)
		);
	}
}
