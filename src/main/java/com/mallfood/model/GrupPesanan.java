package com.mallfood.model;

import com.mallfood.model.enums.StatusBayar;
import com.mallfood.model.enums.SumberPesanan;
import com.mallfood.model.enums.TipePesanan;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class GrupPesanan {
    public static final BigDecimal TARIF_PAJAK = new BigDecimal("0.10");

    private int id;
    private String nomorAntrean;
    private TipePesanan tipePesanan;
    private SumberPesanan sumber;
    private String noHp;
    private String kioskId;
    private StatusBayar statusBayar;
    private final List<Pesanan> daftarPesanan = new ArrayList<>();

    public GrupPesanan(int id, String nomorAntrean, TipePesanan tipePesanan,
                       SumberPesanan sumber, String noHp, String kioskId, StatusBayar statusBayar) {
        this.id = id;
        this.nomorAntrean = nomorAntrean;
        this.tipePesanan = tipePesanan;
        this.sumber = sumber;
        this.noHp = noHp;
        this.kioskId = kioskId;
        this.statusBayar = statusBayar;
    }

    public BigDecimal hitungSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Pesanan pesanan : daftarPesanan) {
            total = total.add(pesanan.hitungSubtotal());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal hitungPajak() {
        return hitungSubtotal().multiply(TARIF_PAJAK).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal hitungTotal() {
        return hitungSubtotal().add(hitungPajak());
    }

    public boolean semuaSiap() {
        if (daftarPesanan.isEmpty()) {
            return false;
        }
        for (Pesanan p : daftarPesanan) {
            if (p.getStatus() != com.mallfood.model.enums.StatusPesanan.SIAP
                    && p.getStatus() != com.mallfood.model.enums.StatusPesanan.DIAMBIL) {
                return false;
            }
        }
        return true;
    }

    public void tambahPesanan(Pesanan pesanan) {
        daftarPesanan.add(pesanan);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomorAntrean() { return nomorAntrean; }
    public void setNomorAntrean(String nomorAntrean) { this.nomorAntrean = nomorAntrean; }
    public TipePesanan getTipePesanan() { return tipePesanan; }
    public void setTipePesanan(TipePesanan tipePesanan) { this.tipePesanan = tipePesanan; }
    public SumberPesanan getSumber() { return sumber; }
    public void setSumber(SumberPesanan sumber) { this.sumber = sumber; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    public String getKioskId() { return kioskId; }
    public void setKioskId(String kioskId) { this.kioskId = kioskId; }
    public StatusBayar getStatusBayar() { return statusBayar; }
    public void setStatusBayar(StatusBayar statusBayar) { this.statusBayar = statusBayar; }
    public List<Pesanan> getDaftarPesanan() { return daftarPesanan; }
}
