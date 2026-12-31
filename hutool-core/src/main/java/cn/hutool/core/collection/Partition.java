package cn.hutool.core.collection;

import cn.hutool.core.lang.Assert;

import java.util.AbstractList;
import java.util.List;

/**
 * 列表分区或分段<br>
 * 通过传入分区长度，将指定列表分区为不同的块，每块区域的长度相同（最后一块可能小于长度）<br>
 * 分区是在原List的基础上进行的，返回的分区是不可变的抽象列表，原列表元素变更，分区中元素也会变更。
 * 参考：Guava的Lists#Partition
 *
 * @param <T> 元素类型
 * @author looly, guava
 * @since 5.7.10
 */
public class Partition<T> extends AbstractList<List<T>> {

	protected final List<T> list;
	protected final int size;

	/**
	 * 列表分区
	 *
	 * @param list 被分区的列表，非空
	 * @param size 每个分区的长度，必须&gt;0
	 */
	public Partition(List<T> list, int size) {
		this.list = Assert.notNull(list);
		this.size = size;
	}

	@Override
	public List<T> get(int index) {
		Assert.checkIndex(index, size());
		final int start = index * size;
		final int end = start + Math.min(size, list.size() - start);
		return list.subList(start, end);
	}

	@Override
	public int size() {
		final int total = list.size();
		if (0 == size || 0 == total) {
			return 0;
		}

		// 向上取整，避免 total + size - 1 溢出
		return (total - 1) / size + 1;
	}

	@Override
	public boolean isEmpty() {
		return list.isEmpty();
	}
}
