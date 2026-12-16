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

import cn.hutool.v7.core.array.ArrayUtil;
import cn.hutool.v7.core.collection.ListUtil;
import cn.hutool.v7.core.io.resource.ResourceUtil;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * test for {@link PartitionIter}
 */
public class PartitionIterTest {

	@Test
	public void testHasNext() {
		final Iterator<Integer> iter = Arrays.asList(1, 2, 3, 4).iterator();
		final PartitionIter<Integer> partitionIter = new PartitionIter<>(iter, 2);
		assertTrue(partitionIter.hasNext());
		assertFalse(new PartitionIter<>(Collections.emptyIterator(), 1).hasNext());
	}

	@Test
	public void testNext() {
		final Iterator<Integer> iter = Arrays.asList(1, 2, 3, 4).iterator();
		final PartitionIter<Integer> partitionIter = new PartitionIter<>(iter, 2);
		assertEquals(Arrays.asList(1, 2), partitionIter.next());
		assertEquals(Arrays.asList(3, 4), partitionIter.next());
	}

	@Test
	public void iterTest() {
		final LineIter lineIter = new LineIter(ResourceUtil.getUtf8Reader("test_lines.csv"));
		final PartitionIter<String> iter = new PartitionIter<>(lineIter, 3);
		for (final List<String> lines : iter) {
			assertFalse(lines.isEmpty());
		}
	}

	@Test
	public void iterMaxTest() {
		final List<Integer> list = ListUtil.view(1, 2, 3, 4, 5, 6, 7, 8, 9, 9, 0, 12, 45, 12);
		final PartitionIter<Integer> iter = new PartitionIter<>(list.iterator(), 3);
		int max = 0;
		for (final List<Integer> lines : iter) {
			max = ArrayUtil.max(max, ArrayUtil.max(lines.toArray(new Integer[0])));
		}
		assertEquals(45, max);
	}

	@Test
	public void nextAfterLastPartitionTest() {
		final PartitionIter<Integer> partitions = new PartitionIter<>(ListUtil.of(1, 2, 3).iterator(), 2);
		assertEquals(ListUtil.of(1, 2), partitions.next());
		assertEquals(ListUtil.of(3), partitions.next());
		assertFalse(partitions.hasNext());
		assertThrows(NoSuchElementException.class, partitions::next);
	}

	@Test
	public void nonPositivePartitionSizeTest() {
		assertThrows(IllegalArgumentException.class, () -> new PartitionIter<>(ListUtil.of(1).iterator(), 0));
		assertThrows(IllegalArgumentException.class, () -> new PartitionIter<>(ListUtil.of(1).iterator(), -1));
	}
}
