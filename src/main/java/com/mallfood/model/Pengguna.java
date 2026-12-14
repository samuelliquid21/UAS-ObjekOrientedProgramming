package com.mallfood.model;

import com.mallfood.model.enums.PeranPengguna;

public abstract class Pengguna {
    private int id;
    private String username;
    private String passwordHash;
    private String nama;
    private boolean aktif;

    protected Pengguna(int id, String username, String passwordHash, String nama, boolean aktif) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nama = nama;
        this.aktif = aktif;
    }

    public abstract PeranPengguna getPeran();

    public abstract boolean bolehUbahStatus(Pesanan pesanan);

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
}
