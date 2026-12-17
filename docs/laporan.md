# Laporan UAS Pemrograman Berorientasi Objek
## MallFood — Sistem Self-Order Food Court Multi-Restoran Berbasis Kiosk, Desktop, dan Web

> **Status dokumen:** draf terisi dari kode nyata di repo (commit `c6c3cad`).
> Bagian yang masih perlu dilengkapi ditandai **`[ISI]`** — terutama gambar class diagram, ERD, dan screenshot.

**Mata kuliah:** Pemrograman Berorientasi Objek
**Kelas / Dosen:** `[ISI]`
**Anggota:**
| Nama | NIM | Peran |
|---|---|---|
| Amel `[nama lengkap]` | `[NIM]` | A1 — Model/OOP + Kiosk + class diagram |
| Samuel (Sardenggan) | `[NIM]` | A2 — Database, repository, API, web, integrasi |
| Demas | `[NIM]` | A3 — Service, exception, SOLID |
| Reyhan | `[NIM]` | A4 — GUI resto/admin/antrean, slide, video |

**Tanggal:** 14 Desember 2026

---

## 1. Pendahuluan

### 1.1 Latar belakang
Food court di mal memiliki banyak restoran dalam satu area, tetapi pelanggan masih harus mengantre dan membayar terpisah di setiap restoran. Jika satu keluarga memesan dari dua restoran, mereka mengantre dua kali, membayar dua kali, dan membawa dua nomor antrean. Waktu makan habis untuk menunggu.

MallFood menyatukan alur tersebut: pelanggan memesan lewat **satu kiosk**, keranjang boleh berisi menu dari beberapa restoran, lalu **bayar sekali** dan mendapat **satu nomor antrean** untuk seluruh grup pesanan. Setiap restoran melihat dan menyiapkan pesanannya sendiri melalui panel resto. Admin mengelola restoran, menu, dan akun. Pelanggan dapat memantau status lewat web, dan layar TV menampilkan antrean per restoran.

### 1.2 Rumusan masalah
1. Bagaimana merancang model OOP yang rapi untuk domain multi-restoran (restoran, menu, pesanan, pembayaran, pengguna)?
2. Bagaimana menerapkan encapsulation, inheritance, polymorphism, abstraction, dan SOLID pada aplikasi nyata?
3. Bagaimana menyimpan data ke PostgreSQL dengan JDBC yang aman (`PreparedStatement`, password di-hash)?
4. Bagaimana menyediakan beberapa tampilan (kiosk, panel resto, admin, web, TV) di atas satu lapisan bisnis yang sama?

### 1.3 Tujuan dan manfaat
- **Tujuan:** membangun aplikasi self-order yang memungkinkan satu keranjang lintas restoran, satu pembayaran, satu nomor antrean, dengan pengelolaan resto/admin dan pemantauan status.
- **Manfaat:** mempersingkat antrean, menghindari pembayaran berulang, mempermudah resto melihat pesanan, dan memberi admin kontrol terpusat.

### 1.4 Batasan
- Tanpa kurir/delivery; pelanggan mengambil di counter restoran.
- **1 grup pesanan = 1 nomor antrean = 1 pembayaran**; di dalamnya boleh ada beberapa pesanan (satu per restoran).
- Satu pesanan hanya milik satu restoran.
- Web bersifat baca (katalog, status, antrean); checkout tetap di kiosk.
- Pembayaran (QRIS/kartu/kasir) dan notifikasi eksternal **disimulasikan**.
- Aplikasi desktop memakai Java Swing + FlatLaf, bukan JavaFX.

---

## 2. Landasan Teori

