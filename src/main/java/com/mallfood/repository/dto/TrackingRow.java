package com.mallfood.repository.dto;

import java.math.BigDecimal;

/**
 * Satu baris hasil tracking: header grup + status satu restoran.
 * Dipakai lapisan API untuk menyusun JSON, bukan model domain.
 */
public record TrackingRow(
        String nomorAntrean,
        String tipePesanan,
        BigDecimal subtotal,
        BigDecimal pajak,
        BigDecimal total,
        String statusBayar,
        String kodePesanan,
        String kodeResto,
        String namaResto,
        int counter,
        String status) {
}
