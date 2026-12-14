package com.mallfood.model;

import com.mallfood.exception.InputTidakValidException;
import com.mallfood.model.enums.StatusPesanan;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Pesanan {
    private String kodePesanan;
    private int grupId;
    private Restoran resto;
    private int counter;
    private StatusPesanan status;
    private String nomorAntrean;
    private final List<ItemKeranjang> items = new ArrayList<>();

    public Pesanan(String kodePesanan, int grupId, Restoran resto, int counter, StatusPesanan status) {
        this.kodePesanan = kodePesanan;
        this.grupId = grupId;
        this.resto = resto;
        this.counter = counter;
        this.status = status;
    }

    public BigDecimal hitungSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemKeranjang item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public void ubahStatus(StatusPesanan baru) throws InputTidakValidException {
        if (!status.bolehKe(baru)) {
            throw new InputTidakValidException(
                    "Status tidak boleh berpindah dari " + status + " ke " + baru + ".");
        }
        this.status = baru;
    }

    public void tambahItem(ItemKeranjang item) {
        items.add(item);
    }

    public String getKodePesanan() { return kodePesanan; }
    public void setKodePesanan(String kodePesanan) { this.kodePesanan = kodePesanan; }
    public int getGrupId() { return grupId; }
    public void setGrupId(int grupId) { this.grupId = grupId; }
    public Restoran getResto() { return resto; }
    public void setResto(Restoran resto) { this.resto = resto; }
    public int getCounter() { return counter; }
    public void setCounter(int counter) { this.counter = counter; }
    public StatusPesanan getStatus() { return status; }
    public void setStatus(StatusPesanan status) { this.status = status; }
    public List<ItemKeranjang> getItems() { return items; }
    public String getNomorAntrean() { return nomorAntrean; }
    public void setNomorAntrean(String nomorAntrean) { this.nomorAntrean = nomorAntrean; }
}
