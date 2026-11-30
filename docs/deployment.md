# Deployment & Demo — MallFood

Sistem ini punya **5 tampilan** dalam **satu proses JVM**: JavaFX (kiosk, panel resto, panel admin) + HTTP server (web HP & layar TV). "Deployment" = menyiapkan mesin demo, build, dan menjalankan skenario 5 tampilan, termasuk **demo notifikasi ke HP + layar TV**.

---

## 1. Arti Deployment di Proyek Ini

| Konteks | Aksi |
|---|---|
| Pengembangan | `mvn javafx:run` di laptop masing-masing |
| Demo/penilaian | Build & jalankan di **satu laptop** + **satu database** |
| Web HP | HP membuka `http://<IP-laptop>:8080` lewat Wi-Fi yang sama |
| Layar TV | TV/monitor kedua membuka `http://<IP-laptop>:8080/antrean` |
| Realtime | Semua tampilan terhubung ke **DB yang sama** |

> "Server" = PostgreSQL + HTTP server bawaan aplikasi. Tidak ada deployment web terpisah.

---

## 2. Opsi Database untuk Demo

### Opsi A — PostgreSQL lokal (paling mudah, offline)
- Jalankan PostgreSQL di laptop demo.
- Semua tampilan memakai `DB_HOST=localhost`.
- **Prasyarat:** laptop demo sudah ter-setup (lihat `setup-dev.md`).

### Opsi B — PostgreSQL cloud (Neon / Supabase / Railway)
- Buat instance, salin host/port/db/user/password.
- Set `DB_SSLMODE=require`.
- Cocok bila anggota demo dari laptop berbeda.
- **Jangan** commit kredensial; isi lewat `.env` lokal.

---

## 3. Menjalankan

### 3.1 Dari source (disarankan saat penilaian)
```bash
git pull
mvn -q clean javafx:run
```

Saat aplikasi start, akan muncul:

```
[INFO] Database terhubung
[INFO] HTTP server aktif di http://0.0.0.0:8080
[INFO] Order notifier aktif di channel pesanan_channel
[INFO] JavaFX siap
```

### 3.2 Mode kiosk / resto / admin

Aplikasi membuka **jendela pemilih mode** saat start:

```
┌────────────────────────────────────┐
│  Pilih Mode                        │
│  [ Kiosk ]  [ Resto ]  [ Admin ]   │
└────────────────────────────────────┘
```

Bisa juga lewat argumen:

```bash
mvn -q javafx:run -Djavafx.args="--kiosk"
mvn -q javafx:run -Djavafx.args="--resto"
mvn -q javafx:run -Djavafx.args="--admin"
```

> Untuk demo realtime, jalankan **dua instance** di terminal berbeda: satu `--kiosk`, satu `--resto`. (Satu instance juga boleh, ganti mode lewat menu.)

### 3.3 Build jar (opsional)
```bash
mvn -q clean package
java --module-path "$JAVAFX_LIB" \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/mallfood.jar --kiosk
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
   http://192.168.1.10:8080
   ```
4. Jika tidak bisa dibuka:
   - Cek firewall: izinkan port `8080`.
   - Cek `APP_HOST=0.0.0.0` di `.env` (jangan `127.0.0.1`).
   - Coba dari laptop dulu: `curl http://localhost:8080/api/resto`.

### 4.2 Layar Antrean TV
1. Sambungkan TV/monitor kedua ke laptop (HDMI) atau buka di HP/tablet.
2. Buka browser fullscreen (F11):
   ```
   http://192.168.1.10:8080/antrean
   ```
3. Halaman auto-refresh 3 detik / SSE — tidak perlu disentuh.

> **Catatan notifikasi:** Web Notification di HP hanya muncul jika halaman **masih terbuka** (tab aktif atau di background). Notifikasi WhatsApp **disimulasikan** (dicatat di tabel `notifikasi`). Saat demo, jelaskan hal ini dan tunjukkan layar TV + badge status sebagai bukti utama.

---

## 5. Persiapan Data Demo

- Jalankan `database/schema.sql` + `database/seed.sql`.
- Pastikan ada **6 resto**, menu dengan stok cukup, dan **2 unit kiosk**.
- Akun demo:

| Username | Password | Peran |
|---|---|---|
| `admin` | (lihat seed) | Admin |
| `resto01` | (lihat seed) | Resto R01 |
| `resto02` | (lihat seed) | Resto R02 |

- (Opsional) Reset data pesanan sebelum demo:
  ```sql
  TRUNCATE item_pesanan, pembayaran, notifikasi, pesanan, grup_pesanan CASCADE;
  ```

---

## 6. Skenario Demo (urutan yang disarankan)

### Bagian 1 — Kiosk 5 langkah (3 menit)
1. Buka mode **Kiosk** → Layar Utama (6 resto, [Mulai pesan]).
2. **Langkah 1**: pilih **Bawa pulang**.
3. **Langkah 2**: pilih **Geprek Bu Rina** → tambah **Nasi Ayam Geprek** (level sedang, +telur) → pindah ke **Kopi Sore** → tambah **Kopi Susu**.
4. **Langkah 3**: tunjukkan keranjang **dua resto**, subtotal, **pajak 10%**, total.
5. **Langkah 4**: isi nomor WhatsApp (opsional) atau [Lewati].
6. **Langkah 5**: pilih **QRIS** → [Saya sudah bayar].
7. Tunjukkan **nomor antrean `A-024`** besar + estimasi per resto.

