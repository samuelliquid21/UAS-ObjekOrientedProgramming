package com.mallfood.model;

import com.mallfood.model.enums.StatusPencairan;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Pencairan {
    public static final BigDecimal TARIF_KOMISI = new BigDecimal("0.10");

    private int id;
    private String kodeResto;
    private LocalDate periodeMulai;
    private LocalDate periodeSelesai;
    private BigDecimal penjualan;
    private StatusPencairan status;

    public Pencairan(int id, String kodeResto, LocalDate periodeMulai, LocalDate periodeSelesai,
                     BigDecimal penjualan, StatusPencairan status) {
        this.id = id;
        this.kodeResto = kodeResto;
        this.periodeMulai = periodeMulai;
        this.periodeSelesai = periodeSelesai;
        this.penjualan = penjualan;
        this.status = status;
    }

    public BigDecimal hitungKomisi() {
        return penjualan.multiply(TARIF_KOMISI).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal hitungDibayarkan() {
        return penjualan.subtract(hitungKomisi());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKodeResto() { return kodeResto; }
    public void setKodeResto(String kodeResto) { this.kodeResto = kodeResto; }
    public LocalDate getPeriodeMulai() { return periodeMulai; }
    public void setPeriodeMulai(LocalDate periodeMulai) { this.periodeMulai = periodeMulai; }
    public LocalDate getPeriodeSelesai() { return periodeSelesai; }
    public void setPeriodeSelesai(LocalDate periodeSelesai) { this.periodeSelesai = periodeSelesai; }
    public BigDecimal getPenjualan() { return penjualan; }
    public void setPenjualan(BigDecimal penjualan) { this.penjualan = penjualan; }
    public StatusPencairan getStatus() { return status; }
    public void setStatus(StatusPencairan status) { this.status = status; }
}
