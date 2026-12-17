# Panduan Tim — MallFood (UAS PBO)

Dokumen ini menggantikan catatan tim yang sebelumnya terpisah-pisah di root.
Isinya: gambaran aplikasi, pembagian tugas, akun, cara setup, struktur folder,
alur kerja Git, dan sisa pekerjaan.

> **Status kode:** selesai dan berjalan (`./run.sh`).
> **Sisa pekerjaan:** diagram, laporan, screenshot, slide, video, PDF, submit.
> **Tracker tim:** tab **CTA** di Google Sheets pada Workspace tim.

---

## 1. Gambaran Aplikasi

MallFood adalah sistem **self-order food court** untuk **1 mall, banyak restoran**.

- Pelanggan memesan di **Kiosk** atau **web HP**.
- **Satu keranjang boleh berisi menu dari beberapa restoran**, **bayar sekali**, dapat **satu nomor antrean**.
- Pelanggan **belanja dulu**, lalu mengambil pesanan di **counter restoran** masing-masing.
- **Tidak ada kurir/delivery.** Pelanggan tidak punya akun; hanya resto dan admin yang login.

**Aturan domain yang tidak boleh diubah:**

- 1 grup pesanan = 1 keranjang = 1 nomor antrean = 1 pembayaran.
- 1 `Pesanan` dalam grup = 1 restoran.
- Pajak **10%** dihitung di tingkat grup (`GrupPesanan`).
- Status per resto: `MENUNGGU_BAYAR → BARU → DIPROSES → SIAP → DIAMBIL` (+ `DIBATALKAN`).
- Metode bayar: `QRIS`, `KARTU`, `KASIR`.

**Tampilan:**

| Tampilan | Teknologi | Lokasi |
|---|---|---|
| Kiosk (5 langkah) | Java Swing + FlatLaf | Tab desktop |
| Panel Resto | Java Swing + FlatLaf | Tab desktop |
| Panel Admin | Java Swing + FlatLaf | Tab desktop |
| Papan Antrean (TV) | Java Swing + web | Tab desktop / `/antrean/{kode}` |
| Web HP (katalog, resto, tracking) | HTML/CSS/JS + Tailwind lokal | `http://<IP>:8080/` |

---

## 2. Tim & Pembagian Tugas

**Tiga orang yang presentasi:** Amel, Demas, Reyhan.
**API, database, repository, dan web:** Samuel (teman) — di luar pembagian tiga orang ini; koordinasi untuk data/URL saat demo.

| Kode | Anggota | Fokus | Folder / file | Deliverable |
|---|---|---|---|---|
| A1 | **Amel** | Model & OOP + Kiosk | `model/`, `model/enums/`, `view/KioskPanel.java` | Class diagram, tabel state/behavior, narasi OOP, screenshot Kiosk |
| A2 | **Demas** | Service, Exception & SOLID | `service/`, `exception/`, wiring `app/Main.java` | ERD, narasi SOLID/exception/keamanan, tabel pengujian |
| A3 | **Reyhan** | GUI Resto/Admin/Antrean + deliverable | `view/RestoPanel.java`, `AdminPanel.java`, `AntreanPanel.java`, `view/theme/UiTheme.java` | Screenshot, QA, slide, video, PDF, submit |
| EXT | **Samuel (teman)** | API, Database, Repository, Web | `database/`, `repository/`, `api/`, `web/`, `app/`, `run.sh` | Support data/URL/API saat demo |

### Branch per orang

| Anggota | Branch |
|---|---|
| Amel | `feat/a1-amel` |
| Demas | `feat/a3-demas` |
| Reyhan | `feat/a4-reyhan` |
| Samuel | `feat/a2-samuel` |

### Sisa pekerjaan

| PIC | Tugas | Target |
|---|---|---|
| Amel | Class diagram, tabel OOP, narasi, screenshot Kiosk, latihan | 15–17 Des |
| Demas | ERD, narasi SOLID/exception/keamanan, tabel uji, kesimpulan, latihan | 15–17 Des |
| Reyhan | Screenshot, QA, slide, video, gabung PDF, submit LeADS | 15–18 Des |
| Tiga orang | Isi identitas, bersihkan `[ISI]`, rehearsal, cek file submit | 15–18 Des |

**Pembagian durasi presentasi:** Amel 3 menit · Demas 3 menit · Reyhan 4 menit + tanya jawab.

### Perbaikan yang diketahui (14 Des)

| Prioritas | Item | PIC |
|---|---|---|
| Tinggi | Web checkout: keranjang, tombol Tambah, `POST /api/pesanan` (API saat ini hanya GET) | Samuel |
| Tinggi | Menu web: aksi tambah, empty state, status website resto tutup | Reyhan |
| Tinggi | Validasi checkout & uji negatif (stok habis, bayar kurang, transisi status liar) | Demas |
| Sedang | CSS responsive 360/768/1366 + screenshot HP | Reyhan |
| Sedang | API: error JSON konsisten + fallback polling 3 detik | Samuel |
| Sedang | Admin: kelola kiosk, pencairan, laporan penjualan (cek scope dulu) | Samuel |
| Sebelum demo | Reset database ke **0 transaksi**; `E2E` membuat data uji | Samuel |
| Dokumen | Class diagram/ERD, isi `[ISI]`, screenshot, slide, video, PDF | Amel, Demas, Reyhan |

Rincian status dan deadline ada di tab **CTA** di Google Sheets pada Workspace tim.

---

## 3. Akun Demo

Password disimpan sebagai **PBKDF2-SHA256** (bukan plaintext).
Database berisi **20 restoran**, **400 menu** (20/resto), **21 akun**, tanpa transaksi dummy.