- **Encapsulation:** data privat, akses lewat method tervalidasi. Contoh: `MenuItem.kurangiStok()` menolak jumlah ≤ 0 dan stok tidak cukup.
- **Inheritance:** kelas turunan mewarisi perilaku induk. Dua hierarki dipakai: `MenuItem → Makanan/Minuman` dan `Pengguna → Admin/AkunResto`.
- **Polymorphism:** method abstract di-override, pemanggilan lewat tipe induk. Contoh: `hitungHarga()`, `getDeskripsi()`, `prosesBayar()`, `bolehUbahStatus()`.
- **Abstraction:** `MenuItem` dan `Pengguna` adalah abstract class; `MetodePembayaran` dan `*Repository` adalah interface.
- **SOLID:** tanggung jawab tunggal per lapisan, terbuka untuk ekstensi, substitusi Liskov pada turunan, interface kecil, dan dependensi ke abstraksi.
- **JDBC + PostgreSQL:** akses data dengan `PreparedStatement` untuk mencegah SQL injection; trigger database untuk notifikasi (tersedia, belum dikonsumsi).
- **Swing + FlatLaf:** GUI desktop; **HTTP server bawaan JDK** (`com.sun.net.httpserver`) untuk API dan web statis.

---

## 3. Analisis Kebutuhan

### 3.1 Aktor
| Aktor | Hak akses |
|---|---|
| Pelanggan (kiosk) | Pilih resto, pilih menu, atur jumlah, bayar, dapat nomor antrean |
| Pelanggan (web) | Lihat katalog, status pesanan, antrean per resto — tanpa login |
| Resto | Login, lihat pesanan masuk, ubah status, kasir, kelola menu, buka/tutup web |
| Admin | Login, dashboard, kelola restoran/akun, buka/tutup resto & web |
| Layar antrean | Menampilkan nomor yang sedang diproses/siap per resto (read-only) |

### 3.2 Kebutuhan fungsional (ringkas)
- **Kiosk:** 5 langkah — sambutan → tipe pesanan → pilih resto & menu (keranjang) → keranjang → pembayaran → sukses dengan nomor antrean.
- **Panel resto:** dashboard statistik, pesanan masuk (kanban BARU/DIPROSES/SIAP), kasir POS, kelola menu (CRUD + aktif/nonaktif), toggle website.
- **Panel admin:** statistik, tabel restoran, tambah resto/akun, buka/tutup resto, toggle web per resto.
- **Web:** katalog 20 resto, halaman per resto `/r/{kode}`, status pesanan, papan antrean per resto `/antrean/{kode}`.
- **Aturan bisnis:** pajak 10% dihitung di level grup; nomor antrean harian `A-001`; transisi status divalidasi; stok berkurang saat checkout; otorisasi lintas resto.

### 3.3 Kebutuhan non-fungsional
- **Keamanan:** password PBKDF2, `PreparedStatement`, otorisasi di service, TV hanya data publik.
- **Keterbacaan:** UI sentuh untuk kiosk, padat informasi untuk desktop, satu kolom untuk web.
- **Portabilitas:** satu perintah `./run.sh` menjalankan desktop + web/API (port 8080).
- **Konsistensi data:** transaksi database untuk checkout, constraint unik nomor antrean per tanggal.

---

## 4. Perancangan Sistem

### 4.1 Arsitektur
Aplikasi memakai arsitektur berlapis:

```
view/ (Swing)   api/ (HTTP)   web/ (HTML/CSS/JS)
        \           |            /
         \          v           /
          service/ (aturan bisnis + otorisasi)
                    |
          repository/ (interface) → impl/ (JDBC)
                    |
               PostgreSQL
```

Satu `OrderService` dipakai oleh kiosk, panel resto, panel admin, dan API/web. Ini bukti **Single Responsibility** (tampilan hanya mengurus UI) dan **Dependency Inversion** (service bergantung pada interface repository, bukan implementasi JDBC).

### 4.2 Class diagram
**`[ISI: tempel class diagram dari draw.io — Amel]`**

