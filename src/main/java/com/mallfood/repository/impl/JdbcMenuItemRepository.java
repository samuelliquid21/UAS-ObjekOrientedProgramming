package com.mallfood.repository.impl;

import com.mallfood.exception.StokHabisException;
import com.mallfood.model.Makanan;
import com.mallfood.model.MenuItem;
import com.mallfood.model.Minuman;
import com.mallfood.repository.KoneksiDb;
import com.mallfood.repository.MenuItemRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMenuItemRepository implements MenuItemRepository {
    private MenuItem map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String kodeResto = rs.getString("kode_resto");
        String nama = rs.getString("nama");
        java.math.BigDecimal harga = rs.getBigDecimal("harga");
        int stok = rs.getInt("stok");
        String kategori = rs.getString("kategori");
        String gambar = rs.getString("gambar_url");
        boolean tersedia = rs.getBoolean("tersedia");
        String tipe = rs.getString("tipe");
        if ("MAKANAN".equals(tipe)) {
            int levelPedas = rs.getInt("level_pedas");
            String porsi = rs.getString("porsi");
            return new Makanan(id, kodeResto, nama, harga, stok, kategori, gambar, tersedia, levelPedas, porsi);
        }
        String ukuran = rs.getString("ukuran");
        String suhu = rs.getString("suhu");
        return new Minuman(id, kodeResto, nama, harga, stok, kategori, gambar, tersedia, ukuran, suhu);
    }

    @Override
    public List<MenuItem> findByResto(String kodeResto) throws SQLException {
        String sql = "SELECT * FROM menu_item WHERE kode_resto = ? ORDER BY kategori, nama";
        List<MenuItem> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeResto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public Optional<MenuItem> findById(int id) throws SQLException {
        String sql = "SELECT * FROM menu_item WHERE id = ?";
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public void kurangiStok(int id, int jumlah) throws SQLException, StokHabisException {
        String sql = "UPDATE menu_item SET stok = stok - ? WHERE id = ? AND stok >= ? AND tersedia";
        try (var sewa = KoneksiDb.pinjamKoneksi();
             PreparedStatement ps = sewa.koneksi().prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, id);
            ps.setInt(3, jumlah);
            if (ps.executeUpdate() == 0) {
                throw new StokHabisException("Stok menu id " + id + " tidak cukup.");
            }
        }
    }

    @Override
    public int simpan(MenuItem item) throws SQLException {
        String sql = """
                INSERT INTO menu_item
                    (kode_resto, nama, harga, stok, tipe, kategori, level_pedas,
                     porsi, ukuran, suhu, gambar_url, tersedia)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindMenu(ps, item);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("id");
            }
        }
    }

    @Override
    public void update(MenuItem item) throws SQLException {
        String sql = """
                UPDATE menu_item SET nama = ?, harga = ?, stok = ?, tipe = ?, kategori = ?,
                    level_pedas = ?, porsi = ?, ukuran = ?, suhu = ?, tersedia = ?
                WHERE id = ?
                """;
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getNama());
            ps.setBigDecimal(2, item.hitungHarga());
            ps.setInt(3, item.getStok());
            ps.setString(4, item instanceof Makanan ? "MAKANAN" : "MINUMAN");
            ps.setString(5, item.getKategori());
            if (item instanceof Makanan m) {
                ps.setInt(6, m.getLevelPedas());
                ps.setString(7, m.getPorsi());
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
            } else {
                Minuman d = (Minuman) item;
                ps.setNull(6, java.sql.Types.INTEGER);
                ps.setNull(7, java.sql.Types.VARCHAR);
                ps.setString(8, d.getUkuran());
                ps.setString(9, d.getSuhu());
            }
            ps.setBoolean(10, item.isTersedia());
            ps.setInt(11, item.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM menu_item WHERE id = ?";
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bindMenu(PreparedStatement ps, MenuItem item) throws SQLException {
        ps.setString(1, item.getKodeResto());
        ps.setString(2, item.getNama());
        ps.setBigDecimal(3, item.hitungHarga());
        ps.setInt(4, item.getStok());
        ps.setString(5, item instanceof Makanan ? "MAKANAN" : "MINUMAN");
        ps.setString(6, item.getKategori());
        if (item instanceof Makanan m) {
            ps.setInt(7, m.getLevelPedas());
            ps.setString(8, m.getPorsi());
            ps.setNull(9, java.sql.Types.VARCHAR);
            ps.setNull(10, java.sql.Types.VARCHAR);
        } else {
            Minuman d = (Minuman) item;
            ps.setNull(7, java.sql.Types.INTEGER);
            ps.setNull(8, java.sql.Types.VARCHAR);
            ps.setString(9, d.getUkuran());
            ps.setString(10, d.getSuhu());
        }
        ps.setString(11, item.getGambarUrl());
        ps.setBoolean(12, item.isTersedia());
    }
}
