# WBS — MallFood

**Work Breakdown Structure** untuk tim 4 orang. Estimasi dalam **hari-orang** (1 hari ≈ 4–6 jam efektif).

**Mulai:** 29 November 2026
**Deadline:** 18 Desember 2026, 23.59 WIB (LeADS)
**Total waktu:** ±20 hari
**Versi:** 4.0 — mengikuti desain Figma final
**Baseline:** `docs/prd.md` v4.0

---

## 1. Peran Tim

| Anggota | Peran | Folder utama |
|---|---|---|
| **A1** | Backend — Model & OOP **+ Kiosk + Web HP/TV** | `model/`, `model/enums/`, `view/kiosk/`, `resources/.../mobile/` |
| **A2** | Backend — Database, Repository, Realtime, API | `database/`, `repository/`, `realtime/`, `api/` |
| **A3** | Backend — Service, Auth, Exception, Wiring | `service/`, `exception/`, `app/` |
| **A4** | **Frontend Desktop (Resto + Admin) + CSS + Figma** | `view/resto/`, `view/admin/`, `view/components/`, `resources/.../view/`, `docs/resources/figma/` |
| Semua | Integrasi, testing, laporan, slide, video | `docs/` |

> **Kenapa A1 dapat kiosk + web?** Kiosk dan web HP/TV adalah **tampilan pelanggan** — satu orang memegang seluruh pengalaman pelanggan supaya konsisten (nomor antrean, status, notifikasi). A4 memegang **tampilan staf** (resto + admin) yang padat tabel dan form.

> **Mitigasi beban A1:** jika kiosk tertinggal, A4 mengambil layar 7–10 (`metode-bayar`, `bayar-qris`, `bayar-kartu`, `berhasil`) setelah panel resto selesai. Jika A4 tertinggal, A1 mengambil `admin-kiosk` setelah web selesai.

---

## 2. Fase & Milestone

| Fase | Tanggal | Fokus | Milestone |
|---|---|---|---|
| **F0 — Kickoff** | 29–30 Nov | Repo, keputusan desain, `pom.xml`, schema 11 tabel | M0: `mvn compile` jalan, DB terisi |
| **F1 — Fondasi** | 1–6 Des | Model, repository, service inti | M1: model + repo + service checkout jadi |
| **F2 — Kiosk & Web** | 7–12 Des | Kiosk 10 layar, web HP, TV | M2: pesan → bayar → nomor antrean jalan |
| **F3 — Resto & Admin** | 13–15 Des | Panel resto 5 layar, panel admin 4 layar | M3: resto bisa ubah status, admin bisa lihat rekap |
| **F4 — Realtime & Polish** | 16–17 Des | Notifier, SSE, TV live, bug fix | M4: TV + HP update otomatis |
| **F5 — Finalisasi** | 18 Des | Laporan, slide, video, submit | M5: **terkirim di LeADS** |

---

## 3. WBS Rinci

Legenda: `[ ]` belum, `[~]` jalan, `[x]` selesai. **Dep** = harus selesai dulu.

### 3.1 F0 — Kickoff & Setup (Semua)

| ID | Task | Owner | Folder | Est | Dep | Output |
|---|---|---|---|---|---|---|
| 0.1 | Baca `prd` v4, `technical-spec` v4, `database` v4, `ui-design` v4 | Semua | `docs/` | 0.5 | — | Paham scope 5 tampilan |
| 0.2 | Setujui `open-decisions.md` (D-01…D-24) | Semua | `docs/` | 0.5 | 0.1 | Keputusan final |
| 0.3 | Setup JDK 17, Maven, PostgreSQL | A2 | root | 1 | — | Env siap |
| 0.4 | Buat `pom.xml` (dari `setup-dev.md` §5) | A2 | root | 0.5 | 0.3 | `mvn compile` jalan |
| 0.5 | `database/schema.sql` (11 tabel + 2 trigger) | A2 | `database/` | 2 | 0.3 | DB terbentuk |
| 0.6 | `database/seed.sql` (6 resto, 24 menu, 10 tambahan, akun, kiosk) | A2 | `database/` | 1 | 0.5 | DB terisi |
| 0.7 | Review aset Figma → tandai layar yang belum ada | A4 | `docs/resources/figma/` | 0.5 | 0.1 | Daftar gap desain |
| 0.8 | Konvensi git & branch per orang | A1 | root | 0.5 | — | Repo siap |