Relasi penting:
- `MenuItem` (abstract) ← `Makanan`, `Minuman`.
- `Pengguna` (abstract) ← `Admin`, `AkunResto`.
- `GrupPesanan` **composition** `Pesanan` **composition** `ItemKeranjang`.
- `Pesanan` terhubung ke satu `Restoran`; `ItemKeranjang` menunjuk `MenuItem`.
- `MetodePembayaran` (interface) ← `PembayaranQRIS`, `PembayaranKartu`, `PembayaranKasir`.
- Repository interface ← implementasi `Jdbc*Repository`.

`GrupPesanan` dipisah dari `Pesanan` karena satu keranjang dapat berisi banyak restoran, sementara pembayaran dan nomor antrean berlaku untuk seluruh grup.

### 4.3 ERD dan skema database
**`[ISI: tempel ERD + screenshot — Samuel]`**

Database `mallfood_db` memiliki **11 tabel**:
`restoran`, `menu_item`, `tambahan`, `pengguna`, `kiosk`, `grup_pesanan`, `pesanan`, `item_pesanan`, `pembayaran`, `notifikasi`, `pencairan`.

Constraint penting:
- `menu_item.kode_resto` → `restoran.kode_resto` (`ON DELETE CASCADE` untuk menu).
- `pengguna.kode_resto` hanya terisi untuk peran resto; dicek dengan CHECK.
- `grup_pesanan` menyimpan `nomor_antrean`, `subtotal`, `pajak`, `total`; unik per `(nomor_antrean, tanggal)`.
- `item_pesanan` menyimpan **snapshot** `harga_satuan` agar harga lama tidak berubah saat menu diubah.
- `pesanan` menyimpan `counter` dan status; `pembayaran` menyimpan metode, status, dan nominal.
- `restoran.web_aktif` menentukan apakah website resto dibuka atau ditutup.

### 4.4 Perancangan UI
**`[ISI: tempel screenshot — Reyhan]`**

| Tampilan | Pendekatan |
|---|---|
| Kiosk | Layar sentuh, kartu besar, alur 5 langkah, keranjang di sisi kanan |
| Panel resto | Sidebar navy, kartu statistik, kanban 3 kolom, tabel menu |
| Panel admin | Dashboard ringkas, tabel resto dengan toggle |
| Web per resto | Satu kolom, fokus menu + antrean resto itu |
| Layar antrean | Read-only, auto-refresh 3 detik, nomor besar per resto |

Alur kiosk: **Sambutan → Tipe Pesanan → Menu (pilih resto + item) → Keranjang → Pembayaran → Sukses**. Nomor antrean ditampilkan besar di layar sukses.

### 4.5 Rancangan notifikasi dan pembaruan data
- **Desktop Panel Resto:** daftar pesanan dimuat ulang otomatis tiap 3 detik; pesanan baru disorot.
- **Web & TV:** polling `GET /api/...` tiap 3 detik. Trigger `pg_notify` tersedia di database, tetapi implementasi saat ini memakai polling agar sederhana dan tetap berjalan tanpa WebSocket/SSE.
- **Tracking pelanggan:** memasukkan nomor antrean menampilkan kartu per restoran beserta status terakhir.
- Keterbatasan: notifikasi WhatsApp/eksternal hanya disimulasikan (tidak ada integrasi API pihak ketiga).

---

## 5. Implementasi

### 5.1 Penerapan OOP

**Encapsulation** — `MenuItem` menyimpan field privat dan menyediakan operasi tervalidasi:

```java
public abstract class MenuItem {
    private int stok;
    public void kurangiStok(int jumlah) throws StokHabisException {
        if (jumlah <= 0)
            throw new StokHabisException("Jumlah pemesanan harus lebih dari 0.");
        if (stok < jumlah)
            throw new StokHabisException("Stok " + nama + " tidak cukup (sisa " + stok + ").");
        stok -= jumlah;
    }
}
```

**Inheritance #1** — `Makanan` dan `Minuman` mewarisi `MenuItem` dan menambah atribut khusus:

