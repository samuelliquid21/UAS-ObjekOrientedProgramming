package com.mallfood.repository;

import com.mallfood.exception.StokHabisException;
import com.mallfood.model.GrupPesanan;
import java.sql.SQLException;

public interface TransaksiCheckout {
    GrupPesanan jalankan(Operasi operasi) throws SQLException, StokHabisException;

    @FunctionalInterface
    interface Operasi {
        GrupPesanan simpan() throws SQLException, StokHabisException;
    }
}
