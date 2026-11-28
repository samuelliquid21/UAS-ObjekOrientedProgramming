# Slide & Video Outline — MallFood

Panduan presentasi + skenario rekaman video demo. Durasi target presentasi **10–15 menit**, video **5–8 menit**.

---

## 1. Struktur Slide (12–15 slide)

| # | Slide | Isi | Waktu |
|---|---|---|---|
| 1 | Judul | Nama app, anggota, mata kuliah | 15 dtk |
| 2 | Latar belakang | Masalah memesan multi-resto di mall | 1 mnt |
| 3 | Solusi & scope | 1 mall, multi-resto, self-pickup Gate 1; tanpa kurir | 1 mnt |
| 4 | Alur pengguna | Diagram pilih resto → checkout → status | 1 mnt |
| 5 | Arsitektur | Diagram lapisan view/service/repository/model | 1 mnt |
| 6 | Class diagram | 8 class + interface + enum | 2 mnt |
| 7 | OOP | Inheritance, polymorphism, abstract, interface (potongan kode) | 2 mnt |
| 8 | SOLID | Tabel 5 prinsip + bukti | 1.5 mnt |
| 9 | Database & ERD | 5 tabel + relasi | 1 mnt |
| 10 | Realtime | Diagram LISTEN/NOTIFY + fallback | 1 mnt |
| 11 | Demo UI | Screenshot 3 layar + Monitor | 1.5 mnt |
| 12 | Pengujian | Tabel skenario & hasil | 1 mnt |
| 13 | Pembagian tugas | Per anggota & folder | 45 dtk |
| 14 | Kesimpulan | Pencapaian & saran | 45 dtk |
| 15 | Penutup | Terima kasih / Q&A | — |

**Tips slide:** sedikit teks, banyak diagram/screenshot; font besar; konsisten warna dengan `ui-design.md`.

---

## 2. Skenario Video Demo (5–8 menit)

Rekam layar penuh (1280×800), suara narasi.

### Bagian A — Pembuka (30 dtk)
- Tampilkan judul & jelaskan singkat: "MallFood, pesan dari resto mana pun di mall, ambil di Gate 1."

### Bagian B — Alur Pesan (2–3 mnt)
1. Tampilkan **Layar 1**: daftar resto + lantai.
2. Klik resto → menu muncul (sebut nama & harga).
3. Tambah 2 item → total keranjang berubah.
4. Klik **Checkout** → tunjukkan **Gate 1**.

### Bagian C — Pembayaran (1–2 mnt)
5. Pilih **Tunai**, isi nominal **kurang** → tampilkan error.
6. Isi nominal cukup → **Buat Pesanan** → status `DIPROSES`.

### Bagian D — Realtime (1–2 mnt)
7. Buka **jendela Monitor**.
8. Ubah status → `SIAP_GATE_1`.
9. Tunjukkan jendela lain berubah **otomatis**.
10. Selesaikan → `SELESAI` di riwayat.

### Bagian E — Kode & Penutup (1 mnt)
- Singgah singkat ke IDE: tunjukkan `MenuItem` (abstract), `MetodePembayaran` (interface), `OrderService`, exception.
- Tutup dengan ringkasan & link repo.

---

## 3. Checklist Rekaman

- [ ] Resolusi jelas, teks terbaca.
- [ ] Tidak ada notifikasi pribadi di layar.
- [ ] Tidak ada data asli/PII.
- [ ] Narasi menjelaskan **setiap** konsep OOP/SOLID saat muncul.
- [ ] Realtime terbukti di video.
- [ ] Durasi ≤ 8 menit.

---

## 4. Checklist Submit (LeADS)

- [ ] Laporan PDF
- [ ] Slide (PPT/PDF)
- [ ] Video demo (link/berkas)
- [ ] Link repo Git
- [ ] Semua nama/NIM benar
- [ ] Terkirim sebelum **18 Des 2026, 23.59 WIB**
