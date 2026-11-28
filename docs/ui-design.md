# UI Design — MallFood

Panduan desain antarmuka. **Wajib diikuti** agar semua layar konsisten dan siap dipamerkan.

**Pemilik desain:** Anggota 4 (Frontend + Figma).
**Sumber kebenaran visual:** file Figma tim (lihat bagian 2). Dokumen ini merangkum *blueprint*-nya supaya bisa dikerjakan tanpa buka Figma terus-menerus.

---

## 1. Prinsip Desain

1. **Simpel & fokus** — pelanggan hanya perlu: pilih resto → pilih menu → bayar → ambil di Gate 1.
2. **Konsisten** — semua layar memakai palet, font, spacing, dan komponen yang sama.
3. **Jelas statusnya** — status pesanan & titik ambil selalu kelihatan.
4. **Aman dari salah input** — pesan error ramah, tombol nonaktif saat tidak valid.
5. **Mudah dipahami dosen saat demo** — alur linier, label bahasa Indonesia.

---

## 2. Alur Figma (untuk Anggota 4)

### 2.1 Struktur file Figma
```
MallFood UI
├── 📄 Cover
├── 🎨 Design System        (color, typography, spacing, komponen)
├── 🖥️ 01 Pilih Resto & Menu
├── 🖥️ 02 Checkout Gate 1
├── 🖥️ 03 Status Gate 1
├── 🖥️ 04 Monitor Pesanan   (bonus)
└── 🧩 Komponen             (button, card, badge, input, table)
```

### 2.2 Aturan kerja di Figma
- Ukuran frame desktop: **1280 × 800** (resolusi target demo).
- Nama frame mengikuti nomor layar: `01 - Pilih Resto & Menu`.
- Semua warna & font diambil dari **Design System**, jangan hardcode per frame.
- Buat tiap komponen sebagai **Component** (button, card, badge), pakai **Variants** untuk state (`default`, `hover`, `disabled`, `error`).
- Ekspor gambar hasil akhir ke `docs/resources/figma/` (PNG) untuk lampiran laporan.
- Beri **handoff note** di tiap frame: nama FXML + `fx:id` yang dipakai.

### 2.3 Deliverable Figma
- [ ] Design System (warna, font, spacing, komponen)
- [ ] 4 frame layar (3 utama + monitor)
- [ ] State penting: kosong, error, sukses
- [ ] Export PNG ke `docs/resources/figma/`

---

## 3. Design System

### 3.1 Warna

| Token | Nilai | Pemakaian |
|---|---|---|
| `--color-primary` | `#E85D04` (oranye) | Tombol utama, aksen |
| `--color-primary-dark` | `#C24A00` | Hover tombol utama |
| `--color-secondary` | `#1D3557` (navy) | Header, teks judul |
| `--color-bg` | `#F7F7F5` | Latar halaman |
| `--color-surface` | `#FFFFFF` | Kartu, panel |
| `--color-border` | `#E3E3DE` | Garis/divider |
| `--color-text` | `#1E1E1E` | Teks utama |
| `--color-text-muted` | `#6B6B66` | Teks sekunder |
| `--color-success` | `#2A9D8F` | Status `SELESAI`/sukses |
| `--color-warning` | `#F4A261` | Status `SIAP_GATE_1` |
| `--color-info` | `#457B9D` | Status `DIPROSES` |
| `--color-danger` | `#D62828` | Error/`DIBATALKAN` |

### 3.2 Tipografi

| Token | Ukuran | Berat | Pemakaian |
|---|---|---|---|
| Display | 28px | 700 | Judul layar |
| H1 | 22px | 700 | Judul section |
| H2 | 18px | 600 | Subjudul/kartu |
| Body | 14px | 400 | Teks umum |
| Caption | 12px | 400 | Keterangan |
| Price | 16px | 700 | Harga |

Font: **Inter** (fallback `Segoe UI`, `System`). Angka harga rata kanan.

### 3.3 Spacing & Radius

- Skala spacing: **4 / 8 / 12 / 16 / 24 / 32** px.
- Radius: kartu `12px`, tombol `8px`, badge `999px` (pil).
- Shadow kartu: `0 2px 8px rgba(0,0,0,0.08)`.
- Padding kartu: `16px`; padding layar: `24px`.

### 3.4 Komponen

