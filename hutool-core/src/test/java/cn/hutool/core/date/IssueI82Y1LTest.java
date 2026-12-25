package cn.hutool.core.date;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class IssueI82Y1LTest {
	@Test
	public void parseTest() {
		final String dt1 = "2023-09-14T05:00:03.648519Z";
		assertEquals("2023-09-14 05:00:03", DateUtil.parse(dt1).toString());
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
		assertEquals(expected, DateUtil.parseISO8601("2023-09-14T05:00:03.648519Z").getTime());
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
