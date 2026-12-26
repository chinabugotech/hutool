package cn.hutool.core.codec;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.Locale;

public class MorseTest {

	private final Morse morseCoder = new Morse();

	@Test
	public void test0() {
		String text = "Hello World!";
		String morse = "...././.-../.-../---/-...../.--/---/.-./.-../-../-.-.--/";
		assertEquals(morse, morseCoder.encode(text));
		assertEquals(morseCoder.decode(morse), text.toUpperCase());
	}

	@Test
	public void test1() {
		String text = "你好，世界！";
		String morse = "-..----.--...../-.--..-.-----.-/--------....--../-..---....-.--./---.-.-.-..--../--------.......-/";
		assertEquals(morseCoder.encode(text), morse);
		assertEquals(morseCoder.decode(morse), text);
	}

	@Test
	public void test2() {
		String text = "こんにちは";
		String morse = "--.....-.-..--/--....-..-..--/--.....--.-.--/--.....--....-/--.....--.----/";
		assertEquals(morseCoder.encode(text), morse);
		assertEquals(morseCoder.decode(morse), text);
	}

	@Test
	public void supplementaryCodePointTest() {
		// 增补平面字符（如 emoji）占两个 char，编码时不能错位吞掉后续字符
		assertEquals("\uD83D\uDE00A", morseCoder.decode(morseCoder.encode("\uD83D\uDE00A")));
		assertEquals("A\uD83D\uDE00B", morseCoder.decode(morseCoder.encode("A\uD83D\uDE00B")));
		assertEquals("\uD83D\uDE00\uD83D\uDE01", morseCoder.decode(morseCoder.encode("\uD83D\uDE00\uD83D\uDE01")));
	}

	@Test
	public void turkishLocaleTest() {
		final Locale defaultLocale = Locale.getDefault();
		Locale.setDefault(Locale.forLanguageTag("tr-TR"));
		try {
			// 土耳其语下 i 会转成 İ，不能影响摩斯编码
			assertEquals("../", morseCoder.encode("i"));
			assertEquals("../", morseCoder.encode("I"));
		} finally {
			Locale.setDefault(defaultLocale);
		}
	}
}
