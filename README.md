# MallFood — Aplikasi Desktop Pemesanan Makanan (1 Mall, Multi-Resto, Self-Pickup Gate 1)

Proyek **UAS Pemrograman Berorientasi Objek (PBO)**. Aplikasi **desktop JavaFX** untuk memesan makanan dari **beberapa restoran di dalam 1 mall**, lalu mengambil pesanan sendiri di **Gate 1**.

> **Status:** Dokumen & rancangan. Kode ditulis oleh tim mengikuti arahan di `docs/`. Dokumen ini **bukan** hasil jadi — ini panduan kerja.

---

## Ringkasan

| Item | Nilai |
|---|---|
| Bentuk aplikasi | Desktop **JavaFX** (FXML + CSS + Controller) |
| Domain | 1 Mall, multi-resto |
| Alur | Pilih resto → menu → keranjang → checkout → bayar → ambil di **Gate 1** |
| 1 pesanan | = **1 restoran** (biar keranjang & status tidak ruwet) |
| Status pesanan | `DIPROSES` → `SIAP_GATE_1` → `SELESAI` |
| Database | PostgreSQL (mendukung realtime `LISTEN/NOTIFY`) |
| Peran | Pelanggan (tanpa login, aplikasi self-service) + layar Monitor untuk demo realtime |
| Tim | 4 mahasiswa |
| Batas akhir | 18 Desember 2026, 23.59 WIB |

**Tanpa kurir, tanpa delivery.** Semua pesanan diambil di Gate 1.

---

## Alur Pengguna

```
Layar 1: Pilih Resto & Menu
   └─ pilih resto (lihat lantai) → pilih Makanan/Minuman + jumlah + catatan → keranjang
Layar 2: Checkout Self-Pickup Gate 1
   └─ ringkasan item + total → pilih Tunai/Transfer → input nominal → validasi → Buat Pesanan
Layar 3: Status Gate 1 & Riwayat
   └─ pesanan aktif: DIPROSES → SIAP_GATE_1 → SELESAI (ambil di Gate 1) + riwayat
```

**Bonus demo realtime:** layar **Monitor Pesanan** (window terpisah) menampilkan pesanan baru/berubah status secara otomatis lewat `LISTEN/NOTIFY`.

---

## Struktur Folder (frontend vs backend)

```
uas-pbo/
├── README.md · AGENTS.md · opencode.json · .gitignore · .env.example
├── docs/                       # semua dokumen & arahan
├── database/                   # panduan database (tanpa SQL siap pakai)
├── src/main/java/com/mallfood/
│   ├── app/                    # BACKEND: bootstrap, config DB, AppContext
│   ├── model/                  # BACKEND: class OOP murni
│   │   └── enums/              #   enum StatusPesanan, TipeMenu, MetodeBayar
│   ├── service/                # BACKEND: OrderService (logika bisnis)
│   ├── repository/             # BACKEND: akses database (JDBC)
│   ├── exception/              # BACKEND: exception kustom
│   ├── realtime/               # BACKEND: OrderNotifier (LISTEN/NOTIFY)
│   └── view/                   # FRONTEND: JavaFX (controller + komponen)
│       └── components/
└── src/main/resources/com/mallfood/view/   # FRONTEND: file .fxml + .css
```

| Lapisan | Folder | Isi |
|---|---|---|
| **Frontend** | `view/` + `resources/.../view/` | FXML, CSS, Controller JavaFX |
| **Backend** | `model/`, `service/`, `repository/`, `realtime/`, `exception/`, `app/` | OOP, bisnis, data, realtime |

> Detail tanggung jawab tiap folder ada di [README tiap folder](src/main/java/com/mallfood) dan `docs/technical-spec.md`.

---

## Pembagian Tugas (4 orang)

| Anggota | Posisi | Folder tanggung jawab |
|---|---|---|
| **Anggota 1** | Backend — Model & OOP | `model/`, `model/enums/` |
| **Anggota 2** | Backend — Database, Repository, Realtime | `repository/`, `realtime/`, `database/`, `app/` (config DB) |
| **Anggota 3** | Backend — Service, Exception, SOLID | `service/`, `exception/`, `app/` (AppContext) |
| **Anggota 4** | **Frontend + Figma** | `view/`, `src/main/resources/.../view/`, `docs/resources/figma/` |
| Semua | Integrasi, laporan, slide, video | `docs/` |

Detail task + estimasi hari + urutan minggu: [`docs/wbs.md`](docs/wbs.md).

---

## Cara Menjalankan (ringkas)

```bash
# 1) Prasyarat: JDK 17+, Maven, JavaFX SDK, PostgreSQL
#    (detail: docs/setup-dev.md)

# 2) Setup database (tabel dibuat tim dari docs/database.md)
createdb mallfood_db
psql -d mallfood_db -f <file-sql-yang-ditulis-tim>

# 3) Konfigurasi
cp .env.example .env
#    isi DB_HOST, DB_NAME, DB_USER, DB_PASSWORD

# 4) Build & jalankan (setelah tim membuat pom.xml dari docs/setup-dev.md)
mvn clean javafx:run
```

> Karena dokumen ini **arahan**, `pom.xml`, file SQL, dan kode Java **dibuat oleh tim** mengikuti dokumen.

---

## Index Dokumen

| Dokumen | Isi |
|---|---|
| [docs/prd.md](docs/prd.md) | Latar belakang, alur, ruang lingkup, kriteria |
| [docs/technical-spec.md](docs/technical-spec.md) | Arsitektur, class, ERD, realtime, keamanan |
| [docs/database.md](docs/database.md) | Schema lengkap (tabel/kolom/relasi) — **deskriptif** |
| [docs/ui-design.md](docs/ui-design.md) | Figma blueprint, wireframe tiap layar, design system |
| [docs/wbs.md](docs/wbs.md) | WBS, owner, estimasi hari, jadwal mingguan |
| [docs/deployment.md](docs/deployment.md) | Cara deploy & demo realtime multi-jendela |
| [docs/setup-dev.md](docs/setup-dev.md) | Setup JDK/JavaFX/PostgreSQL/Maven |
| [docs/git-workflow.md](docs/git-workflow.md) | Alur git pull/push tim |
| [docs/open-decisions.md](docs/open-decisions.md) | Keputusan yang belum final |
| [docs/laporan.md](docs/laporan.md) | Template laporan UAS |
| [docs/slide-outline.md](docs/slide-outline.md) | Slide + skenario video |

---

## Catatan Penting

- **Jangan** menaruh secret (password DB, token) di repo. Hanya `.env.example`.
- **Jangan** menaruh data pribadi asli di seed/dokumen/test.
- **Tidak ada logika bisnis di Controller JavaFX**; semua lewat `service`.
- **Tidak ada SQL di Controller**; semua lewat `repository`.
