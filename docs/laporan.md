# Template Laporan UAS — MallFood

Kerangka laporan sesuai rubrik UAS PBO. Tim mengisi, bukan menyalin mentah. Target 15–25 halaman (tanpa lampiran kode penuh).

---

## Halaman Judul
- Judul: **MallFood — Aplikasi Pemesanan Makanan Multi-Resto (1 Mall, Self-Pickup Gate 1)**
- Mata kuliah, kelas, dosen
- Nama & NIM 4 anggota
- Tanggal

---

## 1. Pendahuluan
- Latar belakang (masalah memesan di banyak resto dalam mall).
- Rumusan masalah.
- Tujuan & manfaat.
- Batasan (tanpa login/kurir/delivery; 1 pesanan = 1 resto).

---

## 2. Landasan Teori (singkat)
- OOP: encapsulation, inheritance, polymorphism, abstraction.
- SOLID ringkas.
- JavaFX (FXML/CSS/Controller), JDBC, PostgreSQL `LISTEN/NOTIFY`.

---

## 3. Analisis Kebutuhan
- Kebutuhan fungsional (rujuk `prd.md` F-01..F-12).
- Kebutuhan non-fungsional.
- Aktor: Pelanggan + Monitor.

---

## 4. Perancangan Sistem
### 4.1 Arsitektur berlapis
- Gambar diagram lapisan (`technical-spec.md` bagian 2).
- Penjelasan tanggung jawab tiap folder.

### 4.2 Class Diagram
- Tempel class diagram + penjelasan relasi (inheritance, composition, aggregation).

### 4.3 ERD & Skema Database
- Tempel ERD + ringkasan tabel (`database.md`).

### 4.4 Perancangan UI
- Tempel screenshot Figma tiap layar.
- Jelaskan alur 3 layar + Monitor.

---

## 5. Implementasi
### 5.1 Penerapan OOP (wajib tampilkan kode inti)
- **Encapsulation**: contoh field private + getter/setter.
- **Inheritance**: `MenuItem` → `Makanan`/`Minuman`.
- **Polymorphism**: override `hitungHarga()`/`getDeskripsi()`/`prosesBayar()`.
- **Abstract class**: potongan `MenuItem`.
- **Interface**: `MetodePembayaran` + implementasi.
- **Exception**: tangkap & tampilkan (`PembayaranKurangException` dll).
- **Collection**: `List<MenuItem>`, `List<ItemKeranjang>`, `List<Pesanan>`.

### 5.2 Penerapan SOLID
- Tabel 5 prinsip + file/class bukti (rujuk `technical-spec.md` bagian 4).

### 5.3 Lapisan
- `repository` (PreparedStatement), `service` (validasi), `view` (controller tanpa logika).

### 5.4 Realtime
- Trigger `pg_notify` + `OrderNotifier` + fallback polling.
- Screenshot dua jendela.

---

## 6. Pengujian
Tabel uji:

| No | Skenario | Input | Harapan | Hasil |
|---|---|---|---|---|
| 1 | Tambah menu | qty 1 | masuk keranjang | Lulus |
| 2 | Bayar kurang | nominal < total | `PembayaranKurangException` | Lulus |
| 3 | Stok habis | qty > stok | `StokHabisException` | Lulus |
| 4 | Checkout | valid | pesanan `DIPROSES` | Lulus |
| 5 | Ubah status | → SIAP_GATE_1 | UI lain refresh | Lulus |
| 6 | Riwayat | selesai | muncul di tabel | Lulus |

(Ubah sesuai hasil nyata; jangan mengarang "Lulus".)

---

## 7. Kesimpulan & Saran
- Pencapaian terhadap tujuan.
- Kendala.
- Pengembangan lanjutan (mis. QRIS, multi-mall).

---

## 8. Lampiran
- Screenshot aplikasi.
- Link repo Git.
- Struktur folder.
- Pembagian tugas tiap anggota (`wbs.md`).

---

## Checklist sebelum submit
- [ ] Semua rubrika tercakup & dirujuk.
- [ ] Kode di laporan = kode di repo (bukan fiktif).
- [ ] Diagram jelas & terbaca.
- [ ] Nama/NIM benar.
- [ ] PDF final diunggah bersama video & slide.
