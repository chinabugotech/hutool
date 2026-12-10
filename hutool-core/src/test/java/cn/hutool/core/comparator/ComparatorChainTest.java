package cn.hutool.core.comparator;

import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class ComparatorChainTest {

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
