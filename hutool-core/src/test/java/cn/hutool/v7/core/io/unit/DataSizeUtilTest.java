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

package cn.hutool.v7.core.io.unit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DataSizeUtilTest {

	@Test
	public void parseTest(){
		long parse = DataSizeUtil.parse("3M");
		assertEquals(3145728, parse);

		parse = DataSizeUtil.parse("3m");
		assertEquals(3145728, parse);

		parse = DataSizeUtil.parse("3MB");
		assertEquals(3145728, parse);

		parse = DataSizeUtil.parse("3mb");
		assertEquals(3145728, parse);

		parse = DataSizeUtil.parse("3.1M");
		assertEquals(3250585, parse);

		parse = DataSizeUtil.parse("3.1m");
		assertEquals(3250585, parse);

		parse = DataSizeUtil.parse("3.1MB");
		assertEquals(3250585, parse);

		parse = DataSizeUtil.parse("-3.1MB");
		assertEquals(-3250585, parse);

		parse = DataSizeUtil.parse("+3.1MB");
		assertEquals(3250585, parse);

		parse = DataSizeUtil.parse("3.1mb");
		assertEquals(3250585, parse);

		parse = DataSizeUtil.parse("3.1");
		assertEquals(3, parse);

		final IllegalArgumentException ie = Assertions.assertThrows(IllegalArgumentException.class,
			() -> DataSizeUtil.parse("3.1.3"));
		assertEquals("'3.1.3' is not a valid data size", ie.getMessage());


	}

	@Test
	public void formatTest(){
		String format = DataSizeUtil.format(Long.MAX_VALUE);
		assertEquals("8 EB", format);

		format = DataSizeUtil.format(1024L * 1024 * 1024 * 1024 * 1024);
		assertEquals("1 PB", format);

		format = DataSizeUtil.format(1024L * 1024 * 1024 * 1024);
		assertEquals("1 TB", format);
	}

	@Test
	void issueI88Z4ZTest() {
		final String size = DataSizeUtil.format(10240000);
		final long bytes = DataSize.parse(size).toBytes();
		assertEquals(10244587, bytes);
	}

	@Test
	void issueICXXVFTest(){
		final long parse = DataSizeUtil.parse("279.40GiB");
		assertEquals(300003465625L, parse);
	}

	@Test
	void formatRoundUpToNextUnitTest(){
		// 保留两位小数后为1024时应进位到下一个单位
		assertEquals("1 MB", DataSizeUtil.format(1048575));
		assertEquals("1 GB", DataSizeUtil.format(1073741823L));
		assertEquals("1 TB", DataSizeUtil.format(1099511627775L));
		assertEquals("1,023.99 KB", DataSizeUtil.format(1048565));
		assertEquals("1,023 B", DataSizeUtil.format(1023));
	}

	@Test
	void parseFormattedPetabytesAndExabytesTest(){
		assertEquals(1L << 50, DataSizeUtil.parse(DataSizeUtil.format(1L << 50)));
		assertEquals(1L << 60, DataSizeUtil.parse(DataSizeUtil.format(1L << 60)));
		assertEquals(3L << 59, DataSizeUtil.parse("1.5 EiB"));
	}

	@Test
	void parseExabytesBoundaryTest(){
		assertEquals(Long.MIN_VALUE, DataSizeUtil.parse("-8 EB"));
		Assertions.assertThrows(IllegalArgumentException.class, () -> DataSizeUtil.parse("8 EB"));
	}
}
