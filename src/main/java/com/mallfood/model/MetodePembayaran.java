package com.mallfood.model;

import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.model.enums.MetodeBayar;
import java.math.BigDecimal;

public interface MetodePembayaran {
    MetodeBayar getMetode();

    BigDecimal prosesBayar(BigDecimal total, BigDecimal nominal) throws PembayaranKurangException;

    default String getNama() {
        return getMetode().name();
    }
}
