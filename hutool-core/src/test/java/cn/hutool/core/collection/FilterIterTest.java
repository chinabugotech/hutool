package cn.hutool.core.collection;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * {@link FilterIter} 单元测试
 * @author chao.wang
 */
public class FilterIterTest {

	@Test
	public void removeAfterSkippingTrailingElementsTest() {
		final List<Integer> values = new ArrayList<>(ListUtil.of(2, 3, 5));
		final FilterIter<Integer> iterator = new FilterIter<>(values.iterator(), value -> value % 2 == 0);
		assertEquals(Integer.valueOf(2), iterator.next());
		assertFalse(iterator.hasNext());

		assertThrows(IllegalStateException.class, iterator::remove);
		assertEquals(ListUtil.of(2, 3, 5), values);
	}

	@Test
	public void removeLastReturnedElementTest() {
		final List<Integer> values = new ArrayList<>(ListUtil.of(1, 2));
		final FilterIter<Integer> iterator = new FilterIter<>(values.iterator(), value -> value % 2 == 0);
		assertEquals(Integer.valueOf(2), iterator.next());

		iterator.remove();
		assertEquals(ListUtil.of(1), values);
		assertThrows(IllegalStateException.class, iterator::remove);
	}

	@Test
	public void checkFilterIter() {
		Iterator<String> it = ListUtil.of("1", "2").iterator();
		// filter 为null
		FilterIter<String> filterIter = new FilterIter<>(it, null);

		int count = 0;
		while (filterIter.hasNext()) {
			if(filterIter.next() != null){
				count++;
			}
		}
		assertEquals(2, count);

		it = ListUtil.of("1", "2").iterator();
		// filter 不为空
		filterIter = new FilterIter<>(it, (key) -> key.equals("1"));
		count = 0;
		while (filterIter.hasNext()) {
			if(filterIter.next() != null){
				count++;
			}
		}
		assertEquals(1, count);
	}

}
