package com.mallfood.repository;

import com.mallfood.model.Restoran;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface RestoranRepository {
    List<Restoran> findAllAktif() throws SQLException;

    List<Restoran> findAll() throws SQLException;

    Optional<Restoran> findByKode(String kodeResto) throws SQLException;

    void simpan(Restoran restoran) throws SQLException;

    void setWebAktif(String kodeResto, boolean webAktif) throws SQLException;

    void setAktif(String kodeResto, boolean aktif) throws SQLException;
}
