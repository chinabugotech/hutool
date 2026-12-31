package cn.hutool.core.codec;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class RotTest {

	@Test
	public void rot13Test() {
		String str = "1f2e9df6131b480b9fdddc633cf24996";

		String encode13 = Rot.encode13(str);
		assertEquals("4s5r2qs9464o713o2sqqqp966ps57229", encode13);

		String decode13 = Rot.decode13(encode13);
		assertEquals(str, decode13);
	}

	@Test
	public void rotAnyOffsetTest() {
		final String str = "Hello World, xyz XYZ 0189";

		assertEquals("Lipps Asvph, bcd BCD 0189", Rot.encode(str, 30, true));
		assertEquals("Ebiil Tloia, uvw UVW 7856", Rot.encode(str, -3, true));

		for (int offset : new int[]{0, 13, 26, 27, 30, 52, 100, -1, -3, -26, -100, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
			assertEquals(str, Rot.decode(Rot.encode(str, offset, true), offset, true));
			assertEquals(str, Rot.decode(Rot.encode(str, offset, false), offset, false));
		}
	}
}
