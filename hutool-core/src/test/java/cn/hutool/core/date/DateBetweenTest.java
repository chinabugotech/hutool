package cn.hutool.core.date;

import cn.hutool.core.date.BetweenFormatter.Level;
import org.junit.jupiter.api.Test;

import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DateBetweenTest {

	@Test
	public void betweenYearTest() {
		Date start = DateUtil.parse("2017-02-01 12:23:46");
		Date end = DateUtil.parse("2018-02-01 12:23:46");
		long betweenYear = new DateBetween(start, end).betweenYear(false);
		assertEquals(1, betweenYear);

		Date start1 = DateUtil.parse("2017-02-01 12:23:46");
		Date end1 = DateUtil.parse("2018-03-01 12:23:46");
		long betweenYear1 = new DateBetween(start1, end1).betweenYear(false);
		assertEquals(1, betweenYear1);

		// 不足1年
		Date start2 = DateUtil.parse("2017-02-01 12:23:46");
		Date end2 = DateUtil.parse("2018-02-01 11:23:46");
		long betweenYear2 = new DateBetween(start2, end2).betweenYear(false);
		assertEquals(0, betweenYear2);
	}

	@Test
	public void betweenYearTest2() {
		Date start = DateUtil.parse("2000-02-29");
		Date end = DateUtil.parse("2018-02-28");
		long betweenYear = new DateBetween(start, end).betweenYear(false);
		assertEquals(18, betweenYear);
	}

	@Test
	public void betweenYearTest3() {
		Date start = DateUtil.parse("20170301");
		Date end = DateUtil.parse("2024-02-29 14:56:18");
		long betweenYear = new DateBetween(start, end).betweenYear(false);
		assertEquals(6, betweenYear);
	}

	@Test
	public void betweenMonthTest() {
		Date start = DateUtil.parse("2017-02-01 12:23:46");
		Date end = DateUtil.parse("2018-02-01 12:23:46");
		long betweenMonth = new DateBetween(start, end).betweenMonth(false);
		assertEquals(12, betweenMonth);

		Date start1 = DateUtil.parse("2017-02-01 12:23:46");
		Date end1 = DateUtil.parse("2018-03-01 12:23:46");
		long betweenMonth1 = new DateBetween(start1, end1).betweenMonth(false);
		assertEquals(13, betweenMonth1);

		// 不足
		Date start2 = DateUtil.parse("2017-02-01 12:23:46");
		Date end2 = DateUtil.parse("2018-02-01 11:23:46");
		long betweenMonth2 = new DateBetween(start2, end2).betweenMonth(false);
		assertEquals(11, betweenMonth2);
	}

	@Test
	public void betweenPartialMonthAndYearInReverseTest() {
		final DateBetween between = DateBetween.create(
			DateUtil.parse("2024-03-15"), DateUtil.parse("2024-03-14"), false);
		assertEquals(0, between.betweenMonth(false));
		assertEquals(0, between.betweenYear(false));
	}

	@Test
	public void betweenIncompleteYearInReverseTest() {
		final Date begin = DateUtil.parse("2024-03-14");
		final Date end = DateUtil.parse("2023-03-15");
		final DateBetween between = DateBetween.create(begin, end, false);
		assertEquals(-11, between.betweenMonth(false));
		assertEquals(-12, between.betweenMonth(true));
		assertEquals(0, between.betweenYear(false));
		assertEquals(-1, between.betweenYear(true));
		assertEquals(11, DateBetween.create(begin, end).betweenMonth(false));
	}

	@Test
	public void betweenYearInReverseTest() {
		final DateBetween between = DateBetween.create(
			DateUtil.parse("2024-03-15"), DateUtil.parse("2023-01-14"), false);
		assertEquals(-1, between.betweenYear(false));
		assertEquals(-14, between.betweenMonth(false));

		// 闰年和非闰年的二月最后一天相差整年。
		final DateBetween leap = DateBetween.create(
			DateUtil.parse("2024-02-29"), DateUtil.parse("2023-02-28"), false);
		assertEquals(-1, leap.betweenYear(false));
		assertEquals(-12, leap.betweenMonth(false));
	}

	@Test
	public void formatWithDateUnitTest() {
		final DateTime start = new DateTime(0L);
		final Date end = new Date(3_661_500L);
		final DateBetween between = new DateBetween(start, end);

		assertEquals("1小时1分1秒500毫秒", between.toString());
		assertEquals("1小时1分1秒", between.toString(DateUnit.SECOND, Level.MILLISECOND));
		assertEquals("1小时1分", between.toString(DateUnit.MINUTE, Level.SECOND));
		assertEquals("1小时", start.between(end, DateUnit.HOUR, Level.MINUTE));
	}

	@Test
	public void betweenMinuteTest() {
		Date date1 = DateUtil.parse("2017-03-01 20:33:23");
		Date date2 = DateUtil.parse("2017-03-01 23:33:23");
		String formatBetween = DateUtil.formatBetween(date1, date2, Level.SECOND);
		assertEquals("3小时", formatBetween);
	}

	@Test
	public void betweenWeeksTest(){
		final long betweenWeek = DateUtil.betweenWeek(
				DateUtil.parse("2020-11-21"),
				DateUtil.parse("2020-11-23"), false);

		final long betweenWeek2 = LocalDateTimeUtil.between(
				LocalDateTimeUtil.parse("2020-11-21", "yyy-MM-dd"),
				LocalDateTimeUtil.parse("2020-11-23", "yyy-MM-dd"),
				ChronoUnit.WEEKS);
		assertEquals(betweenWeek, betweenWeek2);
	}

	@Test
	public void issueI97U3JTest(){
		String dateStr1 = "2024-02-29 23:59:59";
		Date sdate = DateUtil.parse(dateStr1);

		String dateStr2 = "2023-03-01 00:00:00";
		Date edate = DateUtil.parse(dateStr2);

		long result = DateUtil.betweenYear(sdate, edate, false);
		assertEquals(0, result);
	}

	@Test
	public void issueIDFVKGTest() {
		Date b = new Date(1609459200000L); // 2021-01-01 00:00:00
		Date e = new Date(1609545600000L); // 2021-01-02 00:00:00
		DateBetween db = new DateBetween(b, e);

		// 修改原始 date
		b.setTime(0L); // 1970-01-01

		// 期望 DateBetween 不受影响，间隔仍为 1 天
		assertEquals(1, db.between(DateUnit.DAY));
	}
}
