package cn.hutool.http;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.core.lang.Console;
import cn.hutool.http.server.SimpleServer;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link HttpRequest#overallTimeout(int)}整体超时单元测试
 *
 * @author Looly
 */
public class OverallTimeoutTest {

	@Test
	public void defaultDisabledTest() {
		// 默认-1不启用，设置后可读回
		assertEquals(-1, HttpConfig.create().overallTimeout);
		final HttpConfig config = HttpConfig.create().setOverallTimeout(1000);
		assertEquals(1000, config.overallTimeout);

		// 仅构建请求对象验证链式API，不调用execute()，不会发起网络连接
		final HttpRequest request = HttpRequest.get("http://localhost/");
		assertSame(request, request.overallTimeout(500));
	}

	/**
	 * 服务端缓慢滴答返回数据，单次读取超时永不触发，整体超时应强制中断
	 */
	@Test
	public void trickleResponseTest() {
		final SimpleServer server = HttpUtil.createServer(0).addAction("/trickle", (req, res) -> {
			res.sendOk();
			final OutputStream out = res.getOut();
			try {
				for (int i = 0; i < 50; i++) {
					out.write('a');
					out.flush();
					Thread.sleep(100);
				}
			} catch (Exception ignore) {
				// 客户端被看门狗断开后写出失败，忽略
			} finally {
				res.close();
			}
		});
		server.start();

		try {
			final TimeInterval timer = DateUtil.timer();
			// 读取超时设置足够大，保证单次read不会超时，只有整体超时能中断
			final HttpException e = assertThrows(HttpException.class, () ->
				HttpRequest.get("http://localhost:" + server.getAddress().getPort() + "/trickle")
					.timeout(10_000).overallTimeout(500).execute());
			Console.log("Trickle response overall timeout spend {}ms", timer.interval());

			assertTrue(e.getMessage().contains("Overall timeout"));
			assertTrue(timer.interval() < 3000);
		} finally {
			server.getRawServer().stop(0);
		}
	}

	/**
	 * 正常请求不受整体超时影响，且请求对象可复用重新执行
	 */
	@Test
	public void normalRequestTest() {
		final SimpleServer server = HttpUtil.createServer(0)
			.addAction("/ok", (req, res) -> res.write("OK"));
		server.start();

		try {
			final String url = "http://localhost:" + server.getAddress().getPort() + "/ok";
			final HttpRequest request = HttpRequest.get(url).timeout(5000).overallTimeout(5000);
			assertEquals("OK", request.execute().body());
			// 复用请求对象重新执行，上一次看门狗应被取消且不影响本次请求
			assertEquals("OK", request.execute().body());
			// 默认不启用整体超时时行为不变
			assertEquals("OK", HttpRequest.get(url).execute().body());
		} finally {
			server.getRawServer().stop(0);
		}
	}

	/**
	 * 重定向链路中第二跳缓慢响应，整体超时应覆盖重定向后的请求
	 */
	@Test
	public void redirectTest() {
		final AtomicBoolean secondHopHit = new AtomicBoolean(false);
		final SimpleServer second = HttpUtil.createServer(0).addAction("/slow", (req, res) -> {
			secondHopHit.set(true);
			try {
				Thread.sleep(2000);
				res.write("SLOW");
			} catch (Exception ignore) {
				// 客户端被看门狗断开后写出失败，忽略
			}
		});
		second.start();

		final SimpleServer first = HttpUtil.createServer(0).addAction("/redirect", (req, res) -> {
			res.setHeader(Header.LOCATION, "http://localhost:" + second.getAddress().getPort() + "/slow");
			res.send(HttpStatus.HTTP_MOVED_TEMP);
		});
		first.start();

		try {
			final TimeInterval timer = DateUtil.timer();
			final HttpException e = assertThrows(HttpException.class, () ->
				HttpRequest.get("http://localhost:" + first.getAddress().getPort() + "/redirect")
					.timeout(10_000).overallTimeout(500).setFollowRedirects(true).execute());
			Console.log("Redirect overall timeout spend {}ms", timer.interval());

			assertTrue(e.getMessage().contains("Overall timeout"));
			assertTrue(secondHopHit.get());
			assertTrue(timer.interval() < 3000);
		} finally {
			first.getRawServer().stop(0);
			second.getRawServer().stop(0);
		}
	}

	/**
	 * 异步模式下deadline覆盖到sync()为止，超过deadline后读取body应失败
	 */
	@Test
	public void asyncTest() throws InterruptedException {
		final SimpleServer server = HttpUtil.createServer(0).addAction("/trickle", (req, res) -> {
			res.sendOk();
			final OutputStream out = res.getOut();
			try {
				for (int i = 0; i < 50; i++) {
					out.write('a');
					out.flush();
					Thread.sleep(100);
				}
			} catch (Exception ignore) {
				// 客户端被看门狗断开后写出失败，忽略
			} finally {
				res.close();
			}
		});
		server.start();

		try (final HttpResponse response = HttpRequest
			.get("http://localhost:" + server.getAddress().getPort() + "/trickle")
			.timeout(10_000).overallTimeout(500).executeAsync()) {
			// 等待超过deadline，看门狗应已断开连接
			Thread.sleep(800);
			assertThrows(HttpException.class, response::sync);
		} finally {
			server.getRawServer().stop(0);
		}
	}
}
