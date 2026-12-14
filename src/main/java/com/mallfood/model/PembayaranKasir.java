package com.mallfood.model;

import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.model.enums.MetodeBayar;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class PembayaranKasir implements MetodePembayaran {
    @Override
    public MetodeBayar getMetode() {
        return MetodeBayar.KASIR;
    }

    @Override
    public BigDecimal prosesBayar(BigDecimal total, BigDecimal nominal) throws PembayaranKurangException {
        if (nominal.compareTo(total) < 0) {
            throw new PembayaranKurangException("Uang tunai kurang dari total pembayaran.");
        }
        return nominal.subtract(total).setScale(2, RoundingMode.HALF_UP);
    }
}
