package cn.hutool.core.util;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RadixUtilTest {
	@Test
	public void issueIDFPGRTest() {
		String radixs = "0123456789ABC"; // base 13
		String bad = "1X3"; // 'X' 不在 radix 中
		assertThrows(IllegalArgumentException.class, () -> {
			RadixUtil.decode(radixs, bad);
		});
	}

	@Test
	public void encodeMinIntValueTest() {
		// 二进制编码 Integer.MIN_VALUE 应为 32 位 1000...0，不应越界
		String binary = RadixUtil.encode("01", Integer.MIN_VALUE);
		assertEquals("10000000000000000000000000000000", binary);
		assertEquals(Integer.MIN_VALUE, RadixUtil.decodeToInt("01", binary));
		assertEquals(Integer.toUnsignedLong(Integer.MIN_VALUE), RadixUtil.decode("01", binary));

		// 34 进制编码后无符号值与 int 往返应一致
		String r34 = RadixUtil.encode(RadixUtil.RADIXS_34, Integer.MIN_VALUE);
		assertEquals(Integer.toUnsignedLong(Integer.MIN_VALUE), RadixUtil.decode(RadixUtil.RADIXS_34, r34));
		assertEquals(Integer.MIN_VALUE, RadixUtil.decodeToInt(RadixUtil.RADIXS_34, r34));

		// 边界值回归：0、-1、Integer.MAX_VALUE
		assertEquals(0, RadixUtil.decodeToInt(RadixUtil.RADIXS_34, RadixUtil.encode(RadixUtil.RADIXS_34, 0)));
		assertEquals(-1, RadixUtil.decodeToInt(RadixUtil.RADIXS_34, RadixUtil.encode(RadixUtil.RADIXS_34, -1)));
		assertEquals(Integer.MAX_VALUE, RadixUtil.decodeToInt(RadixUtil.RADIXS_34, RadixUtil.encode(RadixUtil.RADIXS_34, Integer.MAX_VALUE)));
	}
}
