package cn.hutool.core.collection;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class ArrayIterTest {

	@Test
	public void equalBoundsSelectAnEmptyRange() {
		final int[] array = {10, 20, 30};
		for (final int bound : new int[]{0, 1, array.length}) {
			final ArrayIter<Integer> iter = new ArrayIter<>(array, bound, bound);
			assertFalse(iter.hasNext());
			assertThrows(NoSuchElementException.class, iter::next);
			iter.reset();
			assertFalse(iter.hasNext());
		}
	}

	@Test
	public void outOfRangeBoundsStillUseDefaults() {
		final String[] array = {"a", "b"};
		assertEquals("a", new ArrayIter<String>(array, 3, 2).next());
		assertEquals("b", new ArrayIter<String>(array, 1, -1).next());
	}
}
