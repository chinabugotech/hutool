package cn.hutool.core.collection;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IterChainTest {

	@Test
	void removeAfterHasNextMovesToNextIteratorTest() {
		final List<Integer> first = new ArrayList<>(Collections.singletonList(1));
		final List<Integer> second = new ArrayList<>(Collections.singletonList(2));
		final IterChain<Integer> chain = new IterChain<>(first.iterator(), second.iterator());

		assertEquals(Integer.valueOf(1), chain.next());
		assertTrue(chain.hasNext());
		chain.remove();
		assertTrue(first.isEmpty());
		assertEquals(Collections.singletonList(2), second);
		assertThrows(IllegalStateException.class, chain::remove);
		assertEquals(Integer.valueOf(2), chain.next());
		chain.remove();
		assertTrue(second.isEmpty());
	}

	@Test
	void removeBeforeNextOnEmptyChainTest() {
		final IterChain<Integer> chain = new IterChain<>();
		assertFalse(chain.hasNext());
		assertThrows(IllegalStateException.class, chain::remove);
	}
}
