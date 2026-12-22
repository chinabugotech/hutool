package cn.hutool.core.io.file;

import cn.hutool.core.io.FileUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.AccessDeniedException;
import java.nio.file.AccessMode;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.WatchService;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileAttributeView;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.nio.file.spi.FileSystemProvider;
import java.net.URI;
import java.util.Map;
import java.util.Set;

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
	 * issue#4464 非默认文件系统删除被拒绝时不应调用{@link Path#toFile()}，
	 * 应抛出原始{@link AccessDeniedException}而不是{@link UnsupportedOperationException}
	 */
	@Test
	public void delFileOnNonDefaultFileSystemTest() {
		final FileSystemProvider provider = new FileSystemProvider() {
			@Override
			public String getScheme() {
				return "test";
			}

			@Override
			public FileSystem newFileSystem(URI uri, Map<String, ?> env) {
				throw new UnsupportedOperationException();
			}

			@Override
			public FileSystem getFileSystem(URI uri) {
				throw new UnsupportedOperationException();
			}

			@Override
			public Path getPath(URI uri) {
				throw new UnsupportedOperationException();
			}

			@Override
			public SeekableByteChannel newByteChannel(Path path, Set<? extends OpenOption> options, FileAttribute<?>... attrs) {
				throw new UnsupportedOperationException();
			}

			@Override
			public DirectoryStream<Path> newDirectoryStream(Path dir, DirectoryStream.Filter<? super Path> filter) {
				throw new UnsupportedOperationException();
			}

			@Override
			public void createDirectory(Path dir, FileAttribute<?>... attrs) {
				throw new UnsupportedOperationException();
			}

			@Override
			public void delete(Path path) throws IOException {
				throw new AccessDeniedException(path.toString());
			}

			@Override
			public void copy(Path source, Path target, CopyOption... options) {
				throw new UnsupportedOperationException();
			}

			@Override
			public void move(Path source, Path target, CopyOption... options) {
				throw new UnsupportedOperationException();
			}

			@Override
			public boolean isSameFile(Path path, Path path2) {
				return path == path2;
			}

			@Override
			public boolean isHidden(Path path) {
				return false;
			}

			@Override
			public FileStore getFileStore(Path path) {
				throw new UnsupportedOperationException();
			}

			@Override
			public void checkAccess(Path path, AccessMode... modes) {
			}

			@Override
			public <V extends FileAttributeView> V getFileAttributeView(Path path, Class<V> type, LinkOption... options) {
				return null;
			}

			@Override
			public <A extends BasicFileAttributes> A readAttributes(Path path, Class<A> type, LinkOption... options) {
				throw new UnsupportedOperationException();
			}

			@Override
			public Map<String, Object> readAttributes(Path path, String attributes, LinkOption... options) {
				throw new UnsupportedOperationException();
			}

			@Override
			public void setAttribute(Path path, String attribute, Object value, LinkOption... options) {
				throw new UnsupportedOperationException();
			}
		};
		final FileSystem fileSystem = new FileSystem() {
			@Override
			public FileSystemProvider provider() {
				return provider;
			}

			@Override
			public void close() {
			}

			@Override
			public boolean isOpen() {
				return true;
			}

			@Override
			public boolean isReadOnly() {
				return false;
			}

			@Override
			public String getSeparator() {
				return "/";
			}

			@Override
			public Iterable<Path> getRootDirectories() {
				throw new UnsupportedOperationException();
			}

			@Override
			public Iterable<FileStore> getFileStores() {
				throw new UnsupportedOperationException();
			}

			@Override
			public Set<String> supportedFileAttributeViews() {
				throw new UnsupportedOperationException();
			}

			@Override
			public Path getPath(String first, String... more) {
				throw new UnsupportedOperationException();
			}

			@Override
			public java.nio.file.PathMatcher getPathMatcher(String syntaxAndPattern) {
				throw new UnsupportedOperationException();
			}

			@Override
			public UserPrincipalLookupService getUserPrincipalLookupService() {
				throw new UnsupportedOperationException();
			}

			@Override
			public WatchService newWatchService() {
				throw new UnsupportedOperationException();
			}
		};
		final Path path = (Path) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{Path.class}, (proxy, method, args) -> {
			switch (method.getName()) {
				case "getFileSystem":
					return fileSystem;
				case "toFile":
					throw new UnsupportedOperationException("test file system does not support #toFile()");
				case "toString":
					return "/read-only/a.txt";
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		assertThrows(AccessDeniedException.class, () -> PathUtil.delFile(path));
	}
}
