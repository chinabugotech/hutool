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

package cn.hutool.v7.setting;

import cn.hutool.v7.core.lang.Console;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Setting单元测试
 *
 * @author Looly
 */
public class SettingTest {

	@Test
	public void settingTest() {
		//noinspection MismatchedQueryAndUpdateOfCollection
		final Setting setting = new Setting("test.setting", true);

		final String driver = setting.getStrByGroup("driver", "demo");
		assertEquals("com.mysql.jdbc.Driver", driver);

		//本分组变量替换
		final String user = setting.getStrByGroup("user", "demo");
		assertEquals("rootcom.mysql.jdbc.Driver", user);

		//跨分组变量替换
		final String user2 = setting.getStrByGroup("user2", "demo");
		assertEquals("rootcom.mysql.jdbc.Driver", user2);

		//默认值测试
		final String value = setting.getStr("keyNotExist", "defaultTest");
		assertEquals("defaultTest", value);
	}

	@Test
	@Disabled
	public void settingTestForAbsPath() {
		//noinspection MismatchedQueryAndUpdateOfCollection
		final Setting setting = new Setting("d:\\excel-plugin\\other.setting", true);
		Console.log(setting.getStr("a"));
	}

	@Test
	public void settingTestForCustom() {
		final Setting setting = new Setting();

		setting.setByGroup("user", "group1", "root");
		setting.setByGroup("user", "group2", "root2");
		setting.setByGroup("user", "group3", "root3");
		setting.set("user", "root4");

		assertEquals("root", setting.getStrByGroup("user", "group1"));
		assertEquals("root2", setting.getStrByGroup("user", "group2"));
		assertEquals("root3", setting.getStrByGroup("user", "group3"));
		assertEquals("root4", setting.get("user"));
	}

	/**
	 * 测试写出是否正常
	 */
	@Test
	public void storeTest() {
		final Setting setting = new Setting("test.setting");
		setting.set("testKey", "testValue");

		setting.store();
	}

	/**
	 * 删除或清空后，总数应同步变化
	 */
	@Test
	public void sizeAfterRemoveTest() {
		final Setting setting = new Setting();
		setting.setByGroup("user", "group1", "root");
		setting.setByGroup("pass", "group1", "123");
		setting.set("user", "root2");
		assertEquals(3, setting.size());

		setting.remove("group1", "user");
		assertEquals(2, setting.size());

		setting.clear("group1");
		assertEquals(1, setting.size());

		setting.remove("user");
		assertEquals(0, setting.size());
		assertTrue(setting.isEmpty());
	}
}
