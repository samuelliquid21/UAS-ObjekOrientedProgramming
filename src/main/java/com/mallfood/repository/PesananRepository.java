package com.mallfood.repository;

import com.mallfood.model.Pesanan;
import com.mallfood.model.enums.StatusPesanan;
import com.mallfood.repository.dto.AntreanRow;
import com.mallfood.repository.dto.TrackingRow;
import java.sql.SQLException;
import java.util.List;

public interface PesananRepository {
    void simpan(Pesanan pesanan) throws SQLException;

    List<Pesanan> findByRestoDanStatus(String kodeResto, List<StatusPesanan> status) throws SQLException;

    boolean updateStatus(String kodePesanan, String kodeResto, StatusPesanan statusAwal,
                         StatusPesanan statusBaru) throws SQLException;

    /**
     * Semua baris pesanan untuk satu nomor antrean, diurutkan per counter.
     * Kosong bila nomor tidak ditemukan.
     */
    List<TrackingRow> findTrackingByNomor(String nomorAntrean) throws SQLException;

    /**
     * Pesanan yang sedang disiapkan (DIPROSES) atau siap diambil (SIAP).
     */
    List<AntreanRow> findAntrean() throws SQLException;

    List<AntreanRow> findAntreanByResto(String kodeResto) throws SQLException;
}
