package com.mallfood.model;

import com.mallfood.exception.StokHabisException;
import java.math.BigDecimal;

public abstract class MenuItem {
    private int id;
    private String kodeResto;
    private String nama;
    private BigDecimal harga;
    private int stok;
    private String kategori;
    private String gambarUrl;
    private boolean tersedia;

    protected MenuItem(int id, String kodeResto, String nama, BigDecimal harga, int stok,
                       String kategori, String gambarUrl, boolean tersedia) {
        this.id = id;
        this.kodeResto = kodeResto;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        this.kategori = kategori;
        this.gambarUrl = gambarUrl;
        this.tersedia = tersedia;
    }

    public abstract BigDecimal hitungHarga();

    public abstract String getDeskripsi();

    public void kurangiStok(int jumlah) throws StokHabisException {
        if (jumlah <= 0) {
            throw new StokHabisException("Jumlah pemesanan harus lebih dari 0.");
        }
        if (stok < jumlah) {
            throw new StokHabisException("Stok " + nama + " tidak cukup (sisa " + stok + ").");
        }
        stok -= jumlah;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKodeResto() { return kodeResto; }
    public void setKodeResto(String kodeResto) { this.kodeResto = kodeResto; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public BigDecimal getHarga() { return harga; }
    public void setHarga(BigDecimal harga) { this.harga = harga; }
    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public String getGambarUrl() { return gambarUrl; }
    public void setGambarUrl(String gambarUrl) { this.gambarUrl = gambarUrl; }
    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    @Override
    public String toString() {
        return nama + " · Rp" + String.format("%,.0f", harga) + " · stok " + stok;
    }
}
