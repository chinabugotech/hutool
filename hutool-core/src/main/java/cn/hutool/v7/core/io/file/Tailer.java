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

package cn.hutool.v7.core.io.file;

import cn.hutool.v7.core.date.DateUnit;
import cn.hutool.v7.core.exception.HutoolException;
import cn.hutool.v7.core.func.SerConsumer;
import cn.hutool.v7.core.io.IORuntimeException;
import cn.hutool.v7.core.io.IoUtil;
import cn.hutool.v7.core.io.watch.WatchKind;
import cn.hutool.v7.core.io.watch.WatchMonitor;
import cn.hutool.v7.core.io.watch.WatchUtil;
import cn.hutool.v7.core.io.watch.watchers.SimpleWatcher;
import cn.hutool.v7.core.lang.Console;
import cn.hutool.v7.core.text.CharUtil;
import cn.hutool.v7.core.util.CharsetUtil;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.util.concurrent.*;

/**
 * 文件内容跟随器，实现类似Linux下"tail -f"命令功能<br>
 * 注意：行内容的读取与预读取均基于ASCII兼容编码（如UTF-8、GBK等）的换行字节扫描，不支持UTF-16、UTF-32等编码
 *
 * @author Looly
 * @since 4.5.2
 */
public class Tailer implements Serializable {
	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 控制台打印的处理类
	 */
	public static final SerConsumer<String> CONSOLE_HANDLER = new ConsoleLineHandler();

	/**
	 * 编码
	 */
	private final Charset charset;
	/**
	 * 行处理器
	 */
	private final SerConsumer<String> lineHandler;
	/**
	 * 初始读取的行数
	 */
	private final int initReadLine;
	/**
	 * 定时任务检查间隔时长
	 */
	private final long period;

	/**
	 * 文件路径
	 */
	private final String filePath;
	/**
	 * 随机访问文件
	 */
	private final RandomAccessFile randomAccessFile;
	/**
	 * 定时任务执行器
	 */
	private final ScheduledExecutorService executorService;
	/**
	 * 文件删除监听器
	 */
	private WatchMonitor fileDeleteWatchMonitor;
	/**
	 * 删除文件后是否退出并抛出异常
	 */
	private boolean stopOnDelete;

	/**
	 * 构造，默认UTF-8编码
	 *
	 * @param file        文件
	 * @param lineHandler 行处理器
	 */
	public Tailer(final File file, final SerConsumer<String> lineHandler) {
		this(file, lineHandler, 0);
	}

	/**
	 * 构造，默认UTF-8编码
	 *
	 * @param file         文件
	 * @param lineHandler  行处理器
	 * @param initReadLine 启动时预读取的行数，1表示一行
	 */
	public Tailer(final File file, final SerConsumer<String> lineHandler, final int initReadLine) {
		this(file, CharsetUtil.UTF_8, lineHandler, initReadLine, DateUnit.SECOND.getMillis());
	}

	/**
	 * 构造
	 *
	 * @param file        文件
	 * @param charset     编码
	 * @param lineHandler 行处理器
	 */
	public Tailer(final File file, final Charset charset, final SerConsumer<String> lineHandler) {
		this(file, charset, lineHandler, 0, DateUnit.SECOND.getMillis());
	}

	/**
	 * 构造
	 *
	 * @param file         文件
	 * @param charset      编码
	 * @param lineHandler  行处理器
	 * @param initReadLine 启动时预读取的行数，1表示一行
	 * @param period       检查间隔
	 */
	public Tailer(final File file, final Charset charset, final SerConsumer<String> lineHandler, final int initReadLine, final long period) {
		checkFile(file);
		this.filePath = file.getAbsolutePath();
		this.charset = charset;
		this.lineHandler = lineHandler;
		this.period = period;
		this.initReadLine = initReadLine;
		this.randomAccessFile = FileUtil.createRandomAccessFile(file, FileMode.r);
		this.executorService = Executors.newSingleThreadScheduledExecutor();
	}

	/**
	 * 设置删除文件后是否退出并抛出异常
	 *
	 * @param stopOnDelete 删除文件后是否退出并抛出异常
	 */
	public void setStopOnDelete(final boolean stopOnDelete) {
		this.stopOnDelete = stopOnDelete;
	}

	/**
	 * 开始监听
	 */
	public void start() {
		start(false);
	}

