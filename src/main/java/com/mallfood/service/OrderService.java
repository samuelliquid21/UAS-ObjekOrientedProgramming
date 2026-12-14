package com.mallfood.service;

import com.mallfood.exception.InputTidakValidException;
import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.exception.StokHabisException;
import com.mallfood.model.GrupPesanan;
import com.mallfood.model.ItemKeranjang;
import com.mallfood.model.MetodePembayaran;
import com.mallfood.model.Pesanan;
import com.mallfood.model.Restoran;
import com.mallfood.model.enums.StatusBayar;
import com.mallfood.model.enums.StatusPesanan;
import com.mallfood.model.enums.SumberPesanan;
import com.mallfood.model.enums.TipePesanan;
import com.mallfood.repository.GrupPesananRepository;
import com.mallfood.repository.MenuItemRepository;
import com.mallfood.repository.PembayaranRepository;
import com.mallfood.repository.PesananRepository;
import com.mallfood.repository.RestoranRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderService {
    private final GrupPesananRepository grupPesananRepository;
    private final PesananRepository pesananRepository;
    private final PembayaranRepository pembayaranRepository;
    private final RestoranRepository restoranRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(GrupPesananRepository grupPesananRepository,
                        PesananRepository pesananRepository,
                        PembayaranRepository pembayaranRepository,
                        RestoranRepository restoranRepository,
                        MenuItemRepository menuItemRepository) {
        this.grupPesananRepository = grupPesananRepository;
        this.pesananRepository = pesananRepository;
        this.pembayaranRepository = pembayaranRepository;
        this.restoranRepository = restoranRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public BigDecimal[] ringkasan(List<ItemKeranjang> keranjang) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemKeranjang item : keranjang) {
            subtotal = subtotal.add(item.getSubtotal());
        }
        subtotal = subtotal.setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal pajak = subtotal.multiply(GrupPesanan.TARIF_PAJAK)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        return new BigDecimal[]{subtotal, pajak, subtotal.add(pajak)};
    }

    public GrupPesanan checkout(List<ItemKeranjang> keranjang, MetodePembayaran metode,
                               BigDecimal nominal, String noHp, TipePesanan tipePesanan,
                               SumberPesanan sumber, String kioskId)
            throws SQLException, InputTidakValidException, StokHabisException,
                   PembayaranKurangException {
        if (keranjang == null || keranjang.isEmpty()) {
            throw new InputTidakValidException("Keranjang masih kosong.");
        }
        if (metode == null) {
            throw new InputTidakValidException("Metode pembayaran belum dipilih.");
        }

        Map<String, Pesanan> perResto = new LinkedHashMap<>();
        for (ItemKeranjang item : keranjang) {
            if (item.getJumlah() <= 0) {
                throw new InputTidakValidException("Jumlah item harus lebih dari 0.");
            }
            String kodeResto = item.getItem().getKodeResto();
            Pesanan pesanan = perResto.get(kodeResto);
            if (pesanan == null) {
                Restoran resto = restoranRepository.findByKode(kodeResto)
                        .orElseThrow(() -> new InputTidakValidException(
                                "Restoran tidak ditemukan: " + kodeResto));
                pesanan = new Pesanan(null, 0, resto, resto.getCounter(),
                        StatusPesanan.MENUNGGU_BAYAR);
                perResto.put(kodeResto, pesanan);
            }
            pesanan.tambahItem(item);
        }

        String nomorAntrean = String.format("A-%03d", grupPesananRepository.hitungHariIni() + 1);
        GrupPesanan grup = new GrupPesanan(0, nomorAntrean, tipePesanan, sumber, noHp,
                kioskId, StatusBayar.MENUNGGU_BAYAR);
        for (Pesanan pesanan : perResto.values()) {
            grup.tambahPesanan(pesanan);
        }

        BigDecimal total = grup.hitungTotal();
        BigDecimal kembalian = metode.prosesBayar(total, nominal);

        int grupId = grupPesananRepository.simpan(grup);
        String tanggal = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        int urutan = 1;
        for (Pesanan pesanan : perResto.values()) {
            String kodePesanan = String.format("MF-%s-%04d-%s",
                    tanggal, urutan++, pesanan.getResto().getInisial());
            pesanan.setKodePesanan(kodePesanan);
            pesanan.setGrupId(grupId);
            pesanan.setStatus(StatusPesanan.BARU);
            pesananRepository.simpan(pesanan);
            for (ItemKeranjang item : pesanan.getItems()) {
                menuItemRepository.kurangiStok(item.getItem().getId(), item.getJumlah());
            }
        }

        grupPesananRepository.updateStatusBayar(grupId, StatusBayar.LUNAS);
        grup.setStatusBayar(StatusBayar.LUNAS);
        pembayaranRepository.simpan(grupId, metode, nominal, kembalian);
        return grup;
    }
}
