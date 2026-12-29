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

package cn.hutool.v7.core.lang.page;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PageInfoTest {
	@Test
	public void pagesTest() {
		PageInfo pageInfo = new PageInfo(20, 3);
		assertEquals(7, pageInfo.getPageCount());

		pageInfo = new PageInfo(20, 4);
		assertEquals(5, pageInfo.getPageCount());
	}

	@Test
	public void getSegmentTest() {
		final PageInfo page = PageInfo.of(20, 10);
		assertEquals("[0, 9]", page.getSegment().toString());
		assertEquals("[10, 19]", page.nextPage().getSegment().toString());
		assertEquals("[20, 20]", page.nextPage().getSegment().toString());
	}

	@Test
	public void getSegmentTest2() {
		final PageInfo page = PageInfo.of(20, 10);
		page.setFirstPageNo(0).setPageNo(0);
		assertEquals("[0, 9]", page.getSegment().toString());
		assertEquals("[10, 19]", page.nextPage().getSegment().toString());
		assertEquals("[20, 20]", page.nextPage().getSegment().toString());
	}

	@Test
	public void startEndOverflowTest() {
		// 大页码相乘溢出时饱和到Integer.MAX_VALUE，不回绕为负数或0
		assertEquals(Integer.MAX_VALUE, PageInfo.of(0, 2).setPageNo(Integer.MAX_VALUE).getBeginIndex());
		assertEquals(Integer.MAX_VALUE, PageInfo.of(0, 4).setPageNo(1073741824).getBeginIndex());
		assertEquals("[2147483647, 2147483647]",
				PageInfo.of(0, 10).setPageNo(Integer.MAX_VALUE).getSegment().toString());
		// 起始位置未溢出、结束位置溢出时同样饱和
		assertEquals(Integer.MAX_VALUE, PageInfo.of(0, 10).setPageNo(214748365).getEndIndex());
		// 正常范围不受影响
		assertEquals(20, PageInfo.of(0, 10).setPageNo(3).getBeginIndex());
		assertEquals(29, PageInfo.of(0, 10).setPageNo(3).getEndIndex());
	}

}
