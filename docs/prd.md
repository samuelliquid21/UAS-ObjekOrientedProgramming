# PRD — MallFood

**Nama Produk:** MallFood (working title)
**Status:** Final untuk implementasi
**Pemilik:** Tim UAS PBO (4 anggota)
**Mata Kuliah:** Pemrograman Berorientasi Objek
**Batas Akhir:** 18 Desember 2026, 23.59 WIB
**Versi:** 4.0 — mengikuti desain Figma final
**Dokumen terkait:** `docs/technical-spec.md`, `docs/database.md`, `docs/ui-design.md`, `docs/wbs.md`

---

## 1. Ringkasan Eksekutif

**One-liner:** Sistem **self-order food court** untuk satu mall — pelanggan memesan dari **kiosk** atau **HP**, **satu keranjang boleh berisi menu dari beberapa restoran**, **bayar sekali**, dapat **satu nomor antrean**, lalu **belanja dulu** sampai pesanannya siap diambil di **counter restoran** masing-masing.

**Gambaran singkat:**

Pelanggan datang ke food court. Ia memesan lewat dua cara:

1. **Kiosk self-order** di lobby — sentuh layar, pilih tipe pesanan, pilih resto & menu (boleh lintas resto), bayar, dapat **nomor antrean**.
2. **HP-nya sendiri** — buka halaman MallFood, pesan, bayar, lalu **tinggal pergi belanja**.

Setelah membayar, pelanggan **tidak menunggu di depan resto**. Ia belanja dulu. Setiap resto menyiapkan bagian pesanannya sendiri dan menekan **"Tandai siap"** di panel resto. Saat siap:

- **Nomor antrean muncul di Layar Antrean TV** (siap diambil + counter),
- **notifikasi WhatsApp** dikirim ke pelanggan (jika nomor diisi),
- **halaman tracking di HP** berubah otomatis.

Pelanggan lalu mengambil di **counter resto** yang tertulis di nomor antreannya.

Di sisi pengelola ada dua aplikasi desktop:

- **Panel Resto** — dipakai tiap restoran (multi-resto): pesanan masuk (3 kolom status), kasir POS untuk pesanan meja, kelola menu & stok, dashboard.
- **Panel Admin** — dipakai pengelola food court: dashboard penjualan, kelola restoran, kelola unit kiosk, pencairan dana (komisi platform 10%).

**Pembeda dari aplikasi pesan-antar biasa:**

| Aspek | MallFood |
|---|---|
| Kurir / delivery | **Tidak ada** — semua self-pickup |
| Keranjang | **Satu keranjang, banyak resto, satu pembayaran** |
| Identitas pelanggan | **Tanpa akun** — cukup nomor antrean |
| Notifikasi | Layar TV + WhatsApp + halaman tracking |
| Pembayaran | QRIS, Kartu (EDC), atau bayar di kasir |

---

## 2. Latar Belakang & Masalah

### 2.1 Kondisi nyata di food court

1. Pelanggan harus **mengantre di depan setiap resto** untuk memesan.
2. Setelah memesan, pelanggan **menunggu di depan resto** sampai makanan jadi — waktu belanjanya habis.
3. Kalau ingin makan dari dua resto, pelanggan harus **mengantre dua kali dan bayar dua kali**.
4. Tidak ada cara memantau status pesanan tanpa kembali ke resto.
5. Tiap resto punya cara sendiri; pengelola mall tidak punya data terpusat.

### 2.2 Masalah yang diselesaikan

| # | Masalah | Solusi MallFood |
|---|---|---|
| M-1 | Antre panjang di depan resto | Pesan dari kiosk atau HP, tanpa antre |
| M-2 | Menunggu di depan resto | **Belanja dulu**, dikabari lewat TV + WhatsApp |
| M-3 | Banyak resto, banyak aplikasi | Satu katalog, satu keranjang, satu pembayaran |
| M-4 | Bayar berulang untuk tiap resto | **Satu pembayaran** untuk seluruh keranjang |
| M-5 | Status pesanan tidak diketahui | Layar TV + tracking HP realtime |
| M-6 | Pengelola buta data | Panel Admin: penjualan, resto, kiosk, pencairan |

### 2.3 Mengapa penting untuk mata kuliah PBO

Sistem ini memaksa pemisahan **tampilan / logika bisnis / akses data** karena ada **empat klien** (kiosk, panel resto, panel admin, web mobile/TV) yang memakai **inti logika yang sama**:

