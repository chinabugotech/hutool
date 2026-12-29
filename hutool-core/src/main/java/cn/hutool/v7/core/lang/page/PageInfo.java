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

import cn.hutool.v7.core.lang.Assert;
import cn.hutool.v7.core.lang.range.DefaultSegment;
import cn.hutool.v7.core.lang.range.Segment;
import cn.hutool.v7.core.math.NumberUtil;

/**
 * 分页信息，通过提供的总数、页码、每页记录数等信息，计算总页数等信息<br>
 * 来自：<a href="https://bbs.csdn.net/topics/360010907">...</a>
 *
 * @author 莫取网名
 */
public class PageInfo {

	private static final int DEFAULT_PAGE_SIZE = 10;

	/**
	 * 创建{@code PageInfo}，默认当前页是1
	 *
	 * @param total    总记录数
	 * @param pageSize 每页显示记录数
	 * @return {@code PageInfo}
	 */
	public static PageInfo of(final int total, final int pageSize) {
		return new PageInfo(total, pageSize);
	}

	/**
	 * 总记录数
	 */
	int total;
	/**
	 * 每页显示记录数
	 */
	int pageSize;
	/**
	 * 总页数
	 */
	int pageCount;
	/**
	 * 首页标识
	 */
	int firstPageNo = 1;
	/**
	 * 当前页
	 */
	int pageNo = firstPageNo;

	/**
	 * 构造
	 *
	 * @param total    总记录数
	 * @param pageSize 每页显示记录数
	 */
	public PageInfo(final int total, final int pageSize) {
		init(total, pageSize);
	}

	/**
	 * 初始化
	 *
	 * @param total    总记录数
	 * @param pageSize 每页显示记录数
	 */
	private void init(final int total, int pageSize) {
		Assert.isTrue(total >= 0, "Total must >= 0");

		//设置基本参数
		this.total = total;

		if (pageSize < 1) {
			pageSize = DEFAULT_PAGE_SIZE;
		}
		this.pageSize = pageSize;
		this.pageCount = NumberUtil.count(total, pageSize);
	}

	/**
	 * 得到记录总数
	 *
	 * @return {int}
	 */
	public int getTotal() {
		return total;
	}

	/**
	 * 得到每页显示多少条记录
	 *
	 * @return {int}
	 */
	public int getPageSize() {
		return pageSize;
	}

	/**
	 * 得到页面总数
	 *
	 * @return {int}
	 */
	public int getPageCount() {
		return pageCount;
	}

	/**
	 * 得到当前页号
	 *
	 * @return {int}
	 */
	public int getPageNo() {
		return pageNo;
	}


	/**
	 * 是否首页
	 *
	 * @return 是否首页
	 */
	public boolean isFirstPage() {
		return getPageIndexBase1() == 1;
	}

	/**
	 * 是否尾页
	 *
	 * @return 是否尾页
	 */
	public boolean isLastPage() {
		return getPageIndexBase1() == this.pageCount;
	}

	/**
	 * 是否有前一页
	 *
	 * @return 是否有前一页
	 */
	public boolean hasPreviousPage() {
		return getPageIndexBase1() > 1;
	}

	/**
	 * 是否有下一页
	 *
	 * @return 是否有下一页
	 */
	public boolean hasNextPage() {
		return getBeginIndex() < this.pageCount;
	}

	/**
	 * 当前页是否可用（是否大于firstPageNum且小于总页数）
	 * @return 是否可用
	 */
	public boolean isValidPage(){
		return this.getPageIndexBase1() <= this.pageCount;
	}

