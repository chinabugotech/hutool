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

package cn.hutool.v7.core.lang.range;

import cn.hutool.v7.core.date.DateField;
import cn.hutool.v7.core.date.DateRange;
import cn.hutool.v7.core.date.DateTime;
import cn.hutool.v7.core.date.DateUtil;
import cn.hutool.v7.core.text.StrUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Range} 单元测试
 *
 * @author Looly
 */
public class RangeTest {

	@Test
	@DisplayName("测试不包含起始元素的迭代")
	void testIteratorWithoutIncludeStart() {
		final Range<Integer> range = new Range<>(1, 5, (current, end, index) -> current + 1, false, true);
		final List<Integer> elements = new ArrayList<>();
		for (final Integer i : range) {
			elements.add(i);
		}

		assertEquals(List.of(2, 3, 4, 5), elements);
	}

	@Test
	public void dateRangeTest() {
		final DateTime start = DateUtil.parse("2017-01-01");
		final DateTime end = DateUtil.parse("2017-01-02");

		final Range<DateTime> range = new Range<>(start, end, (current, end1, index) -> {
			if (current.isAfterOrEquals(end1)) {
				return null;
			}
			return current.offsetNew(DateField.DAY_OF_YEAR, 1);
		});

		final Iterator<DateTime> iterator = range.iterator();
		Assertions.assertTrue(iterator.hasNext());
		assertEquals(DateUtil.parse("2017-01-01"), iterator.next());
		Assertions.assertTrue(iterator.hasNext());
		assertEquals(DateUtil.parse("2017-01-02"), iterator.next());
		assertFalse(iterator.hasNext());
	}

	@Test
	public void dateRangeFuncTest() {
		final Date start = DateUtil.parse("2021-01-01");
		final Date end = DateUtil.parse("2021-01-03");

		final List<Integer> dayOfMonthList = DateUtil.rangeFunc(start, end, DateField.DAY_OF_YEAR, a -> DateTime.of(a).dayOfMonth());
		Assertions.assertArrayEquals(new Integer[]{1, 2, 3}, dayOfMonthList.toArray(new Integer[]{}));

		final List<Integer> dayOfMonthList2 = DateUtil.rangeFunc(null, null, DateField.DAY_OF_YEAR, a -> DateTime.of(a).dayOfMonth());
		Assertions.assertArrayEquals(new Integer[]{}, dayOfMonthList2.toArray(new Integer[]{}));
	}

	@Test
	public void dateRangeConsumeTest() {
		final Date start = DateUtil.parse("2021-01-01");
		final Date end = DateUtil.parse("2021-01-03");

		final StringBuilder sb = new StringBuilder();
		DateUtil.rangeConsume(start, end, DateField.DAY_OF_YEAR, a -> sb.append(DateTime.of(a).dayOfMonth()).append("#"));
		assertEquals("1#2#3#", sb.toString());

		final StringBuilder sb2 = new StringBuilder();
		DateUtil.rangeConsume(null, null, DateField.DAY_OF_YEAR, a -> sb2.append(DateTime.of(a).dayOfMonth()).append("#"));
		assertEquals(StrUtil.EMPTY, sb2.toString());
	}

	@Test
	public void dateRangeTest2() {
		final Date start = DateUtil.parse("2021-01-31");
		final Date end = DateUtil.parse("2021-03-31");

		final DateRange range = DateUtil.range(start, end, DateField.MONTH);
		final Iterator<DateTime> iterator = range.iterator();
		Assertions.assertTrue(iterator.hasNext());
		assertEquals(DateUtil.parse("2021-01-31"), iterator.next());
		Assertions.assertTrue(iterator.hasNext());
		assertEquals(DateUtil.parse("2021-02-28"), iterator.next());
		Assertions.assertTrue(iterator.hasNext());
		assertEquals(DateUtil.parse("2021-03-31"), iterator.next());
		assertFalse(iterator.hasNext());
	}

	@Test
	public void intRangeTest() {
		final Range<Integer> range = new Range<>(1, 1, (current, end, index) -> current >= end ? null : current + 10);
		final Iterator<Integer> iterator = range.iterator();

		Assertions.assertTrue(iterator.hasNext());
		assertEquals(Integer.valueOf(1), iterator.next());
		assertFalse(iterator.hasNext());
	}

