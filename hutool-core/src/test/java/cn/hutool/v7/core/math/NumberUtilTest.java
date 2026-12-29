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

import cn.hutool.v7.core.lang.Console;
import cn.hutool.v7.core.text.StrUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.ParseException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link NumberUtil} 单元测试类
 *
 * @author Looly
 */
public class NumberUtilTest {

	@Test
	public void addTest() {
		final Float a = 3.15f;
		final Double b = 4.22;
		final double result = NumberUtil.add(a, b).doubleValue();
		assertEquals(7.37, result, 0);
	}

	@Test
	public void addTest2() {
		final double a = 3.15f;// 转换丢失精度
		final double b = 4.22;
		final double result = NumberUtil.add(a, b).doubleValue();
		assertEquals(7.37, result, 0.0001);
	}

	@Test
	public void addTest3() {
		final float a = 3.15f;
		final double b = 4.22;
		final double result = NumberUtil.add(a, b, a, b).doubleValue();
		assertEquals(14.74, result, 0);
	}

	@Test
	public void addTest4() {
		BigDecimal result = NumberUtil.add(new BigDecimal("133"), new BigDecimal("331"));
		assertEquals(new BigDecimal("464"), result);

		result = NumberUtil.add(new BigDecimal[]{new BigDecimal("133"), new BigDecimal("331")});
		assertEquals(new BigDecimal("464"), result);
	}

	@Test
	void addTest5() {
		final BigDecimal add = NumberUtil.add(1686036549717L, 1000);
		assertEquals(1686036550717L, add.longValue());
	}

	@Test
	public void addBlankTest() {
		final BigDecimal result = NumberUtil.add("123", " ");
		assertEquals(new BigDecimal("123"), result);
	}

	@Test
	public void subTest() {
		BigDecimal result = NumberUtil.sub(new BigDecimal("133"), new BigDecimal("331"));
		assertEquals(new BigDecimal("-198"), result);

		result = NumberUtil.sub(new BigDecimal[]{new BigDecimal("133"), new BigDecimal("331")});
		assertEquals(new BigDecimal("-198"), result);
	}

	@Test
	public void mulTest() {
		BigDecimal result = NumberUtil.mul(new BigDecimal("133"), new BigDecimal("331"));
		assertEquals(new BigDecimal("44023"), result);

		result = NumberUtil.mul(new BigDecimal[]{new BigDecimal("133"), new BigDecimal("331")});
		assertEquals(new BigDecimal("44023"), result);
	}

	@Test
	public void mulNullTest() {
		final BigDecimal mul = NumberUtil.mul(new BigDecimal("10"), null);
		assertEquals(BigDecimal.ZERO, mul);
	}

	@Test
	public void isIntegerTest() {
		final String[] validNumArr = {"0", "-0", "+0", "12", "+12", "1234567890", "2147483647", "-2147483648",
			"0x012345678", "0X012345678", "0xabcdef", "-0xabcdef", "0x12abcdef", "0x7FFFFFFF", "-0x80000000",
			"01234567", "017777777777", "-020000000000"
		};
		privateIsIntegerTest(validNumArr, true);

		final String[] invalidNumArr = {null, "", "  ", "+", "+1.", ".1", "99L", "99D", "99F", "12.3", "123e1", "-12.3", "1.2.3",
			"2147483648", "0x80000000", "020000000000", "-2147483649", "-0x80000001", "-020000000001", "-020000000001",
			"a", "+a", "123abc", "09"
		};
		privateIsIntegerTest(invalidNumArr, false);
	}

	private void privateIsIntegerTest(final String[] numStrArr, final boolean expected) {
		for (final String numStr : numStrArr) {
			assertEquals(expected, NumberUtil.isInteger(numStr), "未通过的数字为: " + numStr);
		}
	}

