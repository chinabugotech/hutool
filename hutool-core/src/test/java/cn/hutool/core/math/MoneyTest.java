package cn.hutool.core.math;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Currency;

public class MoneyTest {

	@Test
	public void yuanToCentTest() {
		final Money money = new Money("1234.56");
		assertEquals(123456, money.getCent());

		assertEquals(123456, MathUtil.yuanToCent(1234.56));
	}

	@Test
	public void centToYuanTest() {
		final Money money = new Money(1234, 56);
		assertEquals(1234.56D, money.getAmount().doubleValue(), 0);

		assertEquals(1234.56D, MathUtil.centToYuan(123456), 0);
	}

	@Test
	public void currencyScalingTest() {
		Money jpyMoney = new Money(0, Currency.getInstance("JPY"));
		jpyMoney.setAmount(BigDecimal.ONE);
		assertEquals(1, jpyMoney.getCent());
	}

	@Test
	public void fourFractionDigitsTest() {
		final Currency clf = Currency.getInstance("CLF");
		final Money money = new Money("1.2345", clf);
		assertEquals(10000, money.getCentFactor());
		assertEquals(money, new Money(1, 2345, clf));
		assertEquals(money, new Money(1.2345, clf));
		assertArrayEquals(new long[]{6173, 6172}, cents(money.allocate(2)));
	}

	@Test
	public void allocateNegativeTest() {
		assertArrayEquals(new long[]{334, 333, 333}, cents(new Money("10.00").allocate(3)));
		assertArrayEquals(new long[]{-334, -333, -333}, cents(new Money("-10.00").allocate(3)));
		assertArrayEquals(new long[]{-2, -2, -1}, cents(new Money("-0.05").allocate(3)));
		assertArrayEquals(new long[]{-300, -300, -300}, cents(new Money("-9.00").allocate(3)));
	}

	@Test
	public void allocateNegativeByRatiosTest() {
		assertArrayEquals(new long[]{334, 333, 333}, cents(new Money("10.00").allocate(new long[]{1, 1, 1})));
		assertArrayEquals(new long[]{-334, -333, -333}, cents(new Money("-10.00").allocate(new long[]{1, 1, 1})));
		assertArrayEquals(new long[]{-7001, -3000}, cents(new Money("-100.01").allocate(new long[]{7, 3})));
	}

	@Test
	public void allocateZeroRatioTest() {
		assertArrayEquals(new long[]{0, 1, 0}, cents(new Money("0.01").allocate(new long[]{0, 1, 1})));
		assertArrayEquals(new long[]{0, -1, 0}, cents(new Money("-0.01").allocate(new long[]{0, 1, 1})));
	}

	@Test
	public void allocateReturnsSeparateObjectsTest() {
		final Money[] shares = new Money("10.01").allocate(3);
		assertArrayEquals(new long[]{334, 334, 333}, cents(shares));
		shares[0].addTo(new Money("1.00"));
		assertArrayEquals(new long[]{434, 334, 333}, cents(shares));
	}

	private static long[] cents(final Money[] moneys) {
		return Arrays.stream(moneys).mapToLong(Money::getCent).toArray();
	}
}