```java
public class Makanan extends MenuItem {
    private int levelPedas;
    private String porsi;
    @Override public BigDecimal hitungHarga() { return getHarga(); }
    @Override public String getDeskripsi() {
        return getNama() + " | pedas " + levelPedas + "/5 | porsi " + porsi;
    }
}
```

**Inheritance #2** — `Admin` dan `AkunResto` mewarisi `Pengguna`:

```java
public abstract class Pengguna {
    public abstract PeranPengguna getPeran();
    public abstract boolean bolehUbahStatus(Pesanan pesanan);
}
```

**Polymorphism** — `hitungHarga()`, `getDeskripsi()`, `prosesBayar()` pada `MetodePembayaran`, dan `bolehUbahStatus()` dipanggil lewat tipe induk/interface sehingga tampilan tidak perlu tahu kelas konkretnya.

**Abstraction + interface** — `MenuItem` dan `Pengguna` abstract; `MetodePembayaran` punya tiga implementasi (`PembayaranQRIS`, `PembayaranKartu`, `PembayaranKasir`); repository berupa interface (`MenuItemRepository`, `RestoranRepository`, dst.).

**Exception kustom** — `StokHabisException`, `PembayaranKurangException`, `AksesDitolakException`, `InputTidakValidException`. Contoh validasi transisi status:

```java
public void ubahStatus(StatusPesanan baru) throws InputTidakValidException {
    if (!status.bolehKe(baru))
        throw new InputTidakValidException(
            "Status tidak boleh berpindah dari " + status + " ke " + baru + ".");
    this.status = baru;
}
```

**Collection** — `List<ItemKeranjang>` di `Pesanan`, `List<Pesanan>` di `GrupPesanan`, `List<MenuItem>` di katalog kiosk.

### 5.2 Penerapan SOLID

| Prinsip | Bukti di kode |
|---|---|
| **S**ingle Responsibility | `view/` hanya UI; `service/` aturan bisnis; `repository/` akses data; `api/` HTTP |
| **O**pen/Closed | `MetodePembayaran` dan `MenuItem` dapat ditambah implementasi tanpa mengubah pemanggil |
| **L**iskov Substitution | `Makanan`/`Minuman` dapat menggantikan `MenuItem`; `Admin`/`AkunResto` menggantikan `Pengguna` |
| **I**nterface Segregation | Interface repository per entitas (`MenuItemRepository`, `RestoranRepository`, `PesananRepository`) |
| **D**ependency Inversion | `OrderService`/`MenuService` bergantung pada interface repository; implementasi JDBC di-inject dari `Main` |

**Bukti DIP:** kiosk, panel resto, panel admin, dan API memakai service yang sama; tidak ada SQL di `view/` atau `api/`.

### 5.3 Lapisan dan alur checkout
1. Kiosk mengumpulkan `ItemKeranjang` (boleh lintas resto).
2. `OrderService.checkout()` memvalidasi keranjang, metode bayar, dan stok.
3. Service menghitung `subtotal`, `pajak = subtotal × TARIF_PAJAK (10%)`, `total`.
4. Nomor antrean dibuat `A-%03d` dari hitungan pesanan hari itu.
5. Grup, pesanan per resto, item, pembayaran, dan pengurangan stok disimpan lewat repository dalam transaksi.
6. Panel resto menampilkan pesanan; status berjalan `BARU → DIPROSES → SIAP → DIAMBIL`.

### 5.4 Keamanan
- Password disimpan sebagai hash **PBKDF2** (`PasswordUtil`), bukan teks biasa.
- Semua query memakai **`PreparedStatement`**.
- Otorisasi: `AkunResto.bolehUbahStatus()` menolak pesanan milik resto lain (`AksesDitolakException`).
- Web/TV hanya menerima data publik (nomor antrean, resto, counter, status), tanpa nomor HP atau total pembayaran.

