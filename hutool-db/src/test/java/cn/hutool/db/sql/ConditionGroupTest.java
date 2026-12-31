package cn.hutool.db.sql;

import cn.hutool.core.collection.ListUtil;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ConditionGroupTest {
	@Test
	public void ConditionGroupToStringTest() {
		Condition condition1 = new Condition("a", "A");
		Condition condition2 = new Condition("b", "B");
		condition2.setLinkOperator(LogicalOperator.OR);
		Condition condition3 = new Condition("c", "C");
		Condition condition4 = new Condition("d", "D");

		ConditionGroup cg = new ConditionGroup();
		cg.addConditions(condition1, condition2);

		// 条件组嵌套情况
		ConditionGroup cg2 = new ConditionGroup();
		cg2.addConditions(cg, condition3);

		final ConditionBuilder conditionBuilder = ConditionBuilder.of(cg2, condition4);

		assertEquals("((a = ? OR b = ?) AND c = ?) AND d = ?", conditionBuilder.build());
		assertEquals(ListUtil.of("A", "B", "C", "D"), conditionBuilder.getParamValues());
	}

	@Test
	public void wrapNestedConditionGroupTest() {
		final Condition kind = new Condition("kind", "book");
		kind.setLinkOperator(LogicalOperator.OR);
		final ConditionGroup inner = new ConditionGroup();
		inner.addConditions(new Condition("order", 2), kind);
		final ConditionGroup outer = new ConditionGroup();
		outer.addConditions(inner, new Condition("id", 1));

		final SqlBuilder sql = SqlBuilder.create(new Wrapper('`')).select("*").from("t").where(outer);
		assertEquals("SELECT * FROM `t` WHERE ((`order` = ? OR `kind` = ?) AND `id` = ?)", sql.build());
		assertEquals(ListUtil.of(2, "book", 1), sql.getParamValues());

		// 同一条件组可用于不带包装符的查询
		assertEquals("((order = ? OR kind = ?) AND id = ?)", ConditionBuilder.of(outer).build());
	}
}
