package com.mallfood.repository.dto;

/**
 * Satu baris untuk papan antrean TV (hanya data publik).
 */
public record AntreanRow(
        String nomorAntrean,
        String kodeResto,
        String namaResto,
        int counter,
        String status) {
}
