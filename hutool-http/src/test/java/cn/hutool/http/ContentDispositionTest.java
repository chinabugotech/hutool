package cn.hutool.http;

import cn.hutool.core.io.FileUtil;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.InvalidPathException;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 从Content-Disposition头中获取文件名测试。
 */
public class ContentDispositionTest {

	@Test
	public void extendedValueTest() throws IOException {
		assertFileName("你好.txt", "attachment;filename*=UTF-8''%E4%BD%A0%E5%A5%BD.txt");
		assertFileName("你好.txt", "attachment;filename*=utf-8'zh-CN'%E4%BD%A0%E5%A5%BD.txt");
		assertFileName("你好.txt", "attachment;filename*=GBK''%C4%E3%BA%C3.txt");
		assertFileName("你好.txt", "attachment;filename*=\"UTF-8''%E4%BD%A0%E5%A5%BD.txt\"");
		// ServletUtil.write写出的格式
		assertFileName("你好.txt", "attachment;filename=\"%E4%BD%A0%E5%A5%BD.txt\";filename*=UTF-8''%E4%BD%A0%E5%A5%BD.txt");
	}

	@Test
	public void extendedValueSpecialCharTest() throws IOException {
		assertFileName("a b+c.txt", "attachment;filename*=UTF-8''a%20b+c.txt");
		assertFileName("it's;100%.txt", "attachment;filename*=UTF-8''it%27s%3B100%25.txt");
		// 不合法的转义原样返回
		assertFileName("100%.txt", "attachment;filename*=UTF-8''100%.txt");
	}

	@Test
	public void unknownCharsetTest() throws IOException {
		assertFileName("%E4.txt", "attachment;filename*=unknown''%E4.txt");
		assertFileName("%E4.txt", "attachment;filename*=''%E4.txt");
		assertFileName("%E4.txt", "attachment;filename*=not valid''%E4.txt");
	}

	@Test
	public void plainValueTest() throws IOException {
		assertFileName("a%20b.txt", "attachment;filename=a%20b.txt");
		assertFileName("a%20b.txt", "attachment;filename=\"a%20b.txt\"");
		assertFileName("it's.txt", "attachment;filename=\"it's.txt\"");
		assertFileName("example.txt", "attachment;filename*=\"example.txt\"");
	}

	@Test
	public void decodedPathTest() throws IOException {
		assertFileName("b.txt", "attachment;filename*=UTF-8''a%2Fb.txt");
		assertFileName("b.txt", "attachment;filename*=UTF-8''a%5Cb.txt");
		// 解码后不是有效的文件名
		assertFileName("%2E%2E", "attachment;filename*=UTF-8''%2E%2E");
		assertFileName("a%2F..", "attachment;filename*=UTF-8''a%2F..");
		assertFileName("%2F", "attachment;filename*=UTF-8''%2F");
		assertFileName("%20", "attachment;filename*=UTF-8''%20");
		// 值与声明的编码不符
		assertFileName("%C4%E3.txt", "attachment;filename*=UTF-8''%C4%E3.txt");
		// 未转义的路径分隔符
		assertFileName("a/%E4%BD%A0.txt", "attachment;filename*=UTF-8''a/%E4%BD%A0.txt");
	}

	@Test
	public void writeBodyToDirTest(@TempDir final File dir) throws IOException {
		request("attachment;filename*=UTF-8''a%20b.txt", response -> response.writeBody(dir));
		assertArrayEquals(new String[]{"a b.txt"}, dir.list());
	}

	/**
	 * 系统编码或文件系统不支持解码后的文件名时，仍然可以保存
	 */
	@Test
	public void writeBodyUnsupportedNameTest(@TempDir final File dir) throws IOException {
		request("attachment;filename*=UTF-8''a%00b.txt", response -> response.writeBody(dir));
		assertArrayEquals(new String[]{"a%00b.txt"}, dir.list());

		for (final String[] names : new String[][]{{"你好.txt", "%E4%BD%A0%E5%A5%BD.txt"}, {"a:b.txt", "a%3Ab.txt"}}) {
			final File target = FileUtil.mkdir(new File(dir, "target"));
			request("attachment;filename*=UTF-8''" + names[1], response -> response.writeBody(target));
			assertArrayEquals(new String[]{isSupported(target, names[0]) ? names[0] : names[1]}, target.list());
			FileUtil.del(target);
		}
	}

	/**
	 * 解码后的文件名不能写出到目标目录之外，也不能写出到子目录
	 */
	@Test
	public void writeBodySlipTest(@TempDir final File dir) throws IOException {
		final File target = FileUtil.mkdir(new File(dir, "target"));
		for (final String name : new String[]{"..%2Fa.txt", "a%2F..%2F..%2Fa.txt", "..%5Ca.txt", "sub%2Fa.txt"}) {
			request("attachment;filename*=UTF-8''" + name, response -> response.writeBody(target));
			assertArrayEquals(new String[]{"a.txt"}, target.list());
		}
		assertArrayEquals(new String[]{"target"}, dir.list());
	}

	/**
	 * `.`和`..`不是文件名，使用URL中的文件名
	 */
	@Test
	public void writeBodyDotNameTest(@TempDir final File dir) throws IOException {
		for (final String name : new String[]{"filename*=\"UTF-8''..\"", "filename*=UTF-8''.", "filename=\"..\""}) {
			request("attachment;" + name, response -> response.writeBody(dir));
			assertArrayEquals(new String[]{"download"}, dir.list());
			FileUtil.clean(dir);
		}
	}

	private static boolean isSupported(final File dir, final String name) {
		try {
			new File(dir, name).toPath();
			return true;
		} catch (final InvalidPathException e) {
			return false;
		}
	}

	private static void assertFileName(final String expected, final String disposition) throws IOException {
		assertEquals(expected, request(disposition, HttpResponse::getFileNameFromDisposition));
	}

	private static <T> T request(final String disposition, final Function<HttpResponse, T> function) throws IOException {
		final HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/", exchange -> {
			exchange.getResponseHeaders().add("Content-Disposition", disposition);
			exchange.sendResponseHeaders(200, 2);
			exchange.getResponseBody().write(new byte[]{'o', 'k'});
			exchange.close();
		});
		server.start();
		try (final HttpResponse response = HttpRequest.get("http://127.0.0.1:" + server.getAddress().getPort() + "/download").execute()) {
			return function.apply(response);
		} finally {
			server.stop(0);
		}
	}
}
