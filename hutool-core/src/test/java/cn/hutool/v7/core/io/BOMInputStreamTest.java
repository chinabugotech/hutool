/*
 * Copyright (c) 2026 Hutool Team.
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

package cn.hutool.v7.core.io;

import cn.hutool.v7.core.io.stream.BOMInputStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BOMInputStreamTest {
	@ParameterizedTest(name = "prefix={0}, chunk={1}")
	@MethodSource("plainInputs")
	void preservesBytesWithoutCompleteBom(final String name, final int chunkSize, final byte[] input) throws IOException {
		try (final BOMInputStream stream = new BOMInputStream(shortReads(input, chunkSize), "ISO-8859-1")) {
			assertEquals("ISO-8859-1", stream.getCharset());
			assertArrayEquals(input, IoUtil.readBytes(stream, false));
		}
	}

	private static Stream<Arguments> bomInputs() {
		return Stream.of(
			new Object[]{"UTF-8", new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF}},
			new Object[]{"UTF-16BE", new byte[]{(byte) 0xFE, (byte) 0xFF}},
			new Object[]{"UTF-16LE", new byte[]{(byte) 0xFF, (byte) 0xFE}},
			new Object[]{"UTF-32BE", new byte[]{0, 0, (byte) 0xFE, (byte) 0xFF}},
			new Object[]{"UTF-32LE", new byte[]{(byte) 0xFF, (byte) 0xFE, 0, 0}}
		).flatMap(bom -> Stream.of(false, true).flatMap(withPayload -> IntStream.rangeClosed(1, 4)
			.mapToObj(chunkSize -> {
				final byte[] prefix = (byte[]) bom[1];
				final byte[] payload = withPayload ? new byte[]{65, 66, 67, 68, 69} : new byte[0];
				final byte[] input = Arrays.copyOf(prefix, prefix.length + payload.length);
				System.arraycopy(payload, 0, input, prefix.length, payload.length);
				return Arguments.of(bom[0], withPayload, chunkSize, input, payload);
			})));
	}

	private static Stream<Arguments> plainInputs() {
		return Stream.of(
			new byte[0], new byte[]{65}, new byte[]{65, 66, 67, 68, 69},
			new byte[]{(byte) 0xEF}, new byte[]{(byte) 0xEF, (byte) 0xBB},
			new byte[]{(byte) 0xFE}, new byte[]{(byte) 0xFF},
			new byte[]{0, 0, (byte) 0xFE}
		).flatMap(input -> IntStream.rangeClosed(1, 4)
			.mapToObj(chunkSize -> Arguments.of(Arrays.toString(input), chunkSize, input)));
	}

	private static InputStream shortReads(final byte[] input, final int chunkSize) {
		return new ByteArrayInputStream(input) {
			@Override
			public synchronized int read(final byte[] bytes, final int offset, final int length) {
				return super.read(bytes, offset, Math.min(length, chunkSize));
			}
		};
	}
}
