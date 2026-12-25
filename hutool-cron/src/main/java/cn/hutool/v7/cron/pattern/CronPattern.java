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

import cn.hutool.v7.core.collection.CollUtil;
import cn.hutool.v7.core.date.CalendarUtil;
import cn.hutool.v7.cron.pattern.matcher.PatternMatcher;
import cn.hutool.v7.cron.pattern.parser.PatternParser;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 定时任务表达式<br>
 * 表达式类似于Linux的crontab表达式，表达式使用空格分成5个部分，按顺序依次为：
 * <ol>
 * <li><strong>分</strong> ：范围：0~59</li>
 * <li><strong>时</strong> ：范围：0~23</li>
 * <li><strong>日</strong> ：范围：1~31，<strong>"L"</strong> 表示月的最后一天</li>
 * <li><strong>月</strong> ：范围：1~12，同时支持不区分大小写的别名："jan","feb", "mar", "apr", "may","jun", "jul", "aug", "sep","oct", "nov", "dec"</li>
 * <li><strong>周</strong> ：范围：0 (Sunday)~6(Saturday)，7也可以表示周日，同时支持不区分大小写的别名："sun","mon", "tue", "wed", "thu","fri", "sat"，<strong>"L"</strong> 表示周六</li>
 * </ol>
 * <p>
 * 为了兼容Quartz表达式，同时支持6位和7位表达式，其中：<br>
 *
 * <pre>
 * 当为6位时，第一位表示<strong>秒</strong> ，范围0~59，但是第一位不做匹配
 * 当为7位时，最后一位表示<strong>年</strong> ，范围1970~2099，但是第7位不做解析，也不做匹配
 * </pre>
 * <p>
 * 当定时任务运行到的时间匹配这些表达式后，任务被启动。<br>
 * 注意：
 *
 * <pre>
 * 当isMatchSecond为{@code true}时才会匹配秒部分
 * 默认都是关闭的
 * </pre>
 * <p>
 * 对于每一个子表达式，同样支持以下形式：
 * <ul>
 * <li><strong>*</strong> ：表示匹配这个位置所有的时间</li>
 * <li><strong>?</strong> ：表示匹配这个位置任意的时间（与"*"作用一致）</li>
 * <li><strong>*&#47;2</strong> ：表示间隔时间，例如在分上，表示每两分钟，同样*可以使用数字列表代替，逗号分隔</li>
 * <li><strong>2-8</strong> ：表示连续区间，例如在分上，表示2,3,4,5,6,7,8分</li>
 * <li><strong>2,3,5,8</strong> ：表示列表</li>
 * <li><strong>cronA | cronB</strong> ：表示多个定时表达式</li>
 * </ul>
 * 注意：在每一个子表达式中优先级：
 *
 * <pre>
 * 间隔（/） &gt; 区间（-） &gt; 列表（,）
 * </pre>
 * <p>
 * 例如 2,3,6/3中，由于“/”优先级高，因此相当于2,3,(6/3)，结果与 2,3,6等价<br>
 * <br>
 * <p>
 * 一些例子：
 * <ul>
 * <li><strong>5 * * * *</strong> ：每个点钟的5分执行，00:05,01:05……</li>
 * <li><strong>* * * * *</strong> ：每分钟执行</li>
 * <li><strong>*&#47;2 * * * *</strong> ：每两分钟执行</li>
 * <li><strong>* 12 * * *</strong> ：12点的每分钟执行</li>
 * <li><strong>59 11 * * 1,2</strong> ：每周一和周二的11:59执行</li>
 * <li><strong>3-18&#47;5 * * * *</strong> ：3~18分，每5分钟执行一次，即0:03, 0:08, 0:13, 0:18, 1:03, 1:08……</li>
 * </ul>
 *
 * @author Looly
 */
public class CronPattern {

	private final String pattern;
	private final List<PatternMatcher> matchers;

	/**
	 * 解析表达式为 CronPattern
	 *
	 * @param pattern 表达式
	 * @return CronPattern
	 * @since 5.8.0
	 */
	public static CronPattern of(final String pattern) {
		return new CronPattern(pattern);
	}

	/**
	 * 构造
	 *
	 * @param pattern 表达式
	 */
	public CronPattern(final String pattern) {
		this.pattern = pattern;
		this.matchers = PatternParser.parse(pattern);
	}

	// region ----- match

	/**
	 * 给定时间是否匹配定时任务表达式
	 *
	 * @param millis        时间毫秒数
	 * @param isMatchSecond 是否匹配秒
	 * @return 如果匹配返回 {@code true}, 否则返回 {@code false}
	 */
	public boolean match(final long millis, final boolean isMatchSecond) {
		return match(TimeZone.getDefault(), millis, isMatchSecond);
	}

	/**
	 * 给定时间是否匹配定时任务表达式
	 *
	 * @param timezone      时区 {@link TimeZone}
	 * @param millis        时间毫秒数
	 * @param isMatchSecond 是否匹配秒
	 * @return 如果匹配返回 {@code true}, 否则返回 {@code false}
	 */
	public boolean match(final TimeZone timezone, final long millis, final boolean isMatchSecond) {
		final GregorianCalendar calendar = new GregorianCalendar(timezone);
		calendar.setTimeInMillis(millis);
		return match(calendar, isMatchSecond);
	}