### 3.2 F1 — Fondasi Backend

| ID | Task | Owner | Folder | Est | Dep | Output |
|---|---|---|---|---|---|---|
| 1.1 | 8 enum (`StatusPesanan`, `StatusBayar`, `StatusPencairan`, `TipePesanan`, `TipeMenu`, `MetodeBayar`, `PeranPengguna`, `SumberPesanan`) | A1 | `model/enums/` | 0.5 | 0.2 | 8 enum |
| 1.2 | `MenuItem` abstract + `Makanan` + `Minuman` + `Tambahan` | A1 | `model/` | 1.5 | 1.1 | Inheritance #1 |
| 1.3 | `Pengguna` abstract + `Admin` + `AkunResto` | A1 | `model/` | 1 | 1.1 | Inheritance #2 |
| 1.4 | `Restoran`, `Kiosk`, `ItemKeranjang` | A1 | `model/` | 1 | 1.2 | Model katalog |
| 1.5 | `GrupPesanan` + `Pesanan` (subtotal, pajak, total, transisi) | A1 | `model/` | 1.5 | 1.4 | Model inti |
| 1.6 | `MetodePembayaran` + `PembayaranQRIS`/`Kartu`/`Kasir` | A1 | `model/` | 1 | 1.2 | Polimorfisme |
| 1.7 | `Pencairan` (komisi 10%) | A1 | `model/` | 0.5 | 1.4 | Model pencairan |
| 1.8 | 4 exception kustom | A3 | `exception/` | 0.5 | — | Exception |
| 1.9 | 9 interface repository | A2 | `repository/` | 1 | 1.5 | Kontrak data |
| 1.10 | Impl JDBC `Restoran` + `MenuItem` + `Tambahan` + `Pengguna` | A2 | `repository/impl/` | 2 | 1.9, 0.5 | Query dasar |
| 1.11 | Impl JDBC `GrupPesanan` + `Pesanan` + `Pembayaran` | A2 | `repository/impl/` | 2.5 | 1.9, 1.5 | Simpan pesanan |
| 1.12 | Impl JDBC `Kiosk` + `Notifikasi` + `Pencairan` | A2 | `repository/impl/` | 1.5 | 1.9 | Sisa query |

### 3.3 F2 — Kiosk, Web HP & TV

| ID | Task | Owner | Folder | Est | Dep | Output |
|---|---|---|---|---|---|---|
| 2.1 | `OrderService`: keranjang multi-resto & `tambahKeKeranjang` | A3 | `service/` | 1.5 | 1.5, 1.8 | Keranjang |
| 2.2 | `OrderService.checkout` (subtotal per resto, pajak 10%, nomor antrean) | A3 | `service/` | 2 | 2.1, 1.10, 1.11 | Checkout |
| 2.3 | `OrderService.ubahStatusPesanan` + transisi + otorisasi | A3 | `service/` | 1 | 2.2 | Ubah status |
| 2.4 | `AuthService` (PBKDF2) | A3 | `service/` | 1.5 | 1.10 | Login |
| 2.5 | `MenuService` + `LaporanService` + `PencairanService` | A3 | `service/` | 1.5 | 2.2 | CRUD & rekap |
| 2.6 | `AppContext` + `AppConfig` + `DatabaseConfig` | A3 | `app/` | 1 | 2.2 | Wiring |
| 2.7 | `api/` `ApiServer` + `Json` + 5 handler | A2 | `api/` | 2.5 | 2.2 | REST jalan |
| 2.8 | `MainApp` + `ScreenManager` + `Sesi` | A4 | `view/` | 1.5 | 0.4 | Navigasi 3 mode |
| 2.9 | `mallfood.css` (design system v4: navy, primary, chip, badge) | A4 | `resources/.../view/` | 2 | 0.7 | Styling |
| 2.10 | Kiosk 1–3: Layar Utama, Tipe Pesanan, Menu & Restoran | A1 | `view/kiosk/` | 3 | 2.8, 2.1 | Kiosk setengah |
| 2.11 | Kiosk 4–6: Detail Menu, Keranjang, Notifikasi Pelanggan | A1 | `view/kiosk/` | 3 | 2.10, 2.2 | Kiosk 3/4 |
| 2.12 | Kiosk 7–10: Metode Bayar, QRIS, Kartu, Pesanan Berhasil | A1 | `view/kiosk/` | 3 | 2.11, 2.2 | Kiosk lengkap |
| 2.13 | Web HP: `index.html` + `app.js` + `style.css` (katalog & checkout) | A1 | `resources/.../mobile/` | 2.5 | 2.7 | Web pesan |
| 2.14 | Web HP: `status.html` (tracking per resto) | A1 | `resources/.../mobile/` | 1.5 | 2.13 | Web tracking |
| 2.15 | Layar TV: `antrean.html` + `antrean.js` | A1 | `resources/.../mobile/` | 1.5 | 2.7 | TV antrean |

