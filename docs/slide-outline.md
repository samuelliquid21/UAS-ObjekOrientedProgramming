# Slide & Video Outline — MallFood

Panduan presentasi dan skenario rekaman video demo. Durasi target presentasi **12–18 menit**, video **6–9 menit**.

---

## 1. Struktur Slide (16–18 slide)

| # | Slide | Isi | Waktu |
|---|---|---|---|
| 1 | Judul | Nama aplikasi, penyusun, mata kuliah | 15 dtk |
| 2 | Latar belakang | Antre di tiap resto, harus bayar berulang | 1 mnt |
| 3 | Solusi | Satu keranjang multi-resto, satu bayar, satu nomor antrean, belanja dulu | 1 mnt |
| 4 | 5 tampilan | Kiosk, Web HP, TV, Panel Resto, Panel Admin | 1 mnt |
| 5 | Alur kiosk 5 langkah | Diagram dari Figma | 1.5 mnt |
| 6 | Arsitektur | 5 tampilan → 1 service → repository → DB | 1.5 mnt |
| 7 | Class diagram | 2 hierarki + composition `GrupPesanan → Pesanan` | 2 mnt |
| 8 | OOP | Potongan kode: abstract, override, interface | 2 mnt |
| 9 | SOLID | Tabel 5 prinsip + bukti multi-tampilan | 1.5 mnt |
| 10 | Database & ERD | 11 tabel, constraint penting | 1 mnt |
| 11 | Keamanan | PBKDF2, otorisasi lintas resto, PreparedStatement, TV tanpa PII | 1 mnt |
| 12 | Realtime & notifikasi | `pg_notify`/polling → panel resto → TV dan HP | 1.5 mnt |
| 13 | Demo UI | Screenshot 5 tampilan | 1.5 mnt |
| 14 | Pengujian | Tabel skenario & hasil | 1 mnt |
| 15 | Struktur kode | Paket `model`, `service`, `repository`, `view`, `api`, `web` | 45 dtk |
| 16 | Kendala & batasan | Notifikasi dan pembayaran disimulasikan, scope 5 tampilan | 1 mnt |
| 17 | Kesimpulan | Pencapaian & saran | 45 dtk |
| 18 | Penutup | Terima kasih / Q&A | — |

**Tips slide:** sedikit teks, banyak diagram/screenshot; font besar; konsisten dengan palet navy/primary di `ui-design.md`.

---

## 2. Skenario Video Demo (6–9 menit)

Rekam layar penuh, suara narasi. Siapkan satu laptop demo, satu HP, dan satu layar TV (atau browser fullscreen).

### Bagian A — Pembuka (30 dtk)
- Tampilkan judul: *"MallFood — pesan dari resto mana pun di food court, bayar sekali, belanja dulu, ambil di counter."*
- Sebutkan 5 tampilan yang akan didemokan.

### Bagian B — Kiosk 5 langkah (2.5 mnt)
1. Tab **Kiosk** → **[Mulai pesan]**.
2. **Langkah 1**: **Bawa Pulang** → **[Lanjut]**.
3. **Langkah 2**: **Muyami Sushi** → **Salmon Nigiri**; pindah ke **Sakura Ramen** → **Shoyu Ramen**.
4. **Langkah 3**: tunjukkan **2 resto dalam 1 keranjang**, subtotal Rp60.000, **pajak 10%** Rp6.000, total Rp66.000.
5. **Langkah 4**: pilih **QRIS** (atau KARTU/KASIR) → **[Bayar sekarang]**.
6. **Langkah 5**: tunjukkan **nomor antrean `A-001`** dan rincian dua pesanan dari dua restoran.

### Bagian C — Panel resto (1.5 mnt)
7. Tab **Panel Resto** → login `muyami_sushi` → **[Masuk ke panel]**.
8. Buka **Pesanan Masuk**; tunjukkan kartu `A-001` muncul otomatis di kolom **Baru** tanpa refresh.
9. Klik **[Terima]** → kartu pindah ke **Diproses**.
10. Klik **[Tandai siap]** → kartu pindah ke **Siap diambil**.

### Bagian D — TV + HP (2 mnt)
11. Tab **Antrean** (pilih Muyami Sushi) atau browser `/antrean/R01`: `A-001` muncul di **Sedang disiapkan**, lalu pindah ke **Siap diambil**.
12. Browser/HP buka `/status?nomor=A-001`: kartu Muyami Sushi **SIAP**, kartu Sakura Ramen masih **BARU/DIPROSES** (status beda per resto).
13. Opsional: tunjukkan bukti notifikasi di tabel `notifikasi`.

### Bagian E — Admin (1 mnt)
14. Tab **Panel Admin** → login `admin_mallfood` → dashboard: jumlah restoran, resto aktif, website aktif, total menu, grafik kategori.
15. Buka **Restoran & Website** → cari resto → klik **Tutup web** / **Buka web** → tunjukkan halaman `/r/R01` berubah.
16. Opsional: halaman **Kiosk**, **Laporan Penjualan**, dan **Pencairan**.

### Bagian F — Selesai & kode (1 mnt)
- Kembali ke **Panel Resto** → **[Pesanan diambil]** → status `DIAMBIL`, nomor hilang dari papan antrean.
- Singgah ke IDE: `MenuItem` (abstract), `Pengguna` (abstract), `MetodePembayaran` (interface, 3 implementasi), `GrupPesanan` (composition), `OrderService` (satu untuk 5 tampilan), `AksesDitolakException`.
- Tutup dengan ringkasan & link repo.

---

## 3. Checklist Rekaman

- [ ] Resolusi jelas, teks terbaca (kiosk 1920×1080, desktop 1280×800, HP 390×844).
- [ ] Tidak ada notifikasi pribadi di layar.
- [ ] Tidak ada data asli/PII (nomor HP disamarkan).
- [ ] Narasi menjelaskan **setiap** konsep OOP/SOLID saat muncul.
- [ ] Keranjang lintas resto + pajak 10% terbukti.
- [ ] Pesanan masuk ke Panel Resto tanpa refresh terbukti.
- [ ] TV + HP tracking terbukti.
- [ ] Durasi ≤ 9 menit.
