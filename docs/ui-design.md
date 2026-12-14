# UI Design — MallFood

Panduan desain antarmuka **Food Court** (self-order kiosk multi-restoran).
**Sumber kebenaran visual: file Figma tim.** Dokumen ini merangkumnya + menjadi acuan implementasi.

**Pemilik desain:** Anggota 4 (Frontend + Figma)
**Versi:** 4.0 — mengikuti desain Figma final
**Aset:** `docs/resources/figma/`

> Catatan: Figma memakai **6 restoran** sebagai contoh desain. Data seed aplikasi
> berisi **20 restoran**; tata letak/kartu menyesuaikan jumlah data.

---

## 1. Prinsip Desain

1. **Satu merek, empat perangkat.** Kiosk, Mobile, Panel Resto, Panel Admin memakai palet & komponen yang sama.
2. **Kiosk = sentuh.** Layar 1920×1080 landscape, target sentuh ≥ 56 px, font besar, tanpa hover.
3. **Alur bertahap.** Kiosk selalu menampilkan **"Langkah X dari 5"** agar pelanggan tahu posisinya.
4. **Satu keranjang, banyak resto.** Keranjang dikelompokkan per restoran, dibayar sekali.
5. **Status selalu terlihat.** Nomor antrean + badge status tidak pernah tersembunyi.
6. **Aman dari salah input.** Tombol nonaktif saat tidak valid; error ramah.

---

## 2. Inventaris Layar (sesuai Figma)

### 2.1 Kiosk — 10 layar (`docs/resources/figma/kiosk/`)

| # | File | Layar | Isi |
|---|---|---|---|
| 1 | `01-layar-utama.png` | Layar Utama | Nama food court, "Sentuh untuk memesan", 6 resto, toggle Indonesia/English, [Mulai pesan] |
| 2 | `02-tipe-pesanan.png` | Tipe Pesanan | "Makan di sini" / "Bawa pulang" |
| 3 | `03-menu-restoran.png` | Menu & Restoran | Sidebar 6 resto, kategori, banner promo, grid menu, panel "Pesanan Anda" |
| 4 | `04-detail-menu.png` | Detail Menu | Modal: level pedas, tambahan, qty, [Tambah · Rp …] |
| 5 | `05-keranjang.png` | Keranjang | Item per resto, stepper qty, Ringkasan (subtotal, pajak 10%, total) |
| 6 | `06-notifikasi-pelanggan.png` | Notifikasi Pelanggan | QR untuk scan HP + input nomor WhatsApp |
| 7 | `07-metode-bayar.png` | Metode Bayar | QRIS · Kartu debit/kredit · Bayar di kasir |
| 8 | `08-bayar-qris.png` | Bayar QRIS | QR + instruksi e-wallet/m-banking |
| 9 | `09-bayar-kartu.png` | Bayar Kartu | Instruksi mesin EDC |
| 10 | `10-pesanan-berhasil.png` | Pesanan Berhasil | Nomor antrean `A-024`, estimasi per resto, QR pantau, [Cetak struk] |

### 2.2 Mobile — 2 layar (`docs/resources/figma/mobile/`)

| File | Layar | Isi |
|---|---|---|
| `hp-tracking-pesanan.png` | Tracking Pesanan | Kartu per resto: Diterima → Dimasak → Siap, estimasi, counter ambil |
| `hp-notifikasi.png` | Notifikasi | Notifikasi WhatsApp "pesanan siap" |

### 2.3 Panel Resto — 4 layar (`docs/resources/figma/resto/`)

| File | Layar | Isi |
|---|---|---|
| `pesanan-masuk.png` | Pesanan Masuk | 3 kolom: Baru / Diproses / Siap diambil + aksi Terima · Tandai siap · Pesanan diambil |
| `konfirmasi-siap.png` | Konfirmasi Siap | Dialog konfirmasi + penjelasan efek notifikasi |
| `kasir-pos.png` | Kasir (POS) | Pesanan meja, kategori menu, diskon, [Kirim ke dapur], [Bayar] |
| `kelola-menu.png` | Kelola Menu | CRUD menu + stok + ketersediaan |

### 2.4 Panel Admin — 4 layar (`docs/resources/figma/admin/`)

| File | Layar | Isi |
|---|---|---|
| `dashboard.png` | Dashboard | Ringkasan penjualan, pesanan, resto |
| `restoran.png` | Restoran | Daftar & kelola restoran (counter, jam buka) |
| `kiosk.png` | Kiosk | Status & konfigurasi unit kiosk |
| `pencairan.png` | Pencairan Dana | Penjualan, komisi, dibayarkan, status per periode |

