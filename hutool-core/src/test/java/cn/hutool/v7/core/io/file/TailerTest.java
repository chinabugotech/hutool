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

package cn.hutool.v7.core.io.file;

import cn.hutool.v7.core.collection.ListUtil;
import cn.hutool.v7.core.text.StrUtil;
import cn.hutool.v7.core.util.CharsetUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TailerTest {

	@Test
	@Disabled
	public void tailTest() {
		FileUtil.tail(FileUtil.file("d:/test/tail.txt"), CharsetUtil.GBK);
	}

	@Test
	@Disabled
	public void tailWithLinesTest() {
		final Tailer tailer = new Tailer(FileUtil.file("f:/test/test.log"), Tailer.CONSOLE_HANDLER, 2);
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

	@Test
	public void initReadLineLargeFileTest(@TempDir final File dir) {
		final File file = new File(dir, "test.log");
		// 超过8KB缓冲区的行，覆盖跨缓冲区反向扫描
		final String longLine = StrUtil.repeat('x', 10000);
		for (final String lineSeparator : new String[]{"\n", "\r\n", "\r"}) {
			FileUtil.writeUtf8String(String.join(lineSeparator, "first", longLine, "last"), file);
			assertEquals(ListUtil.of("last"), readTail(file, 1));
			assertEquals(ListUtil.of(longLine, "last"), readTail(file, 2));
			assertEquals(ListUtil.of("first", longLine, "last"), readTail(file, 3));
		}

		// 整个文件只有一行且超过缓冲区大小
		final String singleLongLine = StrUtil.repeat('y', 9000);
		FileUtil.writeUtf8String(singleLongLine, file);
		assertEquals(ListUtil.of(singleLongLine), readTail(file, 1));
	}

	@Test
	public void initReadLineCrlfAcrossBufferBoundaryTest(@TempDir final File dir) {
		final File file = new File(dir, "test.log");
		// \r位于第一个8KB缓冲区末尾，\n位于下一个缓冲区开头，验证CRLF跨缓冲区只算一个换行符
		final String tailLine = StrUtil.repeat('x', 8191);
		FileUtil.writeUtf8String("head\r\n" + tailLine, file);
		assertEquals(ListUtil.of(tailLine), readTail(file, 1));
		assertEquals(ListUtil.of("head", tailLine), readTail(file, 2));
	}

	@Test
	public void repeatedStartTest(@TempDir final File dir) {
		final File file = new File(dir, "test.log");
		FileUtil.writeUtf8String("a\nb\nc", file);
		final List<String> lines = new ArrayList<>();
		final Tailer tailer = new Tailer(file, lines::add, 2);
		try {
			tailer.start(true);
			assertEquals(ListUtil.of("b", "c"), lines);
			// 重复start不应重复预读已读取的内容
			tailer.start(true);
			assertEquals(ListUtil.of("b", "c"), lines);
		} finally {
			tailer.stop();
		}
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
