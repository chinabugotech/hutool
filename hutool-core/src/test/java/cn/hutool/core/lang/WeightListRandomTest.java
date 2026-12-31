package cn.hutool.core.lang;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WeightListRandomTest {

	@Test
	public void serializeAndRestoreWeightedEntriesTest() {
		final WeightListRandom<String> pool = new WeightListRandom<>();
		pool.add("first", 2.0);
		pool.add("second", 5.0);

		final WeightListRandom<String> restored = ObjectUtil.cloneByStream(pool);
		assertTrue(restored.remove("second"));
		assertEquals("first", restored.next());
		assertTrue(restored.remove("first"));
		assertTrue(restored.isEmpty());
	}

	@Test
	@Disabled
	public void nextTest() {
		Map<Integer, Times> timesMap = new HashMap<>();
		int size = 100;
		double sumWeight = 0.0;
		WeightListRandom<Integer> pool = new WeightListRandom<>(size);
		for (int i = 0; i < size; i++) {
			double weight = RandomUtil.randomDouble(100);
			pool.add(i, weight);
			sumWeight += weight;
			timesMap.put(i, new Times(weight));
		}

		double d = 0.0001;// 随机误差
		int times = 100000000;// 随机次数
		for (int i = 0; i < times; i++) {
			timesMap.get(pool.next()).num++;
		}
		double finalSumWeight = sumWeight;
		timesMap.forEach((key, times1) -> {
			double expected = times1.weight / finalSumWeight;// 期望概率
			double actual = timesMap.get(key).num * 1.0 / times;// 真实随机概率
			assertTrue(Math.abs(actual - expected) < d);// 检验随机误差是否在误差范围内
		});
	}

	@Test
	public void randomByWeightTest() {
		final WeightListRandom<String> pool = new WeightListRandom<>();
		pool.add("A", 1);

		Assertions.assertThrows(IllegalArgumentException.class, () -> pool.randomByWeight(0));
		Assertions.assertEquals("A", pool.randomByWeight(1));
		// 总权重为10时，允许未抽中池中的元素
		assertTrue(IntStream.range(0, 64).anyMatch(i -> null == pool.randomByWeight(10)));
	}

	private static class Times {
		int num;
		double weight;

		public Times(double weight) {
			this.weight = weight;
		}
	}
}
