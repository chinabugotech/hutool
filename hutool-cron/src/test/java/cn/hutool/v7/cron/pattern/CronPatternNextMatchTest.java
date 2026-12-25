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

package cn.hutool.v7.cron.pattern;

import cn.hutool.v7.core.date.DateField;
import cn.hutool.v7.core.date.DateTime;
import cn.hutool.v7.core.date.DateUtil;
import org.junit.jupiter.api.Test;

import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.*;

public class CronPatternNextMatchTest {

	@Test
	public void nextMatchAllAfterTest() {
		// 匹配所有，返回下一秒的时间
		CronPattern pattern = new CronPattern("* * * * * * *");
		DateTime date = DateUtil.truncate(DateUtil.now(), DateField.SECOND);
		Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
		assertEquals(date.getTime() + 1000, DateUtil.date(calendar).getTime());

		// 匹配所有分，返回下一分钟
		pattern = new CronPattern("0 * * * * * *");
		date = DateUtil.parse("2022-04-08 07:44:16");
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(date.toCalendar());
		assertEquals(DateUtil.parse("2022-04-08 07:45:00"), DateUtil.date(calendar));

		// 匹配所有时，返回下一小时
		pattern = new CronPattern("0 0 * * * * *");
		date = DateUtil.parse("2022-04-08 07:44:16");
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(date.toCalendar());
		assertEquals(DateUtil.parse("2022-04-08 08:00:00"), DateUtil.date(calendar));

		// 匹配所有天，返回明日
		pattern = new CronPattern("0 0 0 * * * *");
		date = DateUtil.parse("2022-04-08 07:44:16");
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(date.toCalendar());
		assertEquals(DateUtil.parse("2022-04-09 00:00:00"), DateUtil.date(calendar));

		// 匹配所有月，返回下一月
		pattern = new CronPattern("0 0 0 1 * * *");
		date = DateUtil.parse("2022-04-08 07:44:16");
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(date.toCalendar());
		assertEquals(DateUtil.parse("2022-05-01 00:00:00"), DateUtil.date(calendar));
	}

	@Test
	public void nextMatchAfterTest(){
		final CronPattern pattern = new CronPattern("23 12 * 12 * * *");

		// 时间正常递增
		//noinspection ConstantConditions
		Calendar calendar = pattern.nextMatchAfter(
				DateUtil.parse("2022-04-12 09:12:12").toCalendar());

		assertTrue(pattern.match(calendar, true));
		assertEquals("2022-04-12 09:12:23", DateUtil.date(calendar).toString());

		// 秒超出规定值的最大值，分+1，秒取最小值
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(
				DateUtil.parse("2022-04-12 09:09:24").toCalendar());
		assertTrue(pattern.match(calendar, true));
		assertEquals("2022-04-12 09:12:23", DateUtil.date(calendar).toString());

		// 秒超出规定值的最大值，分不变，小时+1，秒和分使用最小值
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(
				DateUtil.parse("2022-04-12 09:12:24").toCalendar());
		assertTrue(pattern.match(calendar, true));
		assertEquals("2022-04-12 10:12:23", DateUtil.date(calendar).toString());

		// 天超出规定值的最大值，月+1，天、时、分、秒取最小值
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(
				DateUtil.parse("2022-04-13 09:12:24").toCalendar());
		assertTrue(pattern.match(calendar, true));
		assertEquals("2022-05-12 00:12:23", DateUtil.date(calendar).toString());

		// 跨年
		//noinspection ConstantConditions
		calendar = pattern.nextMatchAfter(
				DateUtil.parse("2021-12-22 00:00:00").toCalendar());
		assertTrue(pattern.match(calendar, true));
		assertEquals("2022-01-12 00:12:23", DateUtil.date(calendar).toString());
	}

	@Test
	public void nextMatchAfterTest2(){
		final CronPattern pattern = new CronPattern("23 12 * 12 * * *");

		// 秒超出规定值的最大值，分不变，小时+1，秒和分使用最小值
		//noinspection ConstantConditions
		final Calendar calendar = pattern.nextMatchAfter(
			DateUtil.parse("2022-04-12 09:12:24").toCalendar());
		assertTrue(pattern.match(calendar, true));
		assertEquals("2022-04-12 10:12:23", DateUtil.date(calendar).toString());
	}

	@Test
	public void nextMatchAfterByWeekTest(){
		final CronPattern pattern = new CronPattern("1 1 1 * * Sat *");
		// 周日，下个周六在4月9日
		final DateTime time = DateUtil.parse("2022-04-03");
		assert time != null;
		final Calendar calendar = pattern.nextMatchAfter(time.toCalendar());
		assertEquals("2022-04-09 01:01:01", DateUtil.date(calendar).toString());
	}

