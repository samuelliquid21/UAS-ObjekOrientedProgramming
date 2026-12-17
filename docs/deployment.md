# Deployment & Demo — MallFood

Sistem ini punya **5 tampilan** dalam **satu proses JVM**: **Java Swing** (Kiosk, Panel Resto, Panel Admin, tab Antrean) + **HTTP server** (web HP & papan TV). "Deployment" = menyiapkan satu laptop demo + satu database, lalu menjalankan skenario 5 tampilan.

---

## 1. Arti Deployment di Proyek Ini

| Konteks | Aksi |
|---|---|
| Pengembangan | `./run.sh` di laptop masing-masing |
| Demo/penilaian | Build & jalankan di **satu laptop** + **satu database** |
| Web HP | HP membuka `http://<IP-laptop>:8080` lewat Wi-Fi yang sama |
| Papan TV | Monitor/TV kedua membuka `http://<IP-laptop>:8080/antrean/R01` |
| Sinkronisasi | Semua tampilan membaca **DB yang sama**; web & panel memuat ulang tiap ±3 detik |

> "Server" = PostgreSQL + HTTP server bawaan aplikasi. Tidak ada deployment web terpisah.

---

## 2. Opsi Database untuk Demo

### Opsi A — PostgreSQL lokal (paling mudah, offline)
- Jalankan PostgreSQL di laptop demo.
- Semua tampilan memakai URL default `jdbc:postgresql://localhost:5432/mallfood_db`.
- **Prasyarat:** laptop demo sudah ter-setup (lihat `setup-dev.md`).

### Opsi B — PostgreSQL cloud (Neon / Supabase / Railway)
- Buat instance, salin URL JDBC + user/password.
- Set `MALLFOOD_DB_URL`, `MALLFOOD_DB_USER`, `MALLFOOD_DB_PASSWORD`.
- Cocok bila anggota demo dari laptop berbeda.
- **Jangan** commit kredensial.

---

## 3. Menjalankan

### 3.1 Dari source (disarankan saat penilaian)
```bash
git pull
./run.sh
```

Saat aplikasi start, akan muncul **satu jendela Swing dengan 4 tab**: **Kiosk**, **Panel Resto**, **Panel Admin**, **Antrean**. Di terminal/log:

```
Web + API: http://localhost:8080
```

### 3.2 Menjalankan dengan database lain
```bash
export MALLFOOD_DB_URL="jdbc:postgresql://localhost:5432/mallfood_db"
export MALLFOOD_DB_USER="mallfood"
export MALLFOOD_DB_PASSWORD="ganti_password_lokal"
export MALLFOOD_BASE_URL="http://192.168.1.10:8080"   # opsional
./run.sh
```

> Tab desktop dipakai bergantian. Untuk demo realtime, cukup satu instance: pesan di tab **Kiosk**, lalu pindah ke tab **Panel Resto**.

### 3.3 Build kelas saja (tanpa menjalankan)
```bash
CP="lib/flatlaf.jar:lib/postgresql.jar"
find src/main/java -name '*.java' > out/sources.txt
javac --add-modules jdk.httpserver -encoding UTF-8 -cp "$CP" -d out @out/sources.txt
```

---

## 4. Menyambungkan HP & TV

### 4.1 HP pelanggan
1. Pastikan laptop dan HP di **Wi-Fi yang sama**.
2. Cari IP laptop:
   ```bash
   hostname -I              # Linux
   ipconfig getifaddr en0   # macOS
   ipconfig                 # Windows
   ```
3. Buka di browser HP:
   ```
   http://192.168.1.10:8080/
   ```
4. Jika tidak bisa dibuka:
   - Cek firewall: izinkan port `8080`.
   - Coba dari laptop dulu: `curl http://localhost:8080/api/resto`.

### 4.2 Papan TV / Layar Antrean
1. Sambungkan TV/monitor kedua (HDMI) atau buka di tablet.
2. Buka browser fullscreen (F11) ke antrean **per resto**:
   ```
   http://192.168.1.10:8080/antrean/R01
   ```
3. Halaman memuat ulang otomatis tiap 3 detik — tidak perlu disentuh.

> **Catatan:** notifikasi WhatsApp **disimulasikan** (dicatat di tabel `notifikasi`). Bukti utama demo adalah perubahan kartu di papan TV dan halaman status web.

---

## 5. Persiapan Data Demo

- Jalankan `database/schema.sql` + `database/seed.sql`.
- Kondisi seed: **20 restoran**, **400 menu** (20 per resto), **21 akun**, **0 transaksi**.
- Akun demo:

| Username | Password | Peran |
|---|---|---|
| `admin_mallfood` | `mymallfoodappweb123` | Admin |
| `muyami_sushi` … `salad_bar` | `<nama_resto>12345678` | Resto R01 … R20 |

Daftar lengkap kredensial resto ada di [`../AKUN_BARU.md`](../AKUN_BARU.md).

- (Opsional) Reset data pesanan sebelum demo:
  ```sql
  TRUNCATE item_pesanan, pembayaran, notifikasi, pesanan, grup_pesanan CASCADE;
  ```

---

## 6. Skenario Demo (urutan yang disarankan)

