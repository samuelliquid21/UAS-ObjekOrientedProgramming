# Pembagian Tugas 3 Orang — MallFood (UAS PBO)

> **Untuk presentasi besok.** Kode aplikasi sudah jadi; tiga orang ini fokus **bukti, laporan, slide, demo, dan submit**.
> **API, database, dan web dikerjakan Samuel (teman) — di luar pembagian 3 orang ini.** Jangan ubah bagian itu; cukup minta data/URL kalau perlu demo.

## Ringkasan Cepat

| Orang | Bagian kode yang sudah ada | Yang WAJIB disiapkan besok |
|---|---|---|
| **Amel** | `model/` (OOP) + `view/KioskPanel.java` | Class diagram, tabel state/behavior/responsibility, narasi OOP, screenshot Kiosk, latihan demo kiosk |
| **Demas** | `service/` + `exception/` | ERD 11 tabel, narasi SOLID, exception, keamanan, kesimpulan, tabel pengujian, latihan checkout |
| **Reyhan** | `view/RestoPanel.java`, `AdminPanel.java`, `AntreanPanel.java` | Screenshot semua tampilan, QA manual, slide, video, gabung PDF, submit LeADS |
| **Teman (Samuel)** | `database/`, `repository/`, `api/`, `web/`, `app/` | Support data/URL/API saja — tidak masuk pembagian 3 |

> Kondisi data: **20 restoran, 400 menu, 21 akun, 0 transaksi**. Akun demo: `admin/admin123`, `resto01/resto123` … `resto20/resto123`.
> Menjalankan aplikasi: `./run.sh` → 4 tab (Kiosk, Panel Resto, Panel Admin, Antrean) + web `http://localhost:8080`.

---

## 1. Amel — Model & OOP + Kiosk

**Yang sudah selesai (jangan dirombak):**
- 2 hierarki inheritance: `MenuItem → Makanan/Minuman`, `Pengguna → Admin/AkunResto`.
- Abstract class, interface `MetodePembayaran`, composition `GrupPesanan → Pesanan → ItemKeranjang`.
- Kiosk 5 langkah di `view/KioskPanel.java`.

**Bawa/siapkan besok:**
- [ ] **Class diagram** (draw.io/PNG) — minimal 8 class inti + 2 hierarki + composition + relasi service/repository.
- [ ] **Tabel state / behavior / responsibility** (bisa dilampirkan di laporan).
- [ ] **Narasi OOP** untuk laporan: encapsulation, inheritance #1/#2, polymorphism, abstract, interface, exception — pakai potongan kode nyata.
- [ ] **Screenshot Kiosk** (welcome, tipe pesanan, menu, keranjang, bayar, nomor antrean).
- [ ] Latihan demo: pesan 2 menu dari 2 resto → bayar → tunjukkan nomor antrean.

**Bukti file yang disebut saat presentasi:**
`model/MenuItem.java`, `Makanan.java`, `Minuman.java`, `Pengguna.java`, `Admin.java`, `AkunResto.java`, `MetodePembayaran.java`, `PembayaranQRIS/Kartu/Kasir.java`, `GrupPesanan.java`, `Pesanan.java`, `ItemKeranjang.java`, `view/KioskPanel.java`.

**Pertanyaan yang harus bisa dijawab:**
- Kenapa `MenuItem` abstract? Apa beda override `hitungHarga()` dan `getDeskripsi()`?
- Di mana polymorphism terlihat?
- Kenapa pajak dihitung di `GrupPesanan`, bukan di Kiosk?

---

## 2. Demas — Service, Exception, SOLID

**Yang sudah selesai (jangan dirombak):**
- `OrderService.checkout` (keranjang multi-resto, pajak 10%, nomor antrean, transisi status).
- `AuthService` (PBKDF2), `MenuService`, `AdminService`, `TrackingService`.
- 4 exception kustom: `StokHabisException`, `PembayaranKurangException`, `AksesDitolakException`, `InputTidakValidException`.

