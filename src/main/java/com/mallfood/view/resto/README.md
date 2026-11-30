# view/resto/ — Layar Panel Resto (Frontend, 5 layar)

| Layar | Controller | FXML |
|---|---|---|
| R1 Login | `RestoLoginController` | `resto-login.fxml` |
| R2 Pesanan Masuk (3 kolom) | `RestoPesananController` | `resto-pesanan.fxml` |
| R3 Konfirmasi Siap (dialog) | `RestoKonfirmasiController` | `resto-konfirmasi.fxml` |
| R4 Kasir POS | `RestoKasirController` | `resto-kasir.fxml` |
| R5 Kelola Menu | `RestoMenuController` | `resto-menu.fxml` |
| (Dashboard) | `RestoDashboardController` | `resto-dashboard.fxml` |

Aturan:
- Login lewat `AuthService`; simpan hasil di `Sesi`.
- Daftar pesanan **hanya restonya** — filter di repository/service, bukan di UI.
- Tiga kolom: `BARU` / `DIPROSES` / `SIAP` (+ aksi `DIAMBIL`).
- Tombol ubah status memanggil `OrderService.ubahStatusPesanan(kode, status, sesi.getPengguna())`.
- Kartu menampilkan **cara notifikasi pelanggan** (WhatsApp / QR HP / layar TV saja).
- Refresh realtime lewat `NotifikasiListener` + `Platform.runLater`.
- Kasir POS memakai `OrderService` yang sama — jangan hitung total sendiri.
