package cn.hutool.json;

import cn.hutool.core.lang.Console;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * JSON字符串格式化单元测试
 * @author looly
 *
 */
public class JSONStrFormatterTest {

	@Test
	public void formatTest() {
		String json = "{'age':23,'aihao':['pashan','movies'],'name':{'firstName':'zhang','lastName':'san','aihao':['pashan','movies','name':{'firstName':'zhang','lastName':'san','aihao':['pashan','movies']}]}}";
		String result = JSONStrFormatter.format(json);
		assertNotNull(result);
	}

	@Test
	public void formatTest2() {
		String json = "{\"abc\":{\"def\":\"\\\"[ghi]\"}}";
		String result = JSONStrFormatter.format(json);
		assertNotNull(result);
	}

	@Test
	public void formatTest3() {
		String json = "{\"id\":13,\"title\":\"《标题》\",\"subtitle\":\"副标题z'c'z'xv'c'xv\",\"user_id\":6,\"type\":0}";
		String result = JSONStrFormatter.format(json);
		assertNotNull(result);
	}

	@Test
	@Disabled
	public void formatTest4(){
		String jsonStr = "{\"employees\":[{\"firstName\":\"Bill\",\"lastName\":\"Gates\"},{\"firstName\":\"George\",\"lastName\":\"Bush\"},{\"firstName\":\"Thomas\",\"lastName\":\"Carter\"}]}";
		Console.log(JSONUtil.formatJsonStr(jsonStr));
	}

	@Test
	public void formatEscapedQuoteTest() {
		// 字符串中转义的引号不是字符串的结尾，其后的逗号和括号不能换行
		String json = "{\"body\":\"{\\\"a\\\":1,\\\"b\\\":2}\",\"c\":3}";
		assertEquals("{\n" +
			"    \"body\": \"{\\\"a\\\":1,\\\"b\\\":2}\",\n" +
			"    \"c\": 3\n" +
			"}", JSONStrFormatter.format(json));
	}

	@Test
	public void formatEscapedBackslashTest() {
		// 转义的反斜杠后的引号是字符串的结尾
		String json = "{\"path\":\"C:\\\\\",\"quoted\":\"\\\\\\\",\"}";
		assertEquals("{\n" +
			"    \"path\": \"C:\\\\\",\n" +
			"    \"quoted\": \"\\\\\\\",\"\n" +
			"}", JSONStrFormatter.format(json));
	}

	@Test
	public void formatStringEndWithColonTest() {
		// 字符串以冒号结尾时，不能在结尾的引号前加空格
		assertEquals("{\n" +
			"    \"key\": \"note:\"\n" +
			"}", JSONStrFormatter.format("{\"key\":\"note:\"}"));
	}

	@Test
	public void formatOtherQuoteInStringTest() {
		// 双引号字符串中的单引号不是字符串的结尾
		assertEquals("{\n" +
			"    \"a\": \"it's, ok\"\n" +
			"}", JSONStrFormatter.format("{\"a\":\"it's, ok\"}"));
	}
}
