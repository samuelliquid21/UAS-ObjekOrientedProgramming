package com.mallfood.repository;

import com.mallfood.exception.StokHabisException;
import com.mallfood.model.GrupPesanan;
import java.sql.Connection;
import java.sql.SQLException;

public final class JdbcTransaksiCheckout implements TransaksiCheckout {
    @Override
    public GrupPesanan jalankan(Operasi operasi) throws SQLException, StokHabisException {
        try (Connection koneksi = KoneksiDb.getConnection()) {
            koneksi.setAutoCommit(false);
            KoneksiDb.TRANSAKSI_CHECKOUT.set(koneksi);
            try {
                // Nomor antrean dihitung setelah giliran transaksi ini tiba.
                try (var kunci = koneksi.prepareStatement(
                        "LOCK TABLE grup_pesanan IN SHARE ROW EXCLUSIVE MODE")) {
                    kunci.execute();
                }
                GrupPesanan grup = operasi.simpan();
                koneksi.commit();
                return grup;
            } catch (SQLException | StokHabisException | RuntimeException error) {
                try {
                    koneksi.rollback();
                } catch (SQLException rollbackError) {
                    error.addSuppressed(rollbackError);
                }
                throw error;
            } finally {
                KoneksiDb.TRANSAKSI_CHECKOUT.remove();
            }
        }
    }
}
