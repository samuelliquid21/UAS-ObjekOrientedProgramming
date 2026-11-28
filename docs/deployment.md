# Deployment & Demo — MallFood

Aplikasi **desktop**, jadi "deployment" = menyiapkan mesin demo + build + skenario menjalankan, termasuk **demo realtime dua jendela**.

---

## 1. Arti Deployment di Proyek Ini

| Konteks | Aksi |
|---|---|
| Pengembangan | `mvn javafx:run` di laptop masing-masing |
| Demo/penilaian | Build & jalankan di satu laptop + **satu database bersama** |
| Realtime | Semua jendela aplikasi terhubung ke **DB yang sama** |

> Tidak ada server web. "Server" = PostgreSQL.

---

## 2. Opsi Database untuk Demo

### Opsi A — PostgreSQL lokal (paling mudah, offline)
- Jalankan PostgreSQL di laptop demo.
- Semua jendela memakai `DB_HOST=localhost`.
- **Prasyarat:** laptop demo sudah ter-setup (lihat `setup-dev.md`).

### Opsi B — PostgreSQL cloud (Neon / Supabase / Railway)
- Buat instance, salin host/port/db/user/password.
- Set `DB_SSLMODE=require`.
- Cocok bila anggota demo dari laptop berbeda.
- **Jangan** commit kredensial; isi lewat `.env` lokal.

---

## 3. Build untuk Demo

### 3.1 Jalankan dari source (disarankan saat penilaian)
```bash
git pull
mvn -q clean javafx:run
```
Kelebihan: mudah diubah; cocok bila dosen minta lihat kode.

### 3.2 Build jar (opsional)
```bash
mvn -q clean package
```
Jalankan dengan module-path JavaFX:
```bash
java --module-path "$JAVAFX_LIB" \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/mallfood.jar
```
> Butuh JavaFX SDK di mesin demo. Jika gagal, kembali ke `javafx:run`.

---

## 4. Persiapan Data Demo

- Jalankan `database/schema.sql` + `database/seed.sql` (dibuat tim).
- Pastikan ada **≥3 resto** dan menu dengan stok cukup.
- (Opsional) Reset data pesanan sebelum demo agar riwayat bersih.

---

## 5. Skenario Demo (urutan)

1. **Buka aplikasi** → tampil Layar 1 (Pilih Resto & Menu).
2. Pilih resto (sebutkan lantainya) → menu muncul.
3. Tambah 2–3 item ke keranjang → total update.
4. **Checkout** → tunjukkan titik ambil **Gate 1**.
5. Pilih **Tunai**, isi nominal **kurang** → tunjukkan error validasi.
6. Isi nominal cukup → **Buat Pesanan** → status `DIPROSES`.
7. **Demo realtime:** buka **jendela Monitor** (atau jendela Status kedua).
8. Ubah status pesanan (via Monitor/Status) `DIPROSES → SIAP_GATE_1`.
9. Tunjukkan jendela lain **berubah otomatis** tanpa refresh.
10. `SIAP_GATE_1 → SELESAI` (diambil di Gate 1) → tampil di riwayat.
11. Tunjukkan **stok berkurang** (opsional).

---

## 6. Demo Realtime Dua Jendela

**Prasyarat:** kedua jendela memakai DB yang sama.

### Langkah
```bash
# Terminal 1
mvn -q javafx:run
# Terminal 2 (jendela kedua) — jika didukung argumen
mvn -q javafx:run -Djavafx.args="--monitor"
```
> Jika aplikasi belum mendukung argumen, buka **layar Monitor** sebagai jendela terpisah dari dalam aplikasi (tombol "Buka Monitor").

### Cara kerja
```
Jendela A buat pesanan ──INSERT──► DB ──trigger──► pg_notify
                                                     │
Jendela B (LISTEN) ◄─────────────────────────────────┘
   └─ Platform.runLater → refresh tabel
```

### Jika realtime gagal saat demo
- Cek semua jendela pakai DB sama.
- Cek trigger `pg_notify` aktif: `SELECT * FROM pg_trigger WHERE tgname='trg_pesanan_notify';`
- Cek koneksi `LISTEN` tidak putus.
- **Fallback polling** (Timeline 2 detik) akan menampilkan perubahan walau notifikasi gagal.

---

## 7. Troubleshooting Demo

| Gejala | Penyebab | Solusi |
|---|---|---|
| Data tidak muncul di jendela lain | DB berbeda | Samakan `.env` |
| Realtime telat | polling fallback | Normal; sebutkan saat demo |
| `Connection refused` | DB mati/port salah | Start PostgreSQL, cek port |
| SSL error (cloud) | `DB_SSLMODE` salah | Set `require` |
| Layout berantakan | resolusi beda | Pakai layout manager, uji 1280×800 |

---

## 8. Checklist Rilis Demo

- [ ] DB + seed siap & teruji
- [ ] `.env` di mesin demo benar (tidak di-commit)
- [ ] `mvn clean javafx:run` sukses
- [ ] Skenario bagian 5 dijalankan sekali (dry run)
- [ ] Realtime dua jendela terbukti
- [ ] Video demo direkam (lihat `slide-outline.md`)
- [ ] Laporan & slide siap
- [ ] Submit LeADS sebelum **18 Des 2026 23.59 WIB**
