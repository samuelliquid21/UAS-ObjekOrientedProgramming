package com.mallfood.model;

import java.math.BigDecimal;

public class Tambahan {
    private int id;
    private String nama;
    private BigDecimal harga;
    private boolean aktif;

    public Tambahan(int id, String nama, BigDecimal harga, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.aktif = aktif;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public void setHarga(BigDecimal harga) { this.harga = harga; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
}
