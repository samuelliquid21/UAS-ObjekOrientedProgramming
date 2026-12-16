package com.mallfood.repository.impl;

import com.mallfood.model.ItemKeranjang;
import com.mallfood.model.Pesanan;
import com.mallfood.model.Restoran;
import com.mallfood.model.Tambahan;
import com.mallfood.model.enums.StatusPesanan;
import com.mallfood.repository.KoneksiDb;
import com.mallfood.repository.PesananRepository;
import com.mallfood.repository.dto.AntreanRow;
import com.mallfood.repository.dto.TrackingRow;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class JdbcPesananRepository implements PesananRepository {
    @Override
    public void simpan(Pesanan pesanan) throws SQLException {
        String sqlPesanan = """
                INSERT INTO pesanan (kode_pesanan, grup_id, kode_resto, counter, status)
                VALUES (?, ?, ?, ?, ?)
                """;
        String sqlItem = """
                INSERT INTO item_pesanan
                    (kode_pesanan, menu_item_id, jumlah, catatan, harga_satuan, subtotal)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (var sewa = KoneksiDb.pinjamKoneksi()) {
            Connection c = sewa.koneksi();
            if (sewa.milikSendiri()) {
                c.setAutoCommit(false);
            }
            try (PreparedStatement ps = c.prepareStatement(sqlPesanan)) {
                ps.setString(1, pesanan.getKodePesanan());
                ps.setInt(2, pesanan.getGrupId());
                ps.setString(3, pesanan.getResto().getKodeResto());
                ps.setInt(4, pesanan.getCounter());
                ps.setString(5, pesanan.getStatus().name());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(sqlItem)) {
                for (ItemKeranjang item : pesanan.getItems()) {
                    BigDecimal satuan = item.getItem().hitungHarga();
                    for (Tambahan t : item.getTambahan()) {
                        satuan = satuan.add(t.getHarga());
                    }
                    satuan = satuan.setScale(2, RoundingMode.HALF_UP);
                    ps.setString(1, pesanan.getKodePesanan());
                    ps.setInt(2, item.getItem().getId());
                    ps.setInt(3, item.getJumlah());
                    ps.setString(4, item.getCatatan());
                    ps.setBigDecimal(5, satuan);
                    ps.setBigDecimal(6, item.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            if (sewa.milikSendiri()) {
                c.commit();
            }
        }
    }

    @Override
    public List<Pesanan> findByRestoDanStatus(String kodeResto, List<StatusPesanan> status)
            throws SQLException {
        if (status.isEmpty()) {
            return new ArrayList<>();
        }
        String in = status.stream().map(s -> "?").collect(Collectors.joining(","));
        String sql = """
                SELECT p.kode_pesanan, p.grup_id, p.kode_resto, p.counter, p.status,
                       r.nama AS r_nama, r.jam_buka AS r_jam, r.inisial AS r_inisial,
                       r.deskripsi AS r_deskripsi, r.aktif AS r_aktif, r.web_aktif AS r_web_aktif,
                       g.nomor_antrean
                FROM pesanan p
                JOIN restoran r ON r.kode_resto = p.kode_resto
                JOIN grup_pesanan g ON g.id = p.grup_id
                WHERE p.kode_resto = ? AND p.status IN (%s)
                ORDER BY p.created_at
                """.formatted(in);
        List<Pesanan> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, kodeResto);
            for (StatusPesanan s : status) {
                ps.setString(idx++, s.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Restoran resto = new Restoran(
                            rs.getString("kode_resto"),
                            rs.getString("r_nama"),
                            rs.getInt("counter"),
                            rs.getString("r_jam"),
                            rs.getString("r_inisial"),
                            rs.getString("r_deskripsi"),
                            rs.getBoolean("r_aktif"),
                            rs.getBoolean("r_web_aktif"));
                    Pesanan p = new Pesanan(
                            rs.getString("kode_pesanan"),
                            rs.getInt("grup_id"),
                            resto,
                            rs.getInt("counter"),
                            StatusPesanan.valueOf(rs.getString("status")));
                    p.setNomorAntrean(rs.getString("nomor_antrean"));
                    hasil.add(p);
                }
            }
            for (Pesanan p : hasil) {
                p.getItems().addAll(muatItem(c, p.getKodePesanan()));
            }
        }
        return hasil;
    }

    private List<ItemKeranjang> muatItem(Connection c, String kodePesanan) throws SQLException {
        String sql = """
                SELECT mi.*, ip.jumlah, ip.catatan
                FROM item_pesanan ip
                JOIN menu_item mi ON mi.id = ip.menu_item_id
                WHERE ip.kode_pesanan = ?
                ORDER BY ip.id
                """;
        List<ItemKeranjang> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodePesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    var item = "MAKANAN".equals(rs.getString("tipe"))
                            ? new com.mallfood.model.Makanan(
                                    rs.getInt("id"), rs.getString("kode_resto"),
                                    rs.getString("nama"), rs.getBigDecimal("harga"),
                                    rs.getInt("stok"), rs.getString("kategori"),
                                    rs.getString("gambar_url"), rs.getBoolean("tersedia"),
                                    rs.getInt("level_pedas"), rs.getString("porsi"))
                            : new com.mallfood.model.Minuman(
                                    rs.getInt("id"), rs.getString("kode_resto"),
                                    rs.getString("nama"), rs.getBigDecimal("harga"),
                                    rs.getInt("stok"), rs.getString("kategori"),
                                    rs.getString("gambar_url"), rs.getBoolean("tersedia"),
                                    rs.getString("ukuran"), rs.getString("suhu"));
                    hasil.add(new ItemKeranjang(item, rs.getInt("jumlah"),
                            rs.getString("catatan")));
                }
            }
        }
        return hasil;
    }

    @Override
    public boolean updateStatus(String kodePesanan, String kodeResto, StatusPesanan statusAwal,
                                StatusPesanan statusBaru) throws SQLException {
        String sql = """
                UPDATE pesanan SET status = ?
                WHERE kode_pesanan = ? AND kode_resto = ? AND status = ?
                """;
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statusBaru.name());
            ps.setString(2, kodePesanan);
            ps.setString(3, kodeResto);
            ps.setString(4, statusAwal.name());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<TrackingRow> findTrackingByNomor(String nomorAntrean) throws SQLException {
        String sql = """
                SELECT g.nomor_antrean, g.tipe_pesanan, g.subtotal, g.pajak, g.total,
                       g.status_bayar, p.kode_pesanan, p.kode_resto, p.counter, p.status,
                       r.nama AS r_nama
                FROM grup_pesanan g
                JOIN pesanan p ON p.grup_id = g.id
                JOIN restoran r ON r.kode_resto = p.kode_resto
                WHERE g.nomor_antrean = ? AND g.tanggal = CURRENT_DATE
                ORDER BY p.counter
                """;
        List<TrackingRow> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomorAntrean);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new TrackingRow(
                            rs.getString("nomor_antrean"),
                            rs.getString("tipe_pesanan"),
                            rs.getBigDecimal("subtotal"),
                            rs.getBigDecimal("pajak"),
                            rs.getBigDecimal("total"),
                            rs.getString("status_bayar"),
                            rs.getString("kode_pesanan"),
                            rs.getString("kode_resto"),
                            rs.getString("r_nama"),
                            rs.getInt("counter"),
                            rs.getString("status")));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<AntreanRow> findAntrean() throws SQLException {
        String sql = """
                SELECT g.nomor_antrean, p.kode_resto, p.counter, p.status,
                       r.nama AS r_nama
                FROM pesanan p
                JOIN grup_pesanan g ON g.id = p.grup_id
                JOIN restoran r ON r.kode_resto = p.kode_resto
                WHERE p.status IN ('DIPROSES', 'SIAP') AND g.tanggal = CURRENT_DATE
                ORDER BY p.status, p.created_at
                """;
        List<AntreanRow> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new AntreanRow(
                        rs.getString("nomor_antrean"),
                        rs.getString("kode_resto"),
                        rs.getString("r_nama"),
                        rs.getInt("counter"),
                        rs.getString("status")));
            }
        }
        return hasil;
    }

    @Override
    public List<AntreanRow> findAntreanByResto(String kodeResto) throws SQLException {
        String sql = """
                SELECT g.nomor_antrean, p.kode_resto, p.counter, p.status,
                       r.nama AS r_nama
                FROM pesanan p
                JOIN grup_pesanan g ON g.id = p.grup_id
                JOIN restoran r ON r.kode_resto = p.kode_resto
                WHERE p.status IN ('DIPROSES', 'SIAP') AND g.tanggal = CURRENT_DATE
                  AND p.kode_resto = ?
                ORDER BY p.status, p.created_at
                """;
        List<AntreanRow> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeResto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new AntreanRow(
                            rs.getString("nomor_antrean"),
                            rs.getString("kode_resto"),
                            rs.getString("r_nama"),
                            rs.getInt("counter"),
                            rs.getString("status")));
                }
            }
        }
        return hasil;
    }
}