### 2.5 Layar Antrean TV — 1 layar (`docs/resources/figma/tv/`)

| File | Layar | Isi |
|---|---|---|
| `layar-antrean.png` | Layar Antrean | "Sedang disiapkan" (A-022, A-023, A-024, B-007) + "Siap diambil" (nomor + resto + counter) |

> **Varian-2** (`docs/resources/figma/varian-2/`) = versi alternatif dari 10 layar kiosk + dashboard. Simpan sebagai referensi; implementasi mengikuti versi utama.

---

## 3. Design System

### 3.1 Warna

| Token | Nilai | Pemakaian |
|---|---|---|
| `--color-navy` | `#12306B` | Sidebar, latar kiosk, header TV |
| `--color-navy-dark` | `#0C2350` | Hover sidebar |
| `--color-primary` | `#1F5FD0` | Tombol utama, aksen, tab aktif |
| `--color-primary-dark` | `#1747A0` | Hover tombol utama |
| `--color-bg` | `#F1F3F7` | Latar halaman |
| `--color-surface` | `#FFFFFF` | Kartu, panel, modal |
| `--color-border` | `#E2E6ED` | Garis, divider, outline tombol sekunder |
| `--color-text` | `#14171F` | Teks utama |
| `--color-muted` | `#5B6472` | Teks sekunder, keterangan |
| `--color-success` | `#1B7F4B` / bg `#DFF3E6` | "Siap diambil", pembayaran berhasil |
| `--color-warning` | `#B8770E` / bg `#FCEBCB` | "Sedang dimasak", "Diproses" |
| `--color-danger` | `#C0271F` / bg `#FBE0DE` | Error, batal |
| `--color-chip` | `#FDF1DC` | Latar gambar menu (krem) |

### 3.2 Tipografi

Font: **Inter** (fallback `Segoe UI`, `System`).

| Token | Kiosk | Desktop | Mobile | Berat |
|---|---|---|---|---|
| Display | 64 px | 32 px | 28 px | 800 |
| H1 | 40 px | 24 px | 22 px | 700 |
| H2 | 28 px | 18 px | 18 px | 600 |
| Body | 22 px | 14 px | 15 px | 400 |
| Caption | 18 px | 12 px | 13 px | 400 |
| Price | 26 px | 16 px | 16 px | 700 |
| Nomor antrean | 160 px | — | 40 px | 800 |

Harga rata kanan, format `Rp 25.000`.

### 3.3 Spacing & Radius

- Skala: **4 / 8 / 12 / 16 / 24 / 32 / 48** px.
- Radius: kartu `16`, tombol `12`, chip/kategori `999`, modal `20`.
- Shadow kartu: `0 2px 10px rgba(16,23,42,0.06)`.
- Padding layar: kiosk `48`, desktop `32`, mobile `16`.
- Target sentuh kiosk: **≥ 56 px**, tombol utama tinggi **64–72 px**.

### 3.4 Komponen

| Komponen | Gaya | Catatan |
|---|---|---|
| **Button Primary** | bg `primary`, teks putih, radius 12 | [Lanjut], [Bayar], [Mulai pesan] |
| **Button Secondary** | outline `primary`, teks `primary` | [Kembali], [Lewati], [Batal] |
| **Button Danger** | teks `danger` | [Hapus] |
| **Resto Rail** | kolom navy, avatar inisial (GB/MS/BK/KS/ES/MM) | Kiosk & POS |
| **Kategori Chip** | pil, aktif = navy penuh | Populer/Ayam/Nasi/Minuman/Tambahan |
| **Card Menu** | surface, gambar krem, nama + harga | Grid 4 kolom di kiosk |
| **Modal Detail Menu** | surface, radius 20, overlay gelap | Level pedas, tambahan, qty |
| **Ringkasan** | panel kanan, subtotal + pajak + total | Kiosk keranjang |
| **Badge Status** | pil berwarna | lihat 3.5 |
| **Kartu Pesanan** | surface, nomor besar + waktu + item + aksi | Panel resto |
| **Nomor Antrean** | font 160 px, bold | Kiosk hasil & layar TV |
| **Input Nomor** | keypad numerik besar | Kiosk notifikasi |

### 3.5 Warna Badge Status

