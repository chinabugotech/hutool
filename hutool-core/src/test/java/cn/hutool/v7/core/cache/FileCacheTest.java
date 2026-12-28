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

package cn.hutool.v7.core.cache;

import cn.hutool.v7.core.cache.file.AbstractFileCache;
import cn.hutool.v7.core.cache.file.LFUFileCache;
import cn.hutool.v7.core.cache.file.LRUFileCache;
import cn.hutool.v7.core.io.file.FileUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 文件缓存单元测试
 * @author Looly
 *
 */
public class FileCacheTest {
	@Test
	public void lfuFileCacheTest() {
		final LFUFileCache cache = new LFUFileCache(1000, 500, 2000);
		assertNotNull(cache);
	}

	@Test
	public void lruFileCacheCapacityTest(@TempDir final File dir) {
		final File[] files = new File[5];
		for (int i = 0; i < files.length; i++) {
			files[i] = FileUtil.writeBytes(new byte[400], new File(dir, i + ".bin"));
		}

		// 容量为1000字节，最多缓存两个文件
		final LRUFileCache cache = new LRUFileCache(1000, 500);
		final byte[] first = cache.getFileBytes(files[0]);
		cache.getFileBytes(files[1]);
		// 访问第一个文件，使第二个文件成为最久未使用的文件
		assertSame(first, cache.getFileBytes(files[0]));
		cache.getFileBytes(files[2]);
		assertEquals(2, cache.getCachedFilesCount());
		assertEquals(800, cache.getUsedSize());
		assertSame(first, cache.getFileBytes(files[0]));

		for (final File file : files) {
			cache.getFileBytes(file);
			assertTrue(cache.getUsedSize() <= cache.capacity());
		}

		// 一个较大的文件需要移除多个文件
		final LRUFileCache largeFileCache = new LRUFileCache(1000, 1000);
		largeFileCache.getFileBytes(files[0]);
		largeFileCache.getFileBytes(files[1]);
		largeFileCache.getFileBytes(FileUtil.writeBytes(new byte[900], new File(dir, "large.bin")));
		assertEquals(1, largeFileCache.getCachedFilesCount());
		assertEquals(900, largeFileCache.getUsedSize());
	}

	@Test
	public void largeCapacityTest(@TempDir final File dir) {
		// 容量为字节数，不应据此预先分配Map空间，否则会内存溢出
		final File file = FileUtil.writeBytes(new byte[10], new File(dir, "small.bin"));
		for (final AbstractFileCache cache : new AbstractFileCache[]{new LRUFileCache(1 << 30), new LFUFileCache(1 << 30)}) {
			assertSame(cache.getFileBytes(file), cache.getFileBytes(file));
			assertEquals(10, cache.getUsedSize());
		}
	}
}