	@Test
	public void isLongTest() {
		final String[] validNumArr = {
			"0", "0L", "-0L", "+0L", "12", "+12", "1234567890123456789", "99L",
			"2147483648", "0x80000000", "020000000000", "-2147483649", "-0x80000001", "-020000000001", "-020000000001",
			"9223372036854775807", "-9223372036854775808",
			"0x0123456789", "0X0123456789", "0x123456789abcdef", "0xabcdef123456789", "0x7FFFFFFF", "-0x80000000",
			"0x7fffffffffffffff", "-0x8000000000000000",
			"01234567", "0777777777777777777777", "-01000000000000000000000"
		};
		privateIsLongTest(validNumArr, true);

		final String[] invalidNumArr = {null, "", "  ", "+", "+1.", ".1", "99D", "99F", "12.3", "123e1", "-12.3", "1.2.3",
			"a", "+a", "123abc", "09",
			"9223372036854775808", "-9223372036854775809",
			"0x8000000000000000", "-0x8000000000000001",
			"01000000000000000000000", "-01000000000000000000001"
		};
		privateIsLongTest(invalidNumArr, false);
	}

	private void privateIsLongTest(final String[] numStrArr, final boolean expected) {
		for (final String numStr : numStrArr) {
			assertEquals(expected, NumberUtil.isLong(numStr), "未通过的数字为: " + numStr);
		}
	}

	@Test
	public void isNumberTest() {
		privateIsNumberTest("28.55", true);
		privateIsNumberTest("12345", true);
		privateIsNumberTest("1234.5", true);
		privateIsNumberTest(".12345", true);
		privateIsNumberTest("1234E5", true);
		privateIsNumberTest("1234E+5", true);
		privateIsNumberTest("1234E-5", true);
		privateIsNumberTest("123.4E5", true);
		privateIsNumberTest("-1234", true);
		privateIsNumberTest("-1234.5", true);
		privateIsNumberTest("-.12345", true);
		privateIsNumberTest("-1234E5", true);
		privateIsNumberTest("0", true);
		privateIsNumberTest("0.1", true); // LANG-1216
		privateIsNumberTest("-0", true);
		privateIsNumberTest("01234", true);
		privateIsNumberTest("-01234", true);
		privateIsNumberTest("-0xABC123", true);
		privateIsNumberTest("-0x0", true);
		privateIsNumberTest("123.4E21D", true);
		privateIsNumberTest("-221.23F", true);
		privateIsNumberTest("22338L", true);

		privateIsNumberTest(null, false);
		privateIsNumberTest("", false);
		privateIsNumberTest(" ", false);
		privateIsNumberTest("\r\n\t", false);
		privateIsNumberTest("--2.3", false);
		privateIsNumberTest(".12.3", false);
		privateIsNumberTest("-123E", false);
		privateIsNumberTest("-123E+-212", false);
		privateIsNumberTest("-123E2.12", false);
		privateIsNumberTest("0xGF", false);
		privateIsNumberTest("0xFAE-1", false);
		privateIsNumberTest(".", false);
		privateIsNumberTest("-0ABC123", false);
		privateIsNumberTest("123.4E-D", false);
		privateIsNumberTest("123.4ED", false);
		privateIsNumberTest("1234E5l", false);
		privateIsNumberTest("11a", false);
		privateIsNumberTest("1a", false);
		privateIsNumberTest("a", false);
		privateIsNumberTest("11g", false);
		privateIsNumberTest("11z", false);
		privateIsNumberTest("11def", false);
		privateIsNumberTest("11d11", false);
		privateIsNumberTest("11 11", false);
		privateIsNumberTest(" 1111", false);
		privateIsNumberTest("1111 ", false);

		privateIsNumberTest("2.", true); // LANG-521
		privateIsNumberTest("1.1L", false); // LANG-664
		privateIsNumberTest("+0xF", true); // LANG-1645
		privateIsNumberTest("+0xFFFFFFFF", true); // LANG-1645
		privateIsNumberTest("+0xFFFFFFFFFFFFFFFF", true); // LANG-1645
		privateIsNumberTest(".0", true); // LANG-1646
		privateIsNumberTest("0.", true); // LANG-1646
		privateIsNumberTest("0.D", true); // LANG-1646
		privateIsNumberTest("0e1", true); // LANG-1646
		privateIsNumberTest("0e1D", true); // LANG-1646
		privateIsNumberTest(".D", false); // LANG-1646
		privateIsNumberTest(".e10", false); // LANG-1646
		privateIsNumberTest(".e10D", false); // LANG-1646
	}

	private void privateIsNumberTest(final String numStr, final boolean expected) {
		assertEquals(expected, NumberUtil.isNumber(numStr));
	}

	@Test
	public void divTest() {
		final double result = NumberUtil.div(0, 1).doubleValue();
		assertEquals(0.0, result, 0);
	}