| Status | Background | Teks |
|---|---|---|
| `BARU` | `#E3F0F7` | `#1F5FD0` |
| `DIPROSES` / "Sedang dimasak" | `#FCEBCB` | `#B8770E` |
| `SIAP` / "Siap diambil" | `#DFF3E6` | `#1B7F4B` |
| `DIAMBIL` | `#EFEFEA` | `#5B6472` |
| `DIBATALKAN` | `#FBE0DE` | `#C0271F` |

---

## 4. Alur Kiosk (5 Langkah)

```
Langkah 1  Tipe Pesanan      Makan di sini / Bawa pulang
Langkah 2  Menu & Restoran   pilih resto → pilih menu → detail → tambah
Langkah 3  Keranjang         periksa item per resto → subtotal + pajak 10%
Langkah 4  Notifikasi         scan QR atau masukkan nomor WhatsApp (opsional)
Langkah 5  Pembayaran        QRIS / Kartu / Bayar di kasir
           ↓
       Pesanan Berhasil      nomor antrean A-024 + estimasi per resto
```

**Aturan navigasi:** setiap langkah punya [Kembali] dan [Lanjut]; [Lanjut] disabled bila langkah belum valid (mis. keranjang kosong). Header selalu menampilkan `[NAMA FOOD COURT]` di kiri dan `Langkah X dari 5 · <konteks>` di kanan.

---

## 5. Wireframe Ringkas (mengacu PNG)

### 5.1 Layar Utama

```
┌──────────────────────────────────────────────────────────────┐
│ [NAMA FOOD COURT]                    ┌────┐┌────┐┌────┐      │
│                                      │ GB ││ MS ││ BK │      │
│  Sentuh untuk                        └────┘└────┘└────┘      │
│  memesan                             ┌────┐┌────┐┌────┐      │
│                                      │ KS ││ ES ││ MM │      │
│  6 restoran, satu keranjang,         └────┘└────┘└────┘      │
│  satu kali bayar                                             │
│                                                              │
│  [ Mulai pesan ]  (Indonesia) (English)                      │
└──────────────────────────────────────────────────────────────┘
```

Latar navy penuh. Tombol utama putih dengan teks navy.

### 5.2 Tipe Pesanan

```
[NAMA FOOD COURT]                       Langkah 1 dari 5

              Makan di sini atau bawa pulang?

   ┌─────────────────────┐   ┌─────────────────────┐
   │        🍳           │   │        🥡           │
   │   Makan di sini     │   │    Bawa pulang      │
   └─────────────────────┘   └─────────────────────┘

[ Kembali ]                                    [ Lanjut ]
```

### 5.3 Menu & Restoran

```
┌────────┬──────────────────────────────────────┬──────────────┐
│ [NAVY] │ Geprek Bu Rina          Buka 10-21  │ Pesanan Anda │
│  GB    │ [Populer][Ayam][Nasi][Minuman]       │ 2 item ·     │
│  MS    │ ┌──────────────────────────────────┐ │ 2 restoran   │
│  BK    │ │ [BANNER PROMO]                   │ │              │
│  KS    │ └──────────────────────────────────┘ │ 1× Nasi Ayam │
│  ES    │ ┌────┐┌────┐┌────┐┌────┐             │    Rp 25.000 │
│  MM    │ │menu││menu││menu││menu│             │ 2× Kopi Susu │
│        │ └────┘└────┘└────┘└────┘             │    Rp 36.000 │
│        │                                      │ ──────────── │
│        │                                      │ Total 61.000 │
│        │                                      │ [Lihat pesanan]│
│        │                                      │ [Batal]      │
└────────┴──────────────────────────────────────┴──────────────┘
```

Panel kanan **selalu terlihat** di langkah 2 — pelanggan tahu isi keranjangnya tanpa pindah layar.

### 5.4 Detail Menu (modal)

```
        ┌─────────────────────────────────────────┐
        │ ┌──────────┐  Nasi Ayam Geprek          │
        │ │  gambar  │  Ayam krispi, sambal…       │
        │ └──────────┘  Rp 25.000                 │
        │                                         │
        │ Level pedas                             │
        │ (Tidak pedas) (Sedang) (Pedas)          │
        │                                         │
        │ Tambahan                                │
        │ (Telur +Rp 4.000) (Keju +Rp 5.000)      │
        │                                         │
        │  [ − ] 1 [ + ]      [ Tambah · Rp 29.000 ]│
        └─────────────────────────────────────────┘
```

### 5.5 Keranjang

