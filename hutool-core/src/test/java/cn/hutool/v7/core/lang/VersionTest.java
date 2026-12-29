/*
 * Copyright (c) 2026 Hutool Team.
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

package cn.hutool.v7.core.lang;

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

	@Test
	public void numericSegmentBeyondIntRangeComparesByValue() {
		assertTrue(Version.of("1.3000000000").compareTo(Version.of("1.2")) > 0);
		assertTrue(Version.of("1.4294967296").compareTo(Version.of("1.0")) > 0);
		assertTrue(Version.of("1.2147483648").compareTo(Version.of("1.2147483647")) > 0);
		assertTrue(Version.of("1.99999999999999999999").compareTo(Version.of("1.2")) > 0);
		assertEquals(Version.of("1.3000000000"), Version.of("01.3000000000.0"));
		assertEquals(Version.of("1.3000000000").hashCode(), Version.of("01.3000000000.0").hashCode());
	}
}
