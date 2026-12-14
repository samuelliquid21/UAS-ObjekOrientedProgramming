# Pembagian Tugas — MallFood (UAS PBO)

> **Kondisi repo:** baseline sudah jalan (commit `c6c3cad`, branch `main`).
> Database: **20 restoran × 20 menu = 400 menu**, 21 akun, tanpa transaksi dummy.
> Tugas tim sekarang: **pahami bagian masing-masing + selesaikan laporan/slide/video + submit**.
> Tracker rinci ada di **`CTA_Tracker_PBO.xlsx`** (sheet: Ringkasan, Pembagian Tugas, Checklist Rubrik, Tracker Progress, Akun & URL).

## Peran & File Nyata

| Peran | Anggota | File tanggung jawab | Status |
|---|---|---|---|
| **A1** — Model & OOP + Kiosk | Amel | `model/` (17 class + 8 enum), `view/KioskPanel.java` | Ada |
| **A2** — Database, Repository, API, Web | Samuel | `database/`, `repository/`, `api/`, `web/`, `app/`, `run.sh` | Ada |
| **A3** — Service & Exception | Demas | `exception/` (4), `service/` (5), wiring di `app/Main.java` | Ada |
| **A4** — GUI Resto/Admin/Antrean | Reyhan | `view/RestoPanel.java`, `view/AdminPanel.java`, `view/AntreanPanel.java` | Ada |
| **Bersama** — UI theme | Samuel + Reyhan | `view/theme/UiTheme.java` | Ada |

## Apa yang Dipresentasikan Tiap Orang

| Orang | Fokus presentasi | Bukti di kode |
|---|---|---|
| Amel | Encapsulation, inheritance, abstract, polymorphism; alur Kiosk 5 langkah | `MenuItem→Makanan/Minuman`, `getDeskripsi()`, `hitungHarga()`, `KioskPanel` |
| Samuel | 11 tabel, ERD, `PreparedStatement`, repository, API/web per resto | `schema.sql`, `Jdbc*Repository`, `api/ApiServer`, `web/` |
| Demas | `OrderService.checkout`, pajak 10%, exception, SOLID | `OrderService.java`, `StokHabisException`, dll. |
| Reyhan | Login role-based, kanban pesanan, kasir, kelola menu, dashboard admin, layar antrean | `RestoPanel`, `AdminPanel`, `AntreanPanel` |
| Semua | Slide + video demo, masing-masing tampil | — |

## Sisa Pekerjaan (per 14 Des 2026)

> Rincian lengkap per task ada di **`CTA_Tracker_PBO.xlsx` sheet “Sisa Kerja (Handoff)”**.
> **Samuel tidak diberi task baru** — hanya support Q&A. Semua dikerjakan Amel/Demas/Reyhan.

| PIC | Yang belum dikerjakan | Target |
|---|---|---|
| **Amel** | Class diagram + tabel state/behavior/responsibility; verifikasi narasi OOP; screenshot Kiosk 6 layar; latihan presentasi | 15–17 Des |
| **Demas** | ERD 11 tabel + screenshot DB; narasi SOLID/exception/keamanan/kesimpulan; tabel pengujian service; latihan presentasi checkout | 15–17 Des |
| **Reyhan** | Rapikan CSS web + hapus duplikasi media query; ganti URL palsu `mallfood.local` & localhost hardcoded; percantik web + responsive 360/768/1366; review UI layar asli; screenshot resto/admin/TV/web; slide; video; PDF; submit LeADS | 15–18 Des |
| **Semua** | Isi nama/NIM/kelas/dosen; bersihkan `[ISI]`; latihan presentasi; rehearsal akhir | 15–18 Des |

## Aturan Kerja

- Satu orang satu branch: `a1-amel`, `a2-samuel`, `a3-demas`, `a4-reyhan`.
- Sebelum push: `./run.sh` harus jalan, lalu `SmokeTest` + `E2ETest`.
- Jangan ubah `database/schema.sql` tanpa koordinasi Samuel (migrasi memengaruhi semua).
- Jangan menghapus nomor antrean, pajak 10%, atau aturan 1 grup = 1 pembayaran.
- Web per resto ada di `/r/{kode}` dan antrean `/antrean/{kode}` — jangan digabung jadi satu antrean.
- Semua anggota wajib bisa menjelaskan bagiannya saat presentasi (nilai individu disesuaikan penguasaan).
