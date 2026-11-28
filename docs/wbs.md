# WBS — MallFood

**Work Breakdown Structure** untuk tim 4 orang. Estimasi dalam **hari-orang** (1 hari ≈ 4–6 jam efektif).

**Mulai:** 27 November 2026
**Deadline:** 18 Desember 2026, 23.59 WIB (LeADS)
**Total waktu:** ±3 minggu

---

## 1. Peran Tim

| Anggota | Peran | Folder utama |
|---|---|---|
| **A1** | Backend — Model & OOP | `model/`, `model/enums/` |
| **A2** | Backend — Database, Repository, Realtime | `repository/`, `realtime/`, `database/`, `app/` (config DB) |
| **A3** | Backend — Service, Exception, SOLID, wiring | `service/`, `exception/`, `app/` (AppContext) |
| **A4** | **Frontend + Figma** | `view/`, `resources/.../view/`, `docs/resources/figma/` |
| Semua | Integrasi, testing, laporan, slide, video | `docs/` |

> Nama anggota diisi tim di bagian bawah (bagian 8).

---

## 2. Fase & Milestone

| Fase | Tanggal | Fokus | Milestone |
|---|---|---|---|
| **F0 — Kickoff & Setup** | 27–29 Nov | Repo, dokumen disetujui, DB lokal, Figma DS | M0: semua bisa `git pull` & run skeleton |
| **F1 — Fondasi Backend** | 30 Nov–6 Des | Model, schema DB, repository, Figma frame | M1: model & DB siap, UI desain final |
| **F2 — Bisnis + UI** | 7–13 Des | Service, exception, controller, FXML, CSS | M2: alur pesan → bayar → status jalan end-to-end |
| **F3 — Realtime + Poles** | 14–17 Des | Notifier, fallback polling, testing, perbaikan | M3: fitur lengkap + bug kritikal nol |
| **F4 — Finalisasi** | 18 Des | Laporan, slide, video, submit | M4: **terkirim di LeADS** |

---

## 3. WBS Rinci

Legenda status: `[ ]` belum, `[~]` jalan, `[x]` selesai. **Dependency** = task yang harus selesai dulu.

### 3.1 F0 — Kickoff & Setup (Semua)

| ID | Task | Owner | Folder | Est | Dependency | Output |
|---|---|---|---|---|---|---|
| 0.1 | Baca `README`, `prd`, `technical-spec`, `database`, `ui-design` | Semua | `docs/` | 0.5 | — | Paham scope |
| 0.2 | Review & setujui `open-decisions.md` | Semua | `docs/` | 0.5 | 0.1 | Keputusan final |
| 0.3 | Setup JDK 17, JavaFX, Maven, PostgreSQL | A2 | root | 1 | — | Env siap |
| 0.4 | Buat `pom.xml` dari `setup-dev.md` | A2 | root | 0.5 | 0.3 | Build jalan |
| 0.5 | Buat `database/schema.sql` + `seed.sql` | A2 | `database/` | 1 | 0.3 | DB lokal terisi |
| 0.6 | Buat `DatabaseConfig` + koneksi tes | A2 | `app/` | 0.5 | 0.5 | Koneksi OK |
| 0.7 | Inisialisasi repo & branching | A1 | root | 0.5 | — | Repo siap |
| 0.8 | Figma: Design System (warna/font/komponen) | A4 | `docs/resources/figma/` | 1.5 | 0.1 | DS Figma |

### 3.2 F1 — Fondasi Backend

