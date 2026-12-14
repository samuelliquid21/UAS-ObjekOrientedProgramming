package com.mallfood.repository;

import com.mallfood.model.MetodePembayaran;
import java.math.BigDecimal;
import java.sql.SQLException;

public interface PembayaranRepository {
    void simpan(int grupId, MetodePembayaran metode, BigDecimal nominal, BigDecimal kembalian)
            throws SQLException;
}
