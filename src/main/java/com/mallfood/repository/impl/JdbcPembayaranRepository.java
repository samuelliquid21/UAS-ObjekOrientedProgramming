package com.mallfood.repository.impl;

import com.mallfood.model.MetodePembayaran;
import com.mallfood.repository.KoneksiDb;
import com.mallfood.repository.PembayaranRepository;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcPembayaranRepository implements PembayaranRepository {
    @Override
    public void simpan(int grupId, MetodePembayaran metode, BigDecimal nominal, BigDecimal kembalian)
            throws SQLException {
        String sql = """
                INSERT INTO pembayaran (grup_id, metode, nominal, kembalian, status)
                VALUES (?, ?, ?, ?, 'LUNAS')
                """;
        try (Connection c = KoneksiDb.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, grupId);
            ps.setString(2, metode.getMetode().name());
            ps.setBigDecimal(3, nominal);
            ps.setBigDecimal(4, kembalian);
            ps.executeUpdate();
        }
    }
}
