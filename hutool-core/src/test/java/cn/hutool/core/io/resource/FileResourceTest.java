package cn.hutool.core.io.resource;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FileResourceTest {

	/**
	 * issue#4466：FileResource内部持有File，非默认文件系统（如zip包内）的Path
	 * 应明确抛IllegalArgumentException，而不是UnsupportedOperationException
	 */
	@Test
	public void pathInZipTest() throws IOException {
		final Path zip = Files.createTempFile("hutool-resource", ".zip");
		try {
			try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
				out.putNextEntry(new ZipEntry("dir/a.txt"));
				out.write(new byte[]{1, 2, 3});
				out.closeEntry();
			}
			try (FileSystem fs = FileSystems.newFileSystem(zip, (ClassLoader) null)) {
				assertThrows(IllegalArgumentException.class, () -> new FileResource(fs.getPath("/dir/a.txt")));
			}
		} finally {
			Files.deleteIfExists(zip);
		}
	}

	@Test
	public void pathOnDefaultFileSystemTest() throws IOException {
		final Path file = Files.createTempFile("hutool-resource", ".txt");
		try {
			assertEquals(file.getFileName().toString(), new FileResource(file).getName());
		} finally {
			Files.deleteIfExists(file);
		}
	}
}
