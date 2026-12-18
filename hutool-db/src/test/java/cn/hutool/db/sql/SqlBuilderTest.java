package cn.hutool.db.sql;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class SqlBuilderTest {

	@Test
	public void queryNullTest() {
		SqlBuilder builder = SqlBuilder.create().select().from("user").where(new Condition("name", "= null"));
		assertEquals("SELECT * FROM user WHERE name IS NULL", builder.build());

		SqlBuilder builder2 = SqlBuilder.create().select().from("user").where(new Condition("name", "is null"));
		assertEquals("SELECT * FROM user WHERE name IS NULL", builder2.build());

		SqlBuilder builder3 = SqlBuilder.create().select().from("user").where(new Condition("name", "!= null"));
		assertEquals("SELECT * FROM user WHERE name IS NOT NULL", builder3.build());

		SqlBuilder builder4 = SqlBuilder.create().select().from("user").where(new Condition("name", "is not null"));
		assertEquals("SELECT * FROM user WHERE name IS NOT NULL", builder4.build());
	}

	@Test
	public void orderByTest() {
		SqlBuilder builder = SqlBuilder.create().select("id", "username").from("user")
				.join("role", SqlBuilder.Join.INNER)
				.on("user.id = role.user_id")
				.where(new Condition("age", ">=", 18),
						new Condition("username", "abc", Condition.LikeType.Contains)
				).orderBy(new Order("id"));

		assertEquals("SELECT id,username FROM user INNER JOIN role ON user.id = role.user_id WHERE age >= ? AND username LIKE ? ORDER BY id", builder.build());
	}

	@Test
	public void likeTest() {
		Condition conditionEquals = new Condition("user", "123", Condition.LikeType.Contains);
		conditionEquals.setPlaceHolder(false);

		SqlBuilder sqlBuilder = new SqlBuilder();
		sqlBuilder.select("id");
		sqlBuilder.from("user");
		sqlBuilder.where(conditionEquals);
		String s1 = sqlBuilder.build();
		assertEquals("SELECT id FROM user WHERE user LIKE '%123%'", s1);
	}

	@Test
	public void inWithoutWrapperTest() {
		assertEquals("id IN (1,2,3)", SqlBuilder.create().in("id", 1, 2, 3).build());
	}

	@Test
	public void inWithWrapperTest() {
		assertEquals("`id` IN (1,2,3)", SqlBuilder.create(new Wrapper('`')).in("id", 1, 2, 3).build());
	}
}
