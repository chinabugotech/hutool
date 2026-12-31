package cn.hutool.core.date;

import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Objects;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CalendarUtilTest {

	@Test
	public void formatChineseDate() {
		Calendar calendar = Objects.requireNonNull(DateUtil.parse("2018-02-24 12:13:14")).toCalendar();
		final String chineseDate = CalendarUtil.formatChineseDate(calendar, false);
		assertEquals("二〇一八年二月二十四日", chineseDate);
		final String chineseDateTime = CalendarUtil.formatChineseDate(calendar, true);
		assertEquals("二〇一八年二月二十四日十二时十三分十四秒", chineseDateTime);
	}

	@Test
	public void isSameWeekAcrossTimeZonesTest() {
		final Calendar local = new GregorianCalendar(TimeZone.getTimeZone("GMT+08:00"));
		local.clear();
		local.set(2024, Calendar.APRIL, 1, 7, 0);
		final Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
		utc.setTimeInMillis(local.getTimeInMillis());

		// 同一时刻，东八区已是周一，UTC 仍是周日
		assertTrue(CalendarUtil.isSameWeek(local, utc, true));
		assertTrue(CalendarUtil.isSameWeek(utc, local, true));
		assertTrue(CalendarUtil.isSameWeek(local, utc, false));
		assertEquals(TimeZone.getTimeZone("UTC"), utc.getTimeZone());

		// 在第一个时区中，回退八小时跨过周一零点，但没有跨过周日零点
		utc.add(Calendar.HOUR_OF_DAY, -8);
		assertFalse(CalendarUtil.isSameWeek(local, utc, true));
		assertTrue(CalendarUtil.isSameWeek(local, utc, false));
	}

	@Test
	public void isSameWeekWithPendingCalendarFieldsTest() {
		final Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
		utc.clear();
		utc.set(2024, Calendar.MARCH, 31, 23, 0);
		final Calendar local = new GregorianCalendar(TimeZone.getTimeZone("GMT+08:00"));
		local.clear();
		local.set(2024, Calendar.MARCH, 28, 7, 0);

		// 不预先读取时间戳，按首个参数的时区判断周界
		assertTrue(CalendarUtil.isSameWeek(utc, local, true));
		assertFalse(CalendarUtil.isSameWeek(utc, local, false));
		assertFalse(CalendarUtil.isSameWeek(local, utc, true));
	}

	@Test
	public void parseTest() {
		assertThrows(IllegalArgumentException.class, () -> {
			final Calendar calendar = CalendarUtil.parse("2021-09-27 00:00:112323", false,
				DatePattern.NORM_DATETIME_FORMAT);

			// https://github.com/chinabugotech/hutool/issues/1849
			// 在使用严格模式时，秒不正确，抛出异常
			DateUtil.date(calendar);
		});
	}
}
