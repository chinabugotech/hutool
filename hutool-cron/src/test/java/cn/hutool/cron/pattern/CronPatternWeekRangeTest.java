package cn.hutool.cron.pattern;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 周的区间以7（周日）结尾
 */
public class CronPatternWeekRangeTest {

	@Test
	public void rangeEndsWithSevenTest() {
		assertWeekDays("0-7", "0123456");
		assertWeekDays("1-7", "0123456");
		assertWeekDays("5-7", "056");
		assertWeekDays("7-7", "0");
		assertWeekDays("7-2", "012");
	}

	@Test
	public void rangeEndsWithSevenAndStepTest() {
		assertWeekDays("0-7/2", "0246");
		assertWeekDays("1-7/2", "0135");
		// 步进没有到达7，不包含周日
		assertWeekDays("2-7/2", "246");
		assertWeekDays("2-7/2,0", "0246");
	}

	/**
	 * 断言表达式匹配一周中的哪些天，0表示周日
	 */
	private static void assertWeekDays(String dayOfWeek, String expected) {
		final CronPattern pattern = CronPattern.of("0 0 * * " + dayOfWeek);
		final StringBuilder days = new StringBuilder();
		for (int i = 0; i < 7; i++) {
			// 2024-01-07为周日
			if (pattern.match(DateUtil.parse("2024-01-07").offset(DateField.DAY_OF_YEAR, i).toCalendar(), false)) {
				days.append(i);
			}
		}
		assertEquals(expected, days.toString(), dayOfWeek);
	}
}