**Bawa/siapkan besok:**
- [ ] **ERD 11 tabel** (PNG) + screenshot isi database (`restoran`, `menu_item`, `pesanan`).
- [ ] **Narasi SOLID** (5 prinsip) + tabel bukti file/class nyata; tekankan DIP `OrderService` dipakai semua tampilan.
- [ ] **Narasi exception & validasi** transisi status + contoh kode.
- [ ] **Narasi keamanan**: PBKDF2, `PreparedStatement`, otorisasi lintas resto, data publik TV.
- [ ] **Tabel pengujian** (pajak 10%, stok habis, bayar kurang, transisi liar) dengan hasil nyata.
- [ ] **Kesimpulan & saran**.
- [ ] Latihan: jelaskan `OrderService.checkout` langkah demi langkah.

**Bukti file:**
`service/OrderService.java`, `AuthService.java`, `MenuService.java`, `AdminService.java`, `TrackingService.java`, `exception/*.java`, `app/Main.java`, `database/schema.sql`.

**Pertanyaan yang harus bisa dijawab:**
- Kenapa validasi bisnis di service, bukan di UI?
- Bagaimana satu pembayaran bisa mencakup beberapa resto?
- Bagaimana mencegah resto lain mengubah pesanan yang bukan miliknya?

---

## 3. Reyhan — Frontend, Screenshot & Deliverable

**Yang sudah selesai (jangan dirombak):**
- Panel Resto: login, dashboard, kanban 3 kolom, kasir POS, kelola menu, toggle website.
- Panel Admin: login, dashboard, daftar resto, buka/tutup web, tambah resto/akun.
- Panel Antrean: pilih resto, 2 kolom TV, auto-refresh 3 detik.
- Web Tailwind per resto + papan antrean + tracking.

**Bawa/siapkan besok:**
- [ ] **Screenshot final**: Kiosk, Panel Resto (dashboard/kanban/kasir/menu), Panel Admin, Antrean, web desktop, web HP (360px).
- [ ] **QA manual**: login resto/admin, terima → siap → diambil, kasir bayar, tambah/ubah/nonaktif menu, toggle web.
- [ ] **Slide 10–12 slide** (pakai `docs/slide-outline.md`): pembagian 4 orang, alur demo, bukti OOP/SOLID.
- [ ] **Video demo** semua anggota tampil (kiosk → bayar → panel resto → web/TV).
- [ ] **Gabung laporan → PDF** 20–30 halaman (nama/NIM lengkap, tanpa `[ISI]`).
- [ ] **Submit LeADS** (kode + PDF + slide + video) sebelum 18 Des 23.59 WIB.

**Bukti file:**
`view/RestoPanel.java`, `AdminPanel.java`, `AntreanPanel.java`, `view/theme/UiTheme.java`, `web/*.html`, `web/app.js`, `web/antrean.js`, `web/style.css`.

**Pertanyaan yang harus bisa dijawab:**
- Bagaimana alur status pesanan dari Baru → Diproses → Siap → Diambil?
- Bagaimana admin membuka/menutup website resto?
- Kenapa antrean dipisah per resto, bukan digabung?

---

## Timeline Sisa (besok harus selesai)

| Waktu | Amel | Demas | Reyhan |
|---|---|---|---|
| **Hari ini** | Class diagram + tabel OOP | ERD + tabel pengujian | Screenshot + QA |
| **Hari ini malam** | Narasi OOP + latihan | Narasi SOLID/exception/keamanan | Slide + video |
| **Besok pagi** | Finalisasi slide bagian OOP | Finalisasi slide bagian SOLID/DB | Gabung PDF + cek semua file |
| **Sebelum presentasi** | Rehearsal 3–4 menit | Rehearsal 3–4 menit | Rehearsal demo + submit |

**Pembagian durasi presentasi (±12 menit):** Amel 3 menit · Demas 3 menit · Reyhan 4 menit (demo) · tanya-jawab 2 menit.

---

## Aturan Penting

- **Jangan ubah API/DB/web** — itu bagian Samuel (teman). Kalau butuh data contoh atau URL, minta ke Samuel.
- **Jangan ubah kode yang sudah jalan** kecuali menemukan bug; fokus ke bukti & laporan.
- Sebelum demo: `./run.sh` harus jalan, DB bersih (0 transaksi), lalu buat 1 pesanan baru.
- Jangan hapus nomor antrean, pajak 10%, atau aturan 1 grup = 1 pembayaran.
- Semua anggota wajib bisa menjelaskan bagiannya tanpa membaca; nilai individu mengikuti penguasaan.
- File tugas rinci: **`CTA_Tracker_PBO.xlsx`** (sheet “Sisa Kerja (Handoff)” & “Checklist Rubrik”).