	@Test
	public void divBigDecimalTest() {
		final BigDecimal result = NumberUtil.div(BigDecimal.ZERO, BigDecimal.ONE);
		assertEquals(BigDecimal.ZERO, result.stripTrailingZeros());
	}

	@Test
	public void roundTest() {

		// 四舍
		final String round1 = NumberUtil.roundStr(2.674, 2);
		final String round2 = NumberUtil.roundStr("2.674", 2);
		assertEquals("2.67", round1);
		assertEquals("2.67", round2);

		// 五入
		final String round3 = NumberUtil.roundStr(2.675, 2);
		final String round4 = NumberUtil.roundStr("2.675", 2);
		assertEquals("2.68", round3);
		assertEquals("2.68", round4);

		// 四舍六入五成双
		final String round31 = NumberUtil.roundStr(4.245, 2, RoundingMode.HALF_EVEN);
		final String round41 = NumberUtil.roundStr("4.2451", 2, RoundingMode.HALF_EVEN);
		assertEquals("4.24", round31);
		assertEquals("4.25", round41);

		// 补0
		final String round5 = NumberUtil.roundStr(2.6005, 2);
		final String round6 = NumberUtil.roundStr("2.6005", 2);
		assertEquals("2.60", round5);
		assertEquals("2.60", round6);

		// 补0
		final String round7 = NumberUtil.roundStr(2.600, 2);
		final String round8 = NumberUtil.roundStr("2.600", 2);
		assertEquals("2.60", round7);
		assertEquals("2.60", round8);
	}

	@Test
	public void roundStrTest() {
		final String roundStr = NumberUtil.roundStr(2.647, 2);
		assertEquals("2.65", roundStr);

		final String roundStr1 = NumberUtil.roundStr(0, 10);
		assertEquals("0.0000000000", roundStr1);
	}

	@Test
	public void roundHalfEvenTest() {
		String roundStr = NumberUtil.roundHalfEven(4.245, 2).toString();
		assertEquals("4.24", roundStr);
		roundStr = NumberUtil.roundHalfEven(4.2450, 2).toString();
		assertEquals("4.24", roundStr);
		roundStr = NumberUtil.roundHalfEven(4.2451, 2).toString();
		assertEquals("4.25", roundStr);
		roundStr = NumberUtil.roundHalfEven(4.2250, 2).toString();
		assertEquals("4.22", roundStr);

		roundStr = NumberUtil.roundHalfEven(1.2050, 2).toString();
		assertEquals("1.20", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2150, 2).toString();
		assertEquals("1.22", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2250, 2).toString();
		assertEquals("1.22", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2350, 2).toString();
		assertEquals("1.24", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2450, 2).toString();
		assertEquals("1.24", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2550, 2).toString();
		assertEquals("1.26", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2650, 2).toString();
		assertEquals("1.26", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2750, 2).toString();
		assertEquals("1.28", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2850, 2).toString();
		assertEquals("1.28", roundStr);
		roundStr = NumberUtil.roundHalfEven(1.2950, 2).toString();
		assertEquals("1.30", roundStr);
	}

	@Test
	public void decimalFormatTest() {
		final long c = 299792458;// 光速

		final String format = NumberUtil.format(",###", c);
		assertEquals("299,792,458", format);
	}

	@Test
	public void decimalFormatNaNTest() {
		assertThrows(IllegalArgumentException.class, () -> {
			final Double a = 0D;
			final Double b = 0D;

			final Double c = a / b;
			Console.log(NumberUtil.format("#%", c));
		});
	}

	@Test
	public void decimalFormatNaNTest2() {
		assertThrows(IllegalArgumentException.class, () -> {
			final Double a = 0D;
			final Double b = 0D;

			Console.log(NumberUtil.format("#%", a / b));
		});
	}

	@Test
	public void decimalFormatDoubleTest() {
		final Double c = 467.8101;

		final String format = NumberUtil.format("0.00", c);
		assertEquals("467.81", format);
	}

	@Test
	public void decimalFormatMoneyTest() {
		final double c = 299792400.543534534;

		final String format = NumberUtil.formatMoney(c);
		assertEquals("299,792,400.54", format);

		final double value = 0.5;
		final String money = NumberUtil.formatMoney(value);
		assertEquals("0.50", money);
	}

	@Test
	public void equalsTest() {
		assertTrue(NumberUtil.equals(new BigDecimal("0.00"), BigDecimal.ZERO));
	}

