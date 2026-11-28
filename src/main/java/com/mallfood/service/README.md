# service/ — Logika Bisnis (Backend)

Isi utama: `OrderService.java`
- `tambahKeKeranjang(...)`, `checkout(...)`, `ubahStatusPesanan(...)`, `riwayat()`.
- Validasi bisnis di sini (stok, jumlah > 0, nominal ≥ total).

Aturan:
- **Tidak ada SQL** dan **tidak ada JavaFX**.
- Bergantung pada abstraksi (`MetodePembayaran`, `MenuItem`) dan interface repository.
