package cn.hutool.core.io.file;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TailerTest {

	@Test
	@Disabled
	public void tailTest() {
		FileUtil.tail(FileUtil.file("d:/test/tail.txt"), CharsetUtil.CHARSET_GBK);
	}

	@Test
	@Disabled
	public void tailWithLinesTest() {
		Tailer tailer = new Tailer(FileUtil.file("f:/test/test.log"), Tailer.CONSOLE_HANDLER, 2);
		tailer.start();
	}

	@Test
	public void initReadLineTest(@TempDir final File dir) {
		final File file = new File(dir, "test.log");
		for (final String lineSeparator : new String[]{"\n", "\r\n", "\r"}) {
			// 首行只有一个字符，包含空行和多字节字符
			final String content = String.join(lineSeparator, "a", "", "中文", "last");
			for (final String text : new String[]{content, content + lineSeparator}) {
				FileUtil.writeUtf8String(text, file);
				assertEquals(ListUtil.of("last"), readTail(file, 1));
				assertEquals(ListUtil.of("中文", "last"), readTail(file, 2));
				assertEquals(ListUtil.of("", "中文", "last"), readTail(file, 3));
				assertEquals(ListUtil.of("a", "", "中文", "last"), readTail(file, 4));
				assertEquals(ListUtil.of("a", "", "中文", "last"), readTail(file, 5));
			}
		}

		FileUtil.writeUtf8String("", file);
		assertEquals(ListUtil.empty(), readTail(file, 1));
	}

	private static List<String> readTail(final File file, final int initReadLine) {
		final List<String> lines = new ArrayList<>();
		final Tailer tailer = new Tailer(file, lines::add, initReadLine);
		try {
			tailer.start(true);
		} finally {
			tailer.stop();
		}
		return lines;
	}
}
