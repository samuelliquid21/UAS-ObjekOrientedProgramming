# service/ — Logika Bisnis (Backend)

Isi:
- `OrderService.java` — `checkout`, `ubahStatusPesanan`, validasi transisi, otorisasi resto.
- `AuthService.java` — login/logout, hash & verifikasi password (PBKDF2).
- `MenuService.java` — daftar/tambah/ubah menu & stok.
- `AdminService.java` — kelola restoran & akun resto.
- `TrackingService.java` — cari grup pesanan & daftar antrean per resto.
- `PasswordUtil.java` — helper PBKDF2.

Aturan:
- **Tidak ada SQL** dan **tidak ada Swing/HTTP**.
- Validasi bisnis di sini: stok, jumlah > 0, nominal ≥ total, transisi status sah, nomor antrean unik.
- **Pajak 10%** dihitung di `GrupPesanan`, bukan di sini; service hanya memanggil.
- **Otorisasi di sini**, bukan di UI: `AkunResto` hanya boleh mengubah pesanan restonya.
- Bergantung pada abstraksi (`MetodePembayaran`, `MenuItem`, `*Repository` interface).
