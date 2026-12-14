package com.mallfood.model;

import java.math.BigDecimal;

public class Minuman extends MenuItem {
    private static final BigDecimal TAMBAHAN_UKURAN_BESAR = new BigDecimal("2000");

    private String ukuran;
    private String suhu;

    public Minuman(int id, String kodeResto, String nama, BigDecimal harga, int stok,
                   String kategori, String gambarUrl, boolean tersedia, String ukuran, String suhu) {
        super(id, kodeResto, nama, harga, stok, kategori, gambarUrl, tersedia);
        this.ukuran = ukuran;
        this.suhu = suhu;
    }

    @Override
    public BigDecimal hitungHarga() {
        boolean besar = ukuran != null
                && (ukuran.equalsIgnoreCase("Besar") || ukuran.equalsIgnoreCase("Large"));
        return besar ? getHarga().add(TAMBAHAN_UKURAN_BESAR) : getHarga();
    }

    @Override
    public String getDeskripsi() {
        return getNama() + " | " + ukuran + " | " + suhu;
    }

    public String getUkuran() { return ukuran; }
    public void setUkuran(String ukuran) { this.ukuran = ukuran; }
    public String getSuhu() { return suhu; }
    public void setSuhu(String suhu) { this.suhu = suhu; }
}