| Peran | Username | Password |
|---|---|---|
| Admin | `admin_mallfood` | `mymallfoodappweb123` |
| Resto R01–R20 | `muyami_sushi` … `salad_bar` | `<nama_resto>12345678` |

Contoh: `muyami_sushi` = R01 Muyami Sushi (counter 1). Daftar lengkap ada di [`../AKUN_BARU.md`](../AKUN_BARU.md).

---

## 4. Cara Setup & Menjalankan

**Prasyarat:** JDK 17+ dan PostgreSQL. Dependency JAR (`lib/`) diunduh otomatis
oleh `run.sh`; bisa juga manual dengan `bash setup-lib.sh`.

```bash
# 1) clone (butuh akses repo; lihat bagian 8)
git clone https://github.com/samuelliquid21/UAS-ObjekOrientedProgramming.git
cd UAS-ObjekOrientedProgramming

# 2) setup database (sekali saja)
bash database/setup-db.sh

# 3) build + jalankan desktop & web
./run.sh
```

Buka di browser:

| URL | Halaman |
|---|---|
| `http://localhost:8080/` | Katalog resto + cek status |
| `http://localhost:8080/r/R01` | Website satu resto |
| `http://localhost:8080/antrean/R01` | Papan antrean TV per resto |
| `http://localhost:8080/status?nomor=A-001` | Tracking pesanan per resto |

Untuk HP, gunakan IP LAN laptop (bukan `localhost`): `http://<IP-LAPTOP>:8080/`.

**Konfigurasi opsional:** `MALLFOOD_DB_URL`, `MALLFOOD_DB_USER`, `MALLFOOD_DB_PASSWORD`, `MALLFOOD_BASE_URL` (lihat `.env.example`).

**Perintah uji:**

```bash
java --add-modules jdk.httpserver -cp "out:lib/flatlaf.jar:lib/postgresql.jar" com.mallfood.app.SmokeTest
java --add-modules jdk.httpserver -cp "out:lib/flatlaf.jar:lib/postgresql.jar" com.mallfood.app.E2ETest
```

---

## 5. Struktur Folder

```
UAS-ObjekOrientedProgramming/
├── README.md
├── CONTRIBUTING.md
├── AGENTS.md
├── run.sh
├── database/          schema.sql, seed.sql, setup-db.sh
├── docs/              dokumen, laporan, slide, aset
├── src/main/java/com/mallfood/
│   ├── app/           Main, config, SmokeTest, E2ETest
│   ├── model/         class OOP (17) + enums (8)
│   ├── exception/     4 exception kustom
│   ├── repository/    interface + impl JDBC
│   ├── service/       Order, Auth, Menu, Admin, Tracking
│   ├── api/           ApiServer + Json
│   ├── util/          AppUrl
│   └── view/          KioskPanel, RestoPanel, AdminPanel, AntreanPanel + theme/
└── web/               HTML/CSS/JS + Tailwind
```

Desktop dan web memakai **service yang sama**. Jangan menaruh SQL di `view/`/`api/`,
dan jangan menaruh logika bisnis di panel/handler.

---

## 6. Alur Kerja Git

Detail lengkap: [`CONTRIBUTING.md`](../CONTRIBUTING.md).

```bash
git checkout main
git pull origin main
git checkout -b feat/a1-amel

# kerjakan bagian sendiri, lalu:
git add <file-yang-diubah>
git commit -m "feat(model): tambah class diagram"
git push -u origin feat/a1-amel
```

Lalu buka **Pull Request** ke `main`. Jangan push langsung ke `main`.
Satu branch untuk satu orang/tugas; jangan mengubah file milik anggota lain tanpa konfirmasi.

**Checklist harian:**

- [ ] `git pull` versi terbaru
- [ ] `./run.sh` berhasil
- [ ] Uji alur Kiosk → Panel Resto → status web/TV
- [ ] Perbarui status tugas di tab **CTA** pada Workspace tim
- [ ] Catat progress/kesulitan di grup

---

## 7. Troubleshooting

| Gejala | Penyebab | Solusi |
|---|---|---|
| `Connection refused` | PostgreSQL mati | `sudo systemctl start postgresql` |
| `password authentication failed` | user/password DB salah | cek env DB / `database/setup-db.sh` |
| `relation ... does not exist` | database belum di-setup | `bash database/setup-db.sh` |
| `ClassNotFoundException` | JAR belum ada | pastikan `lib/flatlaf.jar` & `lib/postgresql.jar` |
| `Address already in use` (8080) | aplikasi lama masih jalan | tutup proses lama |
| Web tidak bisa dibuka dari HP | alamat memakai `localhost` | pakai `http://<IP-LAPTOP>:8080/` |

---

## 8. Akses Repository

Repository saat ini berada di `github.com/samuelliquid21/UAS-ObjekOrientedProgramming`.
Jika teman tidak bisa clone, minta **akses/collaborator** ke pemilik repo,
atau gunakan repository baru yang bisa diakses seluruh tim.

---

## 9. Dokumen Acuan

- [`README.md`](../README.md) — gambaran umum & quickstart
- [`CONTRIBUTING.md`](../CONTRIBUTING.md) — aturan branch, commit, PR
- [`docs/prd.md`](prd.md) — kebutuhan produk
- [`docs/technical-spec.md`](technical-spec.md) — arsitektur & desain
- [`docs/database.md`](database.md) — skema database
- [`docs/ui-design.md`](ui-design.md) — desain UI
- [`docs/deployment.md`](deployment.md) — deployment & demo
- [`docs/setup-dev.md`](setup-dev.md) — setup environment
- [`docs/git-workflow.md`](git-workflow.md) — alur Git detail
- [`docs/laporan.md`](laporan.md), [`docs/slide-outline.md`](slide-outline.md) — deliverable
- [`docs/open-decisions.md`](open-decisions.md) — keputusan desain