- Model OOP harus murni — tidak boleh tahu Swing, SQL, atau HTTP. Kalau tidak, tidak bisa dipakai kiosk, desktop, dan web sekaligus.
- Service harus satu-satunya tempat aturan bisnis — kalau tidak, aturan pajak & pembayaran ditulis ulang di 4 tempat.
- Repository harus satu pintu akses data.

Inilah bukti nyata **Single Responsibility** dan **Dependency Inversion** yang bisa dijelaskan di laporan, bukan sekadar teori.

---

## 3. Peran & Hak Akses

| Peran | Perangkat | Login? | Yang bisa dilakukan |
|---|---|---|---|
| **Pelanggan** | Kiosk / HP | Tidak | Pesan, bayar, pantau nomor antrean, terima notifikasi, ambil di counter |
| **Resto** (multi) | Desktop | Ya | Pesanan masuk **restonya sendiri**, ubah status, kasir POS, kelola menu & stok |
| **Admin** | Desktop | Ya | Dashboard, kelola restoran, kelola unit kiosk, pantau pesanan, pencairan dana |
| **Layar Antrean** | TV (read-only) | Tidak | Menampilkan pesanan yang sedang disiapkan & siap diambil |

### 3.1 Batasan peran

- **Resto hanya melihat pesanannya sendiri.** R01 tidak boleh melihat atau mengubah pesanan R02. Divalidasi di **service**, bukan filter tampilan.
- **Admin tidak mengubah status pesanan** (itu hak resto). Admin memantau dan mengelola master data + pencairan.
- **Pelanggan tidak login.** Identitas = **nomor antrean**; nomor HP/WhatsApp hanya untuk notifikasi.
- **Layar TV tanpa interaksi** dan hanya menampilkan data publik (nomor antrean + nama resto + counter).

---

## 4. Alur Utama

### 4.1 Skenario A — Pesan lewat Kiosk (5 langkah)

```mermaid
flowchart TD
    A[Layar Utama: Sentuh untuk memesan] --> B[Langkah 1: Makan di sini / Bawa pulang]
    B --> C[Langkah 2: Pilih resto + menu + detail + tambahan]
    C --> D{Boleh tambah resto lain?}
    D -->|Ya| C
    D -->|Selesai| E[Langkah 3: Keranjang per resto + subtotal + pajak 10%]
    E --> F[Langkah 4: Notifikasi - scan QR HP atau nomor WhatsApp - opsional]
    F --> G[Langkah 5: Metode bayar QRIS / Kartu / Kasir]
    G --> H[Pesanan berhasil: NOMOR ANTREAN A-024 + estimasi per resto]
    H --> I[Pelanggan belanja dulu]
    I --> J[Resto tandai SIAP]
    J --> K[TV + WhatsApp + HP tracking]
    K --> L[Ambil di counter resto -> DIAMBIL]
```

### 4.2 Skenario B — Pesan lewat HP

```mermaid
flowchart TD
    A[Buka halaman MallFood di HP] --> B[Pilih resto + menu]
    B --> C[Keranjang + checkout]
    C --> D[Bayar: QRIS / Kartu / Kasir]
    D --> E[Nomor antrean tampil di HP]
    E --> F[Halaman tracking: kartu per resto]
    F --> G[Pelanggan belanja]
    G --> H[Resto tekan Tandai siap]
    H --> I[Kartu resto berubah SIAP + notifikasi]
    I --> J[Ambil di counter]
```

### 4.3 Skenario C — Resto memproses pesanan

```mermaid
flowchart TD
    A[Panel Resto login] --> B[Kolom Baru - realtime]
    B --> C[Terima -> DIPROSES]
    C --> D[Masak]
    D --> E[Tandai siap -> SIAP]
    E --> F[Dialog konfirmasi: efek notifikasi]
    F --> G[Muncul di TV + notifikasi pelanggan]
    G --> H[Pesanan diambil -> DIAMBIL]
```

### 4.4 Skenario D — Admin mengelola food court

```mermaid
flowchart TD
    A[Panel Admin login] --> B[Dashboard: penjualan, pesanan, resto aktif, kiosk]
    B --> C[Kelola Restoran: counter, jam buka, aktif]
    B --> D[Kelola Kiosk: unit, lokasi, status online]
    B --> E[Pantau semua pesanan lintas resto]
    B --> F[Pencairan Dana: penjualan - komisi 10% per periode]
```