	@Test
	public void testLastDayOfMonthForEveryMonth1() {
		DateTime date = DateUtil.parse("2023-01-08 07:44:16");
		DateTime result = DateUtil.parse("2023-01-31 03:02:01");
		// 匹配所有月，生成每个月的最后一天
		final CronPattern pattern = new CronPattern("1 2 3 L * ?");
		for (int i = 0; i < 30; i++) {
			//noinspection ConstantConditions
			final Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
			date = DateUtil.date(calendar);
			assertEquals(date, result);
			// 加一秒
			date = date.offset(DateField.SECOND, 1);

			// 移动到下一个月的最后一天
			result = result.offset(DateField.DAY_OF_MONTH, 1);
			final int lastDayOfMonth = DateUtil.getLastDayOfMonth(result);
			result.setField(DateField.DAY_OF_MONTH, lastDayOfMonth);
		}
	}

	@Test
	public void testLastDayOfMonthForEveryMonth2() {
		DateTime date = DateUtil.parse("2023-03-08 07:44:16");
		DateTime result = DateUtil.parse("2023-03-31 03:02:01");
		// 匹配所有月，生成每个月的最后一天
		final CronPattern pattern = new CronPattern("1 2 3 L * ?");
		for (int i = 0; i < 30; i++) {
			//noinspection ConstantConditions
			final Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
			date = DateUtil.date(calendar);
			assertEquals(date, result);
			// 加一秒
			date = date.offset(DateField.SECOND, 1);

			// 移动到下一个月的最后一天
			result = result.offset(DateField.DAY_OF_MONTH, 1);
			final int lastDayOfMonth = DateUtil.getLastDayOfMonth(result);
			result.setField(DateField.DAY_OF_MONTH, lastDayOfMonth);
		}
	}

	@Test
	public void testLastDayOfMonthForEveryYear1() {
		DateTime date = DateUtil.parse("2023-01-08 07:44:16");
		DateTime result = DateUtil.parse("2023-02-28 03:02:01");
		// 匹配每一年2月的最后一天
		final CronPattern pattern = new CronPattern("1 2 3 L 2 ?");
		for (int i = 0; i < 10; i++) {
			//noinspection ConstantConditions
			final Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
			date = DateUtil.date(calendar);
			assertEquals(date, result);
			// 加一秒
			date = date.offset(DateField.SECOND, 1);

			// 移动到下一年的最后一天
			result = result.offset(DateField.YEAR, 1);
			final int lastDayOfMonth = DateUtil.getLastDayOfMonth(result);
			result.setField(DateField.DAY_OF_MONTH, lastDayOfMonth);
		}
	}

	@Test
	public void testLastDayOfMonthForEveryYear2() {
		DateTime date = DateUtil.parse("2022-03-08 07:44:16");
		DateTime result = DateUtil.parse("2023-02-28 03:02:01");
		// 匹配每一年2月的最后一天
		final CronPattern pattern = new CronPattern("1 2 3 L 2 ?");
		for (int i = 0; i < 30; i++) {
			//noinspection ConstantConditions
			final Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
			date = DateUtil.date(calendar);
			assertEquals(date, result);
			// 加一秒
			date = date.offset(DateField.SECOND, 1);

			// 移动到下一年的最后一天
			result = result.offset(DateField.YEAR, 1);
			final int lastDayOfMonth = DateUtil.getLastDayOfMonth(result);
			result.setField(DateField.DAY_OF_MONTH, lastDayOfMonth);
		}
	}

	@Test
	public void testLastDayOfMonthForEveryYear3() {
		final DateTime date = DateUtil.parse("2022-03-08 07:44:16");
		final DateTime result = DateUtil.parse("2023-02-28 03:02:01");
		// 匹配每一年2月的最后一天
		final CronPattern pattern = new CronPattern("1 2 3 L 2 ?");
		final Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
		assertEquals(DateUtil.date( calendar), result);
	}

	@Test
	public void testEveryHour() {
		DateTime date = DateUtil.parse("2022-02-28 07:44:16");
		DateTime result = DateUtil.parse("2022-02-28 08:02:01");
		// 匹配每一年2月的最后一天
		final CronPattern pattern = new CronPattern("1 2 */1 * * ?");
		for (int i = 0; i < 30; i++) {
			//noinspection ConstantConditions
			final Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
			date = DateUtil.date(calendar);
			assertEquals(date, result);
			// 加一秒
			date = date.offset(DateField.SECOND, 1);

			// 移动到下一个小时
			result = result.offset(DateField.HOUR_OF_DAY, 1);
		}
	}

