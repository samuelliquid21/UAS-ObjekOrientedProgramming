package com.mallfood.repository.impl;

import com.mallfood.model.Restoran;
import com.mallfood.repository.KoneksiDb;
import com.mallfood.repository.RestoranRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcRestoranRepository implements RestoranRepository {
    private Restoran map(ResultSet rs) throws SQLException {
        return new Restoran(
                rs.getString("kode_resto"),
                rs.getString("nama"),
                rs.getInt("counter"),
                rs.getString("jam_buka"),
                rs.getString("inisial"),
                rs.getString("deskripsi"),
                rs.getBoolean("aktif"),
                rs.getBoolean("web_aktif"));
    }

    @Override
    public List<Restoran> findAllAktif() throws SQLException {
        String sql = "SELECT * FROM restoran WHERE aktif = true ORDER BY counter";
        List<Restoran> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<Restoran> findAll() throws SQLException {
        String sql = "SELECT * FROM restoran ORDER BY counter";
        List<Restoran> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }

    @Override
    public Optional<Restoran> findByKode(String kodeResto) throws SQLException {
        String sql = "SELECT * FROM restoran WHERE kode_resto = ?";
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeResto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public void simpan(Restoran restoran) throws SQLException {
        String sql = """
                INSERT INTO restoran (kode_resto, nama, counter, jam_buka, inisial, deskripsi, aktif, web_aktif)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, restoran.getKodeResto());
            ps.setString(2, restoran.getNama());
            ps.setInt(3, restoran.getCounter());
            ps.setString(4, restoran.getJamBuka());
            ps.setString(5, restoran.getInisial());
            ps.setString(6, restoran.getDeskripsi());
            ps.setBoolean(7, restoran.isAktif());
            ps.setBoolean(8, restoran.isWebAktif());
            ps.executeUpdate();
        }
    }

    @Override
    public void setWebAktif(String kodeResto, boolean webAktif) throws SQLException {
        String sql = "UPDATE restoran SET web_aktif = ? WHERE kode_resto = ?";
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, webAktif);
            ps.setString(2, kodeResto);
            ps.executeUpdate();
        }
    }

    @Override
    public void setAktif(String kodeResto, boolean aktif) throws SQLException {
        String sql = "UPDATE restoran SET aktif = ? WHERE kode_resto = ?";
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setString(2, kodeResto);
            ps.executeUpdate();
        }
    }
}
