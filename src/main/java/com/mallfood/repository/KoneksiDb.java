package com.mallfood.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class KoneksiDb {
    private static final String URL = System.getenv().getOrDefault(
            "MALLFOOD_DB_URL", "jdbc:postgresql://localhost:5432/mallfood_db");
    private static final String USER = System.getenv().getOrDefault(
            "MALLFOOD_DB_USER", "sardenggan");
    private static final String PASSWORD = System.getenv().getOrDefault(
            "MALLFOOD_DB_PASSWORD", "sardenggan");

    private KoneksiDb() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String getUrl() {
        return URL;
    }

    public static String getUser() {
        return USER;
    }
}
