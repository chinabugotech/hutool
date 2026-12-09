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
	public void equivalentPreReleaseAndBuildTokensHaveEqualHashes() {
		final Version compact = Version.of("1-rc+2");
		final Version padded = Version.of("1.0-rc.0+02.0");
		assertEquals(compact, padded);
		assertEquals(compact.hashCode(), padded.hashCode());
	}
}
