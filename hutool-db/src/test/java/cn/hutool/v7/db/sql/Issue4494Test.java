/*
 * Copyright (c) 2026 Hutool Team.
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

package cn.hutool.v7.db.sql;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4494Test {
	@Test
	public void keepInnerOrderByTest() {
		final String sql = "SELECT * FROM (\r\nSELECT id FROM users ORDER BY id LIMIT 2\r\n) t";
		assertEquals(sql, SqlUtil.removeOuterOrderBy(sql));
		assertEquals(sql, SqlUtil.removeOuterOrderBy(sql + " ORDER BY id DESC"));
	}

	@Test
	public void keepWindowOrderByTest() {
		final String sql = "SELECT row_number() OVER (PARTITION BY age ORDER BY id) FROM users";
		assertEquals(sql, SqlUtil.removeOuterOrderBy(sql));
	}

	@Test
	public void ignoreQuotedAndCommentedOrderByTest() {
		final String sql = "SELECT * FROM users WHERE name = 'a order by b' /* ( */ -- order by id\n";
		assertEquals(sql, SqlUtil.removeOuterOrderBy(sql));
		assertEquals(sql, SqlUtil.removeOuterOrderBy(sql + "ORDER BY name"));

		final String quoted = "SELECT $$a order by b$$ AS note FROM users";
		assertEquals(quoted, SqlUtil.removeOuterOrderBy(quoted + " ORDER BY id"));
	}
}
