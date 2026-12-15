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
    static final ThreadLocal<Connection> TRANSAKSI_CHECKOUT = new ThreadLocal<>();

    private KoneksiDb() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static SewaKoneksi pinjamKoneksi() throws SQLException {
        Connection transaksi = TRANSAKSI_CHECKOUT.get();
        return transaksi == null ? new SewaKoneksi(getConnection(), true)
                : new SewaKoneksi(transaksi, false);
    }

    public record SewaKoneksi(Connection koneksi, boolean milikSendiri) implements AutoCloseable {
        @Override
        public void close() throws SQLException {
            if (milikSendiri) {
                koneksi.close();
            }
        }
    }

    public static String getUrl() {
        return URL;
    }

    public static String getUser() {
        return USER;
    }
}