| ID | Task | Owner | Folder | Est | Dependency | Output |
|---|---|---|---|---|---|---|
| 1.1 | Enum `StatusPesanan`, `TipeMenu`, `MetodeBayar` | A1 | `model/enums/` | 0.5 | 0.2 | 3 enum |
| 1.2 | `MenuItem` (abstract) + `Makanan` + `Minuman` | A1 | `model/` | 1.5 | 1.1 | Inheritance |
| 1.3 | `Restoran`, `ItemKeranjang`, `Pesanan` | A1 | `model/` | 1.5 | 1.2 | Model inti |
| 1.4 | Interface `MetodePembayaran` + 2 implementasi | A1 | `model/` | 1 | 1.2 | Polimorfisme |
| 1.5 | Exception kustom (3) | A3 | `exception/` | 0.5 | — | 3 exception |
| 1.6 | Interface repository | A2 | `repository/` | 1 | 1.3 | Kontrak data |
| 1.7 | Implementasi JDBC `RestoranRepository`, `MenuItemRepository` | A2 | `repository/` | 1.5 | 1.6, 0.5 | Query menu/resto |
| 1.8 | Implementasi JDBC `PesananRepository`, `PembayaranRepository` | A2 | `repository/` | 1.5 | 1.6, 1.3 | Simpan pesanan |
| 1.9 | Figma: frame 3 layar utama | A4 | `docs/resources/figma/` | 2 | 0.8 | 3 frame |
| 1.10 | Figma: frame Monitor + export PNG | A4 | `docs/resources/figma/` | 1 | 1.9 | 4 frame + PNG |

### 3.3 F2 — Bisnis + UI

| ID | Task | Owner | Folder | Est | Dependency | Output |
|---|---|---|---|---|---|---|
| 2.1 | `OrderService`: keranjang & `tambahKeKeranjang` | A3 | `service/` | 1 | 1.3, 1.5 | Keranjang |
| 2.2 | `OrderService.checkout` + validasi pembayaran | A3 | `service/` | 1.5 | 2.1, 1.7, 1.8 | Checkout |
| 2.3 | `OrderService.ubahStatusPesanan` + riwayat | A3 | `service/` | 1 | 2.2 | Ubah status |
| 2.4 | `AppContext` (wiring semua lapisan) | A3 | `app/` | 1 | 2.2 | DI manual |
| 2.5 | `MainApp`, `ScreenManager` (navigasi) | A4 | `view/` | 1.5 | 0.4 | Navigasi layar |
| 2.6 | `pilih-resto.fxml` + `PilihRestoController` | A4 | `view/` + res | 2 | 2.5, 2.1 | Layar 1 |
| 2.7 | `checkout.fxml` + `CheckoutController` | A4 | `view/` + res | 2 | 2.6, 2.2 | Layar 2 |
| 2.8 | `status.fxml` + `StatusController` | A4 | `view/` + res | 1.5 | 2.7, 2.3 | Layar 3 |
| 2.9 | `mallfood.css` (design system) | A4 | `resources/.../view/` | 1.5 | 1.9 | Styling |
| 2.10 | Komponen reusable (card resto/menu, badge) | A4 | `view/components/` | 1 | 2.6 | Komponen |

### 3.4 F3 — Realtime + Poles

| ID | Task | Owner | Folder | Est | Dependency | Output |
|---|---|---|---|---|---|---|
| 3.1 | Trigger `pg_notify` di DB | A2 | `database/` | 0.5 | 0.5 | Trigger |
| 3.2 | `OrderNotifier` (LISTEN/NOTIFY) | A2 | `realtime/` | 1.5 | 3.1, 0.6 | Notifier |
| 3.3 | Integrasi notifier → UI (`Platform.runLater`) | A4 + A2 | `view/`, `realtime/` | 1 | 3.2, 2.8 | Realtime UI |
| 3.4 | Layar Monitor (bonus) | A4 | `view/` + res | 1.5 | 3.3 | Monitor |
| 3.5 | Fallback polling (Timeline 2s) | A2 | `realtime/` | 0.5 | 3.2 | Fallback |
| 3.6 | Testing skenario + exception | Semua | — | 1.5 | 2.8 | Bug list |
| 3.7 | Perbaikan bug & polish UI | Semua | sesuai | 1.5 | 3.6 | Stabil |
| 3.8 | Verifikasi tidak ada SQL/logika di `view/` | A3 | `view/` | 0.5 | 3.7 | Bersih |

