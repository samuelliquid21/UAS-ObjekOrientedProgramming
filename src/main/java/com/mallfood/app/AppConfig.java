package com.mallfood.app;

import com.mallfood.model.GrupPesanan;
import com.mallfood.model.Pencairan;
import java.math.BigDecimal;

public final class AppConfig {
    public static final BigDecimal TARIF_PAJAK = GrupPesanan.TARIF_PAJAK;
    public static final BigDecimal TARIF_KOMISI = Pencairan.TARIF_KOMISI;

    private AppConfig() {
    }
}
