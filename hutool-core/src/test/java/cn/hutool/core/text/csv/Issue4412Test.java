package cn.hutool.core.text.csv;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4412Test {

	@Test
	public void keepQuotedEmptyFieldTest() {
		// 物理空行应跳过，只有包装符的空字段记录属于有效数据
		String csv = "name\nAlice\n\"\"\n\nBob\n";
		CsvReadConfig config = CsvReadConfig.defaultConfig().setContainsHeader(true);
		CsvParser parser = new CsvParser(new StringReader(csv), config);

		CsvRow row = parser.nextRow();
		assertEquals("Alice", row.get(0));
		row = parser.nextRow();
		assertEquals(2, row.getOriginalLineNumber());
		assertEquals("", row.get(0));
		row = parser.nextRow();
		assertEquals(4, row.getOriginalLineNumber());
		assertEquals("Bob", row.get(0));
		assertEquals(null, parser.nextRow());
		IoUtil.close(parser);
	}

	@Test
	public void writerReaderRoundTripTest() {
		// 写出时总是加包装符，读回时不能把这条只有空字段的记录当成空行丢掉
		StringWriter out = new StringWriter();
		CsvWriteConfig writeConfig = CsvWriteConfig.defaultConfig().setAlwaysDelimitText(true);
		CsvWriter writer = new CsvWriter(out, writeConfig);
		writer.writeLine("name");
		writer.writeLine("Alice");
		writer.writeLine("");
		writer.writeLine("Bob");
		writer.close();

		CsvReader reader = new CsvReader(CsvReadConfig.defaultConfig().setContainsHeader(true));
		List<CsvRow> rows = reader.read(StrUtil.getReader(out.toString())).getRows();
		assertEquals(3, rows.size());
		assertEquals("Alice", rows.get(0).get(0));
		assertEquals("", rows.get(1).get(0));
		assertEquals("Bob", rows.get(2).get(0));
	}
}
