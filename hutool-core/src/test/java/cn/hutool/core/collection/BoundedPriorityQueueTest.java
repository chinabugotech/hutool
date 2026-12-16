package cn.hutool.core.collection;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoundedPriorityQueueTest {

	@Test
	void comparatorReturningMinValueTest() {
		final Comparator<Integer> comparator = (a, b) -> a < b ? Integer.MIN_VALUE : Integer.compare(a, b);
		final BoundedPriorityQueue<Integer> queue = new BoundedPriorityQueue<>(2, comparator);
		queue.offer(3);
		queue.offer(1);
		queue.offer(2);

		assertEquals(Arrays.asList(1, 2), queue.toList());
		assertEquals(Integer.valueOf(2), queue.peek());
	}
}