```
[NAMA FOOD COURT]                    Langkah 3 dari 5 · Periksa pesanan

┌──────────────────────────────────┐  ┌──────────────────┐
│ Geprek Bu Rina                   │  │ Ringkasan        │
│ Nasi Ayam Geprek, sedang, +telur │  │ Subtotal 65.000  │
│   [ − ] 1 [ + ]      Rp 29.000   │  │ Pajak 10% 6.500  │
├──────────────────────────────────┤  │ ──────────────── │
│ Kopi Sore                        │  │ Total    71.500  │
│ Kopi Susu                        │  └──────────────────┘
│   [ − ] 2 [ + ]      Rp 36.000   │
└──────────────────────────────────┘
Satu pembayaran untuk semua restoran.
Tiap restoran menyiapkan pesanannya sendiri.

[ Tambah menu ]                                  [ Lanjut ]
```

### 5.6 Notifikasi Pelanggan

```
[NAMA FOOD COURT]                    Langkah 4 dari 5

Mau dikabari saat pesanan siap?

┌────────────────────┐  ┌──────────────────────────┐
│      [ QR ]        │  │ Atau kirim lewat WhatsApp│
│                    │  │ +62 812 ____ ____        │
│ Scan dengan        │  │ (1)(2)(3)                │
│ kamera HP          │  │ (4)(5)(6)                │
│                    │  │ (7)(8)(9)                │
│ Pantau status &    │  │ (Hapus)(0)(Spasi)        │
│ notifikasi, tanpa  │  └──────────────────────────┘
│ instal aplikasi.   │
└────────────────────┘

[ Lewati ]                                [ Kirim & lanjut ]
```

**Aturan:** notifikasi **opsional**. Jika dilewati, pelanggan tetap bisa memantau lewat layar antrean TV. Ini harus tertulis di UI agar tidak menyesatkan.

### 5.7 Metode Bayar

```
[NAMA FOOD COURT]                    Langkah 5 dari 5 · Pembayaran

┌──────────────────────────────────────────────────────────────┐
│ Total pembayaran                                Rp 71.500    │
└──────────────────────────────────────────────────────────────┘

Pilih metode

┌──────────────┐  ┌──────────────────┐  ┌──────────────────┐
│ QRIS         │  │ Kartu debit /    │  │ Bayar di kasir   │
│ Scan dengan  │  │ kredit           │  │ Dapat nomor      │
│ e-wallet /   │  │ Gunakan mesin    │  │ bayar, bayar ke  │
│ m-banking    │  │ EDC di samping   │  │ kasir            │
└──────────────┘  └──────────────────┘  └──────────────────┘

[ Kembali ]                                      [ Lanjut ]
```

### 5.8 Pesanan Berhasil

```
[NAMA FOOD COURT]                                        Selesai

              ✓  Pembayaran berhasil          ┌──────────────────────┐
                                              │ Geprek Bu Rina  8 mnt│
              Nomor antrean Anda              │ Kopi Sore       5 mnt│
                                              └──────────────────────┘
                A-024                         ┌──────────────────────┐
                                              │ [QR] Pantau di HP    │
                                              │ Notifikasi WhatsApp  │
                                              │ dikirim ke +62 812…  │
                                              └──────────────────────┘

[ Cetak struk ]                                    [ Selesai ]
```

Nomor antrean `A-024` memakai font **160 px** — harus terbaca dari jauh.

---

## 6. Panel Resto

### 6.1 Navigasi

Sidebar navy: **Dashboard · Pesanan Masuk · Kasir (POS) · Kelola Menu**.
Header sidebar menampilkan `[NAMA FOOD COURT]` + `Panel Restoran: <nama resto>`.

### 6.2 Pesanan Masuk

```
┌──────────┬──────────────────────────────────────────────────────┐
│ [NAVY]   │ Pesanan Masuk                    (1 pesanan baru)    │
│ Panel    │ ┌──────────────────────────────────────────────────┐ │
│ Restoran │ │ Pesanan baru A-025 masuk dari Kiosk 01 [Terima…] │ │
│          │ └──────────────────────────────────────────────────┘ │
│ Dashboard│  Baru (1)      Diproses (2)        Siap diambil (1)  │
│ Pesanan  │ ┌─────────┐   ┌─────────┐          ┌─────────┐        │
│ Kasir    │ │ A-025   │   │ A-023   │          │ A-021   │        │
│ Kelola   │ │ 09.40   │   │ 09.34   │          │ 09.25   │        │
│          │ │ 1× Nasi │   │ 2× Ayam │          │ 2× Ayam │        │
│          │ │ [Terima]│   │[Tandai  │          │[Pesanan │        │
│          │ └─────────┘   │  siap]  │          │ diambil]│        │
└──────────┴───────────────└─────────┘──────────└─────────┘────────┘
```

