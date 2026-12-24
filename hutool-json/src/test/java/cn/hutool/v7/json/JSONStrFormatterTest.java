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

package cn.hutool.v7.json;

import cn.hutool.v7.core.lang.Console;
import cn.hutool.v7.json.support.JSONStrFormatter;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * JSON字符串格式化单元测试
 * @author Looly
 *
 */
public class JSONStrFormatterTest {

	@Test
	public void formatTest() {
		final String json = "{'age':23,'aihao':['pashan','movies'],'name':{'firstName':'zhang','lastName':'san','aihao':['pashan','movies','name':{'firstName':'zhang','lastName':'san','aihao':['pashan','movies']}]}}";
		final String result = JSONStrFormatter.INSTANCE.format(json);
		assertNotNull(result);
	}

	@Test
	public void formatTest2() {
		final String json = "{\"abc\":{\"def\":\"\\\"[ghi]\"}}";
		final String result = JSONStrFormatter.INSTANCE.format(json);
		assertNotNull(result);
	}

	@Test
	public void formatTest3() {
		final String json = "{\"id\":13,\"title\":\"《标题》\",\"subtitle\":\"副标题z'c'z'xv'c'xv\",\"user_id\":6,\"type\":0}";
		final String result = JSONStrFormatter.INSTANCE.format(json);
		assertNotNull(result);
	}

	@Test
	@Disabled
	public void formatTest4(){
		final String jsonStr = "{\"employees\":[{\"firstName\":\"Bill\",\"lastName\":\"Gates\"},{\"firstName\":\"George\",\"lastName\":\"Bush\"},{\"firstName\":\"Thomas\",\"lastName\":\"Carter\"}]}";
		Console.log(JSONStrFormatter.INSTANCE.format(jsonStr));
	}

	@Test
	public void formatEscapedQuoteTest() {
		// 字符串中转义的引号不是字符串的结尾，其后的逗号和括号不能换行
		final String json = "{\"body\":\"{\\\"a\\\":1,\\\"b\\\":2}\",\"c\":3}";
		assertEquals("""
			{
			  "body": "{\\"a\\":1,\\"b\\":2}",
			  "c": 3
			}""", JSONStrFormatter.INSTANCE.format(json));
	}

	@Test
	public void formatEscapedBackslashTest() {
		// 转义的反斜杠后的引号是字符串的结尾
		final String json = "{\"path\":\"C:\\\\\",\"quoted\":\"\\\\\\\",\"}";
		assertEquals("""
			{
			  "path": "C:\\\\",
			  "quoted": "\\\\\\","
			}""", JSONStrFormatter.INSTANCE.format(json));
	}

	@Test
	public void formatStringEndWithColonTest() {
		// 字符串以冒号结尾时，不能在结尾的引号前加空格
		assertEquals("""
			{
			  "key": "note:"
			}""", JSONStrFormatter.INSTANCE.format("{\"key\":\"note:\"}"));
	}

	@Test
	public void formatOtherQuoteInStringTest() {
		// 双引号字符串中的单引号不是字符串的结尾
		assertEquals("""
			{
			  "a": "it's, ok"
			}""", JSONStrFormatter.INSTANCE.format("{\"a\":\"it's, ok\"}"));
	}
}
