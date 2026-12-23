package cn.hutool.core.collection;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

public class UniqueKeySetTest {

	@Test
	public void addTest(){
		Set<UniqueTestBean> set = new UniqueKeySet<>(UniqueTestBean::getId);
		set.add(new UniqueTestBean("id1", "张三", "地球"));
		set.add(new UniqueTestBean("id2", "李四", "火星"));
		// id重复，替换之前的元素
		set.add(new UniqueTestBean("id2", "王五", "木星"));

		// 后两个ID重复
		assertEquals(2, set.size());
	}

	@Test
	public void cloneTest() {
		UniqueKeySet<String, UniqueTestBean> original = new UniqueKeySet<>(true, UniqueTestBean::getId);
		original.add(new UniqueTestBean("id1", "张三", "地球"));
		original.add(new UniqueTestBean("id2", "李四", "火星"));

		UniqueKeySet<String, UniqueTestBean> cloned = original.clone();
		assertEquals(original, cloned);
		assertNotSame(original, cloned);

		// 修改克隆集合不应影响原集合
		cloned.add(new UniqueTestBean("id3", "王五", "木星"));
		cloned.remove(new UniqueTestBean("id1", "", ""));
		assertEquals(2, original.size());
		assertEquals(2, cloned.size());
		assertTrue(original.contains(new UniqueTestBean("id1", "", "")));
		assertFalse(original.contains(new UniqueTestBean("id3", "", "")));

		// 通过 ObjectUtil.clone 也能正常克隆（不依赖 lambda 可序列化）
		UniqueKeySet<String, UniqueTestBean> viaUtil = ObjectUtil.clone(original);
		assertEquals(original, viaUtil);
		assertNotSame(original, viaUtil);
	}

	@Data
	@AllArgsConstructor
	static class UniqueTestBean{
		private String id;
		private String name;
		private String address;
	}
}
