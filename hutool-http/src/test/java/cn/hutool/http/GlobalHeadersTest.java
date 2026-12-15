package cn.hutool.http;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

public class GlobalHeadersTest {
	private static final String ALLOW_RESTRICTED_HEADERS = "sun.net.http.allowRestrictedHeaders";

	@Test
	public void putDefaultShouldNotEnableRestrictedHeadersTest() {
		final String previousValue = System.getProperty(ALLOW_RESTRICTED_HEADERS);
		try {
			System.clearProperty(ALLOW_RESTRICTED_HEADERS);
			GlobalHeaders.INSTANCE.putDefault(false);
			assertNull(System.getProperty(ALLOW_RESTRICTED_HEADERS));
		} finally {
			if (null == previousValue) {
				System.clearProperty(ALLOW_RESTRICTED_HEADERS);
			} else {
				System.setProperty(ALLOW_RESTRICTED_HEADERS, previousValue);
			}
		}
	}
}