	@Test
	public void toBigDecimalTest() {
		final double a = 3.14;

		BigDecimal bigDecimal = NumberUtil.toBigDecimal(a);
		assertEquals("3.14", bigDecimal.toString());

		bigDecimal = NumberUtil.toBigDecimal("1,234.55");
		assertEquals("1234.55", bigDecimal.toString());

		bigDecimal = NumberUtil.toBigDecimal("1,234.56D");
		assertEquals("1234.56", bigDecimal.toString());

		// issue#3241
		assertEquals(new BigDecimal("9.0E+7"), NumberUtil.toBigDecimal("9.0E+7"));
	}

	@Test
	void emptyToBigDecimalTest() {
		assertThrows(IllegalArgumentException.class, () -> NumberUtil.toBigDecimal(""));
	}

	@Test
	void naNToBigDecimalTest() {
		assertEquals(BigDecimal.ZERO, NumberUtil.toBigDecimal("NaN"));
	}

	@Test
	public void issue2878Test() throws ParseException {
		// https://github.com/chinabugotech/hutool/issues/2878
		// 当数字中包含一些非数字字符时，V7版本中抛出异常
		assertThrows(NumberFormatException.class, () -> NumberUtil.toBigDecimal("345.sdf"));
	}

	@Test
	public void parseIntTest() {
		int number = NumberUtil.parseInt("0xFF");
		assertEquals(255, number);

		number = NumberUtil.parseInt("0xFE");
		assertEquals(254, number);

		// 0开头
		number = NumberUtil.parseInt("010");
		assertEquals(10, number);

		number = NumberUtil.parseInt("10");
		assertEquals(10, number);

		number = NumberUtil.parseInt("   ");
		assertEquals(0, number);

		// 浮点数解析为int时会造成精度丢失
		assertThrows(NumberFormatException.class, () -> {
			NumberUtil.parseInt("22.4D");
		});

		number = NumberUtil.parseInt("0");
		assertEquals(0, number);

		number = NumberUtil.parseInt(".123");
		assertEquals(0, number);
		number = NumberUtil.parseInt(".999");
		assertEquals(0, number);
	}

	@Test
	public void parseIntTest2() {
		// from 5.4.8 issue#I23ORQ@Gitee
		// 千位分隔符去掉
		final int v1 = NumberUtil.parseInt("1,482.00");
		assertEquals(1482, v1);
	}

	@Test
	public void parseIntTest3() {
		assertThrows(NumberFormatException.class, () -> {
			final int v1 = NumberUtil.parseInt("d");
			assertEquals(0, v1);
		});
	}

	@Test
	public void parseIntTest4() {
		assertThrows(NumberFormatException.class, () -> {
			// issue#I5M55F
			// 科学计数法忽略支持，科学计数法一般用于表示非常小和非常大的数字，这类数字转换为int后精度丢失，没有意义。
			final String numberStr = "429900013E20220812163344551";
			NumberUtil.parseInt(numberStr);
		});
	}

	@Test
	public void parseIntTest5() {

		// -------------------------- Parse failed -----------------------

		assertNull(NumberUtil.parseInt("abc", null));

		assertEquals(456, NumberUtil.parseInt("abc", 456));

		// -------------------------- Parse success -----------------------
		assertEquals(789, NumberUtil.parseInt("123.abc", 789));
		assertEquals(123, NumberUtil.parseInt("123.3", null));

	}

	@Test
	public void parseIntOfNaNTest() {
		// https://stackoverflow.com/questions/5876369/why-does-casting-double-nan-to-int-not-throw-an-exception-in-java
		final int v1 = NumberUtil.parseInt("NaN");
		assertEquals(0, v1);
	}

	@Test
	public void parseNumberTest() {
		// from 5.4.8 issue#I23ORQ@Gitee
		// 千位分隔符去掉
		final int v1 = NumberUtil.parseNumber("1,482.00").intValue();
		assertEquals(1482, v1);

		final Number v2 = NumberUtil.parseNumber("1,482.00D");
		assertEquals(1482L, v2.longValue());
	}

	@Test
	public void parseNumberTest2() {
		// issue#I5M55F
		final String numberStr = "429900013E20220812163344551";
		final Number number = NumberUtil.parseNumber(numberStr);
		assertNotNull(number);
		assertInstanceOf(BigDecimal.class, number);
	}

