package cn.hutool.core.text;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * 文本相似度计算工具类单元测试
 * @author looly
 *
 */
public class TextSimilarityTest {

	@Test
	public void similarDegreeTest() {
		String a = "我是一个文本，独一无二的文本";
		String b = "一个文本，独一无二的文本";

		double degree = TextSimilarity.similar(a, b);
		assertEquals(0.8461538462D, degree, 0.01);

		String similarPercent = TextSimilarity.similar(a, b, 2);
		assertEquals("84.62%", similarPercent);
	}

	@Test
	public void similarDegreeTest2() {
		String a = "我是一个文本，独一无二的文本";
		String b = "一个文本，独一无二的文本,#,>>?#$%^%$&^&^%";

		double degree = TextSimilarity.similar(a, b);
		assertEquals(0.8461538462D, degree, 0.01);

		String similarPercent = TextSimilarity.similar(a, b, 2);
		assertEquals("84.62%", similarPercent);
	}

	@Test
	public void similarTest(){
		final double abd = TextSimilarity.similar("abd", "1111");
		assertEquals(0, abd, 0);
	}

	@Test
	public void similarOtherLanguagesTest(){
		// 完全不同的俄文、韩文、假名，不应因为被当作符号去除而视为相同
		assertEquals(0, TextSimilarity.similar("привет", "сауна"), 0);
		assertEquals(0, TextSimilarity.similar("안녕하세요", "감사합니다"), 0);
		assertEquals(0, TextSimilarity.similar("さくら", "ミカン"), 0);

		// issue#4120@Github 罗马数字
		assertEquals(0.5, TextSimilarity.similar("卷Ⅰ", "卷Ⅱ"), 0);

		// 符号仍不参与比较
		assertEquals(1, TextSimilarity.similar("привет, мир!", "привет мир"), 0);
	}
}