### 5.5 Fitur baru pada iterasi terakhir
- **Web per resto:** `/r/{kode}` menampilkan menu dan antrean restoran tersebut; `/antrean/{kode}` untuk layar TV per resto.
- **Toggle web per resto:** kolom `restoran.web_aktif`; jika ditutup, halaman resto menampilkan pesan "Website resto ditutup".
- **Kelola menu (CRUD):** tambah, ubah, hapus, dan aktif/nonaktif menu dari panel resto.
- **Data seed:** 20 restoran × 20 menu = **400 menu**, 21 akun, tanpa transaksi dummy.
- **UI theme:** `view/theme/UiTheme.java` menyatukan warna, font, tombol, kartu statistik, dan navigasi.
- **Logo brand:** `UiTheme.brandLockup()` + `logoMark()` menggambar monogram MallFood langsung dengan Java2D, sehingga tidak ada lagi teks placeholder `[NAMA FOOD COURT]`.
- **Ikon pembayaran:** `UiTheme.paymentMark()` menggambar ikon QRIS, kartu, dan kasir secara vektor (tanpa emoji atau file gambar rusak).
- **Perbaikan bug pembelian ulang:** kode pesanan sebelumnya memakai urutan yang selalu mulai dari 1 sehingga checkout kedua di resto yang sama gagal (`duplicate key`). Sekarang kode memakai `grupId`, dan nomor antrean memakai nilai maksimum hari itu, bukan `count(*)`.

---

## 6. Pengujian

Pengujian dijalankan pada 14 Desember 2026 dengan PostgreSQL lokal dan aplikasi `./run.sh`.

### 6.1 Hasil pengujian otomatis
| Uji | Perintah | Hasil |
|---|---|---|
| Smoke (DB, login, katalog) | `java com.mallfood.app.SmokeTest` | **OK** — 20 resto, 400 menu, 21 akun |
| End-to-end checkout | `java com.mallfood.app.E2ETest` | **OK** — grup `A-001`, stok 15→14, status BARU→DIPROSES→SIAP→DIAMBIL |
| CRUD menu + toggle web | skrip uji service | **OK** — tambah/ubah/hapus menu, `setWebAktif` |
| UI smoke (headless) | konstruksi + login via reflection | **OK** — Kiosk/Resto/Admin/Antrean |
| Endpoint web | `curl` | **200** — `/`, `/r/R01`, `/r/R14`, `/antrean`, `/antrean/R01`, `/status`, `/style.css`, `/app.js` |
| Beli ulang di resto yang sama | harness UI kiosk | **OK** — 5 checkout berturut-turut (`A-001`…`A-005`) tanpa duplikat |
| Isi database | `SELECT count(*)` | 20 resto, 400 menu, 21 akun, 0 transaksi dummy |

### 6.2 Tabel skenario
| No | Skenario | Tampilan | Input | Harapan | Hasil |
|---|---|---|---|---|---|
| 1 | Tambah menu ke keranjang | Kiosk | qty 1 | masuk keranjang | Lulus |
| 2 | Keranjang lintas resto | Kiosk | 2 resto | 1 grup, 2 pesanan | Lulus |
| 3 | Pajak 10% | Kiosk | subtotal 65.000 | total 71.500 | Lulus |
| 4 | Bayar kurang | Kiosk | nominal < total | `PembayaranKurangException` | Lulus |
| 5 | Stok habis | Kiosk | qty > stok | `StokHabisException` | Lulus |
| 6 | Checkout | Kiosk | valid | nomor antrean `A-0xx` | Lulus (`A-001`) |
| 7 | Login resto | Resto | `muyami_sushi` | masuk ke R01 saja | Lulus |
| 8 | Akses lintas resto | Resto | ubah pesanan R02 | `AksesDitolakException` | Lulus (unit) |
| 9 | Transisi liar | Resto | BARU → SIAP | ditolak | Lulus |
| 10 | Pesanan masuk otomatis | Resto | kiosk checkout | muncul tanpa refresh | Lulus (polling 3 dtk) |
| 11 | TV menampilkan nomor | TV | resto tekan Siap | nomor + counter muncul | Lulus |
| 12 | Tracking per resto | Web | nomor antrean | kartu per resto, status beda | Lulus |
| 13 | Web resto ditutup | Web | toggle web off | halaman "ditutup" | Lulus |
| 14 | Kelola menu | Resto | tambah/ubah/hapus | data berubah di DB | Lulus |
| 15 | Nomor antrean unik | Kiosk | 2 checkout | nomor tidak dobel | Lulus |
| 16 | Beli ulang resto sama | Kiosk | 5 checkout | kode pesanan unik | Lulus (`MF-…-0001-MY` … `-0005-MY`) |

