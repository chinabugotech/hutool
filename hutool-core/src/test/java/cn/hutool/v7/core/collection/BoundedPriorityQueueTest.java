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

package cn.hutool.v7.core.collection;

import cn.hutool.v7.core.collection.queue.BoundedPriorityQueue;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoundedPriorityQueueTest {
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
