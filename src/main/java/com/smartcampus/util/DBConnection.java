package com.smartcampus.util;

import com.smartcampus.exception.AppException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Manages the JDBC connection pool (HikariCP) for MySQL database access.
 */
public final class DBConnection {

    private static volatile HikariDataSource dataSource;

    private DBConnection() {
    }

    private static HikariDataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DBConnection.class) {
                if (dataSource == null) {
                    HikariConfig config = new HikariConfig();
                    config.setDriverClassName("com.mysql.cj.jdbc.Driver");
                    config.setJdbcUrl(AppConfig.getDbUrl());
                    config.setUsername(AppConfig.getDbUsername());
                    config.setPassword(AppConfig.getDbPassword());
                    config.setMaximumPoolSize(15);
                    config.setMinimumIdle(2);
                    config.setConnectionTimeout(10_000);
                    config.setIdleTimeout(300_000);
                    config.setMaxLifetime(1_200_000);
                    config.addDataSourceProperty("cachePrepStmts", "true");
                    config.addDataSourceProperty("prepStmtCacheSize", "250");
                    config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
                    dataSource = new HikariDataSource(config);
                }
            }
        }
        return dataSource;
    }

    /**
     * Obtains a pooled JDBC Connection to smart_campus_db.
     */
    public static Connection getConnection() throws SQLException {
        try {
            return getDataSource().getConnection();
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            if (e instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            throw new SQLException("Unable to obtain database connection: " + e.getMessage(), e);
        }
    }

    /**
     * Quietly closes the connection pool on application shutdown.
     */
    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            dataSource = null;
        }
    }

    /**
     * Rolls back a transaction safely without masking the original exception.
     */
    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
                // Intentionally ignored during rollback cleanup
            }
        }
    }
}