### 3.4 F3 — Panel Resto & Admin

| ID | Task | Owner | Folder | Est | Dep | Output |
|---|---|---|---|---|---|---|
| 3.1 | Resto R1 login | A4 | `view/resto/` | 1 | 2.8, 2.4 | Login resto |
| 3.2 | Resto R2 pesanan masuk 3 kolom + realtime | A4 | `view/resto/` | 3 | 3.1, 2.3 | Papan pesanan |
| 3.3 | Resto R3 konfirmasi siap (dialog + efek notifikasi) | A4 | `view/resto/` | 1.5 | 3.2 | Dialog konfirmasi |
| 3.4 | Resto R4 kasir POS (pesanan meja, diskon, kirim, bayar) | A4 | `view/resto/` | 3 | 3.2, 2.2 | POS |
| 3.5 | Resto R5 kelola menu & stok | A4 | `view/resto/` | 2 | 2.5 | CRUD menu |
| 3.6 | Admin A1 login | A4 | `view/admin/` | 0.5 | 2.8, 2.4 | Login admin |
| 3.7 | Admin A2 dashboard (stat card + ringkasan) | A4 | `view/admin/` | 2 | 3.6, 2.5 | Dashboard |
| 3.8 | Admin A3 kelola restoran & unit kiosk | A4 | `view/admin/` | 2.5 | 3.7, 2.5 | CRUD resto/kiosk |
| 3.9 | Admin A4 pencairan dana (komisi 10%) | A4 | `view/admin/` | 2 | 3.7, 2.5 | Pencairan |
| 3.10 | `view/components/` badge status, kartu pesanan, toast | A4 | `view/components/` | 1.5 | 2.9 | Komponen |

### 3.5 F4 — Realtime, Testing & Polish

| ID | Task | Owner | Folder | Est | Dep | Output |
|---|---|---|---|---|---|---|
| 4.1 | Trigger `pg_notify` (`UPDATE OF status`) | A2 | `database/` | 0.5 | 0.5 | Trigger |
| 4.2 | `OrderNotifier` + `NotifikasiListener` | A2 | `realtime/` | 1.5 | 4.1 | Notifier |
| 4.3 | `SseBroadcaster` + `EventHandler` | A2 | `api/` | 1.5 | 4.2, 2.7 | SSE |
| 4.4 | Integrasi notifier → panel resto (refresh kolom) | A4 | `view/resto/` | 1 | 4.2, 3.2 | UI realtime |
| 4.5 | TV auto-refresh + HP fallback polling | A1 | `resources/.../mobile/` | 1 | 4.3, 2.14 | Notif live |
| 4.6 | Simulasi WhatsApp: catat `notifikasi` + tampilkan di HP | A3 | `service/` | 1 | 4.3 | Notif audit |
| 4.7 | Fallback polling desktop (`Timeline` 3s) | A2 | `realtime/` | 0.5 | 4.2 | Fallback |
| 4.8 | Testing 12 skenario + exception | Semua | — | 2 | 3.10 | Bug list |
| 4.9 | Perbaikan bug & polish | Semua | sesuai | 1.5 | 4.8 | Stabil |
| 4.10 | Verifikasi tidak ada SQL/logika di view & handler | A3 | `view/`, `api/` | 0.5 | 4.9 | Bersih |

