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

package cn.hutool.v7.core.codec;

import cn.hutool.v7.core.exception.HutoolException;
import cn.hutool.v7.core.lang.Assert;
import cn.hutool.v7.core.text.StrUtil;
import cn.hutool.v7.core.text.split.SplitUtil;
import cn.hutool.v7.core.text.CharUtil;

import java.util.List;

/**
 * Punycode是一个根据RFC 3492标准而制定的编码系统，主要用于把域名从地方语言所采用的Unicode编码转换成为可用于DNS系统的编码
 * <p>
 * 参考：<a href="https://blog.csdn.net/a19881029/article/details/18262671">https://blog.csdn.net/a19881029/article/details/18262671</a>
 *
 * @author Looly
 * @since 5.5.2
 */
public class PunyCode {
	private static final int TMIN = 1;
	private static final int TMAX = 26;
	private static final int BASE = 36;
	private static final int INITIAL_N = 128;
	private static final int INITIAL_BIAS = 72;
	private static final int DAMP = 700;
	private static final int SKEW = 38;
	private static final char DELIMITER = '-';
	private static final String PUNY_CODE_PREFIX = "xn--";

	/**
	 * 将域名编码为PunyCode，会忽略"."的编码
	 *
	 * @param domain 域名
	 * @return 编码后的域名
	 * @throws HutoolException 计算异常
	 */
	public static String encodeDomain(final String domain) throws HutoolException {
		Assert.notNull(domain, "domain must not be null!");
		final List<String> split = SplitUtil.split(domain, StrUtil.DOT);
		final StringBuilder result = new StringBuilder(domain.length() * 4);
		for (final String str : split) {
			if (!result.isEmpty()) {
				result.append(CharUtil.DOT);
			}
			result.append(encode(str, true));
		}

		return result.toString();
	}

	/**
	 * 将内容编码为PunyCode<br>
	 * 如果内容全部为ASCII字符，则无需编码，原样返回（不加前缀），此时结果不能使用{@link #decode(String)}解码
	 *
	 * @param input 字符串
	 * @return PunyCode字符串
	 * @throws HutoolException 计算异常
	 */
	public static String encode(final CharSequence input) throws HutoolException {
		return encode(input, false);
	}

	/**
	 * 将内容编码为PunyCode<br>
	 * 如果内容全部为ASCII字符，则无需编码，原样返回（不加前缀），此时结果不能使用{@link #decode(String)}解码
	 *
	 * @param input      字符串
	 * @param withPrefix 是否包含 "xn--"前缀
	 * @return PunyCode字符串
	 * @throws HutoolException 计算异常
	 */
	public static String encode(final CharSequence input, final boolean withPrefix) throws HutoolException {
		Assert.notNull(input, "input must not be null!");
		int n = INITIAL_N;
		int delta = 0;
		int bias = INITIAL_BIAS;
		final StringBuilder output = new StringBuilder();
		// Copy all basic code points to the output
		final int[] codePoints = input.codePoints().toArray();
		final int length = codePoints.length;
		int b = 0;
		for (final int c : codePoints) {
			if (isBasic(c)) {
				output.append((char) c);
				b++;
			}
		}
		// Append delimiter
		if (b > 0) {
			if (b == length) {
				// 无需要编码的字符
				return output.toString();
			}
			output.append(DELIMITER);
		}
		int h = b;
		while (h < length) {
			int m = Integer.MAX_VALUE;
			// Find the minimum code point >= n
			for (final int c : codePoints) {
				if (c >= n && c < m) {
					m = c;
				}
			}
			if (m - n > (Integer.MAX_VALUE - delta) / (h + 1)) {
				throw new HutoolException("OVERFLOW");
			}
			delta = delta + (m - n) * (h + 1);
			n = m;
			for (final int c : codePoints) {
				if (c < n) {
					delta++;
					if (0 == delta) {
						throw new HutoolException("OVERFLOW");
					}
				}
				if (c == n) {
					int q = delta;
					for (int k = BASE; ; k += BASE) {
						final int t;
						if (k <= bias) {
							t = TMIN;
						} else if (k >= bias + TMAX) {
							t = TMAX;
						} else {
							t = k - bias;
						}
						if (q < t) {
							break;
						}
						output.append((char) digit2codepoint(t + (q - t) % (BASE - t)));
						q = (q - t) / (BASE - t);
					}
					output.append((char) digit2codepoint(q));
					bias = adapt(delta, h + 1, h == b);
					delta = 0;
					h++;
				}
			}
			delta++;
			n++;
		}

		if (withPrefix) {
			output.insert(0, PUNY_CODE_PREFIX);
		}
		return output.toString();
	}

