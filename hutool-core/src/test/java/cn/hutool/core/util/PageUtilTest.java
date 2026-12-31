package cn.hutool.core.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * 分页单元测试
 *
 * @author Looly
 */
public class PageUtilTest {

	@Test
	public void transToStartEndTest() {
		final int[] startEnd1 = PageUtil.transToStartEnd(0, 10);
		assertEquals(0, startEnd1[0]);
		assertEquals(10, startEnd1[1]);

		final int[] startEnd2 = PageUtil.transToStartEnd(1, 10);
		assertEquals(10, startEnd2[0]);
		assertEquals(20, startEnd2[1]);
	}

	@Test
	public void startEndOverflowTest() {
		// 大页码相乘溢出时饱和到Integer.MAX_VALUE，不回绕为负数或0
		assertEquals(Integer.MAX_VALUE, PageUtil.getStart(Integer.MAX_VALUE, 2));
		assertEquals(Integer.MAX_VALUE, PageUtil.getStart(1073741824, 4));
		assertArrayEquals(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE},
				PageUtil.transToStartEnd(Integer.MAX_VALUE, 10));
		// 起始位置未溢出、结束位置溢出时同样饱和
		assertEquals(Integer.MAX_VALUE, PageUtil.getEnd(214748364, 10));
		// 正常范围不受影响
		assertEquals(20, PageUtil.getStart(2, 10));
		assertEquals(30, PageUtil.getEnd(2, 10));
	}

	@Test
	public void totalPage() {
		final int totalPage = PageUtil.totalPage(20, 3);
		assertEquals(7, totalPage);
	}

	@Test
	public void rainbowTest() {
		final int[] rainbow = PageUtil.rainbow(5, 20, 6);
		assertArrayEquals(new int[]{3, 4, 5, 6, 7, 8}, rainbow);
	}
}
