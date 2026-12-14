# Open Decisions — MallFood

Catatan keputusan desain yang **sudah final** maupun **belum final**. Tujuannya: tidak ada perubahan scope diam-diam, dan setiap keputusan bisa dilacak.

**Cara pakai:** setiap keputusan baru ditambahkan di sini sebelum diimplementasi. Status: `DIPUTUSKAN`, `TERBUKA`, `DITOLAK`.

**Versi:** 4.0 — mengikuti desain Figma final

---

## 1. Keputusan Final

| ID | Keputusan | Status | Alasan |
|---|---|---|---|
| D-01 | **Pelanggan tanpa akun**; hanya resto & admin yang login | DIPUTUSKAN | Pelanggan self-service; login hanya untuk operasional |
| D-02 | **Nomor antrean** `<HURUF>-<3 digit>` (mis. `A-024`), unik per hari | DIPUTUSKAN | Sesuai Figma; mudah dibaca dari jauh dan diucapkan |
| D-03 | **Satu keranjang = satu grup pesanan = satu pembayaran** | DIPUTUSKAN | Sesuai Figma "satu keranjang lintas resto, satu kali bayar" |
| D-04 | **Satu `Pesanan` di dalam grup = satu restoran** | DIPUTUSKAN | Tiap resto punya dapur & status sendiri; menjaga composition OOP |
| D-05 | **Pengambilan di counter restoran** (`restoran.counter`) | DIPUTUSKAN | Sesuai Figma ("ambil di counter 4", TV menampilkan `ct 2`) |
| D-06 | **Tanpa kurir/delivery** | DIPUTUSKAN | Sesuai scope PRD |
| D-07 | Metode bayar **QRIS, Kartu, Kasir** | DIPUTUSKAN | Sesuai Figma; bukti interface + polymorphism (3 implementasi) |
| D-08 | Status per resto: `MENUNGGU_BAYAR → BARU → DIPROSES → SIAP → DIAMBIL` (+`DIBATALKAN`) | DIPUTUSKAN | Sesuai kolom di panel resto Figma |
| D-09 | **Pajak 10%** di tingkat grup | DIPUTUSKAN | Sesuai Figma ("Pajak 10%"); satu perhitungan, bukan per resto |
| D-10 | **Komisi platform 10%** untuk pencairan | DIPUTUSKAN | Sesuai Figma panel admin "Pencairan Dana" |
| D-11 | Realtime **LISTEN/NOTIFY + fallback polling 3 detik** | DIPUTUSKAN | Sesuai spesifikasi; fallback aman saat demo |
| D-12 | Teks UI **Bahasa Indonesia** | DIPUTUSKAN | Konsisten & mudah dinilai |
| D-13 | Package dasar `com.mallfood` | DIPUTUSKAN | Konsisten di semua kelas |
| D-14 | **5 tampilan**: Kiosk, Panel Resto, Panel Admin, Web HP, Layar TV | DIPUTUSKAN | Sesuai Figma |
| D-15 | Nama class domain **Indonesia**, teknis **Inggris** | DIPUTUSKAN | Mengikuti contoh `AGENTS.md` |
| D-16 | **Web HP & TV = halaman web**, bukan aplikasi native | DIPUTUSKAN | Native butuh Android Studio & bahasa lain; mata kuliah menilai Java/OOP |
| D-17 | HTTP server memakai **`com.sun.net.httpserver`** bawaan JDK | DIPUTUSKAN | Nol dependency baru, cukup untuk demo |
| D-18 | JSON ditulis manual di `api/Json.java` | DIPUTUSKAN | Menghindari dependency Jackson/Gson |
| D-19 | **Satu proses JVM** menjalankan desktop **Swing + FlatLaf** + HTTP | DIPUTUSKAN | Demo cukup `./run.sh` (tanpa Maven) |
| D-20 | **Notifikasi WhatsApp disimulasikan** (dicatat di tabel `notifikasi` + log) | DIPUTUSKAN | WhatsApp API asli butuh akun bisnis & biaya; demo tetap bisa membuktikan pengiriman |
| D-21 | Password di-hash **PBKDF2WithHmacSHA256** + salt | DIPUTUSKAN | JDK bawaan, aman, tanpa dependency |
| D-22 | Kiosk & web **tidak login**; identitas = nomor antrean | DIPUTUSKAN | Alur cepat, tanpa hambatan |
| D-23 | Resto hanya bisa mengubah pesanan **restonya sendiri** | DIPUTUSKAN | Otorisasi di service, bukan filter UI |
| D-24 | **Layar Antrean TV** read-only, hanya data publik | DIPUTUSKAN | Privasi: tanpa nomor HP, tanpa total |
| D-25 | Pajak & komisi sebagai konstanta `AppConfig` (`PAJAK_PERSEN`, `KOMISI_PERSEN`) | DIPUTUSKAN | Hindari angka ajaib `0.10` di controller |
| D-26 | `GrupPesanan` sebagai komposisi `Pesanan` (bukan warisan) | DIPUTUSKAN | Menjaga "1 pesanan = 1 resto" tanpa mengorbankan satu keranjang |
| D-27 | Aset web disimpan di folder **`web/`** di root, bukan di `resources` | DIPUTUSKAN | Memisahkan jelas **desktop (Java)** vs **web (HTML/CSS/JS)**; mudah dibuka tim |
| D-28 | Web **read-only**: katalog, tracking, papan TV. Checkout tetap di Kiosk | DIPUTUSKAN | Menghindari duplikasi logika bisnis & menghemat waktu; web bonus |
| D-29 | Seed: **20 restoran**, **20 menu per resto (400 total)**, 21 akun asli; **tanpa transaksi dummy** | DIPUTUSKAN | Data terlihat nyata, DB bersih, admin bisa menambah data |
| D-30 | API + web jalan di **port 8080** dalam JVM yang sama dengan desktop | DIPUTUSKAN | Satu perintah `./run.sh`; semua bisa langsung pakai |
| D-31 | Web **per resto** (`/r/{kode}`, `/antrean/{kode}`), bukan satu halaman gabungan | DIPUTUSKAN | Resto bisa punya tautan sendiri; antrean tidak tercampur |
| D-32 | Kolom **`web_aktif`** per resto + tombol buka/tutup di Panel Resto & Admin | DIPUTUSKAN | Resto bisa menutup website/antrean online saat tutup |
| D-33 | Menu **CRUD dari Panel Resto** (tambah/ubah/hapus/aktif-nonaktif) | DIPUTUSKAN | Rubrik "fungsi dasar lengkap"; resto bisa kelola stok sendiri |

