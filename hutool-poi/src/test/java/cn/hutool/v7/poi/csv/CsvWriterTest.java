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

package cn.hutool.v7.poi.csv;

import cn.hutool.v7.core.io.file.FileUtil;
import cn.hutool.v7.core.lang.Console;
import cn.hutool.v7.core.util.CharsetUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CsvWriterTest {

	@Test
	@Disabled
	public void writeWithAliasTest() {
		final CsvWriteConfig csvWriteConfig = CsvWriteConfig.defaultConfig()
			.addHeaderAlias("name", "姓名")
			.addHeaderAlias("gender", "性别");

		final CsvWriter writer = CsvUtil.getWriter(
			FileUtil.file("d:/test/csvAliasTest.csv"),
			CharsetUtil.GBK, false, csvWriteConfig);

		writer.writeHeaderLine("name", "gender", "address");
		writer.writeLine("张三", "男", "XX市XX区");
		writer.writeLine("李四", "男", "XX市XX区,01号");
		writer.close();
	}

	@Test
	@Disabled
	public void issue2255Test() {
		final String fileName = "D:/test/" + new Random().nextInt(100) + "-a.csv";
		final CsvWriter writer = CsvUtil.getWriter(fileName, CharsetUtil.UTF_8);
		final List<String> list = new ArrayList<>();
		for (int i = 0; i < 10000; i++) {
			list.add(String.valueOf(i));
		}
		Console.log("{} : {}", fileName, list.size());
		for (final String s : list) {
			writer.writeLine(s);
		}
		writer.close();
	}

	@Test
	@Disabled
	public void issue3014Test() {
		// https://blog.csdn.net/weixin_42522167/article/details/112241143
		final File tmp = new File("d:/test/dde_safe.csv");
		final CsvWriter writer = CsvUtil.getWriter(tmp, CharsetUtil.UTF_8);
		//设置 dde 安全模式
		writer.setDdeSafe(true);
		writer.write(
			new String[]{"=12+23"},
			new String[]{"%0A=12+23"},
			new String[]{"=;=12+23"},
			new String[]{"-3+2+cmd |' /C calc' !A0"},
			new String[]{"@SUM(cmd|'/c calc'!A0)"}
		);
		writer.close();
	}

	@Test
	@Disabled
	public void writeAppendTest() {
		final CsvWriter writer = CsvUtil.getWriter(
			FileUtil.file("d:/test/writeAppendTest.csv"),
			CharsetUtil.GBK, true);

		writer.writeHeaderLine("name", "gender", "address");
		writer.writeLine("张三", "男", "XX市XX区");
		writer.writeLine("李四", "男", "XX市XX区,01号");

		writer.writeLine("张三2", "男", "XX市XX区");
		writer.writeLine("李四2", "男", "XX市XX区,01号");
		writer.close();
	}

	@Test
	public void writeCsvReaderTest() {
		assertCopy("id,name\r\n1,Alice\r\n2,Bob");
	}

	@Test
	public void writeCsvReaderBeyondBufferTest() {
		final StringBuilder csv = new StringBuilder("id,name");
		for (int i = 0; i < 1000; i++) {
			csv.append("\r\n").append(i).append(",name").append(i);
		}
		assertCopy(csv.toString());
	}

	private void assertCopy(final String csv) {
		final StringWriter output = new StringWriter();
		try (final CsvReader reader = CsvUtil.getReader(new StringReader(csv));
			 final CsvWriter writer = new CsvWriter(output)) {
			writer.write(reader);
			assertEquals(csv, output.toString());
		}
	}

	@Test
	public void writeStreamTest() {
		final Stream<String[]> stream = Stream.of(new String[]{"1", "Alice"}, new String[]{"2", "Bob"});
		final Iterable<String[]> lines = stream::iterator;
		final StringWriter output = new StringWriter();
		try (final CsvWriter writer = new CsvWriter(output)) {
			writer.write(lines);
			assertEquals("1,Alice\r\n2,Bob", output.toString());
		}
	}

	@Test
	public void writeBeansStreamWithHeaderTest() {
		assertWriteBeans(true, "name\r\nAlice\r\nBob");
	}

	@Test
	public void writeBeansStreamWithoutHeaderTest() {
		assertWriteBeans(false, "Alice\r\nBob");
	}

	private void assertWriteBeans(final boolean header, final String expected) {
		final Stream<User> stream = Stream.of(new User("Alice"), new User("Bob"));
		final Iterable<User> beans = stream::iterator;
		final StringWriter output = new StringWriter();
		try (final CsvWriter writer = new CsvWriter(output)) {
			writer.writeBeans(beans, header);
			assertEquals(expected, output.toString());
		}
	}

	@Test
	public void writeNullAndEmptyTest() {
		final StringWriter output = new StringWriter();
		try (final CsvWriter writer = new CsvWriter(output)) {
			writer.write((Iterable<?>) null);
			writer.write(Collections.emptyList());
			writer.writeBeans(null);
			writer.writeBeans(Collections.emptyList());
		}
		assertEquals("", output.toString());
	}

	public static class User {
		public String name;

		public User(final String name) {
			this.name = name;
		}
	}
}
