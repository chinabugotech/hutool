package cn.hutool.db.ds.pooled;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 连接池等待与归还测试
 */
public class PooledDataSourceTest {

	private static final long MAX_WAIT = 3000;

	/**
	 * 连接池已满时，其它线程归还连接后，等待的线程应立即获得连接
	 */
	@Test
	@Timeout(30)
	public void waitingThreadGetsReturnedConnectionTest() throws Exception {
		final PooledDataSource ds = createDataSource(1, MAX_WAIT);
		final List<Connection> borrowed = borrowAll(ds);
		final ExecutorService executor = Executors.newSingleThreadExecutor();
		try {
			final Future<Connection> waiting = executor.submit(() -> ds.getConnection());
			// 确保线程已经进入等待
			Thread.sleep(300);
			assertFalse(waiting.isDone());

			final long start = System.nanoTime();
			borrowed.remove(0).close();
			final long closeMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
			borrowed.add(waiting.get(20, TimeUnit.SECONDS));
			final long getMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

			assertTrue(closeMillis < 1000, "close() blocked for " + closeMillis + "ms");
			assertTrue(getMillis < 1000, "getConnection() returned after " + getMillis + "ms");
		} finally {
			executor.shutdownNow();
			closeAll(ds, borrowed);
		}
	}

	/**
	 * 线程数多于最大连接数时，所有线程都应能获得连接
	 */
	@Test
	@Timeout(30)
	public void moreThreadsThanConnectionsTest() throws Exception {
		final PooledDataSource ds = createDataSource(2, MAX_WAIT);
		final ExecutorService executor = Executors.newFixedThreadPool(8);
		try {
			final List<Future<?>> futures = new ArrayList<>();
			for (int i = 0; i < 40; i++) {
				futures.add(executor.submit(() -> {
					try (final Connection conn = ds.getConnection()) {
						assertFalse(conn.isClosed());
						Thread.sleep(10);
					}
					return null;
				}));
			}
			for (final Future<?> future : futures) {
				future.get(20, TimeUnit.SECONDS);
			}
		} finally {
			executor.shutdownNow();
			ds.close();
		}
	}

	/**
	 * 一直没有连接归还时，等待maxWait后抛出异常
	 */
	@Test
	@Timeout(30)
	public void timeoutTest() throws Exception {
		final PooledDataSource ds = createDataSource(1, 300);
		final List<Connection> borrowed = borrowAll(ds);
		try {
			final long start = System.nanoTime();
			assertThrows(SQLException.class, ds::getConnection);
			assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) >= 290);
		} finally {
			closeAll(ds, borrowed);
		}
	}

	private static PooledDataSource createDataSource(final int maxActive, final long maxWait) {
		final DbConfig config = new DbConfig("jdbc:sqlite::memory:", null, null);
		config.setMaxActive(maxActive);
		config.setMaxWait(maxWait);
		return new PooledDataSource(config);
	}

	/**
	 * 借出连接直到连接池已满
	 */
	private static List<Connection> borrowAll(final PooledDataSource ds) {
		final List<Connection> borrowed = new ArrayList<>();
		while (borrowed.size() < 10) {
			try {
				borrowed.add(ds.getConnection(0));
			} catch (final SQLException e) {
				return borrowed;
			}
		}
		throw new IllegalStateException("Pool has no limit");
	}

	private static void closeAll(final PooledDataSource ds, final List<Connection> borrowed) throws SQLException {
		for (final Connection conn : borrowed) {
			conn.close();
		}
		ds.close();
	}
}
