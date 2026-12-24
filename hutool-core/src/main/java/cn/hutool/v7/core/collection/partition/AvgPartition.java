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

package cn.hutool.v7.core.collection.partition;

import cn.hutool.v7.core.lang.Assert;

import java.util.List;

/**
 * 列表分区或分段<br>
 * 通过传入分区个数，将指定列表分区为不同的块，每块区域的长度均匀分布（个数差不超过1）<br>
 * <pre>
 *     [1,2,3,4] -》 [1,2], [3, 4]
 *     [1,2,3,4] -》 [1,2], [3], [4]
 *     [1,2,3,4] -》 [1], [2], [3], [4]
 *     [1,2,3,4] -》 [1], [2], [3], [4], []
 * </pre>
 * 分区是在原List的基础上进行的，返回的分区是不可变的抽象列表，原列表元素变更，分区中元素也会变更。<br>
 * 每次获取分区时按照原列表的当前大小重新均分，分区个数保持不变；原列表清空后，各分区均为空列表。<br>
 * 原列表发生结构性修改后，应重新获取分区，不要继续使用修改前取得的子列表。
 *
 * @param <T> 元素类型
 * @author Looly
 * @since 5.7.10
 */
public class AvgPartition<T> extends Partition<T> {

	final int limit;

	/**
	 * 列表分区
	 *
	 * @param list  被分区的列表
	 * @param limit 分区个数
	 */
	public AvgPartition(final List<T> list, final int limit) {
		super(list, list.size() / (limit <= 0 ? 1 : limit));
		Assert.isTrue(limit > 0, "Partition limit must be > 0");
		this.limit = limit;
	}

	@Override
	public List<T> get(final int index) {
		Assert.checkIndex(index, size());
		final int total = list.size();
		final int size = total / limit;
		// 平均分完后剩余的个数，平均放在前remainder个分区中
		final int remainder = total % limit;

		// 当limit个数超过list的size时，size为0，此时每个分区分1个元素，直到remainder个分配完，剩余分区为[]
		final int start = index * size + Math.min(index, remainder);
		int end = start + size;
		if (index + 1 <= remainder) {
			// 将remainder个元素平均分布在前面，每个分区分1个
			end += 1;
		}
		return list.subList(start, end);
	}

	@Override
	public int size() {
		return limit;
	}

	@Override
	public boolean isEmpty() {
		// 分区个数恒为正，原列表为空时各分区为空，但分区列表不为空。
		return false;
	}
}
