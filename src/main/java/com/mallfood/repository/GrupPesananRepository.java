package com.mallfood.repository;

import com.mallfood.model.GrupPesanan;
import com.mallfood.model.enums.StatusBayar;
import java.sql.SQLException;

public interface GrupPesananRepository {
    int simpan(GrupPesanan grup) throws SQLException;

    void updateStatusBayar(int id, StatusBayar status) throws SQLException;

    int hitungHariIni() throws SQLException;
}
