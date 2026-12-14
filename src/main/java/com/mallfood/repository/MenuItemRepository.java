package com.mallfood.repository;

import com.mallfood.exception.StokHabisException;
import com.mallfood.model.MenuItem;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MenuItemRepository {
    List<MenuItem> findByResto(String kodeResto) throws SQLException;

    Optional<MenuItem> findById(int id) throws SQLException;

    void kurangiStok(int id, int jumlah) throws SQLException, StokHabisException;

    int simpan(MenuItem item) throws SQLException;

    void update(MenuItem item) throws SQLException;

    void hapus(int id) throws SQLException;
}