### 3.5 F4 — Finalisasi

| ID | Task | Owner | Folder | Est | Dependency | Output |
|---|---|---|---|---|---|---|
| 4.1 | Tulis laporan (pakai `laporan.md`) | Semua | `docs/` | 2 | 3.7 | Laporan |
| 4.2 | Susun slide (pakai `slide-outline.md`) | Semua | `docs/` | 1 | 4.1 | Slide |
| 4.3 | Rekam video demo (alur + realtime) | A4 | — | 1 | 3.7 | Video |
| 4.4 | Review akhir & submit LeADS | A1 | — | 0.5 | 4.1–4.3 | **Terkirim** |

---

## 4. Total Estimasi

| Anggota | Hari-orang | Fokus |
|---|---|---|
| A1 | ±6 | Model, repo init, review |
| A2 | ±8.5 | DB, repository, realtime, setup |
| A3 | ±6 | Exception, service, wiring, verifikasi |
| A4 | ±15 | Figma, controller, FXML, CSS, monitor, video |
| Semua | ±10 | Kickoff, testing, laporan, slide |

> Beban A4 paling besar (Frontend + Figma). Alokasikan waktu ekstra; A3 membantu integrasi UI bila perlu.

---

## 5. Dependency Map

```
0.1 → 0.2 → (semua mulai)
0.3 → 0.4 → 2.5
0.3 → 0.5 → 0.6 → 3.2
1.1 → 1.2 → 1.3 → 1.6 → 1.7/1.8 → 2.2
1.2 → 1.4
1.3 → 2.1 → 2.2 → 2.3 → 2.8
1.9 → 2.9
2.8 → 3.3 → 3.4
3.2 → 3.3
3.7 → 4.1 → 4.2 → 4.4
```

**Jalur kritis:** setup DB → model → repository → service checkout → controller UI → integrasi → testing → submit.

---

## 6. Checklist per Folder

### `model/`
- [ ] `MenuItem` abstract dengan method abstract
- [ ] `Makanan`/`Minuman` override
- [ ] `Pesanan`, `ItemKeranjang`, `Restoran`, `MetodePembayaran*`
- [ ] Tidak ada import `javafx`/`java.sql`

### `repository/`
- [ ] Interface + implementasi JDBC
- [ ] Semua query PreparedStatement
- [ ] Mapping ResultSet → model

### `service/`
- [ ] Validasi stok/jumlah/total
- [ ] Checkout membuat pesanan `DIPROSES`
- [ ] Tidak ada SQL

### `exception/`
- [ ] 3 exception + pesan jelas

### `realtime/`
- [ ] `OrderNotifier` + fallback polling
- [ ] Payload minimal

### `view/` + `resources/.../view/`
- [ ] 3 layar + Monitor
- [ ] FXML/CSS/controller terpisah
- [ ] Tidak ada logika bisnis/SQL
- [ ] Error ramah, tombol disabled saat invalid

---

## 7. Cut List (jika waktu mepet)

Prioritas **wajib → opsional**:
1. ✅ 3 layar + alur pesan & bayar.
2. ✅ Model OOP + service + repository (bukti rubrik).
3. ✅ Realtime `LISTEN/NOTIFY`.
4. ⚠️ Layar Monitor → bisa digabung ke layar Status.
5. ⚠️ Fallback polling → jika notifier sudah stabil.
6. ⚠️ Animasi/polish ekstra → lewati.

> Jangan memotong: model OOP, exception, collection, validasi bayar, 3 layar.

---

## 8. Pembagian Nama Anggota

| Kode | Nama |
|---|---|
| A1 | ____________________ |
| A2 | ____________________ |
| A3 | ____________________ |
| A4 | ____________________ |
