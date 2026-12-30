package cn.hutool.db.meta;

import cn.hutool.db.ds.simple.SimpleDataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Issue4529Test {
	private static DataSource ds;

	@BeforeAll
	public static void init() throws SQLException {
		ds = new SimpleDataSource("jdbc:h2:mem:issue4529;DB_CLOSE_DELAY=-1", "sa", "");
		try (final Connection conn = ds.getConnection(); final Statement st = conn.createStatement()) {
			st.execute("CREATE TABLE \"my_table\" (\"id\" VARCHAR(100) NOT NULL, \"name\" VARCHAR(100), PRIMARY KEY (\"id\"))");
			st.execute("CREATE TABLE \"myxtable\" (\"id1\" VARCHAR(100) NOT NULL, \"name1\" VARCHAR(100), PRIMARY KEY (\"id1\"))");
			st.execute("COMMENT ON TABLE \"my_table\" IS 'target-table'");
			st.execute("COMMENT ON TABLE \"myxtable\" IS 'sibling-table'");

			st.execute("CREATE TABLE \"my%table\" (\"pid\" VARCHAR(100))");
			st.execute("CREATE TABLE \"myabctable\" (\"aid\" VARCHAR(100))");
			st.execute("COMMENT ON TABLE \"my%table\" IS 'percent-table'");
			st.execute("COMMENT ON TABLE \"myabctable\" IS 'abc-table'");

			st.execute("CREATE TABLE \"my\\table\" (\"bid\" VARCHAR(100))");
			st.execute("CREATE TABLE \"my\\\\table\" (\"cid\" VARCHAR(100))");
			st.execute("COMMENT ON TABLE \"my\\table\" IS 'escape-table'");
			st.execute("COMMENT ON TABLE \"my\\\\table\" IS 'double-escape-table'");
		}
	}

	@Test
	public void underscoreTableMetaTest() {
		final Table table = MetaUtil.getTableMeta(ds, "my_table");
		assertEquals(new HashSet<>(Arrays.asList("id", "name")), columnNames(table));
		assertEquals("target-table", table.getComment());
		assertEquals(new HashSet<>(Arrays.asList("id")), table.getPkNames());
	}

	@Test
	public void underscoreColumnNamesTest() {
		assertArrayEquals(new String[]{"id", "name"}, MetaUtil.getColumnNames(ds, "my_table"));
	}

	@Test
	public void underscoreRemarksTest() throws SQLException {
		try (final Connection conn = ds.getConnection()) {
			assertEquals("target-table", MetaUtil.getRemarks(conn.getMetaData(), conn.getCatalog(), conn.getSchema(), "my_table"));
		}
	}

	@Test
	public void percentTableMetaTest() {
		final Table table = MetaUtil.getTableMeta(ds, "my%table");
		assertEquals(new HashSet<>(Arrays.asList("pid")), columnNames(table));
		assertEquals("percent-table", table.getComment());
	}

	@Test
	public void percentColumnNamesTest() {
		assertArrayEquals(new String[]{"pid"}, MetaUtil.getColumnNames(ds, "my%table"));
	}

	@Test
	public void escapeCharTableMetaTest() {
		final Table table = MetaUtil.getTableMeta(ds, "my\\table");
		assertEquals(new HashSet<>(Arrays.asList("bid")), columnNames(table));
		assertEquals("escape-table", table.getComment());

		final Table doubleEscapeTable = MetaUtil.getTableMeta(ds, "my\\\\table");
		assertEquals(new HashSet<>(Arrays.asList("cid")), columnNames(doubleEscapeTable));
		assertEquals("double-escape-table", doubleEscapeTable.getComment());
	}

	@Test
	public void escapeCharColumnNamesTest() {
		assertArrayEquals(new String[]{"bid"}, MetaUtil.getColumnNames(ds, "my\\table"));
	}

	@Test
	public void emptyEscapeKeepsOriginalPatternTest() {
		final DataSource emptyEscapeDs = wrap(ds, DataSource.class, "");
		final Table table = MetaUtil.getTableMeta(emptyEscapeDs, "my_table");
		assertTrue(columnNames(table).containsAll(Arrays.asList("id", "name", "id1", "name1")));
		assertTrue(Arrays.asList(MetaUtil.getColumnNames(emptyEscapeDs, "my_table")).containsAll(Arrays.asList("id", "name", "id1", "name1")));
	}

	@Test
	public void getTablesByNameTest() {
		final List<String> tables = MetaUtil.getTables(ds, null, "my_table", TableType.TABLE);
		assertEquals(1, tables.size());
		assertEquals("my_table", tables.get(0));
	}

	private static HashSet<String> columnNames(final Table table) {
		final HashSet<String> names = new HashSet<>();
		table.getColumns().forEach(column -> names.add(column.getName()));
		return names;
	}

	@SuppressWarnings("unchecked")
	private static <T> T wrap(final T target, final Class<T> type, final String escape) {
		return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, new InvocationHandler() {
			@Override
			public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
				if (DatabaseMetaData.class == type && "getSearchStringEscape".equals(method.getName())) {
					return escape;
				}
				try {
					final Object result = method.invoke(target, args);
					if (result instanceof Connection) {
						return wrap((Connection) result, Connection.class, escape);
					}
					if (result instanceof DatabaseMetaData) {
						return wrap((DatabaseMetaData) result, DatabaseMetaData.class, escape);
					}
					return result;
				} catch (final InvocationTargetException e) {
					throw e.getCause();
				}
			}
		});
	}
}
