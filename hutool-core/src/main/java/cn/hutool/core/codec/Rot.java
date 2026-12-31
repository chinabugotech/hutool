package cn.hutool.core.codec;

import cn.hutool.core.lang.Assert;

/**
 * RotN（rotate by N places），回转N位密码，是一种简易的替换式密码，也是过去在古罗马开发的凯撒加密的一种变体。<br>
 * 代码来自：https://github.com/orclight/jencrypt
 *
 * @author looly,shuzhilong
 * @since 4.4.1
 */
public class Rot {

	private static final char aCHAR = 'a';
	private static final char zCHAR = 'z';
	private static final char ACHAR = 'A';
	private static final char ZCHAR = 'Z';
	private static final char CHAR0 = '0';
	private static final char CHAR9 = '9';

	/**
	 * Rot-13编码，同时编码数字
	 *
	 * @param message 被编码的消息
	 * @return 编码后的字符串
	 */
	public static String encode13(String message) {
		return encode13(message, true);
	}

	/**
	 * Rot-13编码
	 *
	 * @param message 被编码的消息
	 * @param isEncodeNumber 是否编码数字
	 * @return 编码后的字符串
	 */
	public static String encode13(String message, boolean isEncodeNumber) {
		return encode(message, 13, isEncodeNumber);
	}

	/**
	 * RotN编码
	 *
	 * @param message 被编码的消息
	 * @param offset 位移，常用位移13
	 * @param isEncodeNumber 是否编码数字
	 * @return 编码后的字符串
	 */
	public static String encode(String message, int offset, boolean isEncodeNumber) {
		Assert.notNull(message, "message must not be null");
		final int len = message.length();
		final char[] chars = new char[len];

		for (int i = 0; i < len; i++) {
			chars[i] = encodeChar(message.charAt(i), offset, isEncodeNumber);
		}
		return new String(chars);
	}

	/**
	 * Rot-13解码，同时解码数字
	 *
	 * @param rot 被解码的消息密文
	 * @return 解码后的字符串
	 */
	public static String decode13(String rot) {
		return decode13(rot, true);
	}

	/**
	 * Rot-13解码
	 *
	 * @param rot 被解码的消息密文
	 * @param isDecodeNumber 是否解码数字
	 * @return 解码后的字符串
	 */
	public static String decode13(String rot, boolean isDecodeNumber) {
		return decode(rot, 13, isDecodeNumber);
	}

	/**
	 * RotN解码
	 *
	 * @param rot 被解码的消息密文
	 * @param offset 位移，常用位移13
	 * @param isDecodeNumber 是否解码数字
	 * @return 解码后的字符串
	 */
	public static String decode(String rot, int offset, boolean isDecodeNumber) {
		Assert.notNull(rot, "rot must not be null");
		final int len = rot.length();
		final char[] chars = new char[len];

		for (int i = 0; i < len; i++) {
			chars[i] = decodeChar(rot.charAt(i), offset, isDecodeNumber);
		}
		return new String(chars);
	}

	// ------------------------------------------------------------------------------------------ Private method start
	/**
	 * 编码字符
	 *
	 * @param c 字符
	 * @param offset 位移
	 * @param isEncodeNumber 是否编码数字
	 * @return 编码后的字符
	 */
	private static char encodeChar(char c, int offset, boolean isEncodeNumber) {
		if (isEncodeNumber && c >= CHAR0 && c <= CHAR9) {
			return rotate(c, CHAR0, 10, Math.floorMod(offset, 10));
		}

		// A == 65, Z == 90
		if (c >= ACHAR && c <= ZCHAR) {
			return rotate(c, ACHAR, 26, Math.floorMod(offset, 26));
		}
		// a == 97, z == 122.
		if (c >= aCHAR && c <= zCHAR) {
			return rotate(c, aCHAR, 26, Math.floorMod(offset, 26));
		}
		return c;
	}

	/**
	 * 解码字符
	 *
	 * @param c 字符
	 * @param offset 位移
	 * @param isDecodeNumber 是否解码数字
	 * @return 解码后的字符
	 */
	private static char decodeChar(char c, int offset, boolean isDecodeNumber) {
		// if converting numbers is enabled
		if (isDecodeNumber && c >= CHAR0 && c <= CHAR9) {
			return rotate(c, CHAR0, 10, 10 - Math.floorMod(offset, 10));
		}

		// A == 65, Z == 90
		if (c >= ACHAR && c <= ZCHAR) {
			return rotate(c, ACHAR, 26, 26 - Math.floorMod(offset, 26));
		}
		// a == 97, z == 122.
		if (c >= aCHAR && c <= zCHAR) {
			return rotate(c, aCHAR, 26, 26 - Math.floorMod(offset, 26));
		}
		return c;
	}

	/**
	 * 在从first开始的size个字符内循环后移
	 *
	 * @param c 字符
	 * @param first 第一个字符
	 * @param size 字符个数
	 * @param shift 后移位数，不能为负数
	 * @return 移动后的字符
	 */
	private static char rotate(char c, char first, int size, int shift) {
		return (char) (first + (c - first + shift) % size);
	}
	// ------------------------------------------------------------------------------------------ Private method end
}
