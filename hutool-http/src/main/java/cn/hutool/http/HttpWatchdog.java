package cn.hutool.http;

import cn.hutool.core.thread.ThreadUtil;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 整体超时看门狗<br>
 * 在请求发起时调度一个延时任务，到达deadline后调用{@link HttpConnection#disconnectQuietly()}强制断开连接，
 *
 * <p>
 * 同步模式下请求结束（响应关闭）时取消任务；异步模式下deadline覆盖到{@link HttpResponse#sync()}或{@link HttpResponse#close()}为止。
 */
public class HttpWatchdog {

	/**
	 * 截止时间戳
	 */
	private final long deadline;
	/**
	 * 当前被监视的连接，重定向时会被替换为新连接
	 */
	private volatile HttpConnection connection;
	/**
	 * 调度任务句柄
	 */
	private volatile ScheduledFuture<?> future;

	/**
	 * 构造
	 *
	 * @param overallTimeout 整体超时毫秒数
	 */
	public HttpWatchdog(int overallTimeout) {
		this.deadline = System.currentTimeMillis() + overallTimeout;
	}

	/**
	 * 启动看门狗，调度deadline时刻的断连任务
	 */
	public void start() {
		final long delay = Math.max(this.deadline - System.currentTimeMillis(), 0);
		this.future = Scheduler.INSTANCE.timer.schedule(this::fire, delay, TimeUnit.MILLISECONDS);
	}

	/**
	 * 监视指定连接，重定向产生新连接时重新注册<br>
	 * 如果注册时已超过deadline（看门狗任务已触发过），立即断开新连接
	 *
	 * @param connection 被监视的连接
	 */
	public void watch(HttpConnection connection) {
		this.connection = connection;
		if (isTimeout()) {
			connection.disconnectQuietly();
		}
	}

	/**
	 * 是否已超过deadline
	 *
	 * @return 是否已超时
	 */
	public boolean isTimeout() {
		return System.currentTimeMillis() >= this.deadline;
	}

	/**
	 * 取消看门狗任务，请求正常结束或异常结束时调用
	 */
	public void cancel() {
		final ScheduledFuture<?> future = this.future;
		if (null != future) {
			future.cancel(false);
		}
	}

	/**
	 * 到达deadline，断开当前连接
	 */
	private void fire() {
		final HttpConnection connection = this.connection;
		if (null != connection) {
			connection.disconnectQuietly();
		}
	}

	/**
	 * 全局共享的调度器，守护线程避免阻止JVM退出
	 */
	private enum Scheduler {
		/**
		 * 单例对象
		 */
		INSTANCE;

		private final ScheduledThreadPoolExecutor timer = new ScheduledThreadPoolExecutor(1,
			ThreadUtil.newNamedThreadFactory("hutool-http-watchdog-", true));

		Scheduler() {
			// 取消的任务立即从队列移除，避免大量短超时请求导致队列堆积
			this.timer.setRemoveOnCancelPolicy(true);
		}
	}
}
