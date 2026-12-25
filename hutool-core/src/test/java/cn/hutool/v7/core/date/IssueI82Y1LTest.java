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

package cn.hutool.v7.core.date;

import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class IssueI82Y1LTest {
	@Test
	public void parseTest() {
		final String dt1 = "2023-09-14T05:00:03.648519Z";
		assertEquals("2023-09-14 13:00:03", Objects.requireNonNull(DateUtil.parse(dt1)).toString());
	}

	/**
	 * 'Z'结尾的UTC时间，毫秒部分超出3位（微秒、纳秒）时应截断为毫秒，而不是把整段数字当作毫秒数累加
	 */
	@Test
	public void parseMicrosAndNanosTest() {
		// 2023-09-14T05:00:03.648Z
		final long expected = 1694667603648L;

		// 6位（微秒），如JDK9+的Instant.toString()、PostgreSQL等常见输出
		assertEquals(expected, DateUtil.parse("2023-09-14T05:00:03.648519Z").getTime());
		assertEquals(expected, DateUtil.parse("2023-09-14T05:00:03.648519Z").getTime());
		// 4、5位
		assertEquals(expected, DateUtil.parse("2023-09-14T05:00:03.6485Z").getTime());
		assertEquals(expected, DateUtil.parse("2023-09-14T05:00:03.64851Z").getTime());
		// 9位（纳秒）
		assertEquals(expected, DateUtil.parse("2023-09-14T05:00:03.648519123Z").getTime());
		// 3位保持不变
		assertEquals(expected, DateUtil.parse("2023-09-14T05:00:03.648Z").getTime());

		// 与带时区偏移的格式（issue#2887）行为一致
		assertEquals(DateUtil.parse("2023-09-14T05:00:03.648519+00:00").getTime(),
			DateUtil.parse("2023-09-14T05:00:03.648519Z").getTime());
	}
}
