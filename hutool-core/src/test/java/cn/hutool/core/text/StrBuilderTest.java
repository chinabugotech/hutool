package cn.hutool.core.text;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.core.lang.Console;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * StrBuilder单元测试
 * @author looly
 *
 */
public class StrBuilderTest {

	/**
	 * StrBuilder的性能测试
	 */
	@Test
	@Disabled
	public void benchTest() {
		TimeInterval timer = DateUtil.timer();
		StrBuilder builder = StrBuilder.create();
		for(int i =0; i< 1000000; i++) {
			builder.append("test");
			builder.reset();
		}
		Console.log(timer.interval());

		timer.restart();
		StringBuilder b2 = new StringBuilder();
		for(int i =0; i< 1000000; i++) {
			b2.append("test");
			b2 = new StringBuilder();
		}
		Console.log(timer.interval());
	}

	@Test
	public void appendTest() {
		StrBuilder builder = StrBuilder.create();
		builder.append("aaa").append("你好").append('r');
		assertEquals("aaa你好r", builder.toString());
	}

	@Test
	public void insertTest() {
		StrBuilder builder = StrBuilder.create(1);
		builder.append("aaa").append("你好").append('r');
		builder.insert(3, "数据插入");
		assertEquals("aaa数据插入你好r", builder.toString());
	}

	@Test
	public void insertTest2() {
		StrBuilder builder = StrBuilder.create(1);
		builder.append("aaa").append("你好").append('r');
		builder.insert(8, "数据插入");
		assertEquals("aaa你好r  数据插入", builder.toString());
	}

	@Test
	public void resetTest() {
		StrBuilder builder = StrBuilder.create(1);
		builder.append("aaa").append("你好").append('r');
		builder.insert(3, "数据插入");
		builder.reset();
		assertEquals("", builder.toString());
	}

	@Test
	public void resetTest2() {
		StrBuilder builder = StrBuilder.create(1);
		builder.append("aaa").append("你好").append('r');
		builder.insert(3, "数据插入");
		builder.reset();
		builder.append("bbb".toCharArray());
		assertEquals("bbb", builder.toString());
	}

	@Test
	public void appendObjectTest() {
		StrBuilder builder = StrBuilder.create(1);
		builder.append(123).append(456.123D).append(true).append('\n');
		assertEquals("123456.123true\n", builder.toString());
	}

	@Test
	public void delTest() {
		// 删除全部测试
		StrBuilder strBuilder = new StrBuilder("ABCDEFG");
		int length = strBuilder.length();
		StrBuilder builder = strBuilder.del(0, length);
		assertEquals("", builder.toString());
	}

	@Test
	public void delTest2() {
		// 删除中间部分测试
		StrBuilder strBuilder = new StrBuilder("ABCDEFG");
		StrBuilder builder = strBuilder.del(2,6);
		assertEquals("ABG", builder.toString());
	}

	@Test
	public void delToTest() {
		StrBuilder strBuilder = new StrBuilder("ABCDEFG");

		// 不处理
		StrBuilder builder = strBuilder.delTo(7);
		assertEquals("ABCDEFG", builder.toString());

		// 删除全部
		builder = strBuilder.delTo(0);
		assertEquals("", builder.toString());
	}

	@Test
	public void delStartOutOfRangeTest() {
		// start超出长度时，end按照最大长度计算后小于start，应抛出异常，而非在末尾追加空字符
		final StrBuilder strBuilder = new StrBuilder("ABC");
		assertThrows(StringIndexOutOfBoundsException.class, () -> strBuilder.del(5, 10));
		assertThrows(StringIndexOutOfBoundsException.class, () -> strBuilder.delTo(5));
		assertEquals("ABC", strBuilder.toString());

		// end超出长度，只删除start之后的部分
		assertEquals("AB", strBuilder.del(2, 10).toString());
		assertEquals("AB", strBuilder.del(2, 10).toString());
	}

	@Test
	void issueICTSRZTest() {
		final StrBuilder helloWorld = StrBuilder.create("Hello World");
		helloWorld.insert(6, "Beautiful ", 0, 10);
		Assertions.assertEquals("Hello Beautiful World", helloWorld.toString());
	}

	@Test
	void issueICTSRZTest2() {
		final StrBuilder helloWorld = StrBuilder.create("Hello World");
		helloWorld.insert(6, "Beautiful ");
		Assertions.assertEquals("Hello Beautiful World", helloWorld.toString());
	}

	@Test
	void charAtTest() {
		final StrBuilder helloWorld = StrBuilder.create("Hello World");
		Assertions.assertEquals('d', helloWorld.charAt(-1));
		Assertions.assertEquals('H', helloWorld.charAt(0));
		Assertions.assertEquals('d', helloWorld.charAt(10));
		Assertions.assertThrows(StringIndexOutOfBoundsException.class, () -> helloWorld.charAt(11));;
	}
}