### 3.6 F5 — Finalisasi

| ID | Task | Owner | Folder | Est | Dep | Output |
|---|---|---|---|---|---|---|
| 5.1 | Tulis laporan (pakai `laporan.md`) | Semua | `docs/` | 2 | 4.9 | Laporan |
| 5.2 | Susun slide (pakai `slide-outline.md`) | Semua | `docs/` | 1 | 5.1 | Slide |
| 5.3 | Rekam video demo 5 tampilan | A4 + A1 | — | 1 | 4.9 | Video |
| 5.4 | Review akhir & submit LeADS | A1 | — | 0.5 | 5.1–5.3 | **Terkirim** |

---

## 4. Total Estimasi

| Anggota | Hari-orang | Fokus |
|---|---|---|
| A1 | ±14 | Model (17 file), kiosk (10 layar), web HP (3), TV (2), video |
| A2 | ±13 | DB (11 tabel), repository (9 interface + impl), realtime, API |
| A3 | ±10 | Exception, service (5), wiring, notifikasi, verifikasi |
| A4 | ±18 | Login, panel resto (5), panel admin (4), CSS, komponen, Figma |
| Semua | ±12 | Kickoff, testing, laporan, slide |

> Beban A4 & A1 paling besar. **Mitigasi:** lihat catatan di bagian 1. **Jangan** menambah fitur di luar `prd.md` §5.1.

---

## 5. Dependency Map

```
0.1 → 0.2 → semua mulai
0.3 → 0.4 → 2.8
0.3 → 0.5 → 0.6 → 4.1
1.1 → 1.2 → 1.4 → 1.5 → 1.9 → 1.10/1.11 → 2.2
1.1 → 1.3 → 1.10 (login)
1.2 → 1.6
1.8 → 2.1
1.5 → 2.1 → 2.2 → 2.3 → 3.2
2.2 → 2.7 → 2.13 → 2.14 → 4.5
2.7 → 2.15
2.7 → 4.3 → 4.5
2.8 → 2.10 → 2.11 → 2.12
2.8 → 3.1 → 3.2 → 3.3/3.4 → 4.4
2.5 → 3.5/3.7/3.8/3.9
4.8 → 4.9 → 5.1 → 5.2 → 5.4
```

**Jalur kritis:** setup DB → model `GrupPesanan`/`Pesanan` → repository → `checkout` → API → kiosk/web → resto → realtime → testing → submit.

---

## 6. Checklist per Folder

### `model/`
- [ ] 2 hierarki inheritance (`MenuItem`, `Pengguna`)
- [ ] `GrupPesanan` → `Pesanan` composition (multi-resto)
- [ ] `MetodePembayaran` interface + **3** implementasi
- [ ] Pajak 10% & komisi 10% sebagai konstanta, bukan angka ajaib
- [ ] Tidak ada import `javax.swing`/`java.sql`/`com.sun.net.httpserver`

### `repository/`
- [ ] 9 interface + 9 impl JDBC
- [ ] Semua query `PreparedStatement`
- [ ] Mapping `ResultSet` → model

### `service/`
- [ ] Validasi stok/jumlah/total/transisi status
- [ ] Otorisasi per resto (`AkunResto` hanya restonya)
- [ ] Nomor antrean unik per hari (lock/sequence)
- [ ] Tidak ada SQL

### `exception/`
- [ ] 4 exception + pesan jelas

### `realtime/`
- [ ] `OrderNotifier` + `NotifikasiListener`
- [ ] Payload minimal (kode, nomor, resto, status)

### `api/`
- [ ] Handler tipis (tanpa logika bisnis)
- [ ] SSE + fallback polling
- [ ] JSON di-escape (anti XSS)

