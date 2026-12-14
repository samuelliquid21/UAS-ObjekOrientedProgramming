package com.mallfood.app;

import com.mallfood.repository.KoneksiDb;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseConfig {
    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return KoneksiDb.getConnection();
    }

    public static String getUrl() {
        return KoneksiDb.getUrl();
    }

    public static String getUser() {
        return KoneksiDb.getUser();
    }
}
