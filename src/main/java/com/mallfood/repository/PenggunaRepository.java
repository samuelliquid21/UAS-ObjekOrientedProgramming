package com.mallfood.repository;

import com.mallfood.model.Pengguna;
import java.sql.SQLException;
import java.util.Optional;

public interface PenggunaRepository {
    Optional<Pengguna> findByUsername(String username) throws SQLException;

    void simpan(String username, String passwordHash, String nama, String kodeResto)
            throws SQLException;
}
