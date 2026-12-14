package com.mallfood.repository.impl;

import com.mallfood.model.GrupPesanan;
import com.mallfood.model.enums.StatusBayar;
import com.mallfood.repository.GrupPesananRepository;
import com.mallfood.repository.KoneksiDb;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class JdbcGrupPesananRepository implements GrupPesananRepository {
    @Override
    public int simpan(GrupPesanan grup) throws SQLException {
        String sql = """
                INSERT INTO grup_pesanan
                    (nomor_antrean, tipe_pesanan, sumber, no_hp, kiosk_id,
                     subtotal, pajak, total, status_bayar)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        BigDecimal subtotal = grup.hitungSubtotal();
        BigDecimal pajak = grup.hitungPajak();
        BigDecimal total = grup.hitungTotal();
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, grup.getNomorAntrean());
            ps.setString(2, grup.getTipePesanan().name());
            ps.setString(3, grup.getSumber().name());
            if (grup.getNoHp() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, grup.getNoHp());
            }
            if (grup.getKioskId() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, grup.getKioskId());
            }
            ps.setBigDecimal(6, subtotal);
            ps.setBigDecimal(7, pajak);
            ps.setBigDecimal(8, total);
            ps.setString(9, grup.getStatusBayar().name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                grup.setId(id);
                return id;
            }
        }
    }

    @Override
    public void updateStatusBayar(int id, StatusBayar status) throws SQLException {
        String sql = "UPDATE grup_pesanan SET status_bayar = ? WHERE id = ?";
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public int hitungHariIni() throws SQLException {
        String sql = """
                SELECT COALESCE(MAX(CAST(SUBSTRING(nomor_antrean FROM 3) AS INT)), 0)
                FROM grup_pesanan
                WHERE tanggal = CURRENT_DATE
                """;
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
