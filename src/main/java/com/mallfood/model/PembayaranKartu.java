package com.mallfood.model;

import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.model.enums.MetodeBayar;
import java.math.BigDecimal;

public class PembayaranKartu implements MetodePembayaran {
    @Override
    public MetodeBayar getMetode() {
        return MetodeBayar.KARTU;
    }

    @Override
    public BigDecimal prosesBayar(BigDecimal total, BigDecimal nominal) throws PembayaranKurangException {
        if (nominal.signum() < 0 || nominal.compareTo(total) < 0) {
            throw new PembayaranKurangException("Nominal kartu kurang dari total pembayaran.");
        }
        return BigDecimal.ZERO.setScale(2);
    }
}
