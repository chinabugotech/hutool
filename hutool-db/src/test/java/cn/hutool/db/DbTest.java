package cn.hutool.db;

import cn.hutool.db.handler.EntityListHandler;
import cn.hutool.db.sql.Condition;
import cn.hutool.log.StaticLog;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Db对象单元测试
 * @author looly
 *
 */
public class DbTest {

	@Test
	public void queryTest() throws SQLException {
		List<Entity> find = Db.use().query("select * from user where age = ?", 18);
		assertEquals("王五", find.get(0).get("name"));
	}

	@Test
	public void findTest() throws SQLException {
		List<Entity> find = Db.use().find(Entity.create("user").set("age", 18));
		assertEquals("王五", find.get(0).get("name"));
	}

	@Test
	public void pageTest() throws SQLException {
		// 测试数据库中一共4条数据，第0页有3条，第1页有1条
		List<Entity> page0 = Db.use().page(Entity.create("user"), 0, 3);
		assertEquals(3, page0.size());
		List<Entity> page1 = Db.use().page(Entity.create("user"), 1, 3);
		assertEquals(1, page1.size());
	}

	@Test
	public void pageTest2() throws SQLException {
		String sql = "select * from user order by name";
		// 测试数据库中一共4条数据，第0页有3条，第1页有1条
		List<Entity> page0 = Db.use().page(
				sql, Page.of(0, 3));
		assertEquals(3, page0.size());

		List<Entity> page1 = Db.use().page(
				sql, Page.of(1, 3));
		assertEquals(1, page1.size());
	}

	@Test
	public void pageWithParamsTest() throws SQLException {
		String sql = "select * from user where name = ?";
		PageResult<Entity> result = Db.use().page(
				sql, Page.of(0, 3), "张三");

		assertEquals(2, result.getTotal());
		assertEquals(1, result.getTotalPage());
		assertEquals(2, result.size());
	}

	@Test
	public void pageMultilineUnionTest() throws SQLException {
		// 两个查询各返回4条记录，计数时不能只保留最后一行的 SELECT
		final String sql = "select name from user union all\nselect name from user order by name";
		final PageResult<Entity> result = Db.use().page(sql, Page.of(0, 3));
		assertEquals(8, result.getTotal());
		assertEquals(3, result.getTotalPage());
	}

	@Test
	public void countTest() throws SQLException {
		final long count = Db.use().count("select * from user");
		assertEquals(4, count);
	}

	@Test
	public void countByQueryTest() throws SQLException {
		final long count = Db.use().count(Entity.create("user"));
		assertEquals(4, count);
	}

	@Test
	public void countTest2() throws SQLException {
		final long count = Db.use().count("select * from user order by name DESC");
		assertEquals(4, count);
	}

	@Test
	public void countMultilineSqlTest() throws SQLException {
		final long count = Db.use().count("select * from user\nwhere name = ? order by age desc", "张三");
		assertEquals(2, count);
	}

	@Test
	public void findLikeTest() throws SQLException {
		// 方式1
		List<Entity> find = Db.use().find(Entity.create("user").set("name", "like 王%"));
		assertEquals("王五", find.get(0).get("name"));

		// 方式2
		find = Db.use().findLike("user", "name", "王", Condition.LikeType.StartWith);
		assertEquals("王五", find.get(0).get("name"));

		// 方式3
		find = Db.use().query("select * from user where name like ?", "王%");
		assertEquals("王五", find.get(0).get("name"));
	}

	@Test
	public void findByTest() throws SQLException {
		List<Entity> find = Db.use().findBy("user",
				Condition.parse("age", "> 18"),
				Condition.parse("age", "< 100")
		);
		for (Entity entity : find) {
			StaticLog.debug("{}", entity);
		}
		assertEquals("unitTestUser", find.get(0).get("name"));
	}

	@Test
	@Disabled
	public void txTest() throws SQLException {
		Db.use().tx(db -> {
			db.insert(Entity.create("user").set("name", "unitTestUser2"));
			db.update(Entity.create().set("age", 79), Entity.create("user").set("name", "unitTestUser2"));
			db.del("user", "name", "unitTestUser2");
		});
	}

	@Test
	@Disabled
	public void queryFetchTest() throws SQLException {
		// https://gitee.com/chinabugotech/hutool/issues/I4JXWN
		Db.use().query((conn->{
			PreparedStatement ps = conn.prepareStatement("select * from table",
					ResultSet.TYPE_FORWARD_ONLY,
					ResultSet.CONCUR_READ_ONLY);
			ps.setFetchSize(Integer.MIN_VALUE);
			ps.setFetchDirection(ResultSet.FETCH_FORWARD);
			return ps;
		}), EntityListHandler.create());
	}

	@Test
	@Disabled
	public void findWithDotTest() throws SQLException {
		Db.use().find(Entity.create("user").set("a.b", "1"));
	}
}