| Komponen | Gaya | Catatan |
|---|---|---|
| **Button Primary** | bg `primary`, teks putih, radius 8 | Aksi utama (Buat Pesanan) |
| **Button Secondary** | outline `primary` | Aksi sekunder (Kembali) |
| **Button Danger** | bg `danger` | Hapus/batal |
| **Card Resto** | surface + shadow, judul + lantai | Bisa diklik |
| **Card Menu** | surface, nama + deskripsi + harga + stok | Tombol + |
| **Badge Status** | pil berwarna sesuai status | lihat 3.5 |
| **Input** | border `border`, radius 8, fokus `primary` | Label di atas |
| **Table Riwayat** | header `secondary`, baris zebra | Kolom: kode, resto, total, status |
| **Empty State** | ikon + teks muted | Saat keranjang/riwayat kosong |

### 3.5 Warna Badge Status

| Status | Background | Teks |
|---|---|---|
| `DIPROSES` | `#E3F0F7` | `#457B9D` |
| `SIAP_GATE_1` | `#FCEBDC` | `#C24A00` |
| `SELESAI` | `#DFF3EF` | `#2A9D8F` |
| `DIBATALKAN` | `#FBE0E0` | `#D62828` |

---

## 4. Wireframe Layar

Legend: `[ ]` tombol/field, `{ }` badge, `(#)` teks.

### 4.1 Layar 1 — Pilih Resto & Menu

```
┌──────────────────────────────────────────────────────────────┐
│ MallFood            (Pesan · Ambil di Gate 1)     [Keranjang 3]│
├───────────────────────┬──────────────────────────────────────┤
│ RESTORAN              │  MENU — {Resto Ayam Bakar}  (Lantai 2) │
│ ┌───────────────────┐ │  ┌─────────────────┐ ┌───────────────┐ │
│ │ R01 Ayam Bakar    │ │  │ Ayam Bakar      │ │ Es Teh        │ │
│ │ Lantai 2          │ │  │ Pedas 3 · Porsi │ │ Dingin · Besar│ │
│ │ (dipilih ✓)       │ │  │ Rp 25.000       │ │ Rp 5.000      │ │
│ ├───────────────────┤ │  │ stok 12  [ + ]  │ │ stok 20 [ + ] │ │
│ │ R02 Mie Ayam      │ │  └─────────────────┘ └───────────────┘ │
│ │ Lantai 1          │ │  ┌─────────────────┐                   │
│ ├───────────────────┤ │  │ Nasi Goreng     │   ...             │
│ │ R03 Kopi Senja    │ │  │ Pedas 0 · Porsi │                   │
│ │ Lantai 3          │ │  │ Rp 20.000       │                   │
│ ├───────────────────┤ │  │ stok 8   [ + ]  │                   │
│ │ R04 Bakso Urat    │ │  └─────────────────┘                   │
│ │ Lantai 4          │ │                                       │
│ └───────────────────┘ │                                       │
├───────────────────────┴──────────────────────────────────────┤
│                       Total keranjang: Rp 30.000  [ Checkout ]│
└──────────────────────────────────────────────────────────────┘
```

**Interaksi:** klik card resto → menu berganti; klik `+` → item masuk keranjang & total update (via service); tombol **Checkout** pindah ke layar 2.

### 4.2 Layar 2 — Checkout Gate 1

```
┌──────────────────────────────────────────────────────────────┐
│ MallFood — Checkout                              [ ← Kembali ]│
├──────────────────────────────────────────────────────────────┤
│  Pesanan untuk: {Ayam Bakar · Lantai 2}                       │
│  Titik ambil: (#) Gate 1                                      │
│                                                              │
│  RINGKASAN                                                    │
│  ┌────────────────────────────────────────────────────────┐  │
│  │ Ayam Bakar        x2   Rp 50.000                       │  │
│  │ Es Teh            x1   Rp  5.000                       │  │
│  │ ────────────────────────────────────                   │  │
│  │ TOTAL                  Rp 55.000                       │  │
│  └────────────────────────────────────────────────────────┘  │
│                                                              │
│  METODE BAYAR     (•) Tunai     ( ) Transfer                  │
│  NOMINAL          [ Rp 100.000            ]                   │
│  KEMBALIAN        Rp 45.000                                   │
│  { } error/info area (mis. "Nominal kurang dari total")       │
│                                  [ Buat Pesanan ]             │
└──────────────────────────────────────────────────────────────┘
```

