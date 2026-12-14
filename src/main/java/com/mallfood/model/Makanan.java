package com.mallfood.model;

import java.math.BigDecimal;

public class Makanan extends MenuItem {
    private int levelPedas;
    private String porsi;

    public Makanan(int id, String kodeResto, String nama, BigDecimal harga, int stok,
                   String kategori, String gambarUrl, boolean tersedia, int levelPedas, String porsi) {
        super(id, kodeResto, nama, harga, stok, kategori, gambarUrl, tersedia);
        this.levelPedas = levelPedas;
        this.porsi = porsi;
    }

    @Override
    public BigDecimal hitungHarga() {
        return getHarga();
    }

    @Override
    public String getDeskripsi() {
        return getNama() + " | pedas " + levelPedas + "/5 | porsi " + porsi;
    }

    public int getLevelPedas() { return levelPedas; }
    public void setLevelPedas(int levelPedas) { this.levelPedas = levelPedas; }
    public String getPorsi() { return porsi; }
    public void setPorsi(String porsi) { this.porsi = porsi; }
}
