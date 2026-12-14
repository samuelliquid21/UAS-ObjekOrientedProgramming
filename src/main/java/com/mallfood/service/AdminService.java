package com.mallfood.service;

import com.mallfood.exception.InputTidakValidException;
import com.mallfood.model.Restoran;
import com.mallfood.repository.PenggunaRepository;
import com.mallfood.repository.RestoranRepository;
import java.sql.SQLException;

/**
 * Operasi admin: menambah restoran baru & akun resto.
 * Validasi bisnis di sini, bukan di panel.
 */
public class AdminService {
    private final RestoranRepository restoranRepository;
    private final PenggunaRepository penggunaRepository;

    public AdminService(RestoranRepository restoranRepository,
                        PenggunaRepository penggunaRepository) {
        this.restoranRepository = restoranRepository;
        this.penggunaRepository = penggunaRepository;
    }

    public void tambahResto(String kode, String nama, int counter, String jamBuka,
                            String inisial, String deskripsi)
            throws SQLException, InputTidakValidException {
        if (isBlank(kode) || isBlank(nama) || isBlank(inisial)) {
            throw new InputTidakValidException("Kode, nama, dan inisial wajib diisi.");
        }
        if (counter < 1 || counter > 99) {
            throw new InputTidakValidException("Counter harus 1–99.");
        }
        String kodeBersih = kode.trim().toUpperCase();
        if (restoranRepository.findByKode(kodeBersih).isPresent()) {
            throw new InputTidakValidException("Kode resto " + kodeBersih + " sudah dipakai.");
        }
        restoranRepository.simpan(new Restoran(
                kodeBersih,
                nama.trim(),
                counter,
                isBlank(jamBuka) ? "10.00 - 21.00" : jamBuka.trim(),
                inisial.trim().toUpperCase(),
                deskripsi == null ? "" : deskripsi.trim(),
                true));
    }

    public void tambahAkunResto(String username, String password, String nama, String kodeResto)
            throws SQLException, InputTidakValidException {
        if (isBlank(username) || isBlank(password) || isBlank(nama) || isBlank(kodeResto)) {
            throw new InputTidakValidException("Semua field akun wajib diisi.");
        }
        if (password.length() < 6) {
            throw new InputTidakValidException("Password minimal 6 karakter.");
        }
        String userBersih = username.trim();
        if (penggunaRepository.findByUsername(userBersih).isPresent()) {
            throw new InputTidakValidException("Username " + userBersih + " sudah dipakai.");
        }
        String kodeBersih = kodeResto.trim().toUpperCase();
        restoranRepository.findByKode(kodeBersih).orElseThrow(() ->
                new InputTidakValidException("Restoran " + kodeBersih + " tidak ditemukan."));
        penggunaRepository.simpan(userBersih, PasswordUtil.hash(password), nama.trim(), kodeBersih);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
