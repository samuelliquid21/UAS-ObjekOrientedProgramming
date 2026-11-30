# MallFood — Self-Order Kiosk Multi-Restoran (Food Court, 1 Mall)

Proyek **UAS Pemrograman Berorientasi Objek (PBO)**. Sistem **self-order food court**: pelanggan memesan dari **kiosk** atau **HP**, **satu keranjang boleh berisi menu dari beberapa restoran**, **bayar sekali**, dapat **satu nomor antrean**, lalu **belanja dulu** sampai pesanannya siap diambil di **counter resto** masing-masing.

> **Status:** Dokumen & rancangan lengkap. Kode ditulis oleh tim mengikuti arahan di `docs/`. Dokumen ini **bukan** hasil jadi — ini panduan kerja.

---

## Ringkasan

| Item | Nilai |
|---|---|
| Bentuk | **5 tampilan**: Kiosk (JavaFX), Panel Resto (JavaFX), Panel Admin (JavaFX), Web HP, Layar TV |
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
│   ├── realtime/               # BACKEND: OrderNotifier (LISTEN/NOTIFY)
│   ├── api/                    # BACKEND: HTTP server + handler (web HP & TV)
│   └── view/                   # FRONTEND JavaFX
│       ├── kiosk/              #   10 layar
│       ├── resto/              #   5 layar
│       ├── admin/              #   4 layar
│       └── components/
├── src/main/resources/com/mallfood/
│   ├── view/                   # .fxml + mallfood.css
│   └── mobile/                 # index.html, status.html, antrean.html, app.js, antrean.js, style.css
└── src/test/java/com/mallfood/ # (opsional) unit test JUnit
```

| Lapisan | Folder | Isi |
|---|---|---|
| **Frontend desktop** | `view/` + `resources/.../view/` | FXML, CSS, Controller JavaFX |
| **Frontend web** | `resources/.../mobile/` + `api/` | HTML/JS + handler HTTP |
| **Backend** | `model/`, `service/`, `repository/`, `realtime/`, `exception/`, `app/` | OOP, bisnis, data, realtime |

> Detail tanggung jawab tiap folder ada di README masing-masing folder dan `docs/technical-spec.md`.

---

## Pembagian Tugas (4 orang)

| Anggota | Posisi | Folder tanggung jawab |
|---|---|---|
| **Anggota 1** | Backend — Model & OOP **+ Kiosk + Web HP/TV** | `model/`, `model/enums/`, `view/kiosk/`, `resources/.../mobile/` |
| **Anggota 2** | Backend — Database, Repository, Realtime, API | `database/`, `repository/`, `realtime/`, `api/` |
| **Anggota 3** | Backend — Service, Auth, Exception, Wiring | `service/`, `exception/`, `app/` |
| **Anggota 4** | **Frontend Desktop (Resto + Admin) + CSS + Figma** | `view/resto/`, `view/admin/`, `view/components/`, `resources/.../view/`, `docs/resources/figma/` |
| Semua | Integrasi, laporan, slide, video | `docs/` |

Detail task + estimasi hari + jadwal harian: [`docs/wbs.md`](docs/wbs.md).

---

## Cara Menjalankan (ringkas)

```bash
# 1) Prasyarat: JDK 17+, Maven, PostgreSQL
#    (detail: docs/setup-dev.md)

# 2) Setup database
createdb mallfood_db
psql -d mallfood_db -f database/schema.sql
psql -d mallfood_db -f database/seed.sql

# 3) Konfigurasi
cp .env.example .env
#    isi DB_HOST, DB_NAME, DB_USER, DB_PASSWORD, APP_PORT

# 4) Build & jalankan
mvn clean javafx:run
```

**Buka di browser (satu jaringan Wi-Fi):**

```
Web HP     : http://<IP-laptop>:8080
Layar TV   : http://<IP-laptop>:8080/antrean
```

> Karena dokumen ini **arahan**, `pom.xml`, file SQL, dan kode Java **dibuat oleh tim** mengikuti dokumen.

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
| [docs/setup-dev.md](docs/setup-dev.md) | Setup JDK/JavaFX/PostgreSQL/Maven |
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
