package com.mallfood.service;

import com.mallfood.exception.InputTidakValidException;
import com.mallfood.repository.PesananRepository;
import com.mallfood.repository.dto.AntreanRow;
import com.mallfood.repository.dto.TrackingRow;
import java.sql.SQLException;
import java.util.List;

/**
 * Jembatan baca untuk web: tracking pelanggan & papan antrean TV.
 * Tidak ada SQL di sini; semua lewat repository.
 */
public class TrackingService {
    private final PesananRepository pesananRepository;

    public TrackingService(PesananRepository pesananRepository) {
        this.pesananRepository = pesananRepository;
    }

    public List<TrackingRow> cariTracking(String nomorAntrean)
            throws SQLException, InputTidakValidException {
        if (nomorAntrean == null || nomorAntrean.isBlank()) {
            throw new InputTidakValidException("Nomor antrean wajib diisi.");
        }
        List<TrackingRow> hasil = pesananRepository.findTrackingByNomor(nomorAntrean.trim());
        if (hasil.isEmpty()) {
            throw new InputTidakValidException(
                    "Nomor antrean " + nomorAntrean + " tidak ditemukan hari ini.");
        }
        return hasil;
    }

    public List<AntreanRow> daftarAntrean() throws SQLException {
        return pesananRepository.findAntrean();
    }

    public List<AntreanRow> daftarAntreanResto(String kodeResto) throws SQLException {
        if (kodeResto == null || kodeResto.isBlank()) {
            throw new IllegalArgumentException("Kode resto wajib diisi.");
        }
        return pesananRepository.findAntreanByResto(kodeResto);
    }
}
