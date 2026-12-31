package cn.hutool.core.img;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ColorUtilTest {

	@Test
	public void getColorByNameTurkishLocaleTest() {
		final Locale defaultLocale = Locale.getDefault();
		Locale.setDefault(Locale.forLanguageTag("tr-TR"));
		try {
			assertEquals(Color.WHITE, ColorUtil.getColor("white"));
			assertEquals(Color.PINK, ColorUtil.getColor("pink"));
			assertEquals(Color.LIGHT_GRAY, ColorUtil.getColor("light_gray"));
		} finally {
			Locale.setDefault(defaultLocale);
		}
	}

	@Test
	public void getColorByShortHexTest() {
		assertEquals(Color.WHITE, ColorUtil.getColor("#fff"));
		assertEquals(Color.RED, ColorUtil.getColor("$F00"));
		assertEquals(new Color(0x11, 0x22, 0x33), ColorUtil.hexToColor("123"));

		// 6位形式不变
		assertEquals(new Color(0xfc, 0xf6, 0xd6), ColorUtil.getColor("#fcf6d6"));
		assertEquals(Color.BLACK, ColorUtil.getColor("#000000"));
	}
}
