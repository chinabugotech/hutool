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

package cn.hutool.v7.core.collection;

import cn.hutool.v7.core.collection.set.UniqueKeySet;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class UniqueKeySetTest {

	@Test
	public void addTest(){
		final Set<UniqueTestBean> set = new UniqueKeySet<>(UniqueTestBean::getId);
		set.add(new UniqueTestBean("id1", "张三", "地球"));
		set.add(new UniqueTestBean("id2", "李四", "火星"));
		// id重复，替换之前的元素
		set.add(new UniqueTestBean("id2", "王五", "木星"));

		// 后两个ID重复
		assertEquals(2, set.size());
	}

	@Data
	@AllArgsConstructor
	static class UniqueTestBean{
		private String id;
		private String name;
		private String address;
	}

	@Test
	public void cloneTest() {
		final UniqueKeySet<String, UniqueTestBean> set = new UniqueKeySet<>(UniqueTestBean::getId);
		final UniqueTestBean original = new UniqueTestBean("id1", "张三", "地球");
		set.add(original);

		final UniqueKeySet<String, UniqueTestBean> copy = set.clone();
		assertSame(original, copy.iterator().next());
		final UniqueTestBean replacement = new UniqueTestBean("id1", "李四", "火星");
		copy.add(replacement);
		assertEquals(1, copy.size());
		assertSame(replacement, copy.iterator().next());
		assertSame(original, set.iterator().next());

		set.clear();
		assertEquals(1, copy.size());
	}
}
