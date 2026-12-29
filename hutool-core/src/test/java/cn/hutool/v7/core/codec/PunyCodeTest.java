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

package cn.hutool.v7.core.codec;

import cn.hutool.v7.core.exception.HutoolException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PunyCodeTest {

	@Test
	public void encodeDecodeTest() {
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
	public void encodeDecodeDomainTest() {
		// 全中文
		final String text = "百度.中国";
		final String strPunyCode = PunyCode.encodeDomain(text);
		assertEquals("xn--wxtr44c.xn--fiqs8s", strPunyCode);

		final String decode = PunyCode.decodeDomain(strPunyCode);
		assertEquals(text, decode);
	}

	@Test
	public void encodeDecodeDomainTest2() {
		// 中英文分段
		final String text = "hutool.中国";
		final String strPunyCode = PunyCode.encodeDomain(text);
		assertEquals("hutool.xn--fiqs8s", strPunyCode);

		final String decode = PunyCode.decodeDomain(strPunyCode);
		assertEquals(text, decode);
	}

	@Test
	public void encodeDecodeDomainTest3() {
		// 中英文混合
		final String text = "hutool工具.中国";
		final String strPunyCode = PunyCode.encodeDomain(text);
		assertEquals("xn--hutool-up2j943f.xn--fiqs8s", strPunyCode);

		final String decode = PunyCode.decodeDomain(strPunyCode);
		assertEquals(text, decode);
	}

	@Test
	public void encodeEncodeDomainTest2(){
		final String domain = "赵新虎.com";
		final String strPunyCode = PunyCode.encodeDomain(domain);
		assertEquals("xn--efvz93e52e.com", strPunyCode);
		final String decode = PunyCode.decodeDomain(strPunyCode);
		assertEquals(domain, decode);
	}

	/**
	 * 测试增补码点（辅助平面 Unicode 字符）的 PunyCode 编码与解码。
	 */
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
		assertThrows(HutoolException.class, () -> PunyCode.decode("a?"));
		assertThrows(HutoolException.class, () -> PunyCode.decode("xn--a_b"));
		assertThrows(HutoolException.class, () -> PunyCode.decodeDomain("xn--a_b.com"));
		// 此前空格被当作负数参与计算，返回乱码
		assertThrows(HutoolException.class, () -> PunyCode.decode("a b"));
	}
}
