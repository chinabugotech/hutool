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

package cn.hutool.v7.db.sql;

import cn.hutool.v7.core.io.IoUtil;
import cn.hutool.v7.core.regex.PatternPool;
import cn.hutool.v7.core.regex.ReUtil;
import cn.hutool.v7.core.text.StrUtil;
import cn.hutool.v7.core.util.CharsetUtil;
import cn.hutool.v7.db.DbException;
import cn.hutool.v7.db.Entity;
import cn.hutool.v7.db.sql.Condition.LikeType;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.Charset;
import java.sql.*;
import java.util.List;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQL相关工具类，包括相关SQL语句拼接等
 *
 * @author Looly
 * @since 4.0.10
 */
public class SqlUtil {

	/**
	 * 创建SQL中的order by语句的正则，跳过引号和注释，匹配括号和 ORDER BY 子句的起始位置
	 */
	private static final Pattern PATTERN_ORDER_BY = PatternPool.get(
		"'[^']*'|\"[^\"]*\"|`[^`]*`|\\[[^]]*]|\\$\\$.*?\\$\\$"
			+ "|--[^\\r\\n]*[\\r\\n]*|/\\*.*?\\*/|[()]"
			// 保留行注释后的换行，避免注释掉 count 子查询的右括号
			+ "|(?:\\r\\n|\\s|(?<=\\s))(order\\s+by\\s+)(?=\\S)",
		Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
	/**
	 * SQL中的in语句部分的正则
	 */
	private static final Pattern PATTERN_IN_CLAUSE = PatternPool.get("\\s+in\\s*[(]\\s*$", Pattern.CASE_INSENSITIVE);

	/**
	 * 构件相等条件的where语句<br>
	 * 如果没有条件语句，泽返回空串，表示没有条件
	 *
	 * @param entity      条件实体
	 * @param paramValues 条件值得存放List
	 * @return 带where关键字的SQL部分
	 */
	public static String buildEqualsWhere(final Entity entity, final List<Object> paramValues) {
		if (null == entity || entity.isEmpty()) {
			return StrUtil.EMPTY;
		}

		final StringBuilder sb = new StringBuilder(" WHERE ");
		boolean isNotFirst = false;
		for (final Entry<String, Object> entry : entity.entrySet()) {
			if (isNotFirst) {
				sb.append(" and ");
			} else {
				isNotFirst = true;
			}
			sb.append("`").append(entry.getKey()).append("`").append(" = ?");
			paramValues.add(entry.getValue());
		}

		return sb.toString();
	}

	/**
	 * 通过实体对象构建条件对象
	 *
	 * @param entity 实体对象
	 * @return 条件对象
	 */
	public static Condition[] buildConditions(final Entity entity) {
		if (null == entity || entity.isEmpty()) {
			return null;
		}

		final Condition[] conditions = new Condition[entity.size()];
		int i = 0;
		Object value;
		for (final Entry<String, Object> entry : entity.entrySet()) {
			value = entry.getValue();
			if (value instanceof Condition) {
				conditions[i++] = (Condition) value;
			} else {
				conditions[i++] = new Condition(entry.getKey(), value);
			}
		}

		return conditions;
	}

	/**
	 * 创建LIKE语句中的值，创建的结果为：
	 *
	 * <pre>
	 * 1、LikeType.StartWith: '%value'
	 * 2、LikeType.EndWith: 'value%'
	 * 3、LikeType.Contains: '%value%'
	 * </pre>
	 * <p>
	 * 如果withLikeKeyword为true，则结果为：
	 *
	 * <pre>
	 * 1、LikeType.StartWith: LIKE '%value'
	 * 2、LikeType.EndWith: LIKE 'value%'
	 * 3、LikeType.Contains: LIKE '%value%'
	 * </pre>
	 *
	 * @param value           被查找值
	 * @param likeType        LIKE值类型 {@link LikeType}
	 * @param withLikeKeyword 是否包含LIKE关键字
	 * @return 拼接后的like值
	 */
	public static String buildLikeValue(final String value, final LikeType likeType, final boolean withLikeKeyword) {
		if (null == value) {
			return null;
		}

		final StringBuilder likeValue = StrUtil.builder(withLikeKeyword ? "LIKE " : "");
		switch (likeType) {
			case StartWith:
				likeValue.append(value).append('%');
				break;
			case EndWith:
				likeValue.append('%').append(value);
				break;
			case Contains:
				likeValue.append('%').append(value).append('%');
				break;

			default:
				break;
		}
		return likeValue.toString();
	}

	/**
	 * 格式化SQL
	 *
	 * @param sql SQL
	 * @return 格式化后的SQL
	 */
	public static String formatSql(final String sql) {
		return SqlFormatter.format(sql);
	}

	/**
	 * 将RowId转为字符串
	 *
	 * @param rowId RowId
	 * @return RowId字符串
	 */
	public static String rowIdToString(final RowId rowId) {
		return StrUtil.str(rowId.getBytes(), CharsetUtil.ISO_8859_1);
	}

	/**
	 * Clob字段值转字符串
	 *
	 * @param clob {@link Clob}
	 * @return 字符串
	 * @since 3.0.6
	 */
	public static String clobToStr(final Clob clob) {
		Reader reader = null;
		try {
			reader = clob.getCharacterStream();
			return IoUtil.read(reader);
		} catch (final SQLException e) {
			throw new DbException(e);
		} finally {
			IoUtil.closeQuietly(reader);
		}
	}

	/**
	 * Blob字段值转字符串
	 *
	 * @param blob    {@link Blob}
	 * @param charset 编码
	 * @return 字符串
	 * @since 3.0.6
	 */
	public static String blobToStr(final Blob blob, final Charset charset) {
		InputStream in = null;
		try {
			in = blob.getBinaryStream();
			return IoUtil.read(in, charset);
		} catch (final SQLException e) {
			throw new DbException(e);
		} finally {
			IoUtil.closeQuietly(in);
		}
	}

	/**
	 * 创建Blob对象
	 *
	 * @param conn          {@link Connection}
	 * @param dataStream    数据流，使用完毕后关闭
	 * @param closeAfterUse 使用完毕是否关闭流
	 * @return {@link Blob}
	 * @since 4.5.13
	 */
	public static Blob createBlob(final Connection conn, final InputStream dataStream, final boolean closeAfterUse) {
		Blob blob;
		OutputStream out = null;
		try {
			blob = conn.createBlob();
			out = blob.setBinaryStream(1);
			IoUtil.copy(dataStream, out);
		} catch (final SQLException e) {
			throw new DbException(e);
		} finally {
			IoUtil.closeQuietly(out);
			if (closeAfterUse) {
				IoUtil.closeQuietly(dataStream);
			}
		}
		return blob;
	}

	/**
	 * 创建Blob对象
	 *
	 * @param conn {@link Connection}
	 * @param data 数据
	 * @return {@link Blob}
	 * @since 4.5.13
	 */
	public static Blob createBlob(final Connection conn, final byte[] data) {
		final Blob blob;
		try {
			blob = conn.createBlob();
			blob.setBytes(0, data);
		} catch (final SQLException e) {
			throw new DbException(e);
		}
		return blob;
	}

	/**
	 * 转换为{@link java.sql.Date}
	 *
	 * @param date {@link java.util.Date}
	 * @return {@link java.sql.Date}
	 * @since 3.1.2
	 */
	public static java.sql.Date toSqlDate(final java.util.Date date) {
		return new java.sql.Date(date.getTime());
	}

	/**
	 * 转换为{@link java.sql.Timestamp}
	 *
	 * @param date {@link java.util.Date}
	 * @return {@link java.sql.Timestamp}
	 * @since 3.1.2
	 */
	public static java.sql.Timestamp toSqlTimestamp(final java.util.Date date) {
		return new java.sql.Timestamp(date.getTime());
	}

	/**
	 * 移除 SQL 最外层的 ORDER BY 子句，保留子查询和窗口函数中的排序
	 *
	 * @param selectSql 原始 SQL
	 * @return 移除 ORDER BY 子句后的 SQL
	 */
	public static String removeOuterOrderBy(final String selectSql) {
		if (StrUtil.isEmpty(selectSql)) {
			return selectSql;
		}
		final Matcher matcher = PATTERN_ORDER_BY.matcher(selectSql);
		int depth = 0;
		while (matcher.find()) {
			final char ch = selectSql.charAt(matcher.start());
			if ('(' == ch) {
				depth++;
			} else if (')' == ch) {
				depth--;
			} else if (0 == depth && matcher.start(1) >= 0) {
				return StrUtil.subPre(selectSql, matcher.start());
			}
		}
		return selectSql;
	}

	/**
	 * 判断当前上下文是否在 IN 子句中
	 * 通过检查变量前的SQL文本，判断是否符合 IN 子句的模式
	 *
	 * @param sql 当前已构建的SQL
	 * @return 是否在 IN 子句中
	 */
	public static boolean isInClause(final CharSequence sql) {
		return ReUtil.contains(PATTERN_IN_CLAUSE, sql);
	}
}
