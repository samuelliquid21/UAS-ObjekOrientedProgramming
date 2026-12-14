package com.mallfood.model;

import com.mallfood.model.enums.PeranPengguna;
import java.util.Objects;

public class AkunResto extends Pengguna {
    private Restoran resto;

    public AkunResto(int id, String username, String passwordHash, String nama,
                     boolean aktif, Restoran resto) {
        super(id, username, passwordHash, nama, aktif);
        this.resto = resto;
    }

    @Override
    public PeranPengguna getPeran() {
        return PeranPengguna.RESTO;
    }

    @Override
    public boolean bolehUbahStatus(Pesanan pesanan) {
        return resto != null
                && pesanan != null
                && pesanan.getResto() != null
                && Objects.equals(resto.getKodeResto(), pesanan.getResto().getKodeResto());
    }

    public Restoran getResto() { return resto; }
    public void setResto(Restoran resto) { this.resto = resto; }
}
