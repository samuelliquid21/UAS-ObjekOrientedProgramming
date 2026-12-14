# MallFood — Self-Order Kiosk Multi-Restoran (Food Court, 1 Mall)

Proyek **UAS Pemrograman Berorientasi Objek (PBO)**. Sistem **self-order food court**: pelanggan memesan dari **kiosk** atau **HP**, **satu keranjang boleh berisi menu dari beberapa restoran**, **bayar sekali**, dapat **satu nomor antrean**, lalu **belanja dulu** sampai pesanannya siap diambil di **counter resto** masing-masing.

> **Status:** Dokumen & rancangan lengkap. Kode ditulis oleh tim mengikuti arahan di `docs/`. Dokumen ini **bukan** hasil jadi — ini panduan kerja.

---

## Ringkasan

| Item | Nilai |
|---|---|
| Bentuk | **5 tampilan**: Kiosk (Swing), Panel Resto (Swing), Panel Admin (Swing), Web HP, Layar TV |
| Domain | 1 mall, multi-resto, self-pickup di counter resto |
| Keranjang | **Satu keranjang multi-resto, satu pembayaran** |
| Identitas pelanggan | **Nomor antrean** (`A-024`), tanpa akun |
| Alur | Pilih tipe → pilih resto & menu → keranjang (pajak 10%) → notifikasi → bayar → nomor antrean → belanja → ambil |
| Status per resto | `MENUNGGU_BAYAR` → `BARU` → `DIPROSES` → `SIAP` → `DIAMBIL` (+ `DIBATALKAN`) |
| Metode bayar | `QRIS`, `KARTU`, `KASIR` |
| Database | PostgreSQL, **11 tabel**, realtime `LISTEN/NOTIFY` |
| API web | `com.sun.net.httpserver` bawaan JDK (tanpa dependency) |
| Peran | Pelanggan (tanpa login), Resto (login), Admin (login) |
| Tim | 4 mahasiswa |
| Batas akhir | 18 Desember 2026, 23.59 WIB |

**Tanpa kurir, tanpa delivery.** Semua pesanan diambil sendiri di counter resto.

---

## Alur Pengguna

### Pelanggan

```
Kiosk:  Layar Utama → Tipe pesanan → Menu & Restoran → Keranjang
        → Notifikasi (opsional) → Metode bayar → NOMOR ANTREAN
HP:     Buka halaman MallFood → pesan → bayar → tracking per resto
        ↓
     Belanja dulu di mall
        ↓
     Layar TV + notifikasi: "A-024 siap diambil di counter 2"
        ↓
     Ambil di counter → DIAMBIL
```

### Resto (desktop)

```
Login → Pesanan Masuk (Baru / Diproses / Siap diambil)
      → [Terima] → [Tandai siap] → [Pesanan diambil]
      → Kasir POS untuk pesanan meja
      → Kelola menu & stok
```

### Admin (desktop)

```
Login → Dashboard → Kelola Restoran → Kelola Kiosk → Pencairan Dana
      → pantau semua pesanan (read-only)
```

---

## Struktur Folder

```
uas-pbo/
├── README.md · AGENTS.md · opencode.json · .gitignore · .env.example
├── docs/                       # semua dokumen & arahan
│   └── resources/figma/        # ekspor PNG desain (22 file, 5 kategori)
├── database/                   # schema.sql + seed.sql (ditulis tim)
├── src/main/java/com/mallfood/
│   ├── app/                    # BACKEND: bootstrap, config, wiring
│   ├── model/                  # BACKEND: class OOP murni
│   │   └── enums/              #   8 enum
│   ├── service/                # BACKEND: Order, Auth, Menu, Laporan, Pencairan
│   ├── repository/             # BACKEND: akses database (JDBC) + impl/
│   ├── exception/              # BACKEND: 4 exception kustom
│   ├── realtime/               # BACKEND: placeholder (web memakai polling 3 dtk)
│   ├── api/                    # BACKEND: ApiServer + Json
│   ├── util/                   # BACKEND: AppUrl (URL web dinamis)
│   └── view/                   # FRONTEND Swing: panel 4 tab + theme/UiTheme
├── web/                        # FRONTEND web: HTML/JS + Tailwind (style.css)
├── database/                   # schema.sql + seed.sql
├── lib/                        # flatlaf.jar + postgresql.jar (tidak di-commit)
├── run.sh                      # build + jalankan aplikasi
└── docs/                       # dokumen + aset Figma
```

