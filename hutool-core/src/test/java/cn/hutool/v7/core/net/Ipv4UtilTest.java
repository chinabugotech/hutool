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

package cn.hutool.v7.core.net;

import cn.hutool.v7.core.regex.PatternPool;
import cn.hutool.v7.core.regex.ReUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;

import static org.junit.jupiter.api.Assertions.*;

public class Ipv4UtilTest {

	@Test
	@Disabled
	public void getLocalHostNameTest() {
		// 注意此方法会触发反向DNS解析，导致阻塞，阻塞时间取决于网络！
		assertNotNull(Ipv4Util.getLocalHostName());
	}

	@Test
	public void formatIpBlockTest() {
		for (int i = Ipv4Util.IPV4_MASK_BIT_VALID_MIN; i < Ipv4Util.IPV4_MASK_BIT_MAX; i++) {
			assertEquals("192.168.1.101/" + i, Ipv4Util.formatIpBlock("192.168.1.101", Ipv4Util.getMaskByMaskBit(i)));
		}
	}

	@Test
	public void getMaskBitByMaskTest() {
		final int maskBitByMask = Ipv4Util.getMaskBitByMask("255.255.255.0");
		assertEquals(24, maskBitByMask);
	}

	@Test
	public void getMaskBitByIllegalMaskTest() {
		assertThrows(IllegalArgumentException.class, () -> Ipv4Util.getMaskBitByMask("255.255.0.255"), "非法掩码测试");
	}

	@Test
	public void getMaskByMaskBitTest() {
		final String mask = Ipv4Util.getMaskByMaskBit(24);
		assertEquals("255.255.255.0", mask);
	}

	@Test
	public void longToIpTest() {
		testLongToIp("192.168.1.255");
		testLongToIp("0.0.0.0");
		testLongToIp("0.0.0.255");
		testLongToIp("0.0.255.255");
		testLongToIp("0.255.255.255");
		testLongToIp("255.255.255.255");
		testLongToIp("255.255.255.0");
		testLongToIp("255.255.0.0");
		testLongToIp("255.0.0.0");
		testLongToIp("0.255.255.0");
	}

	@Test
	public void getEndIpStrTest() {
		final String ip = "192.168.1.1";
		final int maskBitByMask = Ipv4Util.getMaskBitByMask("255.255.255.0");
		final String endIpStr = Ipv4Util.getEndIpStr(ip, maskBitByMask);
		assertEquals("192.168.1.255", endIpStr);
	}

	@Test
	public void listTest() {
		final String ip = "192.168.100.2";
		testGenerateIpList(ip, 22, false);
		testGenerateIpList(ip, 22, true);

		testGenerateIpList(ip, 24, false);
		testGenerateIpList(ip, 24, true);

		testGenerateIpList(ip, 26, false);
		testGenerateIpList(ip, 26, true);

		testGenerateIpList(ip, 30, false);
		testGenerateIpList(ip, 30, true);

		testGenerateIpList(ip, 31, false);
		testGenerateIpList(ip, 31, true);

		testGenerateIpList(ip, 32, false);
		testGenerateIpList(ip, 32, true);
	}

	@Test
	public void listTest2() {
		testGenerateIpList("10.1.0.1", "10.2.1.2");

		testGenerateIpList("10.2.1.1", "10.2.1.2");
		testGenerateIpList("10.2.0.1", "10.2.1.2");
		testGenerateIpList("10.1.0.1", "10.2.1.2");
		testGenerateIpList("10.1.2.1", "10.2.1.2");

		testGenerateIpList("10.2.1.2", "10.2.1.2");
		testGenerateIpList("10.2.0.2", "10.2.1.2");
		testGenerateIpList("10.1.1.2", "10.2.1.2");
		testGenerateIpList("10.1.2.2", "10.2.1.2");

		testGenerateIpList("10.2.0.3", "10.2.1.2");
		testGenerateIpList("10.1.0.3", "10.2.1.2");
		testGenerateIpList("10.1.1.3", "10.2.1.2");
		testGenerateIpList("10.1.2.3", "10.2.1.2");

		testGenerateIpList("9.255.2.1", "10.2.1.2");
		testGenerateIpList("9.255.2.2", "10.2.1.2");
		testGenerateIpList("9.255.2.3", "10.2.1.2");

		testGenerateIpList("9.255.1.2", "10.2.1.2");
		testGenerateIpList("9.255.0.2", "10.2.1.2");
		testGenerateIpList("9.255.3.2", "10.2.1.2");
	}

	@Test
	public void isMaskValidTest() {
		final boolean maskValid = Ipv4Util.isMaskValid("255.255.255.0");
		assertTrue(maskValid, "掩码合法检验");
	}

	@Test
	public void isMaskInvalidTest() {
		assertFalse(Ipv4Util.isMaskValid("255.255.0.255"), "掩码非法检验 - 255.255.0.255");
		assertFalse(Ipv4Util.isMaskValid(null), "掩码非法检验 - null值");
		assertFalse(Ipv4Util.isMaskValid(""), "掩码非法检验 - 空字符串");
		assertFalse(Ipv4Util.isMaskValid(" "), "掩码非法检验 - 空白字符串");
	}

	@Test
	public void isMaskBitValidTest() {
		for (int i = 1; i < 32; i++) {
			assertTrue(Ipv4Util.isMaskBitValid(i), "掩码位非法：" + i);
		}
	}

