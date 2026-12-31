package cn.hutool.core.codec;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

public class Base58Test {

	@Test
	public void encodeCheckedTest() {
		String a = "hello world";
		String encode = Base58.encodeChecked(0, a.getBytes());
		assertEquals(1 + "3vQB7B6MrGQZaxCuFg4oh", encode);

		// 无版本位
		encode = Base58.encodeChecked(null, a.getBytes());
		assertEquals("3vQB7B6MrGQZaxCuFg4oh", encode);
	}
	@Test
	public void encodeTest() {
		String a = "hello world";
		String encode = Base58.encode(a.getBytes(StandardCharsets.UTF_8));
		assertEquals("StV1DL6CwTryKyV", encode);
	}
	@Test
	public void decodeCheckedTest() {
		String a = "3vQB7B6MrGQZaxCuFg4oh";
		byte[] decode = Base58.decodeChecked(1 + a);
		assertArrayEquals("hello world".getBytes(StandardCharsets.UTF_8),decode);
		decode = Base58.decodeChecked(a);
		assertArrayEquals("hello world".getBytes(StandardCharsets.UTF_8),decode);
	}
	@Test
	public void decodeInvalidCharTest() {
		// '{', '|', '}', '~' 在默认字母表最大字符 'z' 之后，应同其它非法字符一样抛出 IllegalArgumentException
		for (final String encoded : new String[]{"StV1DL6C{", "StV1DL6C|", "StV1DL6C}", "StV1DL6C~"}) {
			assertThrows(IllegalArgumentException.class, () -> Base58.decode(encoded));
		}
	}

	@Test
	public void testDecode()  {
		String a = "StV1DL6CwTryKyV";
		byte[] decode = Base58.decode(a);
		assertArrayEquals("hello world".getBytes(StandardCharsets.UTF_8),decode);
	}
}
