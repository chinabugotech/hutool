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

import cn.hutool.v7.core.collection.ListUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

public class FilterIterTest {

	@Test
	public void iterNullTest() {
		final Iterator<String> it = ListUtil.of("1", "2").iterator();
		final FilterIter<String> filterIter = new FilterIter<>(it, null);
		int count = 0;
		while (filterIter.hasNext()) {
			if (null != filterIter.next()) {
				count++;
			}
		}
		assertEquals(2, count);
	}

	@Test
	public void hasNext() {
		Iterator<Integer> iter = new FilterIter<>(Arrays.asList(1, 2, 3).iterator(), i -> true);
		Assertions.assertTrue(iter.hasNext());
		iter = new FilterIter<>(Collections.emptyIterator(), i -> true);
		assertFalse(iter.hasNext());
	}

	@Test
	public void next() {
		// 只保留奇数
		final Iterator<Integer> iter = new FilterIter<>(Arrays.asList(1, 2, 3).iterator(), i -> (i & 1) == 1);
		assertEquals((Integer) 1, iter.next());
		assertEquals((Integer) 3, iter.next());
	}

	@Test
	public void remove() {
		final Iterator<Integer> iter = new FilterIter<>(Collections.emptyIterator(), i -> true);
		assertThrows(IllegalStateException.class, iter::remove);
	}

	@Test
	public void getIterator() {
		final FilterIter<Integer> iter = new FilterIter<>(Collections.emptyIterator(), i -> true);
		Assertions.assertSame(Collections.emptyIterator(), iter.getIterator());
	}

	@Test
	public void getFilter() {
		final Predicate<Integer> predicate = i -> true;
		final FilterIter<Integer> iter = new FilterIter<>(Collections.emptyIterator(), predicate);
		Assertions.assertSame(predicate, iter.getFilter());
	}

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
}