	/**
	 * 给定时间是否匹配定时任务表达式
	 *
	 * @param calendar      时间
	 * @param isMatchSecond 是否匹配秒
	 * @return 如果匹配返回 {@code true}, 否则返回 {@code false}
	 */
	public boolean match(final Calendar calendar, final boolean isMatchSecond) {
		return match(PatternUtil.getFields(calendar, isMatchSecond));
	}

	/**
	 * 给定时间是否匹配定时任务表达式
	 *
	 * @param dateTime      时间
	 * @param isMatchSecond 是否匹配秒
	 * @return 如果匹配返回 {@code true}, 否则返回 {@code false}
	 * @since 5.8.0
	 */
	public boolean match(final LocalDateTime dateTime, final boolean isMatchSecond) {
		return match(PatternUtil.getFields(dateTime, isMatchSecond));
	}
	// endregion

	// region ----- nextMatch

	/**
	 * 从当前时间开始，返回匹配到的下一个时间，如果当前时间匹配，直接返回
	 *
	 * @return 匹配到的下一个时间时间戳
	 * @since 7.0.0
	 */
	public long nextMatchFromNow() {
		return nextMatch(Calendar.getInstance()).getTimeInMillis();
	}

	/**
	 * 返回匹配到的下一个时间
	 *
	 * @param calendar 时间
	 * @return 匹配到的下一个时间，如果没有下一个匹配的时间，返回{@code null}
	 */
	public Calendar nextMatchAfter(Calendar calendar) {
		// issue#I9FQUA，当提供的时间已经匹配表达式时，增加1秒以匹配下一个时间
		if (match(calendar, true)) {
			final Calendar newCalendar = Calendar.getInstance(calendar.getTimeZone());
			newCalendar.setTimeInMillis(calendar.getTimeInMillis() + 1000);
			calendar = newCalendar;
		}

		return nextMatch(calendar);
	}

	/**
	 * 从指定时间戳开始，返回匹配到的下一个时间，如果当前时间匹配，直接返回
	 *
	 * @param millis 时间戳
	 * @return 匹配到的下一个时间时间戳
	 * @since 7.0.0
	 */
	public long nextMatch(final long millis) {
		return nextMatch(CalendarUtil.calendar(millis)).getTimeInMillis();
	}

	/**
	 * 返回匹配到的下一个时间，如果给定时间匹配，直接返回
	 *
	 * @param calendar 时间
	 * @return 匹配到的下一个时间，如果没有匹配的时间（如2月31日，或指定的年份已过），返回{@code null}
	 */
	public Calendar nextMatch(final Calendar calendar) {
		// 用“|”组合的多个表达式，分别查找后取最早的时间
		final List<Calendar> nextMatches = new ArrayList<>(matchers.size());
		for (final PatternMatcher matcher : matchers) {
			final Calendar next = nextMatch(matcher, calendar);
			if (null != next) {
				nextMatches.add(next);
			}
		}
		return CollUtil.min(nextMatches);
	}
	// endregion

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final CronPattern that = (CronPattern) o;
		return Objects.equals(pattern, that.pattern);
	}

	@Override
	public int hashCode() {
		return Objects.hash(pattern);
	}

	@Override
	public String toString() {
		return this.pattern;
	}

	/**
	 * 给定时间是否匹配定时任务表达式
	 *
	 * @param fields 时间字段值，{second, minute, hour, dayOfMonth, monthBase1, dayOfWeekBase0, year}
	 * @return 如果匹配返回 {@code true}, 否则返回 {@code false}
	 */
	private boolean match(final int[] fields) {
		for (final PatternMatcher matcher : matchers) {
			if (matcher.match(fields)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 获取单个表达式匹配到的下一个时间，如果给定时间匹配，直接返回
	 *
	 * @param matcher  单个表达式的匹配器
	 * @param calendar 时间
	 * @return {@link Calendar}，毫秒数为0，如果没有匹配的时间，返回{@code null}
	 */
	private static Calendar nextMatch(final PatternMatcher matcher, final Calendar calendar) {
		// 间隔最久的情况为2月29日且指定了周几，跨越非闰年的世纪年时最长间隔40年
		final int maxYear = Math.max(calendar.get(Calendar.YEAR) + 40, Part.YEAR.getMax());

		Calendar next = matcher.nextMatchAfter(PatternUtil.getFields(calendar, true), calendar.getTimeZone());
		while (null != next && !matcher.match(PatternUtil.getFields(next, true))) {
			if (next.get(Calendar.YEAR) > maxYear) {
				// 日期不存在，如2月31日
				return null;
			}
			// 周几不匹配，或当月没有这一天，从第二天开始继续查找
			next.set(Calendar.DAY_OF_MONTH, next.get(Calendar.DAY_OF_MONTH) + 1);
			next = CalendarUtil.beginOfDay(next);
			next = matcher.nextMatchAfter(PatternUtil.getFields(next, true), next.getTimeZone());
		}
		return next;
	}
}
