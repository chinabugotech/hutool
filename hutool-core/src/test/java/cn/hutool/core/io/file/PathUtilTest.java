package cn.hutool.core.io.file;

import cn.hutool.core.io.FileUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PathUtilTest {

	@Test
	@Disabled
	public void copyFileTest(){
		PathUtil.copyFile(
				Paths.get("d:/test/1595232240113.jpg"),
				Paths.get("d:/test/1595232240113_copy.jpg"),
				StandardCopyOption.COPY_ATTRIBUTES,
				StandardCopyOption.REPLACE_EXISTING
				);
	}

	@Test
	@Disabled
	public void copyTest(){
		PathUtil.copy(
				Paths.get("d:/Red2_LYY"),
				Paths.get("d:/test/aaa/aaa.txt")
		);
	}

	@Test
	@Disabled
	public void copyContentTest(){
		PathUtil.copyContent(
				Paths.get("d:/Red2_LYY"),
				Paths.get("d:/test/aaa/")
		);
	}

	@Test
	@Disabled
	public void moveTest(){
		PathUtil.move(Paths.get("d:/lombok.jar"), Paths.get("d:/test/"), false);
	}

	@Test
	@Disabled
	public void moveDirTest(){
		PathUtil.move(Paths.get("c:\\aaa"), Paths.get("d:/test/looly"), false);
	}

	@Test
	@Disabled
	public void delDirTest(){
		PathUtil.del(Paths.get("d:/test/looly"));
	}

	@Test
	@Disabled
	public void getMimeTypeTest(){
		String mimeType = PathUtil.getMimeType(Paths.get("d:/test/test.jpg"));
		assertEquals("image/jpeg", mimeType);

		mimeType = PathUtil.getMimeType(Paths.get("d:/test/test.mov"));
		assertEquals("video/quicktime", mimeType);
	}

	@Test
	public void getMimeOfRarTest(){
		String contentType = FileUtil.getMimeType("a001.rar");
		assertEquals("application/x-rar-compressed", contentType);
	}

	@Test
	public void getMimeOf7zTest(){
		String contentType = FileUtil.getMimeType("a001.7z");
		assertEquals("application/x-7z-compressed", contentType);
	}

	@Test
	public void issue3179Test() {
		final String mimeType = PathUtil.getMimeType(Paths.get("xxxx.jpg"));
		if(FileUtil.isWindows()){
			// Linux下，OpenJDK可能报路径不存在
			assertEquals("image/jpeg", mimeType);
		}
	}

	/**
	 * issue#2893 target不存在空导致异常
	 */
	@Test
	@Disabled
	public void moveTest2(){
		PathUtil.move(Paths.get("D:\\project\\test1.txt"), Paths.get("D:\\project\\test2.txt"), false);
	}

	@Test
	@Disabled
	public void delNullDirTest() {
		Path path = null;
		assertTrue(PathUtil.del(path));
	}

	/**
	 * issue#4466：loopFiles返回List&lt;File&gt;、createRandomAccessFile基于File，
	 * 非默认文件系统（如zip包内）的Path应明确抛IllegalArgumentException，而不是UnsupportedOperationException
	 */
	@Test
	public void nonDefaultFileSystemPathTest() throws IOException {
		final Path zip = Files.createTempFile("hutool-path", ".zip");
		try {
			try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
				out.putNextEntry(new ZipEntry("dir/a.txt"));
				out.write(new byte[]{1, 2, 3});
				out.closeEntry();
			}
			try (FileSystem fs = FileSystems.newFileSystem(zip, (ClassLoader) null)) {
				final Path file = fs.getPath("/dir/a.txt");
				final Path dir = fs.getPath("/dir");
				assertThrows(IllegalArgumentException.class, () -> PathUtil.loopFiles(file, null));
				assertThrows(IllegalArgumentException.class, () -> PathUtil.loopFiles(dir, null));
				assertThrows(IllegalArgumentException.class, () -> FileUtil.createRandomAccessFile(file, FileMode.r));
			}
		} finally {
			Files.deleteIfExists(zip);
		}
	}
}