### Bagian 2 — Panel Resto (2 menit)
8. Buka mode **Resto** → login `resto01`.
9. Tunjukkan kartu pesanan **muncul otomatis** di kolom **Baru**.
10. Tekan **Terima** → pindah ke **Diproses**.
11. Tekan **Tandai siap** → dialog konfirmasi menjelaskan efek notifikasi → **Ya**.

### Bagian 3 — TV + HP (2 menit)
12. Tunjukkan **Layar Antrean TV**: `A-024` pindah dari "Sedang disiapkan" ke **"Siap diambil"** + **counter 2**.
13. Di HP, buka `http://<IP>:8080/status.html?nomor=A-024` → kartu Geprek Bu Rina berubah **SIAP**, kartu Kopi Sore masih **Diproses**.
14. Tunjukkan bukti notifikasi di tabel `notifikasi` (kanal WHATSAPP).

### Bagian 4 — Admin (1 menit)
15. Buka mode **Admin** → login.
16. Dashboard: penjualan, pesanan, resto aktif, unit kiosk.
17. Buka **Kelola Restoran** → ubah counter → tunjukkan TV ikut berubah pada pesanan baru.
18. Buka **Pencairan Dana** → tunjukkan penjualan, komisi 10%, dibayarkan.

### Bagian 5 — Selesai (30 detik)
19. Kembali ke panel resto → **Pesanan diambil** → `DIAMBIL`.
20. Tunjukkan nomor hilang dari TV dan masuk rekap admin.

---

## 7. Demo Realtime Multi-Tampilan

**Prasyarat:** semua tampilan memakai DB yang sama.

```
Kiosk/HP checkout ──INSERT──► grup_pesanan + pesanan ──trigger──► pg_notify
                                                                     │
        ┌──────────────────────┬──────────────────────┬──────────────┤
        ▼                      ▼                      ▼              ▼
  Panel Resto (LISTEN)   Web HP tracking         Layar TV      Notifikasi
  Platform.runLater      SSE / polling           auto-refresh   (simulasi)
```

### Jika realtime gagal saat demo
- Cek semua tampilan pakai DB sama (`.env`).
- Cek trigger aktif:
  ```sql
  SELECT tgname FROM pg_trigger WHERE tgname = 'trg_pesanan_notify';
  ```
- Cek koneksi `LISTEN` tidak putus (lihat log `Order notifier aktif`).
- **Fallback** polling 3 detik akan menampilkan perubahan walau notifikasi gagal.

---

## 8. Troubleshooting Demo

| Gejala | Penyebab | Solusi |
|---|---|---|
| HP tidak bisa buka halaman | Beda Wi-Fi / firewall | Samakan jaringan, izinkan port 8080 |
| Halaman terbuka tapi API kosong | `APP_HOST=127.0.0.1` | Set `0.0.0.0` |
| TV tidak menampilkan nomor | Pesanan masih `BARU`/`MENUNGGU_BAYAR` | Resto harus menekan **Terima** dulu |
| Data tidak muncul di tampilan lain | DB berbeda | Samakan `.env` |
| Notifikasi HP tidak muncul | Izin ditolak / tab ditutup | Minta izin saat checkout; jelaskan batasan browser |
| Realtime telat | fallback polling | Normal; sebutkan saat demo |
| `Connection refused` | DB mati/port salah | Start PostgreSQL, cek port |
| SSL error (cloud) | `DB_SSLMODE` salah | Set `require` |
| Login gagal | Password seed belum di-hash | Jalankan ulang `seed.sql` versi terbaru |
| Total tidak sama dengan hitungan manual | Pajak 10% belum dibulatkan | Cek `GrupPesanan.hitungPajak()` |
| Nomor antrean dobel | Dua kiosk checkout bersamaan | Pastikan lock transaksi di `OrderService` |
| Layout berantakan | resolusi beda | Uji 1920×1080 (kiosk), 1280×800 (desktop), 390×844 (mobile) |

---

## 9. Checklist Rilis Demo

- [ ] DB + seed siap & teruji (11 tabel)
- [ ] `.env` di mesin demo benar (tidak di-commit)
- [ ] `mvn clean javafx:run` sukses
- [ ] HTTP server jalan di port 8080
- [ ] HP bisa membuka halaman web
- [ ] TV bisa membuka `/antrean`
- [ ] Skenario bagian 6 dijalankan sekali (dry run)
- [ ] Realtime kiosk → panel resto terbukti
- [ ] TV + HP tracking terbukti (atau fallback polling dijelaskan)
- [ ] Pencairan admin menampilkan komisi 10%
- [ ] Video demo direkam (lihat `slide-outline.md`)
- [ ] Laporan & slide siap
- [ ] Submit LeADS sebelum **18 Des 2026 23.59 WIB**