	@Test
	public void testLastDayOfMonthForEveryHour() {
		DateTime date = DateUtil.parse("2023-01-28 07:44:16");
		DateTime result = DateUtil.parse("2023-01-31 00:00:00");
		// 匹配每一年2月的最后一天
		final CronPattern pattern = new CronPattern("0 0 */1 L * ?");
		for (int i = 0; i < 400; i++) {
			//noinspection ConstantConditions
			final Calendar calendar = pattern.nextMatchAfter(date.toCalendar());
			date = DateUtil.date(calendar);
			assertEquals(date, result);
			// 加一秒
			date = date.offset(DateField.SECOND, 1);

			// 移动到下一个小时
			final DateTime t = result.setMutable(false).offset(DateField.HOUR_OF_DAY, 1);
			if (t.dayOfMonth() != result.dayOfMonth()) {
				// 移动到下个月最后一天的开始
				result = result.offset(DateField.DAY_OF_MONTH, 1);
				final int lastDayOfMonth = DateUtil.getLastDayOfMonth(result);
				result = result.setField(DateField.DAY_OF_MONTH, lastDayOfMonth);
				result = DateUtil.beginOfDay(result);
			} else {
				result = t;
			}
		}
	}

	@Test
	public void nextMatchAfterWithUnorderedYearsTest() {
		// https://github.com/chinabugotech/hutool/pull/4357
		// 年份列表未按升序书写时，应返回最近的匹配年份，而非书写顺序中第一个满足条件的年份
		final DateTime date = DateUtil.parse("2026-06-01 00:00:00");

		CronPattern pattern = new CronPattern("0 0 0 1 1 ? 2030,2027");
		assertEquals(DateUtil.parse("2027-01-01 00:00:00"), DateUtil.date(pattern.nextMatchAfter(date.toCalendar())));
		assertEquals(DateUtil.parse("2027-01-01 00:00:00"), CronPatternUtil.nextDateAfter(pattern, date));

		pattern = new CronPattern("0 0 0 1 1 ? 2029-2031,2027");
		assertEquals(DateUtil.parse("2027-01-01 00:00:00"), DateUtil.date(pattern.nextMatchAfter(date.toCalendar())));

		// 当年已无匹配时间，跳到下一个匹配年份
		pattern = new CronPattern("0 0 0 1 1 ? 2031,2026,2028");
		assertEquals(DateUtil.parse("2028-01-01 00:00:00"), DateUtil.date(pattern.nextMatchAfter(date.toCalendar())));
	}

	@Test
	public void nextMatchAfterWithMultiplePatternsTest() {
		// 多个表达式时，应返回最早的匹配时间，与书写顺序无关
		final DateTime date = DateUtil.parse("2024-01-01 08:00:00");
		final DateTime expected = DateUtil.parse("2024-01-01 09:00:00");
		assertEquals(expected, CronPatternUtil.nextDateAfter(new CronPattern("0 0 9 * * ?|0 0 18 * * ?"), date));
		assertEquals(expected, CronPatternUtil.nextDateAfter(new CronPattern("0 0 18 * * ?|0 0 9 * * ?"), date));

		// 2024-01-01为周一，周六10点的表达式当天不匹配，不影响另一个表达式当天14点的时间
		final DateTime expected14 = DateUtil.parse("2024-01-01 14:00:00");
		assertEquals(expected14, CronPatternUtil.nextDateAfter(new CronPattern("0 0 10 * * 6|0 0 14 * * ?"), date));
		assertEquals(expected14, CronPatternUtil.nextDateAfter(new CronPattern("0 0 14 * * ?|0 0 10 * * 6"), date));

		// 其中一个表达式的年份已过，不影响其它表达式
		assertEquals(expected, CronPatternUtil.nextDateAfter(new CronPattern("0 0 0 1 1 ? 2020|0 0 9 * * ?"), date));
	}

	@Test
	public void nextMatchAfterWithoutMatchTest() {
		final DateTime date = DateUtil.parse("2024-01-01 08:00:00");
		// 不存在的日期
		assertNull(CronPatternUtil.nextDateAfter(new CronPattern("0 0 0 31 2 ?"), date));
		assertNull(CronPatternUtil.nextDateAfter(new CronPattern("0 0 0 31 4,6,9,11 ?"), date));
		// 年份已过
		assertNull(CronPatternUtil.nextDateAfter(new CronPattern("0 0 0 1 1 ? 2020"), date));
		assertNull(CronPatternUtil.nextDateAfter(new CronPattern("0 0 0 1 1 ? 2024"), date));
	}

	@Test
	public void nextMatchAfterWithLongIntervalTest() {
		// 2月29日且为周一，2100年不是闰年，间隔40年
		assertEquals(DateUtil.parse("2112-02-29 00:00:00"),
			CronPatternUtil.nextDateAfter(new CronPattern("0 0 0 29 2 1"), DateUtil.parse("2072-03-01 00:00:00")));
		// 指定较远的年份
		assertEquals(DateUtil.parse("2099-01-01 00:00:00"),
			CronPatternUtil.nextDateAfter(new CronPattern("0 0 0 1 1 ? 2099"), DateUtil.parse("2024-01-01 00:00:00")));
	}
}
