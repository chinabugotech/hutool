package cn.hutool.core.date;

import cn.hutool.core.date.format.FastDateFormat;
import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

public class FastDateFormatTest {
	private static final TimeZone timezone = TimeZone.getTimeZone("Etc/Utc");

	private static FastDateFormat getHutoolInstance(String pattern) {
		return FastDateFormat.getInstance(pattern, timezone);
	}

	@Test
	public void yearTest() {
		Date date = DateUtil.date(0L);

		assertEquals(
			"1970-01-01 00:00:00",
			getHutoolInstance("yyyy-MM-dd HH:mm:ss").format(date)
		);

		assertEquals(
			"1970-01-01 00:00:00",
			getHutoolInstance("YYYY-MM-dd HH:mm:ss").format(date)
		);

		assertEquals(
			"1970",
			getHutoolInstance("YYYY").format(date)
		);

		assertEquals(
			"70",
			getHutoolInstance("yy").format(date)
		);
	}

	@SuppressWarnings("SuspiciousDateFormat")
	@Test
	public void weekYearTest() {
		Date date = DateUtil.date(0L);

		assertEquals(
			"70",
			new SimpleDateFormat("YY").format(date)
		);

		assertEquals(
			"70",
			getHutoolInstance("YY").format(date)
		);
	}

	@Test
	public void parseTimeZoneNameTest() {
		final FastDateFormat format = FastDateFormat.getInstance(
			DatePattern.JDK_DATETIME_PATTERN, TimeZone.getTimeZone("Asia/Shanghai"), Locale.US);

		assertEquals("2009-09-16T11:26:23Z", parse(format, "Wed Sep 16 11:26:23 UTC 2009"));
		assertEquals("2009-01-16T16:26:23Z", parse(format, "Fri Jan 16 11:26:23 EST 2009"));
		assertEquals("2009-09-16T15:26:23Z", parse(format, "Wed Sep 16 11:26:23 EDT 2009"));
		assertEquals("2009-09-16T02:26:23Z", parse(format, "Wed Sep 16 11:26:23 JST 2009"));
	}

	@Test
	public void parseAmbiguousTimeZoneNameTest() {
		// CST既是中国标准时间，也是北美中部标准时间，以解析器的时区为准
		final String dateStr = "Fri Jan 16 11:26:23 CST 2009";
		final String[][] data = {
			{"Asia/Shanghai", "2009-01-16T03:26:23Z"},
			{"GMT+08:00", "2009-01-16T03:26:23Z"},
			{"America/Chicago", "2009-01-16T17:26:23Z"},
		};
		for (final String[] item : data) {
			final FastDateFormat format = FastDateFormat.getInstance(
				DatePattern.JDK_DATETIME_PATTERN, TimeZone.getTimeZone(item[0]), Locale.US);
			assertEquals(item[1], parse(format, dateStr), item[0]);
		}
	}

	private static String parse(final FastDateFormat format, final String dateStr) {
		try {
			return format.parse(dateStr).toInstant().toString();
		} catch (final ParseException e) {
			throw new IllegalArgumentException(e);
		}
	}
}
