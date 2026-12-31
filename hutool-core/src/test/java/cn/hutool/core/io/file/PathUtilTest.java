package cn.hutool.core.io.file;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PathUtilTest {

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	public void moveContentToDirectoryTest(boolean override, @TempDir Path tempDir) throws IOException {
		final Path src = Files.write(tempDir.resolve("src"), new byte[]{1, 2});
		final Path target = Files.createDirectory(tempDir.resolve("target"));

		FileUtil.moveContent(src.toFile(), target.toFile(), override);

		assertFalse(Files.exists(src));
		assertTrue(Files.isDirectory(target));
		assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(target.resolve("src")));
	}

	@Test
	public void moveContentConflictTest(@TempDir Path tempDir) throws IOException {
		final Path src = Files.write(tempDir.resolve("src"), new byte[]{1, 2});
		final Path target = Files.createDirectory(tempDir.resolve("target"));
		final Path child = Files.write(target.resolve("src"), new byte[]{3});
		final Path other = Files.write(target.resolve("other"), new byte[]{4});

		// 不覆盖时保留源文件和目标文件
		final IORuntimeException error = assertThrows(IORuntimeException.class,
				() -> FileUtil.moveContent(src.toFile(), target.toFile(), false));
		assertTrue(error.getCause() instanceof FileAlreadyExistsException);
		assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(src));
		assertArrayEquals(new byte[]{3}, Files.readAllBytes(child));
		assertArrayEquals(new byte[]{4}, Files.readAllBytes(other));

		// 覆盖时只替换同名文件
		FileUtil.moveContent(src.toFile(), target.toFile(), true);
		assertFalse(Files.exists(src));
		assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(child));
		assertArrayEquals(new byte[]{4}, Files.readAllBytes(other));
	}

	@Test
	public void moveContentRenameTest(@TempDir Path tempDir) throws IOException {
		final Path src = Files.write(tempDir.resolve("src"), new byte[]{1, 2});
		final Path target = tempDir.resolve("target");

		assertEquals(target, PathUtil.moveContent(src, target, false));
		assertFalse(Files.exists(src));
		assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(target));
	}

	@Test
	public void moveDirectoryContentTest(@TempDir Path tempDir) throws IOException {
		final Path src = Files.createDirectory(tempDir.resolve("src"));
		final Path file = Files.write(src.resolve("file"), new byte[]{1, 2});
		final Path target = Files.createDirectory(tempDir.resolve("target"));

		assertEquals(target, PathUtil.moveContent(src, target, false));
		assertTrue(Files.isDirectory(src));
		assertFalse(Files.exists(file));
		assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(target.resolve("file")));
	}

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
}
