# Work Breakdown Structure & Status — MallFood

> **Dokumen hidup.** Implementasi aktual memakai **Java Swing + FlatLaf**, build
> **`javac` + `run.sh`** (tanpa Maven), database **PostgreSQL 11 tabel**, seed
> **20 restoran · 400 menu · 21 akun**. Rincian tugas per orang: [`team.md`](team.md).

## 1. Tim

| Kode | Anggota | Fokus |
|---|---|---|
| A1 | Amel | Model & OOP + Kiosk |
| A2 | Samuel | Database, Repository, API, Web |
| A3 | Demas | Service, Exception, SOLID |
| A4 | Reyhan | GUI Resto/Admin/Antrean + deliverable |

## 2. Fase Selesai

| Fase | Fokus | Status | Bukti |
|---|---|---|---|
| **F0 — Kickoff** | Struktur repo, keputusan desain, schema 11 tabel | Selesai | `database/schema.sql`, `docs/open-decisions.md` |
| **F1 — Fondasi** | Model OOP, repository JDBC, service inti | Selesai | `model/`, `repository/`, `service/` |
| **F2 — Kiosk & Web** | Kiosk 5 langkah, web katalog/resto/tracking, antrean per resto | Selesai | `KioskPanel`, `web/`, `/r/{kode}`, `/antrean/{kode}` |
| **F3 — Resto & Admin** | Panel resto (kanban, kasir, menu, toggle web), panel admin | Selesai | `RestoPanel`, `AdminPanel` |
| **F4 — Integrasi & Polish** | Seed 20 resto/400 menu, URL dinamis, UI theme, E2E | Selesai | `SMOKE OK`, `E2E OK`, commit `67f41aa` |

## 3. Sisa Pekerjaan (Finalisasi)

| ID | Task | PIC | Output | Target |
|---|---|---|---|---|
| F5.1 | Class diagram + tabel state/behavior/responsibility | Amel | `docs/diagrams/`, lampiran laporan | 15 Des |
| F5.2 | Narasi OOP + screenshot Kiosk | Amel | `docs/laporan.md` §5.1 | 16 Des |
| F5.3 | ERD 11 tabel + screenshot DB | Demas | `docs/diagrams/erd.png` | 15 Des |
| F5.4 | Narasi SOLID, exception, keamanan, pengujian, kesimpulan | Demas | `docs/laporan.md` §5–§7 | 16 Des |
| F5.5 | Screenshot panel desktop + web mobile | Reyhan | `docs/screenshots/` | 16 Des |
| F5.6 | QA manual semua alur | Reyhan | Catatan QA | 17 Des |
| F5.7 | Slide presentasi 10–12 slide | Reyhan | `docs/slide-outline.md` | 16 Des |
| F5.8 | Video demo semua anggota | Reyhan + Amel + Demas | `.mp4` | 17 Des |
| F5.9 | Gabung laporan → PDF, bersihkan `[ISI]` | Tiga orang | `docs/laporan.pdf` | 17 Des |
| F5.10 | Submit LeADS (kode + PDF + slide + video) | Reyhan | LeADS | **18 Des 23.59** |

## 4. Jadwal Final

| Tanggal | Target |
|---|---|
| 15 Des | Class diagram (Amel) + ERD (Demas) |
| 16 Des | Narasi laporan, screenshot, slide |
| 17 Des | Video, QA, PDF final, rehearsal |
| 18 Des | Buffer + submit sebelum 23.59 WIB |

## 5. Definition of Done

- [ ] `./run.sh` berjalan; desktop 4 tab + web port 8080.
- [ ] Alur Kiosk → Panel Resto → status web/TV berfungsi.
- [ ] Laporan tanpa placeholder `[ISI]`, identitas lengkap.
- [ ] Slide + video menampilkan semua anggota.
- [ ] Semua file terunggah ke LeADS.
