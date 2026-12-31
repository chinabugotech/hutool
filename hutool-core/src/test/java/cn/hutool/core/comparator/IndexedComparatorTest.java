package cn.hutool.core.comparator;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.Console;
import lombok.AllArgsConstructor;
import lombok.Data;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public class IndexedComparatorTest {
	@Test
	public void sortTest() {
		final Object[] arr ={"a", "b", new User("9", null), "1",3,null,"2"};
		final Collection<Object> set = new HashSet<>(Arrays.asList(arr));


		final List<Object> sortSet = CollectionUtil.sort(set, new ArrayIndexedComparator<>(arr));

		assertEquals("a", sortSet.get(0));
		assertEquals( new User("9", null), sortSet.get(2));
		assertEquals(3, sortSet.get(4));
		assertNull(sortSet.get(5));
	}

	@Test
	public void reversedTest() {
		final Object[] arr ={"a", "b", new User("9", null), "1",3,null,"2"};
		final Collection<Object> set = new HashSet<>(Arrays.asList(arr));

		final List<Object> sortSet = CollectionUtil.sort(set, new ArrayIndexedComparator<>(arr).reversed());

		assertEquals("a", sortSet.get(6));
		assertNull(sortSet.get(1));
		assertEquals( new User("9", null), sortSet.get(4));
		assertEquals(3, sortSet.get(2));
	}

	@Test
	public void compareMissedElementsTest() {
		final IndexedComparator<String> comparator = new IndexedComparator<>("a", "b");
		// 两个元素都不在索引中时视为相等，保持原顺序
		assertEquals(0, comparator.compare("x", "x"));
		assertEquals(0, comparator.compare("x", "y"));
		assertEquals(0, comparator.compare("y", "x"));
		// 未命中元素默认排在命中元素之前
		assertTrue(comparator.compare("x", "a") < 0);
		assertTrue(comparator.compare("a", "x") > 0);

		final IndexedComparator<String> atEnd = new IndexedComparator<String>(true, "a", "b");
		assertEquals(0, atEnd.compare("x", "y"));
		// atEndIfMiss时未命中元素排在命中元素之后
		assertTrue(atEnd.compare("x", "b") > 0);
	}

	@Test
	public void compareWithDuplicateIndexTest() {
		// 索引数组含重复元素时，末尾元素的下标等于map大小，仍应与自身相等
		final IndexedComparator<String> comparator = new IndexedComparator<>("a", "a", "b");
		assertEquals(0, comparator.compare("b", "b"));

		// atEndIfMiss且索引含重复元素时，未命中元素应排在末尾元素之后
		final IndexedComparator<String> atEnd = new IndexedComparator<String>(true, "a", "a", "b");
		assertTrue(atEnd.compare("x", "b") > 0);
		assertTrue(atEnd.compare("b", "x") < 0);
		final List<String> list = new ArrayList<>(Arrays.asList("x", "b"));
		list.sort(atEnd);
		assertEquals(Arrays.asList("b", "x"), list);
	}

	@Test
	public void sortWithMissedElementsTest() {
		final List<String> list = new ArrayList<>(Arrays.asList("x", "b", "y", "a"));
		list.sort(new IndexedComparator<>("a", "b"));
		// 未命中元素保持原相对顺序并排在前面，命中元素按索引顺序
		assertEquals(Arrays.asList("x", "y", "a", "b"), list);
	}

	@Test
	@Disabled
	public void benchmarkSortTest() {
		final Object[] arr ={"a", "b", new User("9", null), "1",3,null,"2"};
		final Collection<Object> set = new HashSet<>(Arrays.asList(arr));

		final StopWatch stopWatch = new StopWatch();

		stopWatch.start();
		for (int i = 0; i < 10_000_000; i++) {
			final List<Object> sortSet = CollectionUtil.sort(set, new IndexedComparator<>(arr));
		}
		stopWatch.stop();


		stopWatch.start();
		for (int i = 0; i < 10_000_000; i++) {
			final List<Object> sortSet = CollectionUtil.sort(set, new ArrayIndexedComparator<>(arr));
		}
		stopWatch.stop();
		Console.log(stopWatch.prettyPrint());
	}

	@Data
	@AllArgsConstructor
	static class User{
		private String a;
		private String b;
	}
}