	@Test
	public void parseNumberTest3() {

		// -------------------------- Parse failed -----------------------

		assertNull(NumberUtil.parseNumber("abc", (Number) null));

		assertNull(NumberUtil.parseNumber(StrUtil.EMPTY, (Number) null));

		assertNull(NumberUtil.parseNumber(StrUtil.repeat(StrUtil.SPACE, 10), (Number) null));

		assertEquals(456, NumberUtil.parseNumber("abc", 456).intValue());

		// -------------------------- Parse success -----------------------

		assertEquals(789, NumberUtil.parseNumber("123.abc", 789).intValue());

		assertEquals(123.3D, NumberUtil.parseNumber("123.3", (Number) null).doubleValue());

		assertNull(NumberUtil.parseNumber("0.123.3", (Number) null));

	}

	@Test
	void issueIDJ1NSTest() {
		final String numberstr1 = "8.37095942E+9";
		final BigDecimal result1 = (BigDecimal) NumberUtil.parseNumber(numberstr1);
		final String numberstr2 = "8.37095942e+9";
		final BigDecimal result2 = (BigDecimal) NumberUtil.parseNumber(numberstr2);
		assertEquals(new BigDecimal("8370959420").toPlainString(), result1.toPlainString());
		assertEquals(new BigDecimal("8370959420").toPlainString(), result2.toPlainString());
	}

	@Test
	public void parseHexNumberTest() {
		// 千位分隔符去掉
		final int v1 = NumberUtil.parseNumber("0xff").intValue();
		assertEquals(255, v1);
	}

	@Test
	public void parseNumberOfNaNTest() {
		// https://stackoverflow.com/questions/5876369/why-does-casting-double-nan-to-int-not-throw-an-exception-in-java
		final Number v1 = NumberUtil.parseNumber("NaN");
		assertEquals(0, v1.intValue());
	}

	@Test
	public void parseLongTest() {
		long number = NumberUtil.parseLong("0xFF");
		assertEquals(255, number);

		// 0开头
		number = NumberUtil.parseLong("010");
		assertEquals(10, number);

		number = NumberUtil.parseLong("10");
		assertEquals(10, number);

		number = NumberUtil.parseLong("   ");
		assertEquals(0, number);

		// 明确float类型时，解析long报错，避免精度丢失问题
		assertThrows(NumberFormatException.class, () -> {
			NumberUtil.parseLong("10F");
		});

		// 明确double类型时，解析long报错，避免精度丢失问题
		assertThrows(NumberFormatException.class, () -> {
			NumberUtil.parseLong("22.4D");
		});

		number = NumberUtil.parseLong("0");
		assertEquals(0, number);

		number = NumberUtil.parseLong(".123");
		assertEquals(0, number);
	}

	@Test
	public void parseLongTest2() {

		// -------------------------- Parse failed -----------------------

		final Long v1 = NumberUtil.parseLong(null, null);
		assertNull(v1);

		final Long v2 = NumberUtil.parseLong(StrUtil.EMPTY, null);
		assertNull(v2);

		final Long v3 = NumberUtil.parseLong("L3221", 1233L);
		assertEquals(1233L, v3);

		// -------------------------- Parse success -----------------------

		final Long v4 = NumberUtil.parseLong("1233L", null);
		assertEquals(1233L, v4);

	}

	@Test
	public void isPowerOfTwoTest() {
		assertFalse(NumberUtil.isPowerOfTwo(-1));
		assertTrue(NumberUtil.isPowerOfTwo(16));
		assertTrue(NumberUtil.isPowerOfTwo(65536));
		assertTrue(NumberUtil.isPowerOfTwo(1));
		assertFalse(NumberUtil.isPowerOfTwo(17));
	}

	@Test
	public void toStrTest() {
		assertEquals("1", NumberUtil.toStr(new BigDecimal("1.0000000000")));
		assertEquals("0", NumberUtil.toStr(NumberUtil.sub(new BigDecimal("9600.00000"), new BigDecimal("9600.00000"))));
		assertEquals("0", NumberUtil.toStr(NumberUtil.sub(new BigDecimal("9600.0000000000"), new BigDecimal("9600.000000"))));
		assertEquals("0", NumberUtil.toStr(new BigDecimal("9600.00000").subtract(new BigDecimal("9600.000000000"))));
	}

