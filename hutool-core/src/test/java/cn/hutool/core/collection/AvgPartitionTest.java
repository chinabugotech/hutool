package cn.hutool.core.collection;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;

import static org.junit.jupiter.api.Assertions.*;

public class AvgPartitionTest {

	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	public void splitAvgReflectsAddedElements(boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3);
		final List<List<Integer>> partitions = ListUtil.splitAvg(source, 2);
		assertEquals(randomAccess, partitions instanceof RandomAccess);
		assertEquals(Arrays.asList(Arrays.asList(1, 2), Collections.singletonList(3)), partitions);

		source.addAll(Arrays.asList(4, 5, 6));
		assertEquals(Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(4, 5, 6)), partitions);
		assertEquals(2, partitions.size());
	}

	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	public void splitAvgReflectsRemovedElements(boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3, 4);
		final List<List<Integer>> partitions = ListUtil.splitAvg(source, 3);

		source.subList(1, source.size()).clear();
		assertEquals(Arrays.asList(Collections.singletonList(1), Collections.emptyList(), Collections.emptyList()), partitions);
		assertEquals(3, partitions.size());
	}

	@ParameterizedTest
	@ValueSource(booleans = {true, false})
	public void splitAvgReflectsClearedAndRepopulatedList(boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3);
		final List<List<Integer>> partitions = ListUtil.splitAvg(source, 2);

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
	public void splitAvgPartitionsRemainBackedBySource(boolean randomAccess) {
		final List<Integer> source = newList(randomAccess, 1, 2, 3);
		final List<List<Integer>> partitions = ListUtil.splitAvg(source, 2);

		partitions.get(0).set(0, 10);
		assertEquals(Arrays.asList(10, 2, 3), source);
		source.set(2, 30);
		assertEquals(Collections.singletonList(30), partitions.get(1));
	}

	private static List<Integer> newList(boolean randomAccess, Integer... values) {
		return randomAccess ? new ArrayList<>(Arrays.asList(values)) : new LinkedList<>(Arrays.asList(values));
	}
}
