package com.mallfood.service;

import com.mallfood.exception.AksesDitolakException;
import com.mallfood.exception.InputTidakValidException;
import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.exception.StokHabisException;
import com.mallfood.model.GrupPesanan;
import com.mallfood.model.ItemKeranjang;
import com.mallfood.model.MenuItem;
import com.mallfood.model.MetodePembayaran;
import com.mallfood.model.Pesanan;
import com.mallfood.model.Pengguna;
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
import com.mallfood.repository.TransaksiCheckout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderService {
    private final GrupPesananRepository grupPesananRepository;
    private final PesananRepository pesananRepository;
    private final PembayaranRepository pembayaranRepository;
    private final RestoranRepository restoranRepository;
    private final MenuItemRepository menuItemRepository;
    private final TransaksiCheckout transaksiCheckout;

    public OrderService(GrupPesananRepository grupPesananRepository,
                        PesananRepository pesananRepository,
                        PembayaranRepository pembayaranRepository,
                        RestoranRepository restoranRepository,
                        MenuItemRepository menuItemRepository,
                        TransaksiCheckout transaksiCheckout) {
        this.grupPesananRepository = grupPesananRepository;
        this.pesananRepository = pesananRepository;
        this.pembayaranRepository = pembayaranRepository;
        this.restoranRepository = restoranRepository;
        this.menuItemRepository = menuItemRepository;
        this.transaksiCheckout = transaksiCheckout;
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

    public record ItemMobile(int idMenu, int jumlah) {}

    public GrupPesanan checkoutMobile(List<ItemMobile> item, MetodePembayaran metode,
                                     BigDecimal nominal, TipePesanan tipe)
            throws SQLException, InputTidakValidException, StokHabisException,
                   PembayaranKurangException {
        List<ItemKeranjang> keranjang = new ArrayList<>();
        for (ItemMobile baris : item) {
            MenuItem menu = menuItemRepository.findById(baris.idMenu())
                    .orElseThrow(() -> new InputTidakValidException("Menu tidak ditemukan."));
            keranjang.add(new ItemKeranjang(menu, baris.jumlah(), ""));
        }
        return checkout(keranjang, metode, nominal, null, tipe, SumberPesanan.MOBILE, null);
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
        if (nominal == null || nominal.signum() < 0) {
            throw new InputTidakValidException("Nominal pembayaran harus berupa angka nonnegatif.");
        }
        if (tipePesanan == null || sumber == null) {
            throw new InputTidakValidException("Tipe dan sumber pesanan harus dipilih.");
        }

        validasiStok(keranjang);
        Map<String, Pesanan> perResto = new LinkedHashMap<>();
        for (ItemKeranjang item : keranjang) {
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

        String kioskPesanan = sumber == SumberPesanan.KASIR ? null : kioskId;
        GrupPesanan grup = new GrupPesanan(0, null, tipePesanan, sumber, noHp,
                kioskPesanan, StatusBayar.MENUNGGU_BAYAR);
        for (Pesanan pesanan : perResto.values()) {
            grup.tambahPesanan(pesanan);
        }

        BigDecimal total = grup.hitungTotal();
        BigDecimal kembalian = metode.prosesBayar(total, nominal);

        return transaksiCheckout.jalankan(() -> simpanCheckout(grup, metode, nominal, kembalian));
    }

    private GrupPesanan simpanCheckout(GrupPesanan grup, MetodePembayaran metode,
                                       BigDecimal nominal, BigDecimal kembalian)
            throws SQLException, StokHabisException {
        grup.setNomorAntrean(String.format("A-%03d", grupPesananRepository.hitungHariIni() + 1));
        int grupId = grupPesananRepository.simpan(grup);
        String tanggal = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        for (Pesanan pesanan : grup.getDaftarPesanan()) {
            String kodePesanan = String.format("MF-%s-%04d-%s",
                    tanggal, grupId, pesanan.getResto().getInisial());
            pesanan.setKodePesanan(kodePesanan);
            pesanan.setGrupId(grupId);
            pesanan.setStatus(StatusPesanan.BARU);
            pesananRepository.simpan(pesanan);
            for (ItemKeranjang item : pesanan.getItems()) {
                menuItemRepository.kurangiStok(item.getItem().getId(), item.getJumlah());
            }
        }

        grupPesananRepository.updateStatusBayar(grupId, StatusBayar.LUNAS);
        pembayaranRepository.simpan(grupId, metode, nominal, kembalian);
        grup.setStatusBayar(StatusBayar.LUNAS);
        return grup;
    }

    public void ubahStatusPesanan(Pesanan pesanan, StatusPesanan tujuan, Pengguna pengguna)
            throws SQLException, InputTidakValidException, AksesDitolakException {
        if (pesanan == null || pengguna == null || !pengguna.isAktif()
                || !pengguna.bolehUbahStatus(pesanan)) {
            throw new AksesDitolakException("Akun ini tidak boleh mengubah status pesanan tersebut.");
        }
        if (tujuan == null || !pesanan.getStatus().bolehKe(tujuan)) {
            throw new InputTidakValidException("Status tidak boleh berpindah dari "
                    + pesanan.getStatus() + " ke " + tujuan + ".");
        }
        if (!pesananRepository.updateStatus(pesanan.getKodePesanan(), pesanan.getResto().getKodeResto(),
                pesanan.getStatus(), tujuan)) {
            throw new InputTidakValidException("Status pesanan sudah berubah. Muat ulang pesanan dan coba lagi.");
        }
        pesanan.ubahStatus(tujuan);
    }

    private void validasiStok(List<ItemKeranjang> keranjang)
            throws SQLException, InputTidakValidException, StokHabisException {
        Map<Integer, Long> jumlahPerMenu = new LinkedHashMap<>();
        for (ItemKeranjang item : keranjang) {
            if (item == null || item.getItem() == null) {
                throw new InputTidakValidException("Ada item keranjang tanpa menu.");
            }
            if (item.getJumlah() <= 0) {
                throw new InputTidakValidException("Jumlah item harus lebih dari 0.");
            }
            jumlahPerMenu.merge(item.getItem().getId(), (long) item.getJumlah(), Long::sum);
        }

        for (var baris : jumlahPerMenu.entrySet()) {
            MenuItem menu = menuItemRepository.findById(baris.getKey())
                    .orElseThrow(() -> new InputTidakValidException("Menu sudah tidak ditemukan."));
            if (!menu.isTersedia()) {
                throw new StokHabisException("Menu " + menu.getNama() + " sedang tidak tersedia.");
            }
            if (baris.getValue() > menu.getStok()) {
                throw new StokHabisException("Stok " + menu.getNama()
                        + " tidak cukup (sisa " + menu.getStok() + ").");
            }
        }
    }
}
