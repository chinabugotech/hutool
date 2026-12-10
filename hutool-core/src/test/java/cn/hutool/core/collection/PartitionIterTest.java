package cn.hutool.core.collection;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.NumberUtil;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

public class PartitionIterTest {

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

	@Test
	public void iterTest() {
		final LineIter lineIter = new LineIter(ResourceUtil.getUtf8Reader("test_lines.csv"));
		final PartitionIter<String> iter = new PartitionIter<>(lineIter, 3);
		for (List<String> lines : iter) {
			assertTrue(lines.size() > 0);
		}
	}

	@Test
	public void iterMaxTest() {
		final List<Integer> list = ListUtil.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 9, 0, 12, 45, 12);
		final PartitionIter<Integer> iter = new PartitionIter<>(list.iterator(), 3);
		int max = 0;
		for (List<Integer> lines : iter) {
			max = NumberUtil.max(max, NumberUtil.max(lines.toArray(new Integer[0])));
		}
		assertEquals(45, max);
	}
}
