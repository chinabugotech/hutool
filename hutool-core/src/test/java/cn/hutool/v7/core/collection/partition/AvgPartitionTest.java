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

package cn.hutool.v7.core.collection.partition;

import cn.hutool.v7.core.collection.ListUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class AvgPartitionTest {
	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	public void splitAvgReflectsAddedElements(final boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3);
		final List<List<Integer>> partitions = ListUtil.avgPartition(source, 2);
		assertEquals(randomAccess, partitions instanceof RandomAccess);
		assertEquals(Arrays.asList(Arrays.asList(1, 2), Collections.singletonList(3)), partitions);

		source.addAll(Arrays.asList(4, 5, 6));
		assertEquals(2, partitions.size());
		assertEquals(Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(4, 5, 6)), partitions);
	}

	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	public void splitAvgReflectsRemovedElements(final boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3, 4);
		final List<List<Integer>> partitions = ListUtil.avgPartition(source, 3);

		source.subList(1, source.size()).clear();
		assertEquals(Arrays.asList(Collections.singletonList(1), Collections.emptyList(), Collections.emptyList()), partitions);
		assertEquals(3, partitions.size());
	}

	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	public void splitAvgReflectsClearedAndRepopulatedList(final boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3);
		final List<List<Integer>> partitions = ListUtil.avgPartition(source, 2);

		source.clear();
		assertEquals(Arrays.asList(Collections.emptyList(), Collections.emptyList()), partitions);
		assertEquals(2, partitions.size());
		assertFalse(partitions.isEmpty());
		assertThrows(IndexOutOfBoundsException.class, () -> partitions.get(-1));
		assertThrows(IndexOutOfBoundsException.class, () -> partitions.get(partitions.size()));

		source.addAll(Arrays.asList(4, 5, 6, 7));
		assertEquals(Arrays.asList(Arrays.asList(4, 5), Arrays.asList(6, 7)), partitions);
	}

	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	public void splitAvgPartitionsRemainBackedBySource(final boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3);
		final List<List<Integer>> partitions = ListUtil.avgPartition(source, 2);

		partitions.get(0).set(0, 10);
		assertEquals(Arrays.asList(10, 2, 3), source);
		source.set(2, 30);
		assertEquals(Collections.singletonList(30), partitions.get(1));
	}

	private static List<Integer> newList(final boolean randomAccess, final Integer... values) {
		return randomAccess ? new ArrayList<>(Arrays.asList(values)) : new LinkedList<>(Arrays.asList(values));
	}
}
