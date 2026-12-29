package cn.hutool.http;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 重定向开关测试。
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
