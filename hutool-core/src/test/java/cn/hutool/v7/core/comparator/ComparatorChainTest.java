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

package cn.hutool.v7.core.comparator;

import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ComparatorChainTest {
	@Test
	void setComparatorRetainsReverseSortTest() {
		final ComparatorChain<String> chain = ComparatorChain.of(Comparator.comparingInt(String::length));
		chain.addComparator(Comparator.naturalOrder(), true);
		chain.setComparator(1, Comparator.comparingInt(text -> text.charAt(0)));

		assertTrue(chain.compare("a", "bb") < 0);
		assertTrue(chain.compare("a", "b") > 0);
		assertThrows(UnsupportedOperationException.class, () -> chain.setComparator(1, Comparator.naturalOrder()));
	}

	@Test
	void setComparatorCanExplicitlyChangeSortDirectionTest() {
		final ComparatorChain<Integer> chain = ComparatorChain.of(Integer::compare, true);
		chain.setComparator(0, Integer::compare, false);

		assertTrue(chain.compare(1, 2) < 0);
	}
}
