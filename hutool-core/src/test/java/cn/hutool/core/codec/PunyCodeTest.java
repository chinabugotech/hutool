package cn.hutool.core.codec;

import cn.hutool.core.exceptions.UtilException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class PunyCodeTest {

	@Test
	public void encodeDecodeTest(){
		final String text = "Hutool编码器";
		final String strPunyCode = PunyCode.encode(text);
		assertEquals("Hutool-ux9js33tgln", strPunyCode);
		String decode = PunyCode.decode("Hutool-ux9js33tgln");
		assertEquals(text, decode);
		decode = PunyCode.decode("xn--Hutool-ux9js33tgln");
		assertEquals(text, decode);
	}

	@Test
	public void encodeDecodeTest2(){
		// 无需编码和解码
		final String text = "Hutool";
		final String strPunyCode = PunyCode.encode(text);
		assertEquals("Hutool", strPunyCode);
	}

	@Test
	public void encodeEncodeDomainTest(){
		final String domain = "赵新虎.中国";
		final String strPunyCode = PunyCode.encodeDomain(domain);
		final String decode = PunyCode.decodeDomain(strPunyCode);
		assertEquals(decode, domain);
	}

	@Test
	public void encodeEncodeDomainTest2(){
		final String domain = "赵新虎.com";
		final String strPunyCode = PunyCode.encodeDomain(domain);
		assertEquals("xn--efvz93e52e.com", strPunyCode);
		final String decode = PunyCode.decodeDomain(strPunyCode);
		assertEquals(domain, decode);
	}

	@Test
	public void encodeEncodeDomainTest3(){
		final String domain = "赵新虎.COM";
		final String strPunyCode = PunyCode.encodeDomain(domain);
		assertEquals("xn--efvz93e52e.COM", strPunyCode);
		final String decode = PunyCode.decodeDomain(strPunyCode);
		assertEquals(domain, decode);
	}

	@Test
	public void supplementaryCodePointsTest() {
		assertEquals("j50i", PunyCode.encode("𠀀"));
		assertEquals("𠀀", PunyCode.decode("j50i"));

		final String label = "a𠀀中𠀀b";
		assertEquals("ab-qy2cz991oba", PunyCode.encode(label));
		assertEquals(label, PunyCode.decode("ab-qy2cz991oba"));
	}

	@Test
	public void decodeInvalidCharTest() {
		// https://github.com/chinabugotech/hutool/issues/4515
		// 非PunyCode字符应抛出UtilException，而非数组越界
		assertThrows(UtilException.class, () -> PunyCode.decode("a?"));
		assertThrows(UtilException.class, () -> PunyCode.decode("xn--a_b"));
		assertThrows(UtilException.class, () -> PunyCode.decodeDomain("xn--a_b.com"));
		// 此前空格被当作负数参与计算，返回乱码
		assertThrows(UtilException.class, () -> PunyCode.decode("a b"));
	}
}
