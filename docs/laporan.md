# Template Laporan UAS — MallFood

Kerangka laporan sesuai rubrik UAS PBO. Tim mengisi, bukan menyalin mentah. Target 20–30 halaman (tanpa lampiran kode penuh).

---

## Halaman Judul
- Judul: **MallFood — Sistem Self-Order Food Court Multi-Restoran Berbasis Kiosk, Desktop, dan Web (1 Keranjang, 1 Pembayaran, 1 Nomor Antrean)**
- Mata kuliah, kelas, dosen
- Nama & NIM 4 anggota
- Tanggal

---

## 1. Pendahuluan
- Latar belakang: antre di depan tiap resto, harus bayar berulang kalau pesan dari dua resto, waktu belanja habis untuk menunggu.
- Rumusan masalah.
- Tujuan & manfaat.
- Batasan: tanpa kurir/delivery; 1 grup = 1 nomor antrean; 1 pesanan = 1 resto; ambil di counter resto; web HP (bukan native); pembayaran & WhatsApp disimulasikan.

---

## 2. Landasan Teori (singkat)
- OOP: encapsulation, inheritance, polymorphism, abstraction.
- SOLID ringkas.
- JavaFX (FXML/CSS/Controller), JDBC, PostgreSQL `LISTEN/NOTIFY`.
- HTTP server bawaan JDK + Server-Sent Events.

---

## 3. Analisis Kebutuhan
- Kebutuhan fungsional per modul (rujuk `prd.md` K/M/R/A/T/X).
- Kebutuhan non-fungsional.
- **Aktor: Pelanggan (kiosk & web), Resto, Admin, Layar Antrean (sistem).**
- Use case diagram 4 aktor + 1 sistem.

---

## 4. Perancangan Sistem
### 4.1 Arsitektur multi-platform
- Gambar diagram `technical-spec.md` bagian 2.1.
- Jelaskan: **5 tampilan, 1 service** — bukti SRP & DIP.

### 4.2 Class Diagram
- Tempel class diagram + penjelasan relasi.
- Tekankan **2 hierarki inheritance** (`MenuItem`, `Pengguna`) dan **composition `GrupPesanan → Pesanan → ItemKeranjang`**.
- Jelaskan kenapa `GrupPesanan` dipisah dari `Pesanan`: satu keranjang, banyak resto, satu pembayaran.

### 4.3 ERD & Skema Database
- Tempel ERD + ringkasan **11 tabel** (`database.md`).
- Jelaskan constraint `pengguna.peran ↔ kode_resto`, `UNIQUE (nomor_antrean, tanggal)`, dan `ON DELETE` yang berbeda (CASCADE vs RESTRICT).
- Jelaskan snapshot `harga_satuan` dan `counter`.

### 4.4 Perancangan UI
- Tempel screenshot Figma: kiosk (10), web HP (2), panel resto (4), panel admin (4), TV (1).
- Jelaskan perbedaan pendekatan: sentuh (kiosk), satu kolom (web), padat informasi (desktop), read-only (TV).
- Jelaskan alur **5 langkah** kiosk.

### 4.5 Rancangan Realtime & Notifikasi
- Diagram `pg_notify` → notifier → panel resto + SSE → web HP + TV.
- Jelaskan kenapa notifikasi WhatsApp disimulasikan dan bagaimana dibuktikan (tabel `notifikasi`).

---

## 5. Implementasi
### 5.1 Penerapan OOP (wajib tampilkan kode inti)
- **Encapsulation**: field private + getter/setter tervalidasi.
- **Inheritance #1**: `MenuItem` → `Makanan`/`Minuman`.
- **Inheritance #2**: `Pengguna` → `Admin`/`AkunResto`.
- **Polymorphism**: `hitungHarga()`, `getDeskripsi()`, `prosesBayar()`, `bolehUbahStatus()`.
- **Abstract class**: potongan `MenuItem` & `Pengguna`.
- **Interface**: `MetodePembayaran` (3 implementasi), `NotifikasiListener`.
- **Exception**: `PembayaranKurangException`, `StokHabisException`, `AksesDitolakException`.
- **Collection**: `List<MenuItem>`, `List<Pesanan>`, `Map<StatusPesanan, Set<...>>`.

### 5.2 Penerapan SOLID
- Tabel 5 prinsip + file/class bukti (rujuk `technical-spec.md` bagian 4).
- **Bukti DIP:** satu `OrderService` dipakai kiosk, panel resto, panel admin, web HP, dan TV.

### 5.3 Lapisan
- `repository` (PreparedStatement), `service` (validasi & otorisasi), `view`/`api` (tipis).

### 5.4 Keamanan
- PBKDF2 untuk password, otorisasi lintas resto di service, payload notifikasi minimal, TV hanya data publik.

### 5.5 Realtime & Notifikasi
- Trigger `pg_notify` + `OrderNotifier` + `SseBroadcaster`.
- Screenshot: kiosk buat pesanan → panel resto berubah → TV & HP berubah.

---

## 6. Pengujian

Tabel uji:

| No | Skenario | Tampilan | Input | Harapan | Hasil |
|---|---|---|---|---|---|
| 1 | Tambah menu | Kiosk | qty 1 | masuk keranjang | |
| 2 | Keranjang lintas resto | Kiosk | 2 resto | 1 grup, 2 pesanan | |
| 3 | Pajak 10% | Kiosk | subtotal 65.000 | total 71.500 | |
| 4 | Bayar kurang | Kiosk | nominal < total | `PembayaranKurangException` | |
| 5 | Stok habis | Kiosk | qty > stok | `StokHabisException` | |
| 6 | Checkout | Kiosk | valid | nomor antrean `A-0xx` | |
| 7 | Login resto | Resto | `resto01` | masuk ke R01 saja | |
| 8 | Akses lintas resto | Resto | ubah pesanan R02 | `AksesDitolakException` | |
| 9 | Transisi liar | Resto | BARU → SIAP | ditolak | |
| 10 | Pesanan masuk realtime | Resto | kiosk checkout | muncul tanpa refresh | |
| 11 | TV menampilkan nomor | TV | resto tekan Siap | nomor + counter muncul | |
| 12 | Tracking per resto | Web HP | nomor antrean | 2 kartu, status beda | |
| 13 | Fallback polling | Web HP | SSE diputus | status tetap update | |
| 14 | Pencairan admin | Admin | periode | komisi 10% benar | |
| 15 | Nomor antrean unik | Kiosk | 2 checkout bersamaan | nomor tidak dobel | |

(Ubah sesuai hasil nyata; jangan mengarang "Lulus".)

---

## 7. Kesimpulan & Saran
- Pencapaian terhadap tujuan.
- Kendala (mis. notifikasi WhatsApp disimulasikan, batasan browser).
- Pengembangan lanjutan (QRIS asli, WhatsApp API, aplikasi native, multi-mall).

---

## 8. Lampiran
- Screenshot 5 tampilan.
- Link repo Git.
- Struktur folder.
- Pembagian tugas tiap anggota (`wbs.md` bagian 8).

---

## Checklist sebelum submit
- [ ] Semua rubrik tercakup & dirujuk.
- [ ] Kode di laporan = kode di repo (bukan fiktif).
- [ ] Class diagram memuat 2 hierarki inheritance + composition grup→pesanan.
- [ ] Diagram jelas & terbaca.
- [ ] Nama/NIM benar.
- [ ] PDF final diunggah bersama video & slide.
