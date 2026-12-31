package cn.hutool.http;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 重定向测试。
 */
public class FollowRedirectsTest {

	@Test
	public void disableFollowRedirectsAfterMaxRedirectCountSetTest() throws Exception {
		assertRedirectDisabled(request -> request.setMaxRedirectCount(2).setFollowRedirects(false));
	}

	@Test
	public void disableFollowRedirectsWhenGloballyEnabledTest() throws Exception {
		final int oldMaxRedirectCount = HttpGlobalConfig.getMaxRedirectCount();
		HttpGlobalConfig.setMaxRedirectCount(2);
		try {
			assertRedirectDisabled(request -> request.setFollowRedirects(false));
		} finally {
			HttpGlobalConfig.setMaxRedirectCount(oldMaxRedirectCount);
		}
	}

	@Test
	public void relativePathLocationTest() throws Exception {
		assertRedirectTo("/app/login", "/app/index", "login");
		assertRedirectTo("/app/login?a=1&b=2", "/app/index?old=1", "login?a=1&b=2");
		assertRedirectTo("/app/login", "/app/", "login");
		assertRedirectTo("/login", "", "login");
		// 冒号不应被识别为协议
		assertRedirectTo("/app/a:b", "/app/index", "a:b");
	}

	@Test
	public void dotSegmentsLocationTest() throws Exception {
		assertRedirectTo("/app/login", "/app/index", "./login");
		assertRedirectTo("/login", "/app/index", "../login");
		// 参数中的内容不处理
		assertRedirectTo("/app/login?url=/a/../b", "/app/index", "login?url=/a/../b");
	}

	@Test
	public void queryOnlyLocationTest() throws Exception {
		assertRedirectTo("/app/index?a=1", "/app/index", "?a=1");
		assertRedirectTo("/app/index?a=1", "/app/index?old=1", "?a=1");
		assertRedirectTo("/?a=1", "", "?a=1");
	}

	/**
	 * 当前URL的参数中包含`?`时，不应影响路径的解析
	 */
	@Test
	public void questionMarkInCurrentQueryTest() throws Exception {
		final String start = "/app/index?u=http%3A%2F%2Fz%2Fa%3Fb%3D1";
		assertRedirectTo("/app/login", start, "login");
		assertRedirectTo("/app/index?a=1", start, "?a=1");
		assertRedirectTo("/login", start, "/login");
		assertRedirectTo("/app/login", "/app/?u=/x?y", "login");
	}

	@Test
	public void absolutePathLocationTest() throws Exception {
		assertRedirectTo("/login?a=1?2", "/app/index", "/login?a=1?2");
		assertRedirectTo("/%E4%BD%A0/a%20b?c=%E5%A5%BD", "/app/index", "/%E4%BD%A0/a%20b?c=%E5%A5%BD");
		// 片段不应发送到服务端
		assertRedirectTo("/login", "/app/index", "/login#top");
	}

	/**
	 * https://github.com/chinabugotech/hutool/issues/3129
	 */
	@Test
	public void protocolRelativeLocationTest() throws Exception {
		final List<String> targetRequests = new CopyOnWriteArrayList<>();
		final HttpServer target = createServer(targetRequests, null);
		try {
			final List<String> requests = redirect("/app/index",
				"//localhost:" + target.getAddress().getPort() + "/login?a=1");
			assertEquals(1, requests.size());
			assertEquals(Collections.singletonList("/login?a=1"), targetRequests);
		} finally {
			target.stop(0);
		}
	}

	private static void assertRedirectTo(String expected, String start, String location) throws IOException {
		final List<String> requests = redirect(start, location);
		assertEquals(2, requests.size());
		assertEquals(expected, requests.get(1), location);
	}

	/**
	 * 请求start，服务端首次返回302及指定的Location
	 *
	 * @return 服务端依次收到的请求URI
	 */
	private static List<String> redirect(String start, String location) throws IOException {
		final List<String> requests = new CopyOnWriteArrayList<>();
		final HttpServer server = createServer(requests, location);
		try (HttpResponse response = HttpRequest.get("http://127.0.0.1:" + server.getAddress().getPort() + start)
			.setMaxRedirectCount(1).execute()) {
			assertEquals(200, response.getStatus());
			return requests;
		} finally {
			server.stop(0);
		}
	}

	private static HttpServer createServer(List<String> requests, String location) throws IOException {
		final HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/", exchange -> {
			requests.add(exchange.getRequestURI().toString());
			if (null != location && 1 == requests.size()) {
				exchange.getResponseHeaders().set(Header.LOCATION.getValue(), location);
				writeEmptyResponse(exchange, 302);
			} else {
				writeEmptyResponse(exchange, 200);
			}
		});
		server.start();
		return server;
	}

	private static void assertRedirectDisabled(Consumer<HttpRequest> requestConfigurer) throws IOException {
		final AtomicBoolean redirected = new AtomicBoolean();
		final HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/start", exchange -> {
			exchange.getResponseHeaders().set(Header.LOCATION.getValue(), "/target");
			writeEmptyResponse(exchange, 302);
		});
		server.createContext("/target", exchange -> {
			redirected.set(true);
			writeEmptyResponse(exchange, 200);
		});
		server.start();
		try {
			final HttpRequest request = HttpRequest.get(
				"http://127.0.0.1:" + server.getAddress().getPort() + "/start");
			requestConfigurer.accept(request);
			try (HttpResponse response = request.execute()) {
				assertEquals(302, response.getStatus());
			}
			assertFalse(redirected.get());
		} finally {
			server.stop(0);
		}
	}

	private static void writeEmptyResponse(com.sun.net.httpserver.HttpExchange exchange, int status) throws IOException {
		exchange.sendResponseHeaders(status, -1);
		exchange.close();
	}
}
