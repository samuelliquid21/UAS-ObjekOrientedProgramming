package com.mallfood.model;

import com.mallfood.model.enums.PeranPengguna;

public class Admin extends Pengguna {
    public Admin(int id, String username, String passwordHash, String nama, boolean aktif) {
        super(id, username, passwordHash, nama, aktif);
    }

    @Override
    public PeranPengguna getPeran() {
        return PeranPengguna.ADMIN;
    }

    @Override
    public boolean bolehUbahStatus(Pesanan pesanan) {
        return true;
    }
}
