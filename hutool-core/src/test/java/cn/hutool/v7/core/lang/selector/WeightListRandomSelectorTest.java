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

package cn.hutool.v7.core.lang.selector;

import cn.hutool.v7.core.date.DateUtil;
import cn.hutool.v7.core.date.StopWatch;
import cn.hutool.v7.core.lang.Console;
import cn.hutool.v7.core.util.ObjUtil;
import cn.hutool.v7.core.util.RandomUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WeightListRandomSelectorTest {

	@Test
	@Disabled
	public void weightListRandomTest() {
		final Map<Integer, Times> timesMap = new HashMap<>();
		final int size = 100;
		int sumWeight = 0;
		final WeightListRandomSelector<Integer> pool = new WeightListRandomSelector<>(size);
		for (int i = 0; i < size; i++) {
			final int weight = RandomUtil.randomInt(1, 100);
			pool.add(i, weight);
			sumWeight += weight;
			timesMap.put(i, new Times(weight));
		}

		final int times = 100000000;// 随机次数
		for (int i = 0; i < times; i++) {
			timesMap.get(pool.select()).num++;
		}

		final int finalSumWeight = sumWeight;
		timesMap.forEach((key, times1) -> {
			final double expected = times1.weight / finalSumWeight;// 期望概率
			final double actual = (double) timesMap.get(key).num / times;// 真实随机概率
			Console.log(expected, actual);
		});
	}

	private static class Times {
		int num;
		double weight;

		public Times(final double weight) {
			this.weight = weight;
		}
	}

	@Test
	public void weightRandomBenchTest() {
		final int size = 100;
		final WeightListRandomSelector<Integer> pool = new WeightListRandomSelector<>(size);
		final WeightRandomSelector<Integer> pool2 = new WeightRandomSelector<>();
		for (int i = 0; i < size; i++) {
			final int weight = RandomUtil.randomInt(1, 100);
			pool.add(i, weight);
			pool2.add(i, weight);
		}

		final int count = 1000;
		final StopWatch stopWatch = DateUtil.createStopWatch();
		stopWatch.start("WeightListRandomSelector");
		for (int i = 0; i < count; i++) {
			pool.select();
		}
		stopWatch.stop();
		stopWatch.start("WeightRandomSelector");
		for (int i = 0; i < count; i++) {
			pool2.select();
		}
		stopWatch.stop();

		//Console.log(stopWatch.prettyPrint());
	}

	@Test
	public void serializeAndRestoreWeightedEntriesTest() {
		final WeightListRandomSelector<String> pool = new WeightListRandomSelector<>();
		pool.add("first", 2);
		pool.add("second", 5);

		final WeightListRandomSelector<String> restored = ObjUtil.cloneByStream(pool);
		assertTrue(restored.remove("second"));
		assertEquals("first", restored.select());
		assertTrue(restored.remove("first"));
		assertTrue(restored.isEmpty());
	}
}
