package cn.hutool.cache.file;

import java.io.File;
import java.util.Iterator;
import java.util.LinkedHashMap;

import cn.hutool.cache.Cache;
import cn.hutool.cache.impl.CacheObj;
import cn.hutool.cache.impl.LRUCache;

/**
 *  使用LRU缓存文件，以解决频繁读取文件引起的性能问题
 * @author Looly
 *
 */
public class LRUFileCache extends AbstractFileCache{
	private static final long serialVersionUID = 1L;

	/**
	 * 构造<br>
	 * 最大文件大小为缓存容量的一半<br>
	 * 默认无超时
	 * @param capacity 缓存容量
	 */
	public LRUFileCache(int capacity) {
		this(capacity, capacity / 2, 0);
	}

	/**
	 * 构造<br>
	 * 默认无超时
	 * @param capacity 缓存容量
	 * @param maxFileSize 最大文件大小
	 */
	public LRUFileCache(int capacity, int maxFileSize) {
		this(capacity, maxFileSize, 0);
	}

	/**
	 * 构造
	 * @param capacity 缓存容量
	 * @param maxFileSize 文件最大大小
	 * @param timeout 默认超时时间，0表示无默认超时
	 */
	public LRUFileCache(int capacity, int maxFileSize, long timeout) {
		super(capacity, maxFileSize, timeout);
	}

	@Override
	protected Cache<File, byte[]> initCache() {
		return new LRUCache<File, byte[]>(LRUFileCache.this.capacity, super.timeout) {
			private static final long serialVersionUID = 1L;

			{
				// 文件缓存的容量为字节数，不能作为Map的初始大小
				this.cacheMap = new LinkedHashMap<>(16, 0.75f, true);
			}

			@Override
			public boolean isFull() {
				return LRUFileCache.this.usedSize > this.capacity;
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
			protected void onRemove(File key, byte[] cachedObject) {
				usedSize -= cachedObject.length;
			}
		};
	}

}