	@Test
	public void toPlainNumberTest() {
		final String num = "5344.34234e3";
		final String s = new BigDecimal(num).toPlainString();
		assertEquals("5344342.34", s);
	}

	@Test
	public void isOddOrEvenTest() {
		final int[] a = {0, 32, -32, 123, -123};
		assertFalse(NumberUtil.isOdd(a[0]));
		assertTrue(NumberUtil.isEven(a[0]));

		assertFalse(NumberUtil.isOdd(a[1]));
		assertTrue(NumberUtil.isEven(a[1]));

		assertFalse(NumberUtil.isOdd(a[2]));
		assertTrue(NumberUtil.isEven(a[2]));

		assertTrue(NumberUtil.isOdd(a[3]));
		assertFalse(NumberUtil.isEven(a[3]));

		assertTrue(NumberUtil.isOdd(a[4]));
		assertFalse(NumberUtil.isEven(a[4]));
	}

	@Test
	public void toBigIntegerTest() {
		final Number number = 1123123;
		final Number number2 = 1123123.123;
		assertNotNull(NumberUtil.toBigInteger(number));
		assertNotNull(NumberUtil.toBigInteger(number2));
	}

	@Test
	public void divIntegerTest() {
		final BigDecimal div = NumberUtil.div(100101300, 100);
		assertEquals(1001013, div.intValue());
	}

	@Test
	public void isDoubleTest() {
		assertFalse(NumberUtil.isDouble(null));
		assertFalse(NumberUtil.isDouble(""));
		assertFalse(NumberUtil.isDouble("  "));
		assertFalse(NumberUtil.isDouble("1"));
		assertFalse(NumberUtil.isDouble("-1"));
		assertFalse(NumberUtil.isDouble("+1"));
		assertFalse(NumberUtil.isDouble("0.1."));
		assertFalse(NumberUtil.isDouble("01"));
		assertFalse(NumberUtil.isDouble("NaN"));
		assertFalse(NumberUtil.isDouble("-NaN"));
		assertFalse(NumberUtil.isDouble("-Infinity"));

		assertTrue(NumberUtil.isDouble("0."));
		assertTrue(NumberUtil.isDouble("0.1"));
		assertTrue(NumberUtil.isDouble("-0.1"));
		assertTrue(NumberUtil.isDouble("+0.1"));
		assertTrue(NumberUtil.isDouble("0.110"));
		assertTrue(NumberUtil.isDouble("00.1"));
		assertTrue(NumberUtil.isDouble("01.1"));
	}

	@Test
	public void rangeTest() {
		final int[] range = NumberUtil.range(0, 10);
		assertEquals(0, range[0]);
		assertEquals(1, range[1]);
		assertEquals(2, range[2]);
		assertEquals(3, range[3]);
		assertEquals(4, range[4]);
		assertEquals(5, range[5]);
		assertEquals(6, range[6]);
		assertEquals(7, range[7]);
		assertEquals(8, range[8]);
		assertEquals(9, range[9]);
		assertEquals(10, range[10]);
	}

	@Test
	public void rangeMinTest() {
		assertThrows(IllegalArgumentException.class, () -> NumberUtil.range(0, Integer.MIN_VALUE));
	}

	@Test
	public void isPrimeTest() {
		assertTrue(NumberUtil.isPrime(2));
		assertTrue(NumberUtil.isPrime(3));
		assertTrue(NumberUtil.isPrime(7));
		assertTrue(NumberUtil.isPrime(17));
		assertTrue(NumberUtil.isPrime(296731));
		assertTrue(NumberUtil.isPrime(99999989));

		assertFalse(NumberUtil.isPrime(4));
		assertFalse(NumberUtil.isPrime(296733));
		assertFalse(NumberUtil.isPrime(20_4123_2399));
	}

	@Test
	public void isPrimeTest2() {
		assertTrue(NumberUtil.isPrime(2));
		assertTrue(NumberUtil.isPrime(3));
		assertFalse(NumberUtil.isPrime(4));
		assertTrue(NumberUtil.isPrime(5));
		assertTrue(NumberUtil.isPrime(7));
		assertFalse(NumberUtil.isPrime(9));
		assertTrue(NumberUtil.isPrime(13));
		assertFalse(NumberUtil.isPrime(25));
		assertFalse(NumberUtil.isPrime(49));
		assertTrue(NumberUtil.isPrime(113));
		assertFalse(NumberUtil.isPrime(121));
		assertTrue(NumberUtil.isPrime(2147483647));
		assertFalse(NumberUtil.isPrime(2147483646));
	}

