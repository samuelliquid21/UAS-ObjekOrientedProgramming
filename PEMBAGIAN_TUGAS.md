# Pembagian Tugas — MallFood (UAS PBO)

> **Kondisi:** backend inti **dan web sudah jalan**. Database berisi 20 restoran, 100 menu, 21 akun (tanpa transaksi dummy).
> Setiap anggota **wajib memahami & mempresentasikan bagiannya**.

## Peran & File Nyata

| Peran | Anggota | File tanggung jawab | Status |
|---|---|---|---|
| **A1** — Model & OOP + Kiosk | Amel | `model/` (17 class), `model/enums/` (8), `view/KioskPanel.java` | Ada |
| **A2** — Database, Repository, API, Web | Samuel (Sardenggan) | `database/`, `repository/`, `api/`, `web/`, `app/`, `run.sh` | Ada |
| **A3** — Service & Exception | Demas | `exception/` (4), `service/` (5), wiring di `Main` | Ada |
| **A4** — GUI Resto/Admin | Reyhan | `view/RestoPanel.java`, `view/AdminPanel.java` | Ada |

## Apa yang Dipresentasikan Tiap Orang

| Orang | Fokus presentasi | Bukti di kode |
|---|---|---|
| Amel | Encapsulation, inheritance, abstract, polymorphism; alur Kiosk | `MenuItem→Makanan/Minuman`, `getDeskripsi()`, `hitungHarga()` |
| Samuel | 11 tabel, ERD, `PreparedStatement`, repository, API/web | `schema.sql`, `Jdbc*Repository`, `api/ApiServer`, `web/` |
| Demas | `OrderService.checkout`, pajak 10%, exception, SOLID | `OrderService.java`, `StokHabisException`, dll. |
| Reyhan | Login role-based, alur status resto, dashboard admin | `RestoPanel`, `AdminPanel` |
| Semua | Slide + video demo, masing-masing tampil | — |

## Sisa Pekerjaan

| Item | PIC utama | Bantuan |
|---|---|---|
| CRUD admin: tambah resto, akun resto, kelola menu/stok | Samuel | Reyhan |
| Class diagram + tabel state/behavior/responsibility | Amel | Samuel |
| Laporan: narasi kode, OOP, 5 SOLID, ERD, pembagian tugas | Semua | — |
| Slide presentasi | Reyhan | Semua |
| Video demo (semua anggota tampil) | Reyhan | Semua |
| Commit + push GitHub, lalu branch per orang | Samuel | — |
| Review akhir + submit LeADS | Samuel | — |

## Catatan Penting

- Semua anggota **wajib bisa menjelaskan** bagiannya saat presentasi (nilai individu disesuaikan penguasaan).
- Jangan menghapus nomor antrean, pajak 10%, atau aturan 1 grup = 1 pembayaran saat presentasi.
- Kode sudah berjalan end-to-end: Kiosk → DB → Panel Resto → Panel Admin → Web status/TV.
- Web ada di folder **`web/`** (bukan di `src/`), dijelaskan di `STRUKTUR_PROYEK.md`.
