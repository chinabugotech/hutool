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

package cn.hutool.v7.core.collection.iter;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * test for {@link IterChain}
 */
public class IterChainTest {

	@Test
	public void testAddChain() {
		final Iterator<Integer> iter1 = Arrays.asList(1, 2).iterator();
		final Iterator<Integer> iter2 = Arrays.asList(3, 4).iterator();
		IterChain<Integer> iterChain = new IterChain<>();
		Assertions.assertSame(iterChain, iterChain.addChain(iter1));
		Assertions.assertSame(iterChain, iterChain.addChain(iter2));
		assertEquals(2, iterChain.allIterators.size());

		iterChain = new IterChain<>(iter1, iter2);
		assertEquals(2, iterChain.allIterators.size());
	}

	@Test
	public void testHasNext() {
		final IterChain<Integer> iterChain = new IterChain<>();
		Assertions.assertFalse(iterChain.hasNext());
		Assertions.assertFalse(iterChain.addChain(Collections.emptyIterator()).hasNext());
		assertTrue(iterChain.addChain(Arrays.asList(3, 4).iterator()).hasNext());
	}

	@Test
	public void testNext() {
		final Iterator<Integer> iter1 = Arrays.asList(1, 2).iterator();
		final Iterator<Integer> iter2 = Arrays.asList(3, 4).iterator();
		final IterChain<Integer> iterChain = new IterChain<>();
		Assertions.assertSame(iterChain, iterChain.addChain(iter1));
		Assertions.assertSame(iterChain, iterChain.addChain(iter2));
		assertEquals((Integer)1, iterChain.next());
		assertEquals((Integer)2, iterChain.next());
		assertEquals((Integer)3, iterChain.next());
		assertEquals((Integer)4, iterChain.next());
	}

	@Test
	public void testRemove() {
		final IterChain<Integer> iterChain = new IterChain<>();
		iterChain.addChain(Arrays.asList(1, 2).iterator());
		assertThrows(IllegalStateException.class, iterChain::remove);
	}

	@Test
	public void testIterator() {
		final Iterator<Integer> iter1 = Arrays.asList(1, 2).iterator();
		final Iterator<Integer> iter2 = Arrays.asList(3, 4).iterator();
		final IterChain<Integer> iterChain = new IterChain<>();
		Assertions.assertSame(iterChain, iterChain.addChain(iter1));
		Assertions.assertSame(iterChain, iterChain.addChain(iter2));

		final Iterator<Iterator<Integer>> iterators = iterChain.iterator();
		Assertions.assertSame(iter1, iterators.next());
		Assertions.assertSame(iter2, iterators.next());
	}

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
