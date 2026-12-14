package com.mallfood.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ItemKeranjang {
    private MenuItem item;
    private int jumlah;
    private String catatan;
    private final List<Tambahan> tambahan = new ArrayList<>();

    public ItemKeranjang(MenuItem item, int jumlah, String catatan) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        this.item = item;
        this.jumlah = jumlah;
        this.catatan = catatan;
    }

    public BigDecimal getSubtotal() {
        BigDecimal satuan = item.hitungHarga();
        for (Tambahan t : tambahan) {
            satuan = satuan.add(t.getHarga());
        }
        return satuan.multiply(BigDecimal.valueOf(jumlah)).setScale(2, RoundingMode.HALF_UP);
    }

    public void ubahJumlah(int jumlahBaru) {
        if (jumlahBaru <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        this.jumlah = jumlahBaru;
    }

    public void tambahTambahan(Tambahan t) {
        tambahan.add(t);
    }

    public MenuItem getItem() { return item; }
    public void setItem(MenuItem item) { this.item = item; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public List<Tambahan> getTambahan() { return tambahan; }
}
