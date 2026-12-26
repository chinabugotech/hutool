package cn.hutool.db.sql;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Issue4066Test {
	/**
	 * 基础测试：简单的 ORDER BY 语句
	 */
	@Test
	public void removeOuterOrderByTest1() {
		// 测试基本的ORDER BY移除
		final String sql = "SELECT * FROM users ORDER BY name";
		final String result = SqlUtil.removeOuterOrderBy(sql);

		assertEquals("SELECT * FROM users", result);
	}

	/**
	 * 多字段 ORDER BY 测试：包含多个排序字段的复杂 ORDER BY语句
	 */
	@Test
	public void removeOuterOrderByTest2() {
		// 测试多字段ORDER BY移除
		final String sql = "SELECT id, name, age FROM users WHERE status = 'active' ORDER BY name ASC, age DESC, created_date";
		final String result = SqlUtil.removeOuterOrderBy(sql);

		assertEquals("SELECT id, name, age FROM users WHERE status = 'active'", result);
	}

	/**
	 * 测试不含Order by的语句
	 */
	@Test
	public void removeOuterOrderByTest3() {
		final String sql = "SELECT * FROM users";
		final String result = SqlUtil.removeOuterOrderBy(sql);

		assertEquals("SELECT * FROM users", result);
	}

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