### 4.5 Skenario E — Layar Antrean TV

```mermaid
flowchart TD
    A[TV membuka /antrean] --> B[Refresh otomatis tiap 3 detik / SSE]
    B --> C[Kolom Sedang disiapkan: DIPROSES]
    B --> D[Kolom Siap diambil: SIAP + nama resto + counter]
    D --> E[Pelanggan melihat nomornya -> ambil]
```

### 4.6 Aturan inti lintas skenario

1. **Satu keranjang = satu grup pesanan = satu nomor antrean = satu pembayaran.**
2. **Satu `Pesanan` di dalam grup = satu restoran.** Resto hanya bisa memproses bagiannya sendiri.
3. **Pajak 10%** dihitung sekali di tingkat grup, bukan per resto.
4. **Pengambilan di counter resto** yang tertulis di kartu pesanan (bukan satu titik seragam).
5. **Pembayaran dilakukan di awal**, sebelum pesanan masuk dapur.
6. **Notifikasi hanya dikirim saat status berubah**, bukan terus-menerus.
7. **Stok berkurang saat checkout**, bukan saat diambil.
8. **Nomor antrean unik per hari**, format `<HURUF>-<3 digit>` (mis. `A-024`).

---

## 5. Ruang Lingkup

### 5.1 Wajib (Must Have) — target demo

| # | Fitur | Klien |
|---|---|---|
| F-01 | Katalog resto + counter + jam buka, menu per resto | Kiosk, HP, Admin |
| F-02 | Detail menu: level pedas, tambahan (add-on), qty | Kiosk, HP |
| F-03 | Keranjang multi-resto, dikelompokkan per resto | Kiosk, HP |
| F-04 | Ringkasan: subtotal + pajak 10% + total | Kiosk, HP |
| F-05 | Tipe pesanan: makan di sini / bawa pulang | Kiosk, HP |
| F-06 | Notifikasi pelanggan: QR ke HP atau nomor WhatsApp (opsional) | Kiosk, HP |
| F-07 | Pembayaran QRIS / Kartu / Kasir (polimorfisme) | Kiosk, HP |
| F-08 | Nomor antrean + estimasi per resto + QR pantau | Kiosk, HP |
| F-09 | Login resto & admin (role-based) | Desktop |
| F-10 | Pesanan masuk per resto, 3 kolom status, realtime | Panel Resto |
| F-11 | Ubah status `BARU → DIPROSES → SIAP → DIAMBIL` | Panel Resto |
| F-12 | Dialog konfirmasi siap + penjelasan efek notifikasi | Panel Resto |
| F-13 | Kasir POS: pesanan meja, diskon, kirim ke dapur, bayar | Panel Resto |
| F-14 | Kelola menu & stok restonya | Panel Resto |
| F-15 | Tracking pesanan per resto di HP | Mobile |
| F-16 | Layar Antrean TV (sedang disiapkan + siap diambil) | TV |
| F-17 | Dashboard admin: penjualan, pesanan, resto, kiosk | Panel Admin |
| F-18 | Kelola restoran & unit kiosk | Panel Admin |
| F-19 | Pencairan dana: penjualan − komisi 10% | Panel Admin |
| F-20 | Error ramah: stok habis, input salah, bayar kurang, akses lintas resto | semua |

### 5.2 Opsional (Nice to Have)

- Toggle bahasa Indonesia / English di kiosk.
- Cetak struk di kiosk (`[Cetak struk]`).
- Grafik penjualan di dashboard admin.
- Estimasi waktu tunggu dihitung dari histori (bukan angka statis).
- Riwayat pesanan pelanggan berdasarkan nomor WhatsApp.

### 5.3 Di Luar Ruang Lingkup

| Tidak dikerjakan | Alasan |
|---|---|
| Kurir / delivery | Semua self-pickup di counter resto |
| Payment gateway asli (Midtrans, dsb.) | Pembayaran disimulasikan (QR/EDC dummy) |
| WhatsApp API asli (Twilio/Fonnte) | Notifikasi disimulasikan: dicatat di tabel `notifikasi` + ditampilkan di halaman |
| Aplikasi mobile native (Android/iOS) | Mobile berupa halaman web |
| Multi-mall | 1 mall, banyak resto |
| Login pelanggan | Menghambat alur kiosk |