**Validasi visual:** tombol **Buat Pesanan** disabled bila nominal < total atau keranjang kosong. Error tampil di area pesan berwarna `danger`.

### 4.3 Layar 3 — Status Gate 1 & Riwayat

```
┌──────────────────────────────────────────────────────────────┐
│ MallFood — Status                                 [ Pesan Lagi]│
├──────────────────────────────────────────────────────────────┤
│  PESANAN AKTIF                                                │
│  ┌────────────────────────────────────────────────────────┐  │
│  │ MF-20261218-0001   {SIAP_GATE_1}                       │  │
│  │ Ayam Bakar · Gate 1 · Total Rp 55.000                  │  │
│  │                                                        │  │
│  │  (✓) DIPROSES ──── (✓) SIAP_GATE_1 ──── ( ) SELESAI    │  │
│  │                                                        │  │
│  │                                  [ Selesai / Ambil ]    │  │
│  └────────────────────────────────────────────────────────┘  │
│                                                              │
│  RIWAYAT                                                      │
│  ┌──────────┬──────────────┬──────────┬────────────┐         │
│  │ Kode     │ Resto        │ Total    │ Status     │         │
│  ├──────────┼──────────────┼──────────┼────────────┤         │
│  │ MF-...01 │ Ayam Bakar   │ 55.000   │ SELESAI    │         │
│  │ MF-...02 │ Kopi Senja   │ 18.000   │ SELESAI    │         │
│  └──────────┴──────────────┴──────────┴────────────┘         │
└──────────────────────────────────────────────────────────────┘
```

**Realtime:** card pesanan aktif & tabel riwayat refresh otomatis saat status berubah (tanpa tombol refresh).

### 4.4 Layar 4 — Monitor Pesanan (bonus demo)

```
┌──────────────────────────────────────────────────────────────┐
│ MONITOR PESANAN — Gate 1                   (●) Live           │
├───────────┬──────────────┬──────────┬────────────────────────┤
│ Kode      │ Resto        │ Total    │ Status                 │
├───────────┼──────────────┼──────────┼────────────────────────┤
│ MF-...01  │ Ayam Bakar   │ 55.000   │ {DIPROSES}             │
│ MF-...02  │ Kopi Senja   │ 18.000   │ {SIAP_GATE_1}          │
│ MF-...03  │ Bakso Urat   │ 40.000   │ {SELESAI}              │
└───────────┴──────────────┴──────────┴────────────────────────┘
```

Baris baru/berubah status muncul otomatis (indikator `Live` hijau).

---

## 5. State Penting

| Layar | Kosong | Error | Sukses |
|---|---|---|---|
| Pilih Menu | "Belum ada menu" | "Stok habis" saat `+` | Toast "Ditambahkan" |
| Checkout | "Keranjang kosong" + tombol disabled | "Nominal kurang dari total" | Pindah ke Status |
| Status | "Belum ada pesanan" | "Gagal memuat riwayat" | Badge berubah otomatis |

---

## 6. Pemetaan ke JavaFX

| Elemen desain | FXML | CSS class |
|---|---|---|
| Header | `HBox` | `.app-header` |
| Card resto | `VBox` | `.card-resto`, `.card-resto:selected` |
| Card menu | `VBox` | `.card-menu` |
| Tombol utama | `Button` | `.button-primary` |
| Tombol sekunder | `Button` | `.button-secondary` |
| Badge status | `Label` | `.badge`, `.badge-diproses`, `.badge-siap`, `.badge-selesai`, `.badge-batal` |
| Input | `TextField` | `.input`, `.input:error` |
| Tabel | `TableView` | `.table-riwayat` |
| Total | `Label` | `.price` |

Nama file: `pilih-resto.fxml`, `checkout.fxml`, `status.fxml`, `monitor.fxml` di `src/main/resources/com/mallfood/view/`, gaya di `mallfood.css`.

---

## 7. Checklist UI

- [ ] Figma Design System lengkap.
- [ ] 4 frame layar + state kosong/error/sukses.
- [ ] Warna/font/spacing sama di semua layar.
- [ ] Badge status berwarna konsisten.
- [ ] Tombol disabled saat tidak valid.
- [ ] Error tampil ramah (bukan stack trace).
- [ ] Layout tidak pecah saat window di-resize (gunakan layout manager).
