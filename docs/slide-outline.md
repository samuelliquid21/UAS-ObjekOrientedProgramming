# Slide & Video Outline — MallFood

Panduan presentasi + skenario rekaman video demo. Durasi target presentasi **12–18 menit**, video **6–9 menit**.

---

## 1. Struktur Slide (16–18 slide)

| # | Slide | Isi | Waktu |
|---|---|---|---|
| 1 | Judul | Nama app, anggota, mata kuliah | 15 dtk |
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
| 12 | Realtime & notifikasi | `pg_notify` → notifier → panel resto + SSE → TV + HP | 1.5 mnt |
| 13 | Demo UI | Screenshot 5 tampilan | 1.5 mnt |
| 14 | Pengujian | Tabel 15 skenario & hasil | 1 mnt |
| 15 | Pembagian tugas | Per anggota & folder | 45 dtk |
| 16 | Kendala & pelajaran | Notifikasi disimulasikan, scope 5 tampilan | 1 mnt |
| 17 | Kesimpulan | Pencapaian & saran | 45 dtk |
| 18 | Penutup | Terima kasih / Q&A | — |

**Tips slide:** sedikit teks, banyak diagram/screenshot; font besar; konsisten dengan palet navy/primary di `ui-design.md`.

---

## 2. Skenario Video Demo (6–9 menit)

Rekam layar penuh, suara narasi. Siapkan dua terminal + satu HP + satu layar TV.

### Bagian A — Pembuka (30 dtk)
- Tampilkan judul: *"MallFood — pesan dari resto mana pun di food court, bayar sekali, belanja dulu, ambil di counter."*
- Sebutkan 5 tampilan yang akan didemokan.

### Bagian B — Kiosk 5 langkah (2.5 mnt)
1. Layar Utama → **[Mulai pesan]**.
2. **Langkah 1**: **Bawa pulang**.
3. **Langkah 2**: Geprek Bu Rina → **Nasi Ayam Geprek** (sedang, +telur) → pindah **Kopi Sore** → **Kopi Susu**.
4. **Langkah 3**: tunjukkan **2 resto dalam 1 keranjang**, subtotal, **pajak 10%**, total.
5. **Langkah 4**: [Lewati] atau isi nomor WhatsApp.
6. **Langkah 5**: **QRIS** → [Saya sudah bayar].
7. Tunjukkan **nomor antrean `A-024`** besar + estimasi per resto.

### Bagian C — Panel resto realtime (1.5 mnt)
8. Buka mode **Resto** → login `muyami_sushi`.
9. Tunjukkan kartu pesanan **muncul otomatis** di kolom **Baru** ("tanpa refresh").
10. **[Terima]** → pindah ke **Diproses**.
11. **[Tandai siap]** → dialog konfirmasi → **Ya**.

### Bagian D — TV + HP (2 mnt)
12. Layar TV: `A-024` muncul di **Siap diambil** + **counter 2**.
13. HP: buka `status.html?nomor=A-024` → kartu Geprek **SIAP**, kartu Kopi **Diproses** (status beda per resto).
14. Tunjukkan bukti notifikasi di tabel `notifikasi`.

### Bagian E — Admin (1 mnt)
15. Mode **Admin** → login.
16. Dashboard: penjualan, pesanan, resto, unit kiosk.
17. **Kelola Restoran** → ubah counter.
18. **Pencairan Dana** → penjualan, komisi 10%, dibayarkan.

### Bagian F — Kode & penutup (1 mnt)
- Singgah ke IDE: `MenuItem` (abstract), `Pengguna` (abstract), `MetodePembayaran` (interface, 3 implementasi), `GrupPesanan` (composition), `OrderService` (satu untuk 5 tampilan), `AksesDitolakException`.
- Tutup dengan ringkasan & link repo.

---

## 3. Checklist Rekaman

- [ ] Resolusi jelas, teks terbaca (kiosk 1920×1080, desktop 1280×800, HP 390×844).
- [ ] Tidak ada notifikasi pribadi di layar.
- [ ] Tidak ada data asli/PII (nomor HP disamarkan).
- [ ] Narasi menjelaskan **setiap** konsep OOP/SOLID saat muncul.
- [ ] Keranjang lintas resto + pajak 10% terbukti.
- [ ] Realtime kiosk → panel resto terbukti.
- [ ] TV + HP tracking terbukti.
- [ ] Durasi ≤ 9 menit.

---

## 4. Checklist Submit (LeADS)

- [ ] Laporan PDF
- [ ] Slide (PPT/PDF)
- [ ] Video demo (link/berkas)
- [ ] Link repo Git
- [ ] Semua nama/NIM benar
- [ ] Terkirim sebelum **18 Des 2026, 23.59 WIB**
