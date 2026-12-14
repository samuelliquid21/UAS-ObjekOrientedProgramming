package com.mallfood.service;

import com.mallfood.exception.AksesDitolakException;
import com.mallfood.model.Pengguna;
import com.mallfood.repository.PenggunaRepository;
import java.sql.SQLException;

public class AuthService {
    private final PenggunaRepository penggunaRepository;

    public AuthService(PenggunaRepository penggunaRepository) {
        this.penggunaRepository = penggunaRepository;
    }

    public Pengguna login(String username, String password)
            throws AksesDitolakException, SQLException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new AksesDitolakException("Username dan password wajib diisi.");
        }
        Pengguna pengguna = penggunaRepository.findByUsername(username.trim())
                .orElseThrow(() -> new AksesDitolakException("Akun tidak ditemukan."));
        if (!pengguna.isAktif()) {
            throw new AksesDitolakException("Akun dinonaktifkan.");
        }
        if (!PasswordUtil.verifikasi(password, pengguna.getPasswordHash())) {
            throw new AksesDitolakException("Password salah.");
        }
        return pengguna;
    }
}
