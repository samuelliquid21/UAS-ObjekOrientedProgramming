# view/kiosk/ — Layar Kiosk (Frontend, 10 layar)

Controller + alur kiosk self-order (tanpa login), **5 langkah**:

| # | Layar | Controller | FXML |
|---|---|---|---|
| 1 | Layar Utama | `KioskUtamaController` | `kiosk-utama.fxml` |
| 2 | Tipe Pesanan | `KioskTipePesananController` | `kiosk-tipe-pesanan.fxml` |
| 3 | Menu & Restoran | `KioskMenuController` | `kiosk-menu.fxml` |
| 4 | Detail Menu (modal) | `KioskDetailMenuController` | `kiosk-detail-menu.fxml` |
| 5 | Keranjang | `KioskKeranjangController` | `kiosk-keranjang.fxml` |
| 6 | Notifikasi Pelanggan | `KioskNotifikasiController` | `kiosk-notifikasi.fxml` |
| 7 | Metode Bayar | `KioskMetodeBayarController` | `kiosk-metode-bayar.fxml` |
| 8 | Bayar QRIS | `KioskBayarController` | `kiosk-bayar-qris.fxml` |
| 9 | Bayar Kartu | `KioskBayarController` | `kiosk-bayar-kartu.fxml` |
| 10 | Pesanan Berhasil | `KioskBerhasilController` | `kiosk-berhasil.fxml` |

Aturan:
- Target sentuh minimal 56 px, font besar (lihat tabel tipografi kiosk), tanpa hover.
- **Nomor antrean font 160 px** di layar 10.
- Reset sesi ke Layar Utama setelah idle.
- Checkout memakai `SumberPesanan.KIOSK`.
- Keranjang **boleh lintas resto** — jangan batasi satu resto.
- Tidak ada perhitungan total/pajak di controller — panggil `OrderService`/`GrupPesanan`.
