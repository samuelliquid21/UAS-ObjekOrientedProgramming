package com.mallfood.model.enums;

public enum StatusPesanan {
    MENUNGGU_BAYAR, BARU, DIPROSES, SIAP, DIAMBIL, DIBATALKAN;

    public boolean bolehKe(StatusPesanan target) {
        return switch (this) {
            case MENUNGGU_BAYAR -> target == BARU || target == DIBATALKAN;
            case BARU -> target == DIPROSES || target == DIBATALKAN;
            case DIPROSES -> target == SIAP || target == DIBATALKAN;
            case SIAP -> target == DIAMBIL;
            case DIAMBIL, DIBATALKAN -> false;
        };
    }
}