### Bagian 1 — Kiosk 5 langkah (3 menit)
1. Tab **Kiosk** → Layar utama → **[Mulai pesan]**.
2. **Langkah 1**: pilih **Bawa Pulang** (atau Makan di Sini).
3. **Langkah 2**: pilih **Muyami Sushi (R01)** → tambah **Salmon Nigiri** / **California Roll**; pindah ke **Sakura Ramen (R02)** → tambah **Shoyu Ramen**.
4. **Langkah 3**: tunjukkan keranjang **dua resto**, subtotal, **pajak 10%**, total.
5. **Langkah 4**: pilih **QRIS** (atau KARTU / KASIR) → bayar.
6. **Langkah 5**: tunjukkan **nomor antrean** besar (mis. `A-001`) + estimasi per resto.

### Bagian 2 — Panel Resto (2 menit)
7. Tab **Panel Resto** → login `muyami_sushi` / `muyami_sushi12345678` (resto **Muyami Sushi**).
8. Tunjukkan pesanan masuk di kolom **Baru** (madre memuat otomatis).
9. Tekan **Terima** → pindah ke **Diproses**; lalu **Tandai siap** → **Siap diambil**.
10. (Opsional) Tunjukkan **Kasir (POS)** dan **Kelola Menu** (tambah/ubah/nonaktifkan).

### Bagian 3 — TV + HP (2 menit)
11. Tab **Antrean** atau browser `http://<IP>:8080/antrean/R01`: nomor pindah dari **Sedang disiapkan** ke **Siap diambil**.
12. Di HP, buka `http://<IP>:8080/status?nomor=A-001` → kartu Muyami Sushi berubah **SIAP**, kartu Sakura Ramen tetap **DIPROSES**.
13. Tunjukkan bukti notifikasi di tabel `notifikasi` (kanal WHATSAPP).

### Bagian 4 — Admin (1 menit)
14. Tab **Panel Admin** → login `admin_mallfood` / `mymallfoodappweb123`.
15. Dashboard: total restoran, resto aktif, website aktif, total menu, grafik menu per kategori.
16. Buka **Restoran & Website** → cari resto → **Buka/Tutup web** atau **Aktifkan/Nonaktifkan** → tunjukkan status web berubah.
17. (Opsional) **Tambah restoran** / **Tambah akun resto**.

### Bagian 5 — Selesai (30 detik)
18. Kembali ke Panel Resto → **Pesanan diambil** → status `DIAMBIL`.
19. Tunjukkan nomor hilang dari papan TV.

---

## 7. Alur Data Multi-Tampilan

```
Kiosk / web ──checkout──► grup_pesanan + pesanan (PostgreSQL)
                                   │
        ┌──────────────────────────┼──────────────────────────┐
        ▼                          ▼                          ▼
  Panel Resto (polling)     Web HP tracking (polling)   Papan TV (polling 3 dtk)
  ubah status               /status?nomor=...            /antrean/{kode}
```

- Tidak ada SSE/websocket; semua tampilan memakai **polling ±3 detik**.
- Panel Resto memuat ulang kanban; web status & papan TV memuat ulang data JSON dari API.

### Jika tampilan tidak ikut berubah
- Pastikan semua tampilan memakai DB yang sama (environment variable).
- Pastikan server masih hidup: `curl http://localhost:8080/api/resto`.
- Tunggu satu siklus polling (≤3 detik); kalau perlu refresh browser.

---

## 8. Troubleshooting Demo

| Gejala | Penyebab | Solusi |
|---|---|---|
| HP tidak bisa buka halaman | Beda Wi-Fi / firewall | Samakan jaringan, izinkan port 8080 |
| Halaman terbuka tapi data kosong | DB berbeda / kosong | Cek env DB & jalankan seed |
| TV tidak menampilkan nomor | Pesanan masih `BARU` | Resto harus menekan **Terima** dulu |
| Data tidak muncul di tampilan lain | DB berbeda | Samakan environment variable |
| Web tanpa style | `web/style.css` hilang/rusak | Build ulang Tailwind (lihat `setup-dev.md` §7) |
| `ClassNotFoundException FlatLaf` | `lib/flatlaf.jar` tidak ada | Jalankan `bash setup-lib.sh` |
| `Connection refused` | DB mati/URL salah | Start PostgreSQL, cek `MALLFOOD_DB_URL` |
| Login gagal | Password seed belum di-hash | Jalankan ulang `seed.sql` terbaru |
| Total beda dengan hitungan manual | Pajak belum dibulatkan | Cek `GrupPesanan.hitungPajak()` |
| Layout berantakan | resolusi beda | Uji 1920×1080 (kiosk), 1360×860 (desktop), 390×844 (mobile) |

---

## 9. Checklist Rilis Demo

- [ ] DB + seed siap (11 tabel, 20 resto, 400 menu)
- [ ] `lib/flatlaf.jar` & `lib/postgresql.jar` tersedia
- [ ] `./run.sh` sukses, jendela 4 tab tampil
- [ ] HTTP server jalan di port 8080
- [ ] HP bisa membuka halaman web & `/r/R01`
- [ ] Papan TV bisa membuka `/antrean/R01`
- [ ] Skenario bagian 6 dijalankan sekali (dry run)
- [ ] Panel Resto menerima & mengubah status pesanan
- [ ] TV + HP tracking terbukti
- [ ] Admin dashboard & toggle web terbukti
- [ ] Video demo direkam (lihat `slide-outline.md`)
- [ ] Laporan & slide siap
- [ ] Submit LeADS sebelum **18 Des 2026 23.59 WIB**