	@Test
	public void parseFloatTest() {

		// -------------------------- Parse failed -----------------------

		assertNull(NumberUtil.parseFloat("abc", null));

		assertNull(NumberUtil.parseFloat("a123.33", null));
		assertNull(NumberUtil.parseFloat("123.33a", null));

		assertNull(NumberUtil.parseFloat("..123", null));


		assertEquals(1233F, NumberUtil.parseFloat(StrUtil.EMPTY, 1233F));

		// -------------------------- Parse success -----------------------


		assertEquals(0.123F, NumberUtil.parseFloat(".123", null));

	}

	@Test
	public void parseDoubleTest() {

		// -------------------------- Parse failed -----------------------

		assertNull(NumberUtil.parseDouble("abc", null));
		assertNull(NumberUtil.parseDouble("a123.33", null));
		assertNull(NumberUtil.parseDouble("..123", null));
		assertEquals(1233D, NumberUtil.parseDouble(StrUtil.EMPTY, 1233D));

		assertThrows(NumberFormatException.class, () -> NumberUtil.parseDouble("123.33a"));
		// -------------------------- Parse success -----------------------

		assertEquals(0.123D, NumberUtil.parseDouble(".123", null));
	}

	@Test
	void naNToIntTest() {
		assertEquals(0, Double.valueOf(Double.NaN).intValue());
	}

	@Test
	void numberFormatTest() throws ParseException {
		final Number naN = NumberFormat.getInstance().parse("NaN");
		Assertions.assertEquals(0, naN.intValue());
	}

	@Test
	void issueI6ZD1RTest() {
		assertFalse(NumberUtil.isInteger("999999999999999"));
	}

	@Test
	void formatThousands() {
		// issue#I7OIA6
		assertEquals(
			"123,456,789.111111",
			NumberUtil.formatThousands(123456789.111111D, 6));
	}

	@Test
	void nullToZeroTest() {
		assertEquals(0, NumberUtil.nullToZero((Integer) null));
		assertEquals(0L, NumberUtil.nullToZero((Long) null));
		assertEquals(0D, NumberUtil.nullToZero((Double) null));
		assertEquals(0D, NumberUtil.nullToZero((Double) null));
		assertEquals(0F, NumberUtil.nullToZero((Float) null));
		assertEquals(0, NumberUtil.nullToZero((Short) null));
		assertEquals(0, NumberUtil.nullToZero((Byte) null));
		assertEquals(BigDecimal.ZERO, NumberUtil.nullToZero((BigDecimal) null));
		assertEquals(BigInteger.ZERO, NumberUtil.nullToZero((BigInteger) null));
	}

	@Test
	public void isValidNumberTest() {
		final boolean validNumber = NumberUtil.isValidNumber(1);
		assertTrue(validNumber);
	}

	@Test
	public void testPowZero() {
		final BigDecimal number = new BigDecimal("2.5");
		final int exponent = 0;
		final BigDecimal expected = new BigDecimal("1");
		assertEquals(expected, NumberUtil.pow(number, exponent));
	}

	@Test
	public void testPowNegative() {
		final BigDecimal number = new BigDecimal("2.5");
		final int exponent = -2;
		final BigDecimal expected = new BigDecimal("0.16");
		assertEquals(expected, NumberUtil.pow(number, exponent));
	}

	@Test
	public void testPowSmallNumber() {
		final BigDecimal number = new BigDecimal("0.1");
		final int exponent = -3;
		final BigDecimal expected = new BigDecimal("1000.00");
		assertEquals(expected, NumberUtil.pow(number, exponent));
	}

	@Test
	public void issue3636Test() {
		final Number number = NumberUtil.parseNumber("12,234,456");
		assertEquals(new BigDecimal(12234456), number);
	}

	@Test
	public void testGetFloatBinaryStr() {
		// 获取浮点数的 IEEE 754 原始比特位字符串
		final String result = NumberUtil.getBinaryStr(3.5);
		assertEquals("0100000000001100000000000000000000000000000000000000000000000000", result);
	}