	/**
	 * 获取当前页的开始记录index（包含）
	 *
	 * @return 开始记录index（包含）
	 */
	public int getBeginIndex() {
		// 相乘可能会导致越界，用long计算并饱和到Integer.MAX_VALUE，避免回绕为负数或0
		final long begin = ((long) getPageIndexBase1() -1) * this.pageSize;
		return begin > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) begin;
	}

	/**
	 * 获取当前页的结束记录index（不包含）
	 * <ul>
	 *     <li>当开始index超出total时，返回正常值</li>
	 *     <li>当开始index未超出total但是计算的end超出时，返回total + 1</li>
	 *     <li>当开始index和end都未超出时，返回正常值</li>
	 * </ul>
	 *
	 * @return 结束记录index（不包含）
	 */
	public int getEndIndexExclude() {
		return getEndIndex() + 1;
	}

	/**
	 * 获取当前页的结束记录index（包含）
	 * <ul>
	 *     <li>当开始index超出total时，返回正常值</li>
	 *     <li>当开始index未超出total但是计算的end超出时，返回total</li>
	 *     <li>当开始index和end都未超出时，返回正常值</li>
	 * </ul>
	 *
	 * @return 结束记录index（包含）
	 */
	public int getEndIndex() {
		final long begin = getBeginIndex();
		long end = begin + this.pageSize - 1;
		if (begin <= this.total && end > this.total) {
			end = this.total;
		}
		// 相加可能会导致越界，饱和到Integer.MAX_VALUE，避免回绕为负数
		return end > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) end;
	}

	/**
	 * 将页数和每页条目数转换为开始位置和结束位置<br>
	 * 此方法用于包括结束位置的分页方法<br>
	 * 例如：
	 * <pre>
	 * 页码：1，每页10 =》 [0, 9]
	 * 页码：2，每页10 =》 [10, 19]
	 * ……
	 * </pre>
	 *
	 * @return {@link Segment}
	 */
	public Segment<Integer> getSegment() {
		return new DefaultSegment<>(getBeginIndex(), getEndIndex());
	}

	/**
	 * 获取设置首页编号，即以数字几为第一页标志
	 *
	 * @return 设置首页编号
	 */
	public int getFirstPageNo() {
		return this.firstPageNo;
	}

	/**
	 * 设置首页编号，即以数字几为第一页标志<br>
	 * 如设置0，则0表示第一页，1表示第二页<br>
	 * 设置此参数后，须调用{@link #setPageNo(int)} 重新设置当前页的页码
	 *
	 * @param firstPageNo 首页编号
	 * @return this
	 */
	public PageInfo setFirstPageNo(final int firstPageNo) {
		this.firstPageNo = firstPageNo;
		return this;
	}

	/**
	 * 设置当前页码，具体这个页码代表实际页，取决于{@link #setFirstPageNo(int)}设置的值。
	 * 例如当{@link #setFirstPageNo(int)}设置为1时，1表示首页；设置为0时，0表示首页，依次类推。<br>
	 * 当设置页码小于{@link #getFirstPageNo()}值时，始终为{@link #getFirstPageNo()}
	 *
	 * @param pageNo 当前页码
	 * @return this
	 */
	public PageInfo setPageNo(final int pageNo) {
		//根据输入可能错误的当前号码进行自动纠正
		// 不判断后边界，因为当页码超出边界，应该返回一个空区间的数据，而非始终保持在最后一页
		this.pageNo = Math.max(pageNo, firstPageNo);
		return this;
	}

	/**
	 * 下一页，即当前页码+1<br>
	 * 当超过末页时，此方法指向的页码值始终为{@link #getPageCount()} + 1，即最后一页后的空白页。
	 *
	 * @return this
	 */
	public PageInfo nextPage() {
		return setPageNo(this.pageNo + 1);
	}

	/**
	 * 上一页，即当前页码-1,直到第一页则始终为第一页
	 *
	 * @return this
	 */
	public PageInfo previousPage() {
		return setPageNo(this.pageNo - 1);
	}

	public String toString() {
		return "{" +
				"total=" + total +
				",pages=" + pageCount +
				",pageNumber=" + pageNo +
				",limit=" + pageSize +
				",isFirstPage=" + isFirstPage() +
				",isLastPage=" + isLastPage() +
				",hasPreviousPage=" + hasPreviousPage() +
				",hasNextPage=" + hasNextPage() +
				"}";
	}

	/**
	 * 获取页码序号，第一个序号就是1
	 * @return 页码序号
	 */
	private int getPageIndexBase1(){
		return this.pageNo - this.firstPageNo + 1;
	}
}