| Lapisan | Folder | Isi |
|---|---|---|
| **Frontend desktop** | `view/` | Panel Swing + `theme/UiTheme` |
| **Frontend web** | `web/` + `api/` | HTML/JS + Tailwind + handler HTTP |
| **Backend** | `model/`, `service/`, `repository/`, `exception/`, `app/`, `util/` | OOP, bisnis, data |

> Detail tanggung jawab tiap folder ada di README masing-masing folder dan `docs/technical-spec.md`.

---

## Pembagian Tugas (4 orang)

| Anggota | Posisi | Folder tanggung jawab |
|---|---|---|
| **Anggota 1** | Backend — Model & OOP **+ Kiosk** | `model/`, `model/enums/`, `view/KioskPanel.java` |
| **Anggota 2** | Backend — Database, Repository, API, Web | `database/`, `repository/`, `api/`, `web/`, `app/`, `run.sh` |
| **Anggota 3** | Backend — Service, Auth, Exception, Wiring | `service/`, `exception/`, `app/Main.java` |
| **Anggota 4** | **Frontend Desktop (Resto + Admin + Antrean) + Figma** | `view/RestoPanel.java`, `view/AdminPanel.java`, `view/AntreanPanel.java`, `view/theme/`, `docs/resources/figma/` |
| Semua | UI theme, integrasi, laporan, slide, video | `docs/` |

Detail task + estimasi hari + jadwal harian: [`docs/wbs.md`](docs/wbs.md).

---

## Cara Menjalankan (ringkas)

```bash
# 1) Prasyarat: JDK 17+, PostgreSQL (Maven tidak dipakai)
#    Detail: docs/setup-dev.md
#    Siapkan lib/flatlaf.jar dan lib/postgresql.jar

# 2) Setup database
createdb mallfood_db
psql -d mallfood_db -f database/schema.sql
psql -d mallfood_db -f database/seed.sql

# 3) Konfigurasi (opsional; ada default lokal)
export MALLFOOD_DB_URL="jdbc:postgresql://localhost:5432/mallfood_db"
export MALLFOOD_DB_USER="mallfood"
export MALLFOOD_DB_PASSWORD="ganti_password_lokal"

# 4) Build & jalankan
./run.sh
```

**Buka di browser (satu jaringan Wi-Fi):**

```
Katalog web : http://<IP-laptop>:8080/
Web resto   : http://<IP-laptop>:8080/r/R01
Papan TV    : http://<IP-laptop>:8080/antrean/R01
Status      : http://<IP-laptop>:8080/status?nomor=A-001
```

> Desktop tampil sebagai **4 tab**: Kiosk, Panel Resto, Panel Admin, Antrean.

---

## Index Dokumen

| Dokumen | Isi |
|---|---|
| [docs/prd.md](docs/prd.md) | Latar belakang, 5 tampilan, alur, ruang lingkup, kriteria |
| [docs/technical-spec.md](docs/technical-spec.md) | Arsitektur, class diagram, API, realtime, keamanan |
| [docs/database.md](docs/database.md) | Schema lengkap 11 tabel — **deskriptif** |
| [docs/ui-design.md](docs/ui-design.md) | Blueprint Figma + wireframe 22 layar |
| [docs/wbs.md](docs/wbs.md) | WBS, owner, estimasi hari, jadwal harian |
| [docs/deployment.md](docs/deployment.md) | Cara menjalankan & demo 5 tampilan |
| [docs/setup-dev.md](docs/setup-dev.md) | Setup JDK/Swing/PostgreSQL + `run.sh` |
| [docs/git-workflow.md](docs/git-workflow.md) | Alur git pull/push tim |
| [docs/open-decisions.md](docs/open-decisions.md) | Keputusan desain final & terbuka |
| [docs/laporan.md](docs/laporan.md) | Template laporan UAS |
| [docs/slide-outline.md](docs/slide-outline.md) | Slide + skenario video |

---

## Catatan Penting

- **Jangan** menaruh secret (password DB, token) di repo. Hanya `.env.example`.
- **Jangan** menaruh data pribadi asli di seed/dokumen/test.
- **Password wajib di-hash** (PBKDF2), termasuk di seed.
- **Tidak ada logika bisnis di Controller/handler**; semua lewat `service`.
- **Tidak ada SQL di Controller/handler**; semua lewat `repository`.
- **Kelima tampilan memakai service yang sama** — jangan menduplikasi aturan bisnis.
- **Pajak 10% dan komisi 10%** hanya boleh didefinisikan di `AppConfig`, bukan di UI.
