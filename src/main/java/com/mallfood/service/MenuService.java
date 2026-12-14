package com.mallfood.service;

import com.mallfood.exception.InputTidakValidException;
import com.mallfood.model.Makanan;
import com.mallfood.model.MenuItem;
import com.mallfood.model.Minuman;
import com.mallfood.model.Restoran;
import com.mallfood.repository.MenuItemRepository;
import com.mallfood.repository.RestoranRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class MenuService {
    private final RestoranRepository restoranRepository;
    private final MenuItemRepository menuItemRepository;

    public MenuService(RestoranRepository restoranRepository, MenuItemRepository menuItemRepository) {
        this.restoranRepository = restoranRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public List<Restoran> daftarRestoran() throws SQLException {
        return restoranRepository.findAllAktif();
    }

    public List<Restoran> daftarRestoranSemua() throws SQLException {
        return restoranRepository.findAll();
    }

    public List<MenuItem> menuResto(String kodeResto) throws SQLException {
        return menuItemRepository.findByResto(kodeResto);
    }

    public Restoran muatResto(String kodeResto) throws SQLException, InputTidakValidException {
        Restoran resto = restoranRepository.findByKode(kodeResto)
                .orElseThrow(() -> new InputTidakValidException("Restoran tidak ditemukan: " + kodeResto));
        for (MenuItem item : menuItemRepository.findByResto(kodeResto)) {
            resto.tambahMenu(item);
        }
        return resto;
    }

    public void setWebAktif(String kodeResto, boolean aktif) throws SQLException {
        restoranRepository.setWebAktif(kodeResto, aktif);
    }

    public void setRestoAktif(String kodeResto, boolean aktif) throws SQLException {
        restoranRepository.setAktif(kodeResto, aktif);
    }

    public void tambahMenu(String kodeResto, String nama, String kategori, BigDecimal harga,
                           int stok, boolean makanan, int levelPedas, String porsi,
                           String ukuran, String suhu)
            throws SQLException, InputTidakValidException {
        validasiMenu(nama, harga, stok);
        MenuItem item = makanan
                ? new Makanan(0, kodeResto, nama.trim(), harga, stok, kategori,
                        null, true, levelPedas, porsi == null ? "1 porsi" : porsi)
                : new Minuman(0, kodeResto, nama.trim(), harga, stok, kategori,
                        null, true, ukuran == null ? "Gelas" : ukuran,
                        suhu == null ? "DINGIN" : suhu);
        menuItemRepository.simpan(item);
    }

    public void ubahMenu(int id, String kodeResto, String nama, String kategori, BigDecimal harga,
                         int stok, boolean makanan, boolean tersedia, int levelPedas,
                         String porsi, String ukuran, String suhu)
            throws SQLException, InputTidakValidException {
        validasiMenu(nama, harga, stok);
        MenuItem item = makanan
                ? new Makanan(id, kodeResto, nama.trim(), harga, stok, kategori,
                        null, tersedia, levelPedas, porsi == null ? "1 porsi" : porsi)
                : new Minuman(id, kodeResto, nama.trim(), harga, stok, kategori,
                        null, tersedia, ukuran == null ? "Gelas" : ukuran,
                        suhu == null ? "DINGIN" : suhu);
        menuItemRepository.update(item);
    }

    public void hapusMenu(int id) throws SQLException {
        menuItemRepository.hapus(id);
    }

    private void validasiMenu(String nama, BigDecimal harga, int stok)
            throws InputTidakValidException {
        if (nama == null || nama.isBlank()) {
            throw new InputTidakValidException("Nama menu wajib diisi.");
        }
        if (harga == null || harga.signum() < 0) {
            throw new InputTidakValidException("Harga tidak boleh negatif.");
        }
        if (stok < 0) {
            throw new InputTidakValidException("Stok tidak boleh negatif.");
        }
    }
}