	@Test
	public void rangeByStepTest() {
		final Date start = DateUtil.parse("2017-01-01");
		final Date end = DateUtil.parse("2017-01-03");

		// 测试包含开始和结束情况下步进为1的情况
		DateRange range = DateUtil.range(start, end, DateField.DAY_OF_YEAR);
		Iterator<DateTime> iterator = range.iterator();
		assertEquals(iterator.next(), DateUtil.parse("2017-01-01"));
		assertEquals(iterator.next(), DateUtil.parse("2017-01-02"));
		assertEquals(iterator.next(), DateUtil.parse("2017-01-03"));
		try {
			iterator.next();
			Assertions.fail("已超过边界，下一个元素不应该存在！");
		} catch (final NoSuchElementException ignored) {
		}

		// 测试多步进的情况
		range = new DateRange(start, end, DateField.DAY_OF_YEAR, 2);
		iterator = range.iterator();
		assertEquals(DateUtil.parse("2017-01-01"), iterator.next());
		assertEquals(DateUtil.parse("2017-01-03"), iterator.next());
	}

	@Test
	public void rangeDayOfYearTest() {
		final Date start = DateUtil.parse("2017-01-01");
		final Date end = DateUtil.parse("2017-01-05");

		// 测试不包含开始结束时间的情况
		final DateRange range = new DateRange(start, end, DateField.DAY_OF_YEAR, 1, false, false);
		final Iterator<DateTime> iterator = range.iterator();
		assertEquals(DateUtil.parse("2017-01-02"), iterator.next());
		assertEquals(DateUtil.parse("2017-01-03"), iterator.next());
		assertEquals(DateUtil.parse("2017-01-04"), iterator.next());
		try {
			iterator.next();
			Assertions.fail("不包含结束时间情况下，下一个元素不应该存在！");
		} catch (final NoSuchElementException ignored) {
		}
	}

	@Test
	public void rangeToListTest() {
		final Date start = DateUtil.parse("2017-01-01");
		final Date end = DateUtil.parse("2017-01-31");

		final List<DateTime> rangeToList = DateUtil.rangeToList(start, end, DateField.DAY_OF_YEAR);
		assertEquals(DateUtil.parse("2017-01-01"), rangeToList.get(0));
		assertEquals(DateUtil.parse("2017-01-02"), rangeToList.get(1));
	}


	@Test
	public void rangeContains() {
		// 开始区间
		final Date start = DateUtil.parse("2017-01-01");
		final Date end = DateUtil.parse("2017-01-31");
		final DateRange startRange = DateUtil.range(start, end, DateField.DAY_OF_YEAR);
		// 结束区间
		final Date start1 = DateUtil.parse("2017-01-31");
		final Date end1 = DateUtil.parse("2017-02-02");
		final DateRange endRange = DateUtil.range(start1, end1, DateField.DAY_OF_YEAR);
		// 交集
		final List<DateTime> dateTimes = DateUtil.rangeContains(startRange, endRange);
		assertEquals(1, dateTimes.size());
		assertEquals(DateUtil.parse("2017-01-31"), dateTimes.get(0));
	}

	@Test
	public void rangeNotContains() {
		// 开始区间
		final Date start = DateUtil.parse("2017-01-01");
		final Date end = DateUtil.parse("2017-01-30");
		final DateRange startRange = DateUtil.range(start, end, DateField.DAY_OF_YEAR);
		// 结束区间
		final Date start1 = DateUtil.parse("2017-01-01");
		final Date end1 = DateUtil.parse("2017-01-31");
		final DateRange endRange = DateUtil.range(start1, end1, DateField.DAY_OF_YEAR);
		// 差集
		final List<DateTime> dateTimes1 = DateUtil.rangeNotContains(startRange, endRange);

		assertEquals(1, dateTimes1.size());
		assertEquals(DateUtil.parse("2017-01-31"), dateTimes1.get(0));
	}

	@Test
	public void sameStartAndEndWithExcludedEndTest() {
		final Range<Integer> range = new Range<>(1, 1, (current, end, index) -> null, true, false);
		assertFalse(range.iterator().hasNext());
		assertThrows(NoSuchElementException.class, range.iterator()::next);
	}

	@Test
	public void sameDateRangeWithExcludedEndTest() {
		final DateTime start = DateUtil.parse("2021-01-01");
		final DateRange range = new DateRange(start, start, DateField.DAY_OF_YEAR, 1, true, false);
		assertFalse(range.iterator().hasNext());
		assertThrows(NoSuchElementException.class, range.iterator()::next);
	}

}