	/**
	 * 开始监听
	 *
	 * @param async 是否异步执行
	 */
	public void start(final boolean async) {
		// 初始读取
		try {
			this.readTail();
		} catch (final IOException e) {
			throw new IORuntimeException(e);
		}

		final LineReadWatcher lineReadWatcher = new LineReadWatcher(this.randomAccessFile, this.charset, this.lineHandler);
		final ScheduledFuture<?> scheduledFuture = this.executorService.scheduleAtFixedRate(//
			lineReadWatcher, //
			0, //
			this.period, TimeUnit.MILLISECONDS//
		);

		// 监听删除
		if (stopOnDelete) {
			fileDeleteWatchMonitor = WatchUtil.of(this.filePath, WatchKind.DELETE.getValue());
			fileDeleteWatchMonitor.setWatcher(new SimpleWatcher() {
				@Serial
				private static final long serialVersionUID = 4497160994840060329L;

				@Override
				public void onDelete(final WatchEvent<?> event, final WatchKey key) {
					super.onDelete(event, key);
					stop();
					throw new IORuntimeException("{} has been deleted", filePath);
				}
			});
			fileDeleteWatchMonitor.start();
		}

		if (!async) {
			try {
				scheduledFuture.get();
			} catch (final ExecutionException e) {
				throw new HutoolException(e);
			} catch (final InterruptedException e) {
				// ignore and exist
			}
		}
	}

	/**
	 * 结束，此方法需在异步模式或
	 */
	public void stop() {
		try {
			this.executorService.shutdown();
		} finally {
			IoUtil.closeQuietly(this.randomAccessFile);
			IoUtil.closeQuietly(this.fileDeleteWatchMonitor);
		}
	}

	// ---------------------------------------------------------------------------------------- Private method start

	/**
	 * 预读取行
	 *
	 * @throws IOException IO异常
	 */
	private void readTail() throws IOException {
		final long len = this.randomAccessFile.length();

		if (initReadLine > 0) {
			// this.randomAccessFile.seek(findTailStart(len));
			// 从当前位置与倒数第initReadLine行起始位置中较靠后的位置开始读取，避免重复预读已读取的内容
			final long currentPosition = this.randomAccessFile.getFilePointer();
			final long tailStart = Math.max(findTailStart(len), currentPosition);
			this.randomAccessFile.seek(tailStart);
			while (this.randomAccessFile.getFilePointer() < len) {
				FileUtil.readLine(this.randomAccessFile, this.charset, this.lineHandler);
			}
		}

		// 将指针置于末尾
		try {
			this.randomAccessFile.seek(len);
		} catch (IOException e) {
			throw new IORuntimeException(e);
		}
	}

	/**
	 * 从文件末尾向前查找预读取内容的起始位置
	 *
	 * @param len 文件长度
	 * @return 倒数第{@link #initReadLine}行的起始位置，行数不足时返回0
	 * @throws IOException IO异常
	 */
	private long findTailStart(final long len) throws IOException {
		int lineCount = 0;
		// 当前字节的后继字节，用于识别CRLF
		int next = -1;
		long position = len;
		final byte[] buffer = new byte[IoUtil.DEFAULT_BUFFER_SIZE];
		while (position > 0) {
			final int readLen = (int) Math.min(buffer.length, position);
			final long chunkStart = position - readLen;
			this.randomAccessFile.seek(chunkStart);
			this.randomAccessFile.readFully(buffer, 0, readLen);
			for (int i = readLen - 1; i >= 0; i--) {
				final int c = buffer[i] & 0xFF;
				// 文件末尾的换行符属于最后一行，CRLF视为一个换行符
				if (position < len && (c == CharUtil.LF || (c == CharUtil.CR && next != CharUtil.LF))) {
					lineCount++;
					if (lineCount >= this.initReadLine) {
						return position;
					}
				}
				next = c;
				position--;
			}
		}
		return 0;
	}

	/**
	 * 检查文件有效性
	 *
	 * @param file 文件
	 */
	private static void checkFile(final File file) {
		if (!file.exists()) {
			throw new HutoolException("File [{}] not exist !", file.getAbsolutePath());
		}
		if (!file.isFile()) {
			throw new HutoolException("Path [{}] is not a file !", file.getAbsolutePath());
		}
	}
	// ---------------------------------------------------------------------------------------- Private method end

	/**
	 * 命令行打印的行处理器
	 *
	 * @author Looly
	 * @since 4.5.2
	 */
	public static class ConsoleLineHandler implements SerConsumer<String> {
		@Serial
		private static final long serialVersionUID = 1L;

		@Override
		public void accepting(final String line) {
			Console.log(line);
		}
	}

}
