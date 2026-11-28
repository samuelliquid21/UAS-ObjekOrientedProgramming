# PRD — MallFood

**Nama Produk:** MallFood (working title)
**Status:** Draft untuk review
**Pemilik:** Tim UAS PBO (4 anggota)
**Mata Kuliah:** Pemrograman Berorientasi Objek
**Batas Akhir:** 18 Desember 2026, 23.59 WIB
**Versi:** 2.0
**Dokumen terkait:** `docs/technical-spec.md`, `docs/database.md`, `docs/ui-design.md`, `docs/wbs.md`

---

## 1. Ringkasan Eksekutif

**One-liner:** Aplikasi **desktop JavaFX** untuk memesan makanan dari **beberapa restoran di dalam 1 mall**, lalu mengambil sendiri pesanan di **Gate 1**.

**Gambaran:** Pelanggan membuka aplikasi, memilih restoran (dengan info lantai), memilih menu (Makanan/Minuman), memasukkan ke keranjang, lalu checkout. Pada checkout pelanggan memilih metode bayar (Tunai/Transfer), membayar, dan mendapatkan kode pesanan. Pesanan diproses restoran lalu ditandai **siap diambil di Gate 1**. Pelanggan memantau status dan menyelesaikan pesanan saat mengambilnya.

Desain dibuat ramping dan jelas: **tanpa kurir, tanpa delivery, tanpa login**. Fokus pada penerapan **OOP + SOLID + JavaFX GUI**.

---

## 2. Latar Belakang & Masalah

Mall sering memiliki banyak restoran di lantai berbeda. Pelanggan butuh satu cara memesan dari resto mana pun tanpa aplikasi berbeda-beda, dan butuh titik ambil yang seragam.

**Masalah yang disimulasikan:**
1. Pelanggan bingung memesan dari banyak resto di mall.
2. Titik ambil tidak seragam.
3. Sulit memantau status pesanan.

**Solusi:** 1 aplikasi, 1 mall, multi-resto, titik ambil seragam **Gate 1**, status pesanan jelas.

**Mengapa penting untuk pembelajaran:** memaksa pemisahan tampilan/logika/data, serta memunculkan inheritance, polymorphism, abstract class, interface, exception, dan collection yang bisa dijelaskan di laporan.

---

## 3. Tujuan

1. Menyediakan alur pemesanan multi-resto yang lengkap dan bisa didemokan.
2. Menerapkan **≥6 class domain** dengan relasi yang tepat.
3. Menerapkan **≥3 prinsip SOLID**.
4. Menyediakan **3 layar JavaFX** yang rapi & konsisten (plus 1 layar Monitor untuk demo realtime).
5. Memisahkan logika bisnis dari controller.
6. Menunjukkan data **realtime** (pesanan/status) untuk demo video.

---

## 4. Persona

### 4.1 Pelanggan (utama)
- Mahasiswa/pengunjung mall yang ingin makan.
- Kebutuhan: lihat resto & menu, pesan, bayar, tahu kapan siap diambil di Gate 1.

### 4.2 Petugas Resto / Monitor Gate (untuk demo realtime)
- Mengawasi pesanan masuk dan mengubah status `DIPROSES → SIAP_GATE_1 → SELESAI`.
- Diwakili **layar Monitor** (bonus), bukan peran login terpisah.

---

## 5. Ruang Lingkup

### 5.1 Wajib (Must Have)

| Fitur | Keterangan |
|---|---|
| Daftar restoran | Menampilkan nama + lantai |
| Lihat menu per resto | Makanan/Minuman + harga + stok |
| Keranjang | Tambah item, ubah jumlah, catatan, hapus |
| Checkout self-pickup | Ringkasan + total + info Gate 1 |
| Pembayaran | Tunai / Transfer (interface `MetodePembayaran`) |
| Validasi | Jumlah > 0, nominal bayar ≥ total, stok cukup |
| Buat pesanan | Status awal `DIPROSES` |
| Status & riwayat | `DIPROSES → SIAP_GATE_1 → SELESAI` |
| Realtime (demo) | Pesanan/status muncul otomatis di layar Monitor |

### 5.2 Opsional (Nice to Have)
- Layar Monitor terpisah (bonus, untuk video).
- Kode pesanan otomatis & tampil jelas.
- Stok berkurang otomatis setelah pesanan dibuat.

