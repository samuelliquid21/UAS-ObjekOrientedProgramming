package com.mallfood.model;

import java.util.ArrayList;
import java.util.List;

public class Restoran {
    private String kodeResto;
    private String nama;
    private int counter;
    private String jamBuka;
    private String inisial;
    private String deskripsi;
    private boolean aktif;
    private boolean webAktif;
    private final List<MenuItem> menu = new ArrayList<>();

    public Restoran(String kodeResto, String nama, int counter, String jamBuka,
                    String inisial, String deskripsi, boolean aktif) {
        this(kodeResto, nama, counter, jamBuka, inisial, deskripsi, aktif, aktif);
    }

    public Restoran(String kodeResto, String nama, int counter, String jamBuka,
                    String inisial, String deskripsi, boolean aktif, boolean webAktif) {
        this.kodeResto = kodeResto;
        this.nama = nama;
        this.counter = counter;
        this.jamBuka = jamBuka;
        this.inisial = inisial;
        this.deskripsi = deskripsi;
        this.aktif = aktif;
        this.webAktif = webAktif;
    }

    public void tambahMenu(MenuItem item) {
        menu.add(item);
    }

    public MenuItem cariMenu(int id) {
        for (MenuItem item : menu) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public boolean bisaMelayani() {
        return aktif && !menu.isEmpty();
    }

    public String getKodeResto() { return kodeResto; }
    public void setKodeResto(String kodeResto) { this.kodeResto = kodeResto; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public int getCounter() { return counter; }
    public void setCounter(int counter) { this.counter = counter; }
    public String getJamBuka() { return jamBuka; }
    public void setJamBuka(String jamBuka) { this.jamBuka = jamBuka; }
    public String getInisial() { return inisial; }
    public void setInisial(String inisial) { this.inisial = inisial; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public boolean isWebAktif() { return webAktif; }
    public void setWebAktif(boolean webAktif) { this.webAktif = webAktif; }
    public List<MenuItem> getMenu() { return menu; }

    @Override
    public String toString() {
        return kodeResto + " · " + nama;
    }
}