	@Test
	public void isMaskBitInvalidTest() {
		final boolean maskBitValid = Ipv4Util.isMaskBitValid(33);
		assertFalse(maskBitValid, "掩码位非法检验");
	}

	@Test
	public void ipv4ToLongTest() {
		long l = Ipv4Util.ipv4ToLong("127.0.0.1");
		assertEquals(2130706433L, l);
		l = Ipv4Util.ipv4ToLong("114.114.114.114");
		assertEquals(1920103026L, l);
		l = Ipv4Util.ipv4ToLong("0.0.0.0");
		assertEquals(0L, l);
		l = Ipv4Util.ipv4ToLong("255.255.255.255");
		assertEquals(4294967295L, l);
	}

	@Test
	public void getMaskIpLongTest() {
		for (int i = 1; i <= 32; i++) {
			assertEquals(Ipv4Util.ipv4ToLong(MaskBit.get(i)), MaskBit.getMaskIpLong(i));
		}
	}

	@SuppressWarnings("SameParameterValue")
	private void testGenerateIpList(final String fromIp, final String toIp) {
		assertEquals(
				Ipv4Util.countByIpRange(fromIp, toIp),
				Ipv4Util.list(fromIp, toIp).size()
		);
	}

	@SuppressWarnings("SameParameterValue")
	private void testGenerateIpList(final String ip, final int maskBit, final boolean isAll) {
		assertEquals(
				Ipv4Util.countByMaskBit(maskBit, isAll),
				Ipv4Util.list(ip, maskBit, isAll).size()
		);
	}

	private static void testLongToIp(final String ip) {
		final long ipLong = Ipv4Util.ipv4ToLong(ip);
		final String ipv4 = Ipv4Util.longToIpv4(ipLong);
		assertEquals(ip, ipv4);
	}

	@Test
	public void isInnerTest() {
		assertTrue(Ipv4Util.isInnerIP(Ipv4Util.LOCAL_IP));
		assertTrue(Ipv4Util.isInnerIP("192.168.5.12"));
		assertTrue(Ipv4Util.isInnerIP("172.20.10.1"));

		assertFalse(Ipv4Util.isInnerIP("180.10.2.5"));
		assertFalse(Ipv4Util.isInnerIP("192.160.10.3"));
	}

	@Test
	public void isPublicTest() {
		assertTrue(Ipv4Util.isPublicIP("180.10.2.5"));
		assertTrue(Ipv4Util.isPublicIP("192.160.10.3"));

		assertFalse(Ipv4Util.isPublicIP(Ipv4Util.LOCAL_IP));
		assertFalse(Ipv4Util.isPublicIP("192.168.5.12"));
		assertFalse(Ipv4Util.isPublicIP("127.0.0.1"));
		assertFalse(Ipv4Util.isPublicIP("172.20.10.1"));
	}

	@Test
	public void getMaskBitByIpRange() {
		final String ip = "192.168.100.2";
		for (int i = 1; i <= 32; i++) {
			final String beginIpStr = Ipv4Util.getBeginIpStr(ip, i);
			final String endIpStr = Ipv4Util.getEndIpStr(ip, i);
			assertEquals(Ipv4Util.getMaskByMaskBit(i), Ipv4Util.getMaskByIpRange(beginIpStr, endIpStr));
		}
	}

	@Test
	@Disabled
	public void getLocalhostTest() {
		final InetAddress localhost = Ipv4Util.getLocalhost();
		assertNotNull(localhost);
	}

	@Test
	@Disabled
	public void getLocalMacAddressTest() {
		final String macAddress = Ipv4Util.getLocalMacAddress();
		assertNotNull(macAddress);

		// 验证MAC地址正确
		final boolean match = ReUtil.isMatch(PatternPool.MAC_ADDRESS, macAddress);
		assertTrue(match);
	}

	@Test
	public void matchesTest() {
		final boolean matches1 = Ipv4Util.matches("127.*.*.1", "127.0.0.1");
		assertTrue(matches1);

		final boolean matches2 = Ipv4Util.matches("192.168.*.1", "127.0.0.1");
		assertFalse(matches2);
	}

	@Test
	public void listNoAvailableAddressTest() {
		// /31和/32没有网络地址和广播地址之外的可用地址，应返回空列表，而不是抛出异常
		assertEquals(0, Ipv4Util.countByMaskBit(31, false));
		assertTrue(Ipv4Util.list("10.0.0.0", 31, false).isEmpty());
		assertTrue(Ipv4Util.list("10.0.0.0", 32, false).isEmpty());

		// 全量地址不受影响
		assertEquals(2, Ipv4Util.list("10.0.0.0", 31, true).size());
		assertEquals(1, Ipv4Util.list("10.0.0.0", 32, true).size());
	}

	@Test
	public void isInnerIPLoopbackTest() {
		assertTrue(Ipv4Util.isInnerIP("127.0.0.0"));
		assertTrue(Ipv4Util.isInnerIP("127.0.0.1"));
		assertTrue(Ipv4Util.isInnerIP("127.0.0.1"));
		assertTrue(Ipv4Util.isInnerIP("127.0.1.1"));
		assertTrue(Ipv4Util.isInnerIP("127.255.255.255"));

		assertFalse(Ipv4Util.isInnerIP("126.255.255.255"));
		assertFalse(Ipv4Util.isInnerIP("128.0.0.0"));
	}
}
