# resources/com/mallfood/view/ — FXML & CSS (Frontend)

Isi:
- **Kiosk** (10): `kiosk-utama.fxml`, `kiosk-tipe-pesanan.fxml`, `kiosk-menu.fxml`, `kiosk-detail-menu.fxml`, `kiosk-keranjang.fxml`, `kiosk-notifikasi.fxml`, `kiosk-metode-bayar.fxml`, `kiosk-bayar-qris.fxml`, `kiosk-bayar-kartu.fxml`, `kiosk-berhasil.fxml`
- **Resto** (5): `resto-login.fxml`, `resto-pesanan.fxml`, `resto-konfirmasi.fxml`, `resto-kasir.fxml`, `resto-menu.fxml`, `resto-dashboard.fxml`
- **Admin** (4): `admin-login.fxml`, `admin-dashboard.fxml`, `admin-restoran.fxml`, `admin-kiosk.fxml`, `admin-pencairan.fxml`
- `mallfood.css` — semua gaya (design system v4)

Aturan:
- FXML = layout; CSS = gaya; kode Java di `view/`.
- Nama `fx:id` dipakai controller; jangan menaruh logika di FXML.
- Palet/komponen: `docs/ui-design.md` bagian 3 & 10.
- Kelas wajib ada: `.sidebar`, `.chip`, `.badge-*`, `.nomor-antrean`, `.keypad`, `.modal`.