> **Catatan:** keputusan "mobile = halaman web" dan "notifikasi WhatsApp disimulasikan" dicatat di `docs/open-decisions.md`.

---

## 6. Status Pesanan

Ada **dua tingkat status**: status **grup** (pembayaran) dan status **per resto** (pemenuhan).

### 6.1 Status per `Pesanan` (per resto)

```mermaid
stateDiagram-v2
    [*] --> MENUNGGU_BAYAR: checkout
    MENUNGGU_BAYAR --> BARU: pembayaran sah
    MENUNGGU_BAYAR --> DIBATALKAN: gagal bayar / dibatalkan
    BARU --> DIPROSES: resto menekan Terima
    BARU --> DIBATALKAN: resto menolak
    DIPROSES --> SIAP: resto menekan Tandai siap
    DIPROSES --> DIBATALKAN: stok habis di dapur
    SIAP --> DIAMBIL: pelanggan mengambil
    DIAMBIL --> [*]
    DIBATALKAN --> [*]
```

| Status | Arti | Siapa yang mengubah |
|---|---|---|
| `MENUNGGU_BAYAR` | Pesanan dibuat, pembayaran belum sah | Sistem |
| `BARU` | Pembayaran sah, menunggu resto menerima | Sistem (setelah bayar) |
| `DIPROSES` | Resto sudah menerima, sedang dimasak | Resto |
| `SIAP` | Siap diambil di counter resto | Resto |
| `DIAMBIL` | Sudah diambil pelanggan | Resto |
| `DIBATALKAN` | Dibatalkan | Sistem / Resto |

**Aturan transisi:** perubahan hanya boleh mengikuti panah di atas. Service wajib menolak transisi liar (mis. `SIAP` langsung dari `BARU`).

### 6.2 Status grup (`GrupPesanan`)

| Status bayar | Arti |
|---|---|
| `MENUNGGU_BAYAR` | Ada minimal satu pesanan yang belum lunas (mis. bayar di kasir) |
| `LUNAS` | Semua pesanan dalam grup sudah `BARU` ke atas |

Status grup **diturunkan** dari status pesanan anaknya — tidak disimpan ganda sebagai sumber kebenaran.

---

## 7. Kebutuhan Fungsional (rinci)

### 7.1 Modul Kiosk (10 layar, 5 langkah)

| ID | Layar | Kebutuhan | Aturan |
|---|---|---|---|
| K-01 | Layar Utama | Daftar resto (inisial + nama) + [Mulai pesan] | Hanya resto `aktif = true` |
| K-02 | Tipe Pesanan | Makan di sini / Bawa pulang | Wajib dipilih sebelum lanjut |
| K-03 | Menu & Restoran | Sidebar resto, kategori, grid menu, panel keranjang | Menu hanya `tersedia` & `stok > 0` |
| K-04 | Detail Menu | Level pedas, tambahan, qty, [Tambah] | Harga tambahan ikut dihitung service |
| K-05 | Keranjang | Item per resto, stepper, subtotal, pajak 10%, total | Total dihitung service |
| K-06 | Notifikasi Pelanggan | QR ke HP / input nomor WhatsApp | Opsional; boleh [Lewati] |
| K-07 | Metode Bayar | QRIS / Kartu / Bayar di kasir | Nominal ≥ total untuk kasir |
| K-08 | Bayar QRIS | QR + instruksi | Simulasi: tekan [Saya sudah bayar] |
| K-09 | Bayar Kartu | Instruksi EDC | Simulasi: tekan [Pembayaran berhasil] |
| K-10 | Pesanan Berhasil | Nomor antrean 160 px, estimasi per resto, QR pantau | Reset ke Layar Utama setelah 60 detik idle |

### 7.2 Modul Mobile (HP pelanggan)

| ID | Kebutuhan | Aturan |
|---|---|---|
| M-01 | Buka katalog tanpa login | URL langsung, tanpa instal |
| M-02 | Pesan & bayar seperti kiosk | Aturan sama, satu service |
| M-03 | Halaman tracking | Akses via nomor antrean / scan QR |
| M-04 | Satu kartu per resto | Status tiap resto bisa berbeda |
| M-05 | Status berubah otomatis | SSE, fallback polling 3 detik |
| M-06 | Notifikasi saat `SIAP` | Web Notification + suara (jika diizinkan) |
| M-07 | Tetap bisa dibuka kembali | Nomor antrean tersimpan di `localStorage` |

