package com.mallfood.repository.impl;

import com.mallfood.model.Admin;
import com.mallfood.model.AkunResto;
import com.mallfood.model.Pengguna;
import com.mallfood.model.Restoran;
import com.mallfood.repository.KoneksiDb;
import com.mallfood.repository.PenggunaRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcPenggunaRepository implements PenggunaRepository {
    private static final String SQL = """
            SELECT p.id, p.username, p.password_hash, p.nama, p.peran, p.aktif,
                   r.kode_resto AS r_kode, r.nama AS r_nama, r.counter AS r_counter,
                   r.jam_buka AS r_jam, r.inisial AS r_inisial,
                   r.deskripsi AS r_deskripsi, r.aktif AS r_aktif
            FROM pengguna p
            LEFT JOIN restoran r ON r.kode_resto = p.kode_resto
            WHERE p.username = ?
            """;

    @Override
    public Optional<Pengguna> findByUsername(String username) throws SQLException {
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                int id = rs.getInt("id");
                String uname = rs.getString("username");
                String hash = rs.getString("password_hash");
                String nama = rs.getString("nama");
                boolean aktif = rs.getBoolean("aktif");
                String peran = rs.getString("peran");
                if ("ADMIN".equals(peran)) {
                    return Optional.of(new Admin(id, uname, hash, nama, aktif));
                }
                Restoran resto = null;
                String kode = rs.getString("r_kode");
                if (kode != null) {
                    resto = new Restoran(
                            kode,
                            rs.getString("r_nama"),
                            rs.getInt("r_counter"),
                            rs.getString("r_jam"),
                            rs.getString("r_inisial"),
                            rs.getString("r_deskripsi"),
                            rs.getBoolean("r_aktif"));
                }
                return Optional.of(new AkunResto(id, uname, hash, nama, aktif, resto));
            }
        }
    }

    @Override
    public void simpan(String username, String passwordHash, String nama, String kodeResto)
            throws SQLException {
        String sql = """
                INSERT INTO pengguna (username, password_hash, nama, peran, kode_resto, aktif)
                VALUES (?, ?, ?, 'RESTO', ?, TRUE)
                """;
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, nama);
            ps.setString(4, kodeResto);
            ps.executeUpdate();
        }
    }
}
