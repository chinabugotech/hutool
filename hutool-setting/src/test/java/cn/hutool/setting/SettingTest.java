package cn.hutool.setting;

import cn.hutool.core.lang.Console;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Setting单元测试
 *
 * @author Looly
 */
public class SettingTest {

	@Test
	public void settingTest() {
		//noinspection MismatchedQueryAndUpdateOfCollection
		Setting setting = new Setting("test.setting", true);

		String driver = setting.getByGroup("driver", "demo");
		assertEquals("com.mysql.jdbc.Driver", driver);

		//本分组变量替换
		String user = setting.getByGroup("user", "demo");
		assertEquals("rootcom.mysql.jdbc.Driver", user);

		//跨分组变量替换
		String user2 = setting.getByGroup("user2", "demo");
		assertEquals("rootcom.mysql.jdbc.Driver", user2);

		//默认值测试
		String value = setting.getStr("keyNotExist", "defaultTest");
		assertEquals("defaultTest", value);
	}

	@Test
	@Disabled
	public void settingTestForAbsPath() {
		//noinspection MismatchedQueryAndUpdateOfCollection
		Setting setting = new Setting("d:\\excel-plugin\\other.setting", true);
		Console.log(setting.getStr("a"));
	}

	@Test
	public void settingTestForCustom() {
		Setting setting = new Setting();

		setting.setByGroup("user", "group1", "root");
		setting.setByGroup("user", "group2", "root2");
		setting.setByGroup("user", "group3", "root3");
		setting.set("user", "root4");

		assertEquals("root", setting.getByGroup("user", "group1"));
		assertEquals("root2", setting.getByGroup("user", "group2"));
		assertEquals("root3", setting.getByGroup("user", "group3"));
		assertEquals("root4", setting.get("user"));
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

	/**
	 * 测试写出是否正常
	 */
	@Test
	public void storeTest() {
		Setting setting = new Setting("test.setting");
		setting.set("testKey", "testValue");

		setting.store();
	}
}