### 7.3 Modul Panel Resto

| ID | Kebutuhan | Aturan |
|---|---|---|
| R-01 | Login akun resto | Password PBKDF2, bukan plaintext |
| R-02 | Hanya pesanan restonya | Divalidasi di service, bukan filter UI |
| R-03 | Tiga kolom: Baru / Diproses / Siap diambil | Realtime tanpa refresh |
| R-04 | Terima → `DIPROSES` | Hanya dari `BARU` |
| R-05 | Tandai siap → `SIAP` + dialog konfirmasi | Hanya dari `DIPROSES` |
| R-06 | Pesanan diambil → `DIAMBIL` | Hanya dari `SIAP` |
| R-07 | Kartu menampilkan cara notifikasi pelanggan | WhatsApp / QR HP / layar TV saja |
| R-08 | Kasir POS: pesanan meja, diskon, kirim ke dapur, bayar | Memakai `OrderService` yang sama |
| R-09 | Kelola menu & stok | CRUD + toggle `tersedia` |

### 7.4 Modul Panel Admin

| ID | Kebutuhan | Aturan |
|---|---|---|
| A-01 | Login admin | Peran berbeda dari resto |
| A-02 | Dashboard | Penjualan, pesanan, resto aktif, unit kiosk |
| A-03 | Kelola restoran | Kode, nama, counter, jam buka, aktif |
| A-04 | Kelola unit kiosk | ID, lokasi, status online, versi |
| A-05 | Pantau semua pesanan | Read-only terhadap status |
| A-06 | Pencairan dana | Penjualan − komisi 10% per periode |
| A-07 | Kelola akun resto | Tambah / reset akun resto |

### 7.5 Modul Layar Antrean (TV)

| ID | Kebutuhan | Aturan |
|---|---|---|
| T-01 | Dua kolom: Sedang disiapkan / Siap diambil | Data dari service |
| T-02 | Auto-refresh | SSE + fallback polling 3 detik |
| T-03 | Nomor + nama resto + counter | Tanpa data pribadi |
| T-04 | Tanpa interaksi | Fullscreen, font besar |

### 7.6 Modul Bersama (dipakai semua klien)

| ID | Kebutuhan | Aturan |
|---|---|---|
| X-01 | Hitung subtotal, pajak, total | Satu implementasi di `GrupPesanan` |
| X-02 | Validasi pembayaran | `PembayaranKurangException` |
| X-03 | Validasi stok | `StokHabisException` |
| X-04 | Validasi input | `InputTidakValidException` |
| X-05 | Otorisasi lintas resto | `AksesDitolakException` |
| X-06 | Nomor antrean unik per hari | Format `<HURUF>-<3 digit>` |
| X-07 | Broadcast perubahan status | `pg_notify` → panel resto, TV, HP |

---

## 8. Kebutuhan Non-Fungsional

| Aspek | Target | Cara |
|---|---|---|
| Arsitektur | Berlapis, inti dipakai 4 klien | `model`/`service`/`repository` terpisah dari `view` & `api` |
| Reusability | 0 duplikasi aturan bisnis | Semua klien memanggil service yang sama |
| Realtime | Status tampil < 2 detik | `LISTEN/NOTIFY` + SSE; fallback polling 3 detik |
| Keamanan | Tanpa SQL injection | `PreparedStatement` di semua query |
| Keamanan | Tanpa password plaintext | PBKDF2WithHmacSHA256 + salt |
| Privasi | Tanpa PII asli | Seed fiktif; nomor HP disamarkan |
| Privasi | TV hanya data publik | Nomor antrean + resto + counter |
| GUI | Konsisten | Ikut `docs/ui-design.md` |
| Portabilitas | JDK 17+ | `javac` / `run.sh` + Swing |
| Ketahanan demo | Tetap jalan tanpa internet | Semua lokal, tanpa CDN wajib |
| Aksesibilitas | Kontras ≥ 4.5:1, target sentuh ≥ 56 px | Design system |

---

## 9. Arsitektur Multi-Platform (ringkas)

Detail lengkap di `docs/technical-spec.md`.

