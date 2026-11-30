# model/enums/ — Enum Domain (Backend)

| Enum | Nilai |
|---|---|
| `StatusPesanan` | `MENUNGGU_BAYAR`, `BARU`, `DIPROSES`, `SIAP`, `DIAMBIL`, `DIBATALKAN` |
| `StatusBayar` | `MENUNGGU_BAYAR`, `LUNAS` |
| `StatusPencairan` | `MENUNGGU`, `DIPROSES`, `TERKIRIM` |
| `TipePesanan` | `MAKAN_DI_SINI`, `BAWA_PULANG` |
| `TipeMenu` | `MAKANAN`, `MINUMAN` |
| `MetodeBayar` | `QRIS`, `KARTU`, `KASIR` |
| `PeranPengguna` | `ADMIN`, `RESTO` |
| `SumberPesanan` | `KIOSK`, `MOBILE`, `KASIR` |

Aturan:
- Enum tanpa logika bisnis berat.
- Nilai enum **harus sama** dengan nilai `CHECK` di `database/schema.sql`.
- `StatusPesanan` dipakai sebagai key `Map<StatusPesanan, Set<StatusPesanan>>` untuk validasi transisi di `OrderService`.
