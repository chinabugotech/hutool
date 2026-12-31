package cn.hutool.core.lang;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class VersionTest {

	@Test
	public void equivalentVersionsWorkAsHashKeys() {
		final Set<Version> versions = new HashSet<>();
		versions.add(Version.of("1.12"));

		assertTrue(versions.contains(Version.of("1.12.0")));
		assertFalse(versions.add(Version.of("01.12.0.0")));
		assertTrue(versions.add(Version.of("1.12.1")));
	}

	@Test
	public void numericSegmentBeyondIntRangeComparesByValue() {
		assertTrue(Version.of("1.3000000000").compareTo(Version.of("1.2")) > 0);
		assertTrue(Version.of("1.4294967296").compareTo(Version.of("1.0")) > 0);
		assertTrue(Version.of("1.2147483648").compareTo(Version.of("1.2147483647")) > 0);
		assertTrue(Version.of("1.99999999999999999999").compareTo(Version.of("1.2")) > 0);
		assertEquals(Version.of("1.3000000000"), Version.of("01.3000000000.0"));
		assertEquals(Version.of("1.3000000000").hashCode(), Version.of("01.3000000000.0").hashCode());
	}

	@Test
	public void equivalentPreReleaseAndBuildTokensHaveEqualHashes() {
		final Version compact = Version.of("1-rc+2");
		final Version padded = Version.of("1.0-rc.0+02.0");
		assertEquals(compact, padded);
		assertEquals(compact.hashCode(), padded.hashCode());
	}
}