### `view/kiosk/`
- [ ] 10 layar, urutan Langkah 1–5 benar
- [ ] Nomor antrean font 160 px
- [ ] Reset sesi setelah idle
- [ ] Target sentuh ≥ 56 px

### `view/resto/`
- [ ] Login, pesanan 3 kolom, konfirmasi siap, kasir POS, kelola menu
- [ ] Hanya pesanan restonya (lewat service)
- [ ] Realtime refresh kolom

### `view/admin/`
- [ ] Login, dashboard, restoran, kiosk, pencairan
- [ ] Angka dari service, bukan hitung di controller

### `resources/.../mobile/`
- [ ] `index.html`, `status.html`, `antrean.html`, `app.js`, `antrean.js`, `style.css`
- [ ] Tracking per resto (satu kartu per resto)
- [ ] Tanpa `innerHTML` untuk data server

---

## 7. Cut List (jika waktu mepet)

Prioritas **wajib → opsional**:

1. ✅ Model OOP + service + repository (bukti rubrik).
2. ✅ Kiosk Langkah 1–5 (10 layar) + nomor antrean.
3. ✅ Panel resto: login + pesanan masuk + ubah status.
4. ✅ Web HP tracking per resto.
5. ✅ Realtime `LISTEN/NOTIFY` → panel resto.
6. ⚠️ Layar TV → bisa diganti halaman `/antrean` sederhana tanpa animasi.
7. ⚠️ Kasir POS → bisa dipotong, cukup pesanan masuk.
8. ⚠️ Admin pencairan → tampilkan tabel statis dari `LaporanService`.
9. ⚠️ WhatsApp simulasi → cukup catat `notifikasi` + badge di HP.
10. ⚠️ Toggle bahasa ID/EN → lewati.
11. ⚠️ Cetak struk → lewati.

> **Jangan dipotong:** model OOP (2 hierarki), exception, collection, validasi bayar, keranjang multi-resto, nomor antrean, login resto.

---

## 8. Pembagian Nama Anggota

| Kode | Nama | NIM |
|---|---|---|
| A1 | ____________________ | __________ |
| A2 | ____________________ | __________ |
| A3 | ____________________ | __________ |
| A4 | ____________________ | __________ |

---

## 9. Jadwal Harian (ringkas)

| Tanggal | A1 | A2 | A3 | A4 |
|---|---|---|---|---|
| 29 Nov | Baca docs | `pom.xml` | Baca docs | Review Figma |
| 30 Nov | Enum + MenuItem | Schema 11 tabel | Exception | `mallfood.css` |
| 1 Des | Makanan/Minuman/Tambahan | Seed | Tunggu model | `MainApp` + `ScreenManager` |
| 2 Des | Pengguna + Restoran | Interface repo | Tunggu repo | Login resto/admin |
| 3 Des | GrupPesanan + Pesanan | Impl repo (katalog) | `OrderService` keranjang | Panel resto R2 |
| 4 Des | Pembayaran* + Pencairan | Impl repo (pesanan) | `checkout` | Panel resto R3 |
| 5 Des | Review model | Impl repo (sisa) | `AuthService` | Panel resto R4 (POS) |
| 6 Des | Kiosk 1–3 | API dasar | `AppContext` | Panel resto R5 |
| 7 Des | Kiosk 4–6 | API tracking | `MenuService` | Admin A2 |
| 8 Des | Kiosk 7–10 | API antrean | `LaporanService` | Admin A3 |
| 9 Des | Web HP index | Review SQL | `PencairanService` | Admin A4 |
| 10 Des | Web HP status | Realtime trigger | Notifikasi simulasi | Komponen |
| 11 Des | Layar TV | `OrderNotifier` | Testing service | Integrasi realtime |
| 12 Des | Polish kiosk | `SseBroadcaster` | Testing auth | Polish UI |
| 13–15 Des | Bug fix kiosk/web | Bug fix API | Bug fix service | Bug fix resto/admin |
| 16–17 Des | Laporan | Laporan | Laporan | Video |
| 18 Des | Submit | — | — | — |