**Tiga kolom = tiga status per resto:** `BARU` → `DIPROSES` → `SIAP` → `DIAMBIL`.
Kartu menampilkan **cara notifikasi** pelanggan (`WhatsApp +62 812••••` / `Scan QR (HP)` / `Layar antrean saja`) — jadi resto tahu apa yang akan terjadi saat menekan "Tandai siap".

### 6.3 Konfirmasi Siap

Dialog sebelum mengubah status, menjelaskan efeknya:

```
┌────────────────────────────────────────────┐
│ Pesanan A-022 siap diambil?                │
│                                            │
│ Pelanggan dikabari otomatis:               │
│  • Muncul di layar antrean (siap diambil)  │
│  • Tidak ada notifikasi HP (pelanggan      │
│    memilih layar antrean saja)             │
│                                            │
│ [ Batal ]              [ Ya, tandai siap ] │
└────────────────────────────────────────────┘
```

### 6.4 Kasir (POS)

```
┌────────────────────────┬─────────────────────────────────────┐
│ Pesanan baru           │ [Populer][Ayam][Nasi][Minuman]      │
│ Meja 4 · Makan di sini │ ┌────┐┌────┐┌────┐┌────┐            │
│                        │ │menu││menu││menu││menu│            │
│ 1× Nasi Ayam Geprek    │ └────┘└────┘└────┘└────┘            │
│ 2× Es Teh Manis        │                                     │
│ 1× Telur Dadar         │                                     │
│ ────────────────────── │                                     │
│ Pajak 10%     Rp 4.100 │                                     │
│ Total        Rp 45.100 │                                     │
│ [Hapus][Diskon]        │                                     │
│ [Kirim ke dapur][Bayar]│                                     │
└────────────────────────┴─────────────────────────────────────┘
```

### 6.5 Kelola Menu

Tabel menu resto: nama, kategori, harga, stok, tersedia. Form tambah/ubah sebagai modal.

---

## 7. Panel Admin

Sidebar navy: **Dashboard · Restoran · Kiosk · Pencairan**.

| Layar | Isi |
|---|---|
| **Dashboard** | Ringkasan penjualan, jumlah pesanan, resto aktif, unit kiosk |
| **Restoran** | Daftar resto: kode, nama, counter, jam buka, status aktif |
| **Kiosk** | Daftar unit kiosk: ID, lokasi, status online, versi |
| **Pencairan Dana** | Tabel: Restoran · Periode · Penjualan · Komisi · Dibayarkan · Status |

```
Pencairan Dana                              [ Proses semua ]

Restoran       Periode   Penjualan    Komisi      Dibayarkan   Status
Geprek Bu Rina 1–7 Nov   Rp21.400.000 Rp2.140.000 Rp19.260.000 {Terkirim}
Kopi Sore      1–7 Nov   Rp14.200.000 Rp1.420.000 Rp12.780.000 {Diproses}
```

**Komisi platform = 10%** dari penjualan resto. Angka di layar harus berasal dari `LaporanService`, bukan dihitung di controller.

---

## 8. Layar Antrean (TV)

```
┌──────────────────────────────────────────────────────────────┐
│ [NAMA FOOD COURT]                          Status pesanan    │
├──────────────────────────────┬───────────────────────────────┤
│ Sedang disiapkan             │ Siap diambil                  │
│ ┌────────┐┌────────┐        │  A-021  Geprek Bu Rina · ct 2 │
│ │ A-022  ││ A-023  │        │  A-019  Kopi Sore · ct 4      │
│ └────────┘└────────┘        │                               │
│ ┌────────┐┌────────┐        │                               │
│ │ A-024  ││ B-007  │        │                               │
│ └────────┘└────────┘        │                               │
└──────────────────────────────┴───────────────────────────────┘
```

Latar navy, teks putih, nomor sangat besar. **Tanpa interaksi** — hanya menampilkan.

---

## 9. Mobile (HP Pelanggan)

### 9.1 Tracking Pesanan