### 5.3 Di Luar Ruang Lingkup
- Kurir/delivery.
- Login/peran.
- Aplikasi web/mobile.
- Payment gateway asli.
- GPS/peta.

---

## 6. Alur Pengguna

```mermaid
flowchart TD
    A[Layar 1: Pilih Resto & Menu] --> B[Pilih resto + lantai]
    B --> C[Pilih Makanan/Minuman + jumlah]
    C --> D[Keranjang]
    D --> E[Layar 2: Checkout Gate 1]
    E --> F[Pilih Tunai/Transfer + input nominal]
    F --> G{Valid?}
    G -->|Tidak| F
    G -->|Ya| H[Buat Pesanan: DIPROSES]
    H --> I[Layar 3: Status Gate 1]
    I --> J[SIAP_GATE_1]
    J --> K[Ambil di Gate 1 -> SELESAI]
```

**Aturan inti:** 1 pesanan = **1 restoran**. Jika ingin memesan dari resto lain, buat pesanan baru.

---

## 7. Status Pesanan

```mermaid
stateDiagram-v2
    [*] --> DIPROSES
    DIPROSES --> SIAP_GATE_1: Resto selesai menyiapkan
    SIAP_GATE_1 --> SELESAI: Diambil di Gate 1
    DIPROSES --> DIBATALKAN: Dibatalkan
```

| Status | Arti |
|---|---|
| `DIPROSES` | Pesanan diterima & disiapkan resto |
| `SIAP_GATE_1` | Siap diambil di Gate 1 |
| `SELESAI` | Sudah diambil pelanggan |
| `DIBATALKAN` | Dibatalkan |

---

## 8. Kebutuhan Fungsional (ringkas)

| ID | Kebutuhan |
|---|---|
| F-01 | Aplikasi menampilkan daftar restoran beserta lantai |
| F-02 | Memilih resto menampilkan menu (Makanan/Minuman) |
| F-03 | Pelanggan menambah item & jumlah ke keranjang |
| F-04 | Keranjang menampilkan subtotal & total |
| F-05 | Checkout menampilkan info titik ambil "Gate 1" |
| F-06 | Pelanggan memilih metode bayar & input nominal |
| F-07 | Sistem memvalidasi pembayaran (nominal ≥ total) |
| F-08 | Sistem membuat pesanan dengan status `DIPROSES` |
| F-09 | Stok berkurang saat pesanan dibuat (opsional/idealnya) |
| F-10 | Layar status menampilkan pesanan aktif & riwayat |
| F-11 | Perubahan status tampil tanpa refresh (realtime) |
| F-12 | Error (stok habis, input salah, bayar kurang) ditampilkan ramah |

---

## 9. Kebutuhan Non-Fungsional

| Aspek | Target |
|---|---|
| Arsitektur | Berlapis (view/service/repository), konsisten `AGENTS.md` |
| Keamanan | PreparedStatement, `.env` tidak di-commit, tanpa PII |
| GUI | Rapi & konsisten sesuai `docs/ui-design.md` |
| Realtime | Pesanan/status tampil < 2 detik (LISTEN/NOTIFY atau fallback) |
| Portabilitas | JDK 17+ + JavaFX, jalan Windows/Linux/macOS |
| Data | Seed data fiktif, tanpa PII |

---

## 10. Kriteria Keberhasilan (selaras rubrik UAS)

| Kriteria rubrik | Target proyek |
|---|---|
| 6+ class domain + class diagram | 8 class inti + 2 enum + interface |
| ≥3 SOLID | 5 prinsip dijelaskan + contoh class |
| Encapsulation/Inheritance/Polymorphism | `MenuItem` → `Makanan`/`Minuman` |
| Abstract + interface | `MenuItem` (abstract), `MetodePembayaran` (interface) |
| Exception + Collection | 3 exception kustom + `List` |
| 3 layar GUI | Pilih Resto & Menu, Checkout, Status (+ Monitor) |
| Program jalan tanpa error | sempoa skenario lulus |
| Laporan/slide/video | `laporan.md`, `slide-outline.md`, video demo |

---

## 11. Risiko & Mitigasi

| Risiko | Mitigasi |
|---|---|
| Scope membengkak | Ikuti cut list di `docs/wbs.md` |
| Realtime rewel saat demo | Fallback polling |
| Integrasi terlambat | Kerjakan per lapisan sesuai WBS |
| GUI tidak konsisten | Wajib ikut `docs/ui-design.md` |
