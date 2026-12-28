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

package cn.hutool.v7.core.cache.file;

import cn.hutool.v7.core.cache.Cache;
import cn.hutool.v7.core.cache.impl.CacheObj;
import cn.hutool.v7.core.cache.impl.LRUCache;

import java.io.File;
import java.io.Serial;
import java.util.Iterator;

/**
 *  使用LRU缓存文件，以解决频繁读取文件引起的性能问题
 * @author Looly
 *
 */
public class LRUFileCache extends AbstractFileCache{
	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 构造<br>
	 * 最大文件大小为缓存容量的一半<br>
	 * 默认无超时
	 * @param capacity 缓存容量
	 */
	public LRUFileCache(final int capacity) {
		this(capacity, capacity / 2, 0);
	}

	/**
	 * 构造<br>
	 * 默认无超时
	 * @param capacity 缓存容量
	 * @param maxFileSize 最大文件大小
	 */
	public LRUFileCache(final int capacity, final int maxFileSize) {
		this(capacity, maxFileSize, 0);
	}

	/**
	 * 构造
	 * @param capacity 缓存容量（文件字节数）
	 * @param maxFileSize 文件最大大小
	 * @param timeout 默认超时时间，0表示无默认超时
	 */
	public LRUFileCache(final int capacity, final int maxFileSize, final long timeout) {
		super(capacity, maxFileSize, timeout);
	}

	@Override
	protected Cache<File, byte[]> initCache() {
		// 容量以文件字节数计量，内层缓存不限制条目数量，由pruneCache按usedSize淘汰
		return new LRUCache<>(0, super.timeout) {
			@Serial
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isFull() {
				return LRUFileCache.this.usedSize > LRUFileCache.this.capacity;
			}

			@Override
			protected int pruneCache() {
				int count = super.pruneCache();
				// 从最久未使用的文件开始移除，直到已使用空间不超过容量
				final Iterator<CacheObj<File, byte[]>> values = cacheObjIter();
				while (isFull() && values.hasNext()) {
					final CacheObj<File, byte[]> co = values.next();
					values.remove();
					onRemove(co.getKey(), co.getValue());
					count++;
				}
				return count;
			}

			@Override
			protected void onRemove(final File key, final byte[] cachedObject) {
				usedSize -= cachedObject.length;
			}
		};
	}

}