	@Test
	void issue4237Test() {
		// 以 0 开头且第二位是数字的字符串应该被当作八进制数。
		// 但 "0008" 包含了数字 '8'，超出了八进制的范围（0-7），因此被判定为非法数字。
		assertFalse(NumberUtil.isNumber("0008"));
	}

	@Test
	public void isBesideAtIntegerLimitsTest() {
		assertFalse(NumberUtil.isBeside(Integer.MIN_VALUE, Integer.MAX_VALUE));
		assertFalse(NumberUtil.isBeside(Integer.MAX_VALUE, Integer.MIN_VALUE));
		assertTrue(NumberUtil.isBeside(Integer.MIN_VALUE, Integer.MIN_VALUE + 1));
		assertTrue(NumberUtil.isBeside(Integer.MAX_VALUE, Integer.MAX_VALUE - 1));
	}

	@Test
	public void isBesideAtLongLimitsTest() {
		assertFalse(NumberUtil.isBeside(Long.MIN_VALUE, Long.MAX_VALUE));
		assertFalse(NumberUtil.isBeside(Long.MAX_VALUE, Long.MIN_VALUE));
		assertFalse(NumberUtil.isBeside(Long.MAX_VALUE, Long.MAX_VALUE));
		assertTrue(NumberUtil.isBeside(Long.MIN_VALUE, Long.MIN_VALUE + 1));
		assertTrue(NumberUtil.isBeside(Long.MAX_VALUE, Long.MAX_VALUE - 1));
	}

	@Test
	public void rangeAtIntegerLimitsTest() {
		assertArrayEquals(new int[]{Integer.MAX_VALUE - 1, Integer.MAX_VALUE},
			NumberUtil.range(Integer.MAX_VALUE - 1, Integer.MAX_VALUE));
		assertArrayEquals(new int[]{Integer.MIN_VALUE + 1, Integer.MIN_VALUE},
			NumberUtil.range(Integer.MIN_VALUE + 1, Integer.MIN_VALUE));
	}

	@Test
	public void rangeWithLargeSpanTest() {
		assertArrayEquals(new int[]{-1500000000, 0, 1500000000},
			NumberUtil.range(-1500000000, 1500000000, 1500000000));
		assertArrayEquals(new int[]{Integer.MIN_VALUE, 0},
			NumberUtil.range(Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE));
		assertArrayEquals(new int[]{Integer.MAX_VALUE, -1},
			NumberUtil.range(Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE));
	}

	@Test
	public void rangeWithTooManyElementsTest() {
		assertThrows(IllegalArgumentException.class, () -> NumberUtil.range(Integer.MIN_VALUE, Integer.MAX_VALUE, 2));
	}

	@Test
	public void rangeStepTest() {
		assertArrayEquals(new int[]{1, 3, 5}, NumberUtil.range(1, 6, -2));
		assertArrayEquals(new int[]{6, 4, 2}, NumberUtil.range(6, 1, 2));
		assertArrayEquals(new int[]{3}, NumberUtil.range(3, 3, -2));
		assertArrayEquals(new int[]{1, 2, 3}, NumberUtil.range(1, 3, 0));
	}

	@Test
	public void testDivisorWithNegativeAndZero() {
		// 最大公约数恒为非负，结果不应随参数顺序变化
		assertEquals(5, MathUtil.gcd(5, 0));
		assertEquals(5, MathUtil.gcd(0, 5));
		assertEquals(0, MathUtil.gcd(0, 0));
	}

	@Test
	public void testMultipleWithNegativeAndZero() {
		// 最小公倍数恒为非负
		assertEquals(0, MathUtil.multiple(5, 0));
		assertEquals(0, MathUtil.multiple(0, 5));
	}

	@Test
	public void toBigIntegerBeyondLongTest() {
		final BigInteger expected = new BigInteger("100000000000000000000");
		assertEquals(expected, NumberUtil.toBigInteger(new BigDecimal("100000000000000000000")));
		assertEquals(expected, NumberUtil.toBigInteger(1e20d));
		assertEquals(expected.negate(), NumberUtil.toBigInteger(-1e20f));
	}

	@Test
	public void toBigIntegerDropsFractionTest() {
		assertEquals(BigInteger.valueOf(123), NumberUtil.toBigInteger(123.9d));
		assertEquals(BigInteger.valueOf(-123), NumberUtil.toBigInteger(new BigDecimal("-123.9")));
	}
}
