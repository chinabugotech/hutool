package cn.hutool.http.server;

import cn.hutool.core.map.multi.ListValueMap;
import cn.hutool.http.HttpUtil;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HttpServerRequestTest {

	@Test
	public void getParamsWithEncodedValueTest() {
		final AtomicReference<ListValueMap<String, String>> params = new AtomicReference<>();
		final SimpleServer server = new SimpleServer("127.0.0.1", 0);
		server.addAction("/", (request, response) -> {
			params.set(request.getParams());
			response.write("ok");
		});
		server.start();
		try {
			// a为1&b=2，c为%41，d为中文
			HttpUtil.get("http://127.0.0.1:" + server.getAddress().getPort() + "/?a=1%26b%3D2&c=%2541&d=%E4%B8%AD%E6%96%87&e=1+1");
		} finally {
			server.getRawServer().stop(0);
		}

		assertEquals(4, params.get().size());
		assertEquals("1&b=2", params.get().get("a", 0));
		assertEquals("%41", params.get().get("c", 0));
		assertEquals("中文", params.get().get("d", 0));
		// 与之前一致，URL参数中的+不解码为空格
		assertEquals("1+1", params.get().get("e", 0));
	}
}
