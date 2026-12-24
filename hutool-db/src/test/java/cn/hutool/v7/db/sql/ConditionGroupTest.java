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

import cn.hutool.v7.core.collection.ListUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConditionGroupTest {
	@Test
	public void ConditionGroupToStringTest() {
		final Condition condition1 = new Condition("a", "A");
		final Condition condition2 = new Condition("b", "B");
		condition2.setLinkOperator(LogicalOperator.OR);
		final Condition condition3 = new Condition("c", "C");
		final Condition condition4 = new Condition("d", "D");

		final ConditionGroup cg = new ConditionGroup();
		cg.addConditions(condition1, condition2);

		// 条件组嵌套情况
		final ConditionGroup cg2 = new ConditionGroup();
		cg2.addConditions(cg, condition3);

		final ConditionBuilder conditionBuilder = ConditionBuilder.of(cg2, condition4);

		assertEquals("((a = ? OR b = ?) AND c = ?) AND d = ?", conditionBuilder.build());
		assertEquals(ListUtil.view("A", "B", "C", "D"), conditionBuilder.getParamValues());
	}

	@Test
	public void wrapNestedConditionGroupTest() {
		final Condition kind = new Condition("kind", "book");
		kind.setLinkOperator(LogicalOperator.OR);
		final ConditionGroup inner = new ConditionGroup();
		inner.addConditions(new Condition("order", 2), kind);
		final ConditionGroup outer = new ConditionGroup();
		outer.addConditions(inner, new Condition("id", 1));

		final SqlBuilder sql = SqlBuilder.of(new QuoteWrapper('`')).select("*").from("t").where(outer);
		assertEquals("SELECT * FROM `t` WHERE ((`order` = ? OR `kind` = ?) AND `id` = ?)", sql.build());
		assertEquals(ListUtil.of(2, "book", 1), sql.getParamValues());

		// 同一条件组可用于不带包装符的查询
		assertEquals("((order = ? OR kind = ?) AND id = ?)", ConditionBuilder.of(outer).build());
	}
}
