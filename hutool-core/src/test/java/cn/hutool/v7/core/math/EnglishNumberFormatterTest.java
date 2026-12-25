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

package cn.hutool.v7.core.math;

import cn.hutool.v7.core.convert.ConvertUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EnglishNumberFormatterTest {
	@Test
	public void testFormatNull() {
		// 测试传入null值的情况
		final String result = EnglishNumberFormatter.format(null);
		assertEquals("", result);
	}

	@Test
	public void testFormatInteger() {
		// 测试传入整数的情况
		String result = EnglishNumberFormatter.format(1234);
		assertEquals("ONE THOUSAND TWO HUNDRED AND THIRTY FOUR ONLY", result);

		result = EnglishNumberFormatter.format(1204);
		assertEquals("ONE THOUSAND TWO HUNDRED AND FOUR ONLY", result);

		result = EnglishNumberFormatter.format(1004);
		assertEquals("ONE THOUSAND FOUR ONLY", result);
	}

	@Test
	public void testFormatDecimal() {
		// 测试传入小数的情况
		final String result = EnglishNumberFormatter.format(1234.56);
		assertEquals("ONE THOUSAND TWO HUNDRED AND THIRTY FOUR AND CENTS FIFTY SIX ONLY", result);
	}

	@Test
	public void testFormatLargeNumber() {
		// 测试传入大数字的情况
		final String result = EnglishNumberFormatter.format(1234567890123L);
		assertEquals("ONE TRILLION TWO HUNDRED AND THIRTY FOUR BILLION FIVE HUNDRED AND SIXTY SEVEN MILLION EIGHT HUNDRED AND NINETY THOUSAND ONE HUNDRED AND TWENTY THREE ONLY", result);
	}

	@Test
	public void testFormatNonNumeric() {
		assertThrows(NumberFormatException.class, ()->{
			// 测试传入非数字字符串的情况
			EnglishNumberFormatter.format("non-numeric");
		});
	}

	@Test
	public void issue3579Test() {
		assertEquals("ZERO AND CENTS TEN ONLY", EnglishNumberFormatter.format(0.1));
		assertEquals("ZERO AND CENTS ONE ONLY", EnglishNumberFormatter.format(0.01));
	}

	// Double、Float、BigDecimal的toString返回科学计数法时，不能丢失数量级
	@Test
	public void testScientificNotation() {
		assertEquals("TWELVE MILLION THREE HUNDRED AND FORTY FIVE THOUSAND SIX HUNDRED AND SEVENTY EIGHT AND CENTS NINETY ONLY",
			EnglishNumberFormatter.format(12345678.9));
		assertEquals("MINUS TEN MILLION ONLY", EnglishNumberFormatter.format(-1.0E7));
		assertEquals("TEN BILLION ONLY", EnglishNumberFormatter.format(new BigDecimal("1E+10")));
		assertEquals("ONE THOUSAND ONLY", ConvertUtil.numberToWord(new BigDecimal("1E+3")));
	}

	// 超过TRILLION的整数，覆盖long的取值范围
	@Test
	public void testBeyondTrillion() {
		assertEquals("ONE QUADRILLION ONLY", EnglishNumberFormatter.format(1_000_000_000_000_000L));
		assertEquals("NINE QUINTILLION TWO HUNDRED AND TWENTY THREE QUADRILLION THREE HUNDRED AND SEVENTY TWO TRILLION THIRTY SIX BILLION "
				+ "EIGHT HUNDRED AND FIFTY FOUR MILLION SEVEN HUNDRED AND SEVENTY FIVE THOUSAND EIGHT HUNDRED AND SEVEN ONLY",
			EnglishNumberFormatter.format(Long.MAX_VALUE));
	}
}