---

## 2. Keputusan Terbuka

| ID | Pertanyaan | Opsi | Rekomendasi | Dampak |
|---|---|---|---|---|
| O-01 | Detail subclass Makanan/Minuman di DB | (a) kolom nullable `level_pedas/porsi/ukuran/suhu`; (b) satu kolom `JSONB` | **(a)** simpel & mudah di-query | Perlu keputusan sebelum `schema.sql` |
| O-02 | Cara membuat nomor antrean | (a) counter harian di `OrderService` + lock; (b) `SEQUENCE` PostgreSQL per hari | **(a)** mudah dibaca saat demo | Pengaruh ke repository |
| O-03 | Pengurangan stok | (a) saat checkout di `OrderService`; (b) trigger DB | **(a)** logika bisnis terlihat OOP | Butuh transaksi DB |
| O-04 | Sumber konfigurasi | (a) `.env` + library dotenv; (b) environment variable + parser `.env` sendiri | **(b)** tanpa dependency baru | Kemudahan setup |
| O-05 | Huruf pada nomor antrean | (a) selalu `A`; (b) `A` = makan di sini, `B` = bawa pulang | **(b)** sesuai contoh Figma (`A-024`, `B-007`) | Tambah 1 baris di generator |
| O-06 | DB saat demo | (a) lokal; (b) cloud (Neon/Supabase) | **(a)** bila satu laptop; **(b)** bila lintas mesin | Setup & koneksi |
| O-07 | Pesanan `SIAP` yang tidak diambil | (a) tetap `SIAP` sampai diambil; (b) auto-`DIBATALKAN` setelah N jam | **(a)** untuk demo; **(b)** jika ada waktu | Tambah 1 job |
| O-08 | Unit test JUnit 5 | (a) tambah `junit-jupiter` scope test; (b) tanpa test otomatis | **(a)** menaikkan nilai "program tanpa error" | Dependency test-scope |
| O-09 | Estimasi waktu per resto | (a) angka statis dari seed; (b) dihitung dari rata-rata histori | **(a)** cukup untuk demo | Mempengaruhi `Pesanan`/service |
| O-10 | Cetak struk di kiosk | (a) tampilkan preview saja; (b) kirim ke printer | **(a)** printer thermal tidak tersedia saat demo | Tombol jadi non-fungsional |
| O-11 | Toggle bahasa ID/EN | (a) hanya visual (tidak berfungsi); (b) benar-benar mengganti teks | **(a)** atau dilewati | Menambah kerja A1 |

---

## 3. Keputusan yang Ditolak

| ID | Usulan | Alasan ditolak |
|---|---|---|
| X-01 | Menambah kurir/delivery | Di luar scope PRD; menyulitkan |
| X-02 | Aplikasi mobile native (Android/iOS) | Butuh tooling & bahasa lain; tidak menilai Java |
| X-03 | Payment gateway asli (Midtrans, dsb.) | Butuh akun & jaringan; pembayaran disimulasikan |
| X-04 | WhatsApp Business API asli | Butuh akun bisnis, biaya, dan verifikasi |
| X-05 | Multi-mall | Memperluas domain tanpa nilai tambah rubrik |
| X-06 | Login untuk pelanggan | Menghambat alur kiosk; tidak perlu untuk penilaian |
| X-07 | Keranjang lintas *mall* | Melanggar D-06 & scope |
| X-08 | Menyimpan password plaintext | Melanggar keamanan dasar |
| X-09 | Menghitung pajak per resto | Membuat total tidak konsisten; melanggar D-09 |

---

## 4. Format Menambah Keputusan

```
### O-XX — <judul>
- Tanggal: <yyyy-mm-dd>
- Pengusul: <nama>
- Konteks: <kenapa perlu diputuskan>
- Opsi: <a/b/c>
- Keputusan: <pilihan> (DIPUTUSKAN) / belum
- Konsekuensi: <dampak ke kode/dokumen>
```

---

## 5. Riwayat Perubahan Scope

| Versi | Perubahan | Alasan |
|---|---|---|
| 2.0 | 1 aplikasi desktop, tanpa login, tanpa mobile | Scope awal |
| 3.0 | 4 klien (kiosk, resto, admin, mobile), login resto/admin, notifikasi HP, Gate 1 | Konsep self-order kiosk multi-resto |
| **4.0** | **Satu keranjang multi-resto, nomor antrean, QRIS/Kartu/Kasir, pajak 10%, counter per resto, layar TV, kasir POS, pencairan komisi 10%, 11 tabel** | **Mengikuti desain Figma final tim** |

> Perubahan 3.0 → 4.0 menyentuh **semua** dokumen: `prd.md`, `technical-spec.md`, `database.md`, `ui-design.md`, `wbs.md`, `AGENTS.md`, `README.md`, `deployment.md`, `setup-dev.md`, `laporan.md`, `slide-outline.md`, `git-workflow.md`, dan README tiap folder. Semua sudah disinkronkan.
