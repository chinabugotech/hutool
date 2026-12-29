package cn.hutool.core.text.csv;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Console;
import cn.hutool.core.util.CharsetUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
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
	public void writeWithAliasTest(){
		final CsvWriteConfig csvWriteConfig = CsvWriteConfig.defaultConfig()
				.addHeaderAlias("name", "姓名")
				.addHeaderAlias("gender", "性别");

		final CsvWriter writer = CsvUtil.getWriter(
				FileUtil.file("d:/test/csvAliasTest.csv"),
				CharsetUtil.CHARSET_GBK, false, csvWriteConfig);

		writer.writeHeaderLine("name", "gender", "address");
		writer.writeLine("张三", "男", "XX市XX区");
		writer.writeLine("李四", "男", "XX市XX区,01号");
		writer.close();
	}

	@Test
	@Disabled
	public void issue2255Test(){
		String fileName = "D:/test/" + new Random().nextInt(100) + "-a.csv";
		CsvWriter writer = CsvUtil.getWriter(fileName, CharsetUtil.CHARSET_UTF_8);
		List<String> list = new ArrayList<>();
		for (int i = 0; i < 10000; i++) {
			list.add(i+"");
		}
		Console.log("{} : {}", fileName, list.size());
		for (String s : list) {
			writer.writeLine(s);
		}
		writer.close();
	}

	@Test
	@Disabled
	public void writeAppendTest(){
		final CsvWriter writer = CsvUtil.getWriter(
				FileUtil.file("d:/test/writeAppendTest.csv"),
				CharsetUtil.CHARSET_GBK, true);

		writer.writeHeaderLine("name", "gender", "address");
		writer.writeLine("张三", "男", "XX市XX区");
		writer.writeLine("李四", "男", "XX市XX区,01号");

		writer.writeLine("张三2", "男", "XX市XX区");
		writer.writeLine("李四2", "男", "XX市XX区,01号");
		writer.close();
	}

	@Test
	public void writeCsvReaderTest() throws IOException {
		assertCopy("id,name\r\n1,Alice\r\n2,Bob");
	}

	@Test
	public void writeCsvReaderBeyondBufferTest() throws IOException {
		final StringBuilder csv = new StringBuilder("id,name");
		for (int i = 0; i < 1000; i++) {
			csv.append("\r\n").append(i).append(",name").append(i);
		}
		assertCopy(csv.toString());
	}

	private void assertCopy(final String csv) throws IOException {
		final StringWriter output = new StringWriter();
		try (CsvReader reader = CsvUtil.getReader(new StringReader(csv));
			 CsvWriter writer = new CsvWriter(output)) {
			writer.write(reader);
			assertEquals(csv, output.toString());
		}
	}

	@Test
	public void writeStreamTest() {
		final Stream<String[]> stream = Stream.of(new String[]{"1", "Alice"}, new String[]{"2", "Bob"});
		final Iterable<String[]> lines = stream::iterator;
		final StringWriter output = new StringWriter();
		try (CsvWriter writer = new CsvWriter(output)) {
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
		try (CsvWriter writer = new CsvWriter(output)) {
			writer.writeBeans(beans, header);
			assertEquals(expected, output.toString());
		}
	}

	@Test
	public void writeNullAndEmptyTest() {
		final StringWriter output = new StringWriter();
		try (CsvWriter writer = new CsvWriter(output)) {
			writer.write((Iterable<?>) null);
			writer.write(Collections.emptyList());
			writer.writeBeans(null);
			writer.writeBeans(Collections.emptyList());
		}
		assertEquals("", output.toString());
	}

	public static class User {
		public String name;

		public User(String name) {
			this.name = name;
		}
	}
}
