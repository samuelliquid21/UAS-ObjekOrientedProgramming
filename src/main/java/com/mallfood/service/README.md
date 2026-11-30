# service/ — Logika Bisnis (Backend)

Isi:
- `OrderService.java` — `tambahKeKeranjang`, `checkout`, `ubahStatusPesanan`, `cariGrup`, `daftarAntrean`.
- `AuthService.java` — login/logout, hash & verifikasi password (PBKDF2).
- `MenuService.java` — daftar/tambah/ubah menu & stok, kelola tambahan (add-on).
- `LaporanService.java` — rekap penjualan per resto & tanggal.
- `PencairanService.java` — hitung penjualan, komisi 10%, dibayarkan per periode.

Aturan:
- **Tidak ada SQL** dan **tidak ada JavaFX/HTTP**.
- Validasi bisnis di sini: stok, jumlah > 0, nominal ≥ total, transisi status sah, nomor antrean unik.
- **Pajak 10%** dihitung di `GrupPesanan`, bukan di sini; service hanya memanggil.
- **Otorisasi di sini**, bukan di UI: `AkunResto` hanya boleh mengubah pesanan restonya.
- Bergantung pada abstraksi (`MetodePembayaran`, `MenuItem`, `*Repository` interface).
