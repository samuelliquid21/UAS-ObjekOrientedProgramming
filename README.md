# MallFood

**Self-order food court multi-restoran** — satu keranjang lintas resto, satu pembayaran,
satu nomor antrean. Aplikasi self-order food court untuk satu mall dengan banyak restoran.

Pelanggan memesan lewat **kiosk** atau **web**, membayar sekali, lalu mengambil pesanan
di **counter restoran** masing-masing. Tanpa kurir, tanpa akun pelanggan.

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing%20%2B%20FlatLaf-1F5FD0)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Status](https://img.shields.io/badge/status-active-1B7F4B)

## Fitur

- **Desktop 4 tab** (Swing + FlatLaf): Kiosk, Panel Resto, Panel Admin, Papan Antrean.
- **Kiosk 5 langkah**: tipe pesanan → resto & menu → keranjang → bayar → nomor antrean.
- **Keranjang lintas resto** dengan pajak 10% dan satu pembayaran per grup.
- **Panel Resto**: dashboard, kanban pesanan, kasir POS, kelola menu, toggle website resto.
- **Panel Admin**: statistik, kelola restoran/akun, buka-tutup website resto.
- **Web**: katalog, halaman per resto (`/r/{kode}`), tracking, dan papan antrean TV (`/antrean/{kode}`).
- **Database PostgreSQL 11 tabel** dengan seed 20 restoran, 400 menu, dan 21 akun.

## Arsitektur

```
view/ (Swing)  ─┐
                ├─► service ─► repository ─► PostgreSQL
api/ (HTTP)    ─┘        ↑
                       model
```

- Tidak ada SQL di `view/`, `api/`, atau `service/`.
- Tidak ada logika bisnis di panel/handler.
- Lima tampilan memakai `service` yang sama.

Detail: [`docs/technical-spec.md`](docs/technical-spec.md).

## Menjalankan

Prasyarat: **JDK 17+** dan **PostgreSQL**. Dependency JAR diunduh otomatis
oleh `run.sh` (atau jalankan `bash setup-lib.sh`).

```bash
# 1) database (sekali saja)
bash database/setup-db.sh

# 2) build + jalankan desktop & web
./run.sh
```

Web: `http://localhost:8080/` · `http://localhost:8080/r/R01` · `http://localhost:8080/antrean/R01`

Akun demo: `admin_mallfood` / `mymallfoodappweb123` · resto: `<nama_resto>` / `<nama_resto>12345678` (daftar lengkap di [`AKUN_BARU.md`](AKUN_BARU.md)).

Setup lengkap: [`docs/setup-dev.md`](docs/setup-dev.md) · Deployment: [`docs/deployment.md`](docs/deployment.md).

## Struktur

```
├── database/    schema.sql, seed.sql, setup-db.sh
├── docs/        dokumentasi, laporan, slide, aset
├── src/main/java/com/mallfood/
│   ├── app/          bootstrap, config, SmokeTest, E2ETest
│   ├── model/        class domain OOP + enums
│   ├── service/      Order, Auth, Menu, Admin, Tracking
│   ├── repository/   interface + implementasi JDBC
│   ├── api/          ApiServer + Json
│   ├── view/         panel Swing + theme
│   └── util/
└── web/         HTML/CSS/JS + Tailwind lokal
```

## Tim

| Anggota | Fokus |
|---|---|
| **Amel** | Model, OOP, Kiosk |
| **Demas** | Service, Exception, SOLID |
| **Reyhan** | GUI Resto/Admin/Antrean, deliverable |
| **Samuel** | Database, Repository, API, Web |

Panduan kerja, pembagian tugas, akun, dan alur branch: [`docs/team.md`](docs/team.md).
Aturan kontribusi: [`CONTRIBUTING.md`](CONTRIBUTING.md).

## Dokumentasi

| Dokumen | Isi |
|---|---|
| [`docs/README.md`](docs/README.md) | Index dokumentasi |
| [`docs/team.md`](docs/team.md) | Panduan tim & pembagian tugas |
| [`docs/prd.md`](docs/prd.md) | Kebutuhan produk |
| [`docs/technical-spec.md`](docs/technical-spec.md) | Arsitektur & desain teknis |
| [`docs/database.md`](docs/database.md) | Skema database |
| [`docs/ui-design.md`](docs/ui-design.md) | Design system & wireframe |
| [`docs/wbs.md`](docs/wbs.md) | Rencana kerja |
| [`docs/laporan.md`](docs/laporan.md) | Template laporan |

## Catatan Keamanan

- Password di-hash dengan **PBKDF2-HMAC-SHA256**.
- Semua query memakai `PreparedStatement`.
- Jangan commit `.env`, secret produksi, atau data pribadi. Gunakan `.env.example` sebagai template; kredensial demo resmi ada di [`AKUN_BARU.md`](AKUN_BARU.md).
