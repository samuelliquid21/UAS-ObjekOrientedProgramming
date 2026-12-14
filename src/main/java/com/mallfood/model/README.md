# model/ — Domain OOP Murni (Backend)

Isi:

| Kelompok | Class |
|---|---|
| Menu | `MenuItem` (abstract), `Makanan`, `Minuman`, `Tambahan` |
| Katalog | `Restoran`, `Kiosk` |
| Keranjang & pesanan | `ItemKeranjang`, `GrupPesanan`, `Pesanan` |
| Akun | `Pengguna` (abstract), `Admin`, `AkunResto` |
| Pembayaran | `MetodePembayaran` (interface), `PembayaranQRIS`, `PembayaranKartu`, `PembayaranKasir` |
| Keuangan | `Pencairan` |

Aturan:
- **Tidak** boleh import `javax.swing`, `java.sql`, atau `com.sun.net.httpserver`.
- Encapsulation (field private + getter/setter tervalidasi).
- Dua hierarki inheritance wajib terlihat: `MenuItem` dan `Pengguna`.
- **`GrupPesanan` → `Pesanan` → `ItemKeranjang` adalah composition** — ini yang mewujudkan "satu keranjang, banyak resto, satu pembayaran".
- Pajak 10% di `GrupPesanan.hitungPajak()`; komisi 10% di `Pencairan.hitungKomisi()`.
- Relasi & diagram: `docs/technical-spec.md` bagian 3.