### 6.3 Kendala pengujian
- Uji tampilan dilakukan sebagian secara *headless*; validasi visual akhir perlu dilakukan di layar asli.
- Notifikasi eksternal dan pembayaran asli tidak diuji karena disimulasikan.

---

## 7. Kesimpulan dan Saran

### 7.1 Kesimpulan
MallFood berhasil menerapkan konsep OOP pada aplikasi nyata: dua hierarki inheritance, abstract class, interface, polymorphism, exception kustom, serta pemisahan lapisan yang konsisten. Satu keranjang lintas restoran dengan satu pembayaran dan satu nomor antrean berjalan end-to-end. Fitur tambahan berupa web per resto, papan antrean per resto, toggle website, dan CRUD menu membuat aplikasi lebih lengkap dan sesuai kebutuhan food court.

### 7.2 Kendala
- Pembayaran dan notifikasi eksternal masih simulasi.
- Pembaruan web/TV memakai polling, belum SSE/WebSocket.
- Class diagram dan ERD final masih dalam proses pembuatan.

### 7.3 Pengembangan lanjutan
- Integrasi QRIS/WhatsApp asli.
- SSE/WebSocket untuk pembaruan real-time.
- Aplikasi mobile native dan dukungan multi-mal.
- Riwayat pesanan dan laporan penjualan per periode.

---

## 8. Lampiran
- Screenshot 5 tampilan: **`[ISI]`**
- Class diagram: **`[ISI]`**
- ERD: **`[ISI]`**
- Link repo: `https://github.com/samuelliquid21/UAS-ObjekOrientedProgramming`
- Struktur folder & pembagian tugas: lihat [`team.md`](team.md)
- Tracker: tab **CTA** di Google Sheets pada Workspace tim.

---

## 9. Pembagian Tugas dan Status

| Anggota | Tanggung jawab | Deliverable | Status |
|---|---|---|---|
| Amel | Model/OOP, `KioskPanel`, class diagram | Class diagram + tabel class + screenshot kiosk | Model & kiosk selesai; diagram **belum** |
| Samuel | Database, repository, API, web, integrasi | Baseline kode/DB/web | **Selesai**; tidak ada task baru |
| Demas | Service, exception, SOLID | ERD + narasi SOLID/exception/pengujian/keamanan | Kode selesai; dokumen **proses** |
| Reyhan | GUI resto/admin/antrean, web/CSS | CSS + localhost + screenshot + slide + video + PDF + submit | Kode selesai; **belum** |
| Amel + Demas + Reyhan | Pahami bagian, presentasi, laporan | Laporan PDF | **proses** |

---

## Checklist sebelum submit
- [x] Kode di laporan sesuai repo (bukan fiktif).
- [ ] Class diagram memuat 2 hierarki inheritance + composition grup→pesanan.
- [ ] ERD 11 tabel terlampir dan terbaca.
- [ ] Screenshot 5 tampilan terlampir.
- [ ] Nama/NIM lengkap dan benar.
- [ ] Laporan diekspor ke PDF.
- [ ] Slide + video siap.
- [ ] Submit LeADS sebelum 18 Desember 2026, 23.59 WIB.