	/**
	 * 解码 PunyCode为域名
	 *
	 * @param domain 域名
	 * @return 解码后的域名
	 * @throws HutoolException 计算异常
	 */
	public static String decodeDomain(final String domain) throws HutoolException {
		Assert.notNull(domain, "domain must not be null!");
		final List<String> split = SplitUtil.split(domain, StrUtil.DOT);
		final StringBuilder result = new StringBuilder(domain.length() / 4 + 1);
		for (final String str : split) {
			if (!result.isEmpty()) {
				result.append(CharUtil.DOT);
			}
			result.append(StrUtil.startWithIgnoreEquals(str, PUNY_CODE_PREFIX) ? decode(str) : str);
		}

		return result.toString();
	}

	/**
	 * 解码 PunyCode为字符串<br>
	 * 传入内容必须为PunyCode编码后的内容，"xn--"前缀可选。由于无前缀时无法区分普通ASCII字符串和PunyCode，
	 * 未经编码的ASCII字符串也会被当作PunyCode解码，解码域名请使用{@link #decodeDomain(String)}
	 *
	 * @param input PunyCode
	 * @return 字符串
	 * @throws HutoolException 计算异常或传入内容不是有效的PunyCode
	 */
	public static String decode(String input) throws HutoolException {
		Assert.notNull(input, "input must not be null!");
		input = StrUtil.removePrefixIgnoreCase(input, PUNY_CODE_PREFIX);

		int n = INITIAL_N;
		int i = 0;
		int bias = INITIAL_BIAS;
		final int[] output = new int[input.length()];
		int size = 0;
		int d = input.lastIndexOf(DELIMITER);
		if (d > 0) {
			for (int j = 0; j < d; j++) {
				final char c = input.charAt(j);
				if (isBasic(c)) {
					output[size++] = c;
				}
			}
			d++;
		} else {
			d = 0;
		}
		final int length = input.length();
		while (d < length) {
			final int oldi = i;
			int w = 1;
			for (int k = BASE; ; k += BASE) {
				if (d == length) {
					throw new HutoolException("BAD_INPUT");
				}
				final int c = input.charAt(d++);
				final int digit = codepoint2digit(c);
				if (digit > (Integer.MAX_VALUE - i) / w) {
					throw new HutoolException("OVERFLOW");
				}
				i = i + digit * w;
				final int t;
				if (k <= bias) {
					t = TMIN;
				} else if (k >= bias + TMAX) {
					t = TMAX;
				} else {
					t = k - bias;
				}
				if (digit < t) {
					break;
				}
				w = w * (BASE - t);
			}
			bias = adapt(i - oldi, size + 1, oldi == 0);
			if (i / (size + 1) > Integer.MAX_VALUE - n) {
				throw new HutoolException("OVERFLOW");
			}
			n = n + i / (size + 1);
			i = i % (size + 1);
			if (!Character.isValidCodePoint(n)) {
				throw new HutoolException("BAD_INPUT");
			}
			System.arraycopy(output, i, output, i + 1, size - i);
			output[i++] = n;
			size++;
		}

		return new String(output, 0, size);
	}

	private static int adapt(int delta, final int numpoints, final boolean first) {
		if (first) {
			delta = delta / DAMP;
		} else {
			delta = delta / 2;
		}
		delta = delta + (delta / numpoints);
		int k = 0;
		while (delta > ((BASE - TMIN) * TMAX) / 2) {
			delta = delta / (BASE - TMIN);
			k = k + BASE;
		}
		return k + ((BASE - TMIN + 1) * delta) / (delta + SKEW);
	}

	private static boolean isBasic(final int c) {
		return c < 0x80;
	}

	/**
	 * 将数字转为字符，对应关系为：
	 * <pre>
	 *     0 -&gt; a
	 *     1 -&gt; b
	 *     ...
	 *     25 -&gt; z
	 *     26 -&gt; '0'
	 *     ...
	 *     35 -&gt; '9'
	 * </pre>
	 *
	 * @param d 输入字符
	 * @return 转换后的字符
	 * @throws HutoolException 无效字符
	 */
	private static int digit2codepoint(final int d) throws HutoolException {
		Assert.checkBetween(d, 0, 35);
		if (d < 26) {
			// 0..25 : 'a'..'z'
			return d + 'a';
		} else if (d < 36) {
			// 26..35 : '0'..'9';
			return d - 26 + '0';
		} else {
			throw new HutoolException("BAD_INPUT");
		}
	}

	/**
	 * 将字符转为数字，对应关系为：
	 * <pre>
	 *     a -&gt; 0
	 *     b -&gt; 1
	 *     ...
	 *     z -&gt; 25
	 *     '0' -&gt; 26
	 *     ...
	 *     '9' -&gt; 35
	 * </pre>
	 *
	 * @param c 输入字符
	 * @return 转换后的字符
	 * @throws HutoolException 无效字符
	 */
	private static int codepoint2digit(final int c) throws HutoolException {
		if (c >= '0' && c <= '9') {
			// '0'..'9' : 26..35
			return c - '0' + 26;
		} else if (c >= 'a' && c <= 'z') {
			// 'a'..'z' : 0..25
			return c - 'a';
		} else {
			throw new HutoolException("BAD_INPUT");
		}
	}
}
