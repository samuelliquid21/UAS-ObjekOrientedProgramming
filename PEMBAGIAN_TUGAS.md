# Pembagian Tugas — MallFood (UAS PBO)

> **Status per 14 Des 2026:** baseline kode **sudah jalan** dan sudah dirapikan.
> Database: **20 restoran × 20 menu = 400 menu**, 21 akun, tanpa transaksi dummy.
> UI desktop 4 tab, web per resto + Tailwind, URL dinamis, dan `SMOKE/E2E` sudah lulus.
> **Sisa tugas = laporan, diagram, screenshot, slide, video, PDF, submit.** Kode tidak perlu diubah kecuali menemukan bug.
> Tracker rinci: **`CTA_Tracker_PBO.xlsx`** (sheet: Ringkasan, Sisa Kerja, Pembagian Tugas, Checklist Rubrik, Tracker Progress, Akun & URL).

## Peran & File Nyata

| Peran | Anggota | File tanggung jawab | Status kode |
|---|---|---|---|
| **A1** — Model & OOP + Kiosk | Amel | `model/` (17 class + 8 enum), `view/KioskPanel.java` | Selesai |
| **A2** — Database, Repository, API, Web | Samuel (Sardenggan) | `database/`, `repository/`, `api/`, `web/`, `app/`, `run.sh` | Selesai |
| **A3** — Service & Exception | Demas | `exception/` (4), `service/` (5), wiring di `app/Main.java` | Selesai |
| **A4** — GUI Resto/Admin/Antrean | Reyhan | `view/RestoPanel.java`, `view/AdminPanel.java`, `view/AntreanPanel.java` | Selesai |
| **Bersama** — UI theme | Samuel + Reyhan | `view/theme/UiTheme.java` | Selesai |

## Apa yang Dipresentasikan Tiap Orang

| Orang | Fokus presentasi | Bukti di kode |
|---|---|---|
| Amel | Encapsulation, inheritance, abstract, polymorphism; alur Kiosk 5 langkah | `MenuItem→Makanan/Minuman`, `getDeskripsi()`, `hitungHarga()`, `KioskPanel` |
| Samuel | 11 tabel, ERD, `PreparedStatement`, repository, API/web per resto | `schema.sql`, `Jdbc*Repository`, `api/ApiServer`, `web/` |
| Demas | `OrderService.checkout`, pajak 10%, exception, SOLID | `OrderService.java`, `StokHabisException`, dll. |
| Reyhan | Login role-based, kanban pesanan, kasir, kelola menu, dashboard admin, papan antrean | `RestoPanel`, `AdminPanel`, `AntreanPanel` |
| Semua | Slide + video demo, masing-masing tampil | — |

## Sudah Selesai (14 Des 2026)

| Area | Bukti |
|---|---|
| Desktop 4 tab (Kiosk, Panel Resto, Panel Admin, Antrean) | `view/*Panel.java`, `app/Main.java` |
| Web per resto + papan antrean + tracking | `web/r/{kode}`, `/antrean/{kode}`, `/status` |
| Tailwind lokal (tanpa CDN) | `web/style.css`, `tailwind.config.js`, `web/tailwind-input.css` |
| URL dinamis (tanpa `mallfood.local`/localhost hardcoded) | `util/AppUrl.java`, `web/app.js` |
| Penyaringan kanban + item pesanan | `JdbcPesananRepository.muatItem` |
| Uji koneksi, login, checkout, transisi status | `SMOKE OK`, `E2E OK` |

## Sisa Pekerjaan (per 14 Des 2026)

> Rincian lengkap per task ada di **`CTA_Tracker_PBO.xlsx` sheet “Sisa Kerja (Handoff)”**.
> **Samuel tidak diberi task baru** — hanya support Q&A + review akhir.

| PIC | Yang belum dikerjakan | Target |
|---|---|---|
| **Amel** | Class diagram + tabel state/behavior/responsibility; verifikasi narasi OOP; screenshot Kiosk 6 layar; latihan presentasi | 15–17 Des |
| **Demas** | ERD 11 tabel + screenshot DB; narasi SOLID/exception/keamanan/kesimpulan; tabel pengujian service; latihan presentasi checkout | 15–17 Des |
| **Reyhan** | Screenshot panel resto/admin/TV/web desktop & mobile; QA manual login/kanban/kasir/toggle web; slide; video; gabung laporan → PDF; submit LeADS | 15–18 Des |
| **Semua** | Isi nama/NIM/kelas/dosen; bersihkan `[ISI]`; latihan presentasi; rehearsal akhir | 15–18 Des |

## Aturan Kerja

- Satu orang satu branch: `a1-amel`, `a2-samuel`, `a3-demas`, `a4-reyhan`.
- Sebelum push: `./run.sh` harus jalan, lalu `SmokeTest` + `E2ETest`.
- Jangan ubah `database/schema.sql` tanpa koordinasi Samuel (migrasi memengaruhi semua).
- Jangan menghapus nomor antrean, pajak 10%, atau aturan 1 grup = 1 pembayaran.
- Web per resto ada di `/r/{kode}` dan antrean `/antrean/{kode}` — jangan digabung jadi satu antrean.
- Semua anggota wajib bisa menjelaskan bagiannya saat presentasi (nilai individu disesuaikan penguasaan).
