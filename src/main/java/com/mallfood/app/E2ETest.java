package com.mallfood.app;

import com.mallfood.model.GrupPesanan;
import com.mallfood.model.ItemKeranjang;
import com.mallfood.model.MenuItem;
import com.mallfood.model.PembayaranKasir;
import com.mallfood.model.Pengguna;
import com.mallfood.model.Pesanan;
import com.mallfood.model.enums.StatusPesanan;
import com.mallfood.model.enums.SumberPesanan;
import com.mallfood.model.enums.TipePesanan;
import com.mallfood.repository.impl.JdbcGrupPesananRepository;
import com.mallfood.repository.impl.JdbcMenuItemRepository;
import com.mallfood.repository.impl.JdbcPembayaranRepository;
import com.mallfood.repository.impl.JdbcPenggunaRepository;
import com.mallfood.repository.impl.JdbcPesananRepository;
import com.mallfood.repository.impl.JdbcRestoranRepository;
import com.mallfood.service.AuthService;
import com.mallfood.service.MenuService;
import com.mallfood.service.OrderService;
import java.math.BigDecimal;
import java.util.List;

public class E2ETest {
    public static void main(String[] args) throws Exception {
        JdbcMenuItemRepository menuRepo = new JdbcMenuItemRepository();
        JdbcRestoranRepository restoranRepo = new JdbcRestoranRepository();
        JdbcGrupPesananRepository grupRepo = new JdbcGrupPesananRepository();
        JdbcPesananRepository pesananRepo = new JdbcPesananRepository();
        JdbcPembayaranRepository pembayaranRepo = new JdbcPembayaranRepository();
        AuthService auth = new AuthService(new JdbcPenggunaRepository());
        MenuService menuService = new MenuService(restoranRepo, menuRepo);
        OrderService orderService = new OrderService(
                grupRepo, pesananRepo, pembayaranRepo, restoranRepo, menuRepo);

        System.out.println("restoran aktif = " + menuService.daftarRestoran().size());
        Pengguna resto = auth.login("resto01", "resto123");
        System.out.println("login resto01 -> " + resto.getPeran() + " / " + resto.getNama());

        MenuItem item = menuRepo.findById(3).orElseThrow();
        int stokAwal = item.getStok();
        System.out.println("menu = " + item.getNama() + " | stok awal = " + stokAwal);

        List<ItemKeranjang> keranjang = List.of(new ItemKeranjang(item, 1, "tes e2e"));
        GrupPesanan grup = orderService.checkout(keranjang, new PembayaranKasir(),
                new BigDecimal("200000"), null, TipePesanan.BAWA_PULANG,
                SumberPesanan.KIOSK, "KIOSK-01");
        System.out.println("GRUP_ID=" + grup.getId() + " nomor=" + grup.getNomorAntrean()
                + " subtotal=" + grup.hitungSubtotal() + " pajak=" + grup.hitungPajak()
                + " total=" + grup.hitungTotal() + " statusBayar=" + grup.getStatusBayar());
        System.out.println("stok setelah = " + menuRepo.findById(3).orElseThrow().getStok());

        List<Pesanan> daftar = pesananRepo.findByRestoDanStatus("R01",
                List.of(StatusPesanan.BARU, StatusPesanan.DIPROSES, StatusPesanan.SIAP));
        Pesanan target = null;
        for (Pesanan p : daftar) {
            System.out.println("  pesanan " + p.getKodePesanan() + " grup=" + p.getGrupId()
                    + " status=" + p.getStatus());
            if (p.getGrupId() == grup.getId()) {
                target = p;
            }
        }
        if (target == null) {
            throw new IllegalStateException("Pesanan hasil checkout tidak ditemukan!");
        }
        target.ubahStatus(StatusPesanan.DIPROSES);
        pesananRepo.updateStatus(target.getKodePesanan(), StatusPesanan.DIPROSES);
        System.out.println("-> DIPROSES ok");
        target.ubahStatus(StatusPesanan.SIAP);
        pesananRepo.updateStatus(target.getKodePesanan(), StatusPesanan.SIAP);
        System.out.println("-> SIAP ok");
        target.ubahStatus(StatusPesanan.DIAMBIL);
        pesananRepo.updateStatus(target.getKodePesanan(), StatusPesanan.DIAMBIL);
        System.out.println("-> DIAMBIL ok");
        System.out.println("E2E OK");
    }
}