```
┌───────────┐ ┌───────────┐ ┌───────────┐ ┌───────────┐ ┌───────────┐
│  Kiosk    │ │  Panel    │ │  Panel    │ │  Web HP   │ │  TV       │
│ (Swing)  │ │  Resto    │ │  Admin    │ │  (mobile) │ │ (antrean) │
└─────┬─────┘ └─────┬─────┘ └─────┬─────┘ └─────┬─────┘ └─────┬─────┘
      │             │             │             │             │
      └─────────────┴──────┬──────┴─────────────┘             │
                           │                                 │
                    ┌──────▼──────┐                  ┌───────▼──────┐
                    │   service   │◄─────────────────│    api/      │
                    │   (inti)    │                  │ (HttpServer) │
                    └──────┬──────┘                  └──────────────┘
                           │
                    ┌──────▼──────┐
                    │ repository  │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │ PostgreSQL  │──pg_notify──► realtime/ ──► UI, TV, HP
                    └─────────────┘
```

**Prinsipnya:** kiosk, panel resto, panel admin, web HP, dan TV **tidak** punya logika sendiri. Semuanya "pintu masuk" ke `service` yang sama. Inilah bukti nyata SRP + DIP.

---

## 10. Kriteria Keberhasilan (selaras rubrik UAS)

| Kriteria rubrik | Target proyek |
|---|---|
| ≥6 class domain + class diagram | 14 class inti + 6 enum + 3 interface |
| ≥3 prinsip SOLID | 5 prinsip, dengan bukti multi-klien |
| Encapsulation / Inheritance / Polymorphism | `MenuItem`→`Makanan`/`Minuman`; `Pengguna`→`Admin`/`AkunResto`; `MetodePembayaran` |
| Abstract class + interface | `MenuItem`, `Pengguna`, `MetodePembayaran`, `NotifikasiListener` |
| Exception + Collection | 4 exception + `List`/`Map` |
| ≥3 layar GUI | Kiosk 10, Panel Resto 5, Panel Admin 4, Web 2, TV 1 |
| GUI ↔ OOP via event handling | Controller hanya memanggil service |
| Program jalan tanpa error | Semua skenario 4.1–4.5 lulus |
| Laporan / slide / video | `laporan.md`, `slide-outline.md`, video demo |

---

## 11. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Scope 4 klien + 10 layar kiosk | Tidak selesai | Fase: kiosk → resto → mobile/TV → admin (lihat `wbs.md`) |
| Web mobile butuh server | Kompleksitas naik | `HttpServer` bawaan JDK, 0 dependency |
| Notifikasi WhatsApp tidak nyata | Demo dianggap gagal | Jujur: disimulasikan + dibuktikan lewat tabel `notifikasi` dan log |
| Realtime rewel | Demo gagal | Fallback polling 3 detik + tombol refresh manual |
| 4 orang menyentuh file sama | Konflik git | Satu folder satu orang, branch terpisah |
| Password bocor di repo | Nilai keamanan turun | Hash + `.env` tidak di-commit |

---

## 12. Perubahan dari Versi 3.0

| Hal | v3.0 | v4.0 |
|---|---|---|
| Keranjang | 1 pesanan = 1 resto, bayar per pesanan | **1 keranjang multi-resto, 1 pembayaran** |
| Identitas pesanan | Kode `MF-YYYYMMDD-XXXX` | **Nomor antrean `A-024`** |
| Titik ambil | Gate 1 (seragam) | **Counter masing-masing resto** |
| Metode bayar | Tunai, Transfer | **QRIS, Kartu, Kasir** |
| Pajak | Tidak ada | **PPN 10%** di tingkat grup |
| Tipe pesanan | Tidak ada | **Makan di sini / Bawa pulang** |
| Status | `MENUNGGU_BAYAR → DIPROSES → SIAP_GATE_1 → SELESAI` | `MENUNGGU_BAYAR → BARU → DIPROSES → SIAP → DIAMBIL` |
| Notifikasi | Web Notification | **Layar TV + WhatsApp (simulasi) + halaman tracking** |
| Kiosk | 4 layar | **10 layar (5 langkah)** |
| Panel Resto | 4 layar | **5 layar (+ Kasir POS)** |
| Panel Admin | 5 layar | **4 layar (+ Pencairan Dana)** |
| Tabel database | 7 | **11** |

**Konsekuensi:** `AGENTS.md`, `README.md`, `technical-spec.md`, `database.md`, `wbs.md`, `deployment.md`, `open-decisions.md`, `laporan.md`, `slide-outline.md` **wajib** mengikuti v4.0. Semua sudah disinkronkan.