```
[NAMA FOOD COURT]
Pesanan A-024

┌────────────────────────────────────┐
│ Geprek Bu Rina      [Sedang dimasak]│
│  ✓ Diterima   ✓ Dimasak   ③ Siap   │
│  1× Nasi Ayam Geprek · est. 5 menit│
└────────────────────────────────────┘
┌────────────────────────────────────┐
│ Kopi Sore           [Siap diambil] │
│  ✓ Diterima   ✓ Dimasak   ✓ Siap   │
│  2× Kopi Susu · ambil di counter 4 │
└────────────────────────────────────┘

Anda akan dapat notifikasi saat pesanan siap.
Nomor juga tampil di layar antrean.

[         Lihat bukti pesanan        ]
```

**Satu kartu per resto** — karena tiap resto menyiapkan sendiri. Ini poin desain paling penting: pelanggan melihat bahwa pesanannya bisa siap tidak bersamaan.

### 9.2 Notifikasi

Notifikasi WhatsApp berisi nomor antrean + resto + counter. Jika pelanggan melewati langkah notifikasi, hanya layar TV yang menampilkan.

---

## 10. Pemetaan ke Implementasi

Aplikasi desktop adalah **satu `JFrame` dengan 4 tab** (Java Swing + FlatLaf),
bukan FXML/CSS. Semua gaya memakai token di `view/theme/UiTheme.java`.

### 10.1 Kiosk — `view/KioskPanel.java`

| Layar | Implementasi |
|---|---|
| 1 Layar utama | `buildWelcome()` |
| 2 Tipe pesanan | `buildTipe()` |
| 3 Pilih resto & menu | `buildMenu()` |
| 4 Keranjang | `buildKeranjang()` |
| 5 Pembayaran | `buildBayar()` (QRIS / KARTU / KASIR) |
| 6 Nomor antrean / sukses | `buildSukses()` |

### 10.2 Resto — `view/RestoPanel.java`

| Layar | Implementasi |
|---|---|
| Login | `buildLogin()` |
| Dashboard | `buildDashboard()` |
| Pesanan masuk (kanban) | `buildPesanan()` + `renderKanban()` |
| Kasir (POS) | `buildKasir()` |
| Kelola Menu | `buildMenu()` |
| Toggle website | `buildSidebar()` + `ubahWeb()` |

### 10.3 Admin — `view/AdminPanel.java`

| Layar | Implementasi |
|---|---|
| Login | `buildLogin()` |
| Dashboard | `buildDashboard()` + `BarChart` |
| Restoran & Website | `renderResto()` + `restoRow()` |
| Tambah restoran / akun | `tambahResto()`, `tambahAkun()` |

### 10.4 Papan Antrean — `view/AntreanPanel.java`

- Pilih resto lewat `JComboBox` (per resto, tidak digabung).
- Dua kolom: **Sedang disiapkan** dan **Siap diambil**.
- `javax.swing.Timer` 3 detik memuat ulang antrean.

### 10.5 Web & TV — folder `web/`

| Layar | File |
|---|---|
| Katalog + cek status | `index.html` + `app.js` |
| Menu + antrean per resto | `resto.html` + `app.js` |
| Tracking per pesanan | `status.html` + `app.js` |
| Papan antrean TV per resto | `antrean.html` + `antrean.js` (polling 3 detik) |
| Gaya | `style.css` (Tailwind build) + `tailwind-input.css` |

### 10.6 Komponen bersama

| Elemen | Implementasi |
|---|---|
| Sidebar navy | `UiTheme.RoundedPanel` + nav button |
| Kartu | `UiTheme.RoundedPanel`, `UiTheme.statCard` |
| Kategori chip / badge | `UiTheme.pill(...)` |
| Tombol | `UiTheme.primaryButton`, `softButton`, `dangerButton` |
| Input | `UiTheme.textField(...)` + `PlaceholderField` |
| Nomor antrean | label besar di `KioskPanel` & `AntreanPanel` |
| Grafik | `UiTheme.BarChart` |

---

## 11. Checklist UI

- [x] Aset Figma diekspor ke `docs/resources/figma/` (22 PNG, 5 kategori).
- [x] Design System diterapkan di `UiTheme` (warna, font, radius, shadow).
- [ ] Kiosk 10 layar sesuai urutan Langkah 1–5.
- [ ] Panel resto 4 layar + dialog konfirmasi.
- [ ] Panel admin 4 layar.
- [ ] Mobile tracking per-resto + layar antrean TV.
- [ ] Badge status konsisten (5 status).
- [ ] Tombol disabled saat tidak valid.
- [ ] Error ramah, bukan stack trace.
- [ ] Nomor antrean terbaca dari jauh (kiosk & TV).
- [ ] Target sentuh kiosk ≥ 56 px; kontras teks ≥ 4.5:1.
