# AGENTS.md — Aturan Wajib untuk AI/Agent & Tim

Dokumen ini mengikat **semua** yang menyentuh kode proyek **MallFood**, termasuk AI/agent. Tujuannya: kode **konsisten, aman, jelas, dan tidak asal-asalan**.

> **Baca dulu:** `README.md` → `docs/prd.md` → `docs/technical-spec.md` → `docs/database.md` → `docs/ui-design.md` → `docs/wbs.md`.

---

## 1. Konteks Proyek (jangan salah paham)

MallFood adalah **sistem self-order food court** untuk **1 mall, banyak restoran**.

**Lima tampilan, satu inti logika:**

| Tampilan | Teknologi | Login |
|---|---|---|
| **Kiosk** (10 layar, 5 langkah) | Java Swing + FlatLaf | tidak |
| **Panel Resto** (5 layar) | Java Swing + FlatLaf | ya |
| **Panel Admin** (4 layar) | Java Swing + FlatLaf | ya |
| **Web HP** (tracking pesanan) | HTML/CSS/JS via `api/` | tidak |
| **Layar Antrean TV** | HTML/CSS/JS via `api/` | tidak |

**Alur inti:** pelanggan memesan di kiosk/HP → **satu keranjang boleh berisi menu dari beberapa resto** → **bayar sekali** → dapat **satu nomor antrean** → **belanja dulu** → resto menandai siap → **muncul di layar TV + notifikasi** → ambil di **counter resto** masing-masing.

**Aturan domain yang tidak boleh dilanggar:**

- **1 grup pesanan = 1 keranjang = 1 nomor antrean = 1 pembayaran.**
- **1 `Pesanan` di dalam grup = 1 restoran.**
- Pengambilan di **counter restoran** (`restoran.counter`), bukan satu titik seragam.
- **Tidak ada kurir/delivery.**
- Pelanggan **tidak** punya akun. Hanya resto & admin yang login.
- **Pajak 10%** dihitung di tingkat grup (`GrupPesanan.hitungPajak()`).
- Status per resto: `MENUNGGU_BAYAR` → `BARU` → `DIPROSES` → `SIAP` → `DIAMBIL` (+ `DIBATALKAN`).
- Metode bayar: `QRIS`, `KARTU`, `KASIR`.

Jika permintaan bertentangan dengan ini (mis. menambah kurir, menghapus nomor antrean, memindahkan pajak ke tiap resto), **berhenti dan tanyakan**.

---

## 2. Arsitektur Berlapis (WAJIB)

```
view/ (Swing)   ─┐
                 ├─► service (bisnis) ─► repository (SQL) ─► PostgreSQL
api/ (HTTP)     ─┘            ↑
                            model (OOP murni)
```

**Aturan keras:**

1. **Tidak ada logika bisnis di `view/` maupun `api/`.** Controller & handler hanya: baca input, panggil `service`, tampilkan hasil/error.
2. **Tidak ada SQL di `view/`, `api/`, maupun `service/`.** Semua akses database lewat `repository/`.
3. **Model (`model/`) tidak tahu database, Swing, maupun HTTP.** Hanya state + behavior.
4. **Service bergantung pada abstraksi** (`MetodePembayaran` interface, `MenuItem` abstract, `*Repository` interface), bukan class konkret.
5. **Kelima tampilan memakai service yang sama.** Kalau ada aturan bisnis yang ditulis dua kali (mis. pajak di kiosk dan di handler API), itu bug arsitektur.

**Cara cepat mendeteksi pelanggaran:**

| Gejala | Artinya |
|---|---|
| `Controller` berisi `SELECT`/`INSERT` | SQL di view — salah |
| `Controller` berisi `for` menghitung total/pajak | Logika bisnis di view — salah |
| `model` meng-import `javax.swing`/`java.sql`/`com.sun.net.httpserver` | Model tidak murni — salah |
| Handler API menghitung kembalian sendiri | Duplikasi aturan bisnis — salah |
| `service` memanggil `Jdbc*Repository` langsung | Melanggar DIP — salah |
| Angka `0.10` muncul di controller | Pajak/komisi hardcode — salah, pakai `AppConfig` |

---

## 3. Tanggung Jawab Tiap Folder

| Folder | Lapisan | Isi | Tidak boleh berisi |
|---|---|---|---|
| `app/` | Backend | `Main`, `AppContext`, `AppConfig`, `DatabaseConfig` | Logika bisnis |
| `model/` | Backend | `MenuItem`, `Makanan`, `Minuman`, `Tambahan`, `Restoran`, `Kiosk`, `ItemKeranjang`, `GrupPesanan`, `Pesanan`, `Pengguna`, `Admin`, `AkunResto`, `Pencairan`, `MetodePembayaran` + 3 implementasi | SQL, Swing, HTTP |
| `model/enums/` | Backend | `StatusPesanan`, `StatusBayar`, `StatusPencairan`, `TipePesanan`, `TipeMenu`, `MetodeBayar`, `PeranPengguna`, `SumberPesanan` | Logika |
| `service/` | Backend | `OrderService`, `AuthService`, `MenuService`, `AdminService`, `TrackingService` | SQL, Swing, HTTP |
| `repository/` | Backend | interface + implementasi JDBC (`impl/`) | Logika bisnis |
| `exception/` | Backend | `StokHabisException`, `InputTidakValidException`, `PembayaranKurangException`, `AksesDitolakException` | — |
| `realtime/` | Backend | `OrderNotifier`, `NotifikasiListener` | — |
| `api/` | Backend | `ApiServer`, `SseBroadcaster`, `Json`, `handler/` | Logika bisnis, SQL |
| `view/` | Frontend | `KioskPanel`, `RestoPanel`, `AdminPanel`, `AntreanPanel` (4 tab) | Logika bisnis, SQL |
| `view/theme/` | Frontend | `UiTheme` (token warna, tipografi, komponen, `BarChart`) | Logika bisnis |
| `util/` | Backend | `AppUrl` (URL web dinamis per resto) | Logika bisnis |
| `web/` | Frontend | `index.html`, `resto.html`, `status.html`, `antrean.html`, `app.js`, `antrean.js`, `style.css`, `tailwind-input.css` | Logika bisnis (panggil API saja) |

---

## 4. Konvensi Java

- **Bahasa identifier**: Indonesia untuk domain (`Pesanan`, `hitungTotal`) atau Inggris untuk teknis (`OrderService`) — **pilih satu dan konsisten per lapisan**. Teks UI: **Indonesia**.
- Class: `PascalCase` (`GrupPesanan`). Method/variabel: `camelCase` (`hitungPajak`). Konstanta: `UPPER_SNAKE_CASE`. Package: huruf kecil (`com.mallfood.service`).
- Semua method publik: tipe parameter & return eksplisit.
- Field `private` (encapsulation); akses lewat getter/setter + validasi.
- `final` untuk field yang tidak berubah.
- Tidak ada `System.out.println` untuk logika; gunakan exception + tampilkan di UI.
- Komentar hanya untuk logika rumit.
- **Uang pakai `BigDecimal` atau `double` yang konsisten** — jangan campur di satu perhitungan.

---

## 5. Aturan Swing (Frontend Desktop)

- Satu `JFrame` dengan `JTabbedPane` berisi **4 tab**: `KioskPanel`, `RestoPanel`, `AdminPanel`, `AntreanPanel`.
- Styling terpusat di `view/theme/UiTheme.java` (warna, font, tombol, pill, stat card, `BarChart`, `RoundedPanel`). Jangan bikin gaya ad-hoc di panel.
- Event handler (ActionListener/DocumentListener) hanya memanggil service lalu memperbarui komponen.
- **Threading**: operasi lambat (DB) tidak boleh memblokir Event Dispatch Thread. Jalankan di background lalu `SwingUtilities.invokeLater(...)` untuk update UI; timer UI memakai `javax.swing.Timer`.
- Validasi format input **boleh** di panel; validasi bisnis **wajib** di service.
- Error ditampilkan lewat dialog/label ramah (bukan `printStackTrace`).
- Ikuti `docs/ui-design.md` (palet navy/primary, font, spacing, komponen).
- **Kiosk**: target sentuh minimal 56 px, tanpa hover, nomor antrean besar.
- **Resto/Admin**: daftar/tabel memakai komponen `UiTheme`; badge status memakai `UiTheme.pill`.
- URL web yang ditampilkan wajib lewat `AppUrl` (bukan `localhost` hardcoded).

Contoh pola benar:

```java
private void onBayar() {
    try {
        GrupPesanan grup = orderService.checkout(
            keranjang, metodeTerpilih, nominal, noHp, TipePesanan.BAWA_PULANG,
            SumberPesanan.KIOSK);
        tampilkanNomorAntrean(grup);
    } catch (PembayaranKurangException | InputTidakValidException
             | StokHabisException ex) {
        tampilkanError(ex.getMessage());
    }
}
```

Contoh salah:

```java
private void onBayar() {
    double total = 0;                       // SALAH: bisnis di panel
    for (ItemKeranjang i : keranjang) total += i.getSubtotal();
    double pajak = total * 0.10;            // SALAH: pajak hardcode
    // ... SQL ...                          // SALAH: SQL di panel
}
```

---

## 6. Aturan Lapisan API (Web HP & TV)

- Handler **hanya** tiga langkah: baca request → panggil service → tulis JSON.
- **Tidak ada dependency baru** untuk JSON/HTTP. Pakai `com.sun.net.httpserver` dan `api/Json.java`.
- Semua teks dari database yang dikirim ke HTML **wajib di-escape** (di server atau pakai `textContent` di JS). **Jangan** `innerHTML` dengan data server.
- Endpoint tulis (`POST /api/pesanan`) tetap melewati validasi service — tidak ada validasi ganda di handler.
- SSE untuk notifikasi; **wajib** ada fallback polling 3 detik.
- Layar TV **hanya** mengirim data publik: nomor antrean, nama resto, counter, status. **Jangan** kirim nomor HP atau total.

---

## 7. Prinsip OOP yang Harus Terlihat

- **Encapsulation**: field `private`, akses tervalidasi.
- **Inheritance** (2 hierarki): `MenuItem` → `Makanan`, `Minuman`; `Pengguna` → `Admin`, `AkunResto`.
- **Polymorphism**: `hitungHarga()`, `getDeskripsi()`, `prosesBayar()`, `bolehUbahStatus()`.
- **Abstract class**: `MenuItem`, `Pengguna`.
- **Interface**: `MetodePembayaran`, `NotifikasiListener`, `*Repository`.
- **Composition**: `GrupPesanan` → `Pesanan` → `ItemKeranjang`; `Restoran` → `MenuItem`.
- **Collection**: `List<MenuItem>`, `List<Pesanan>`, `List<ItemKeranjang>`, `Map<StatusPesanan, Set<StatusPesanan>>`.
- **Exception**: `StokHabisException`, `InputTidakValidException`, `PembayaranKurangException`, `AksesDitolakException`.

---

## 8. SOLID yang Wajib Terlihat

| Prinsip | Bukti |
|---|---|
| **S** | `Pesanan` (subtotal), `GrupPesanan` (nomor antrean & pajak), `Pembayaran*` (aturan bayar), `OrderService` (alur), Controller (tampilan) |
| **O** | Tambah `PembayaranDompetDigital` atau tipe menu baru cukup class baru, tanpa ubah `Pesanan`/`OrderService` |
| **L** | `Makanan`/`Minuman` bisa menggantikan `MenuItem`; `Admin`/`AkunResto` bisa menggantikan `Pengguna` |
| **I** | `MetodePembayaran` & `NotifikasiListener` kecil dan fokus |
| **D** | `OrderService` bergantung pada interface repository & abstraksi model |

**Bukti DIP paling kuat:** lima tampilan berbeda (kiosk, resto, admin, web HP, TV) memakai `OrderService` yang sama.

---

## 9. Keamanan (WAJIB)

- **Selalu** `PreparedStatement`; jangan menyusun SQL dengan konkatenasi string (anti SQL injection).
- **Password wajib di-hash** (`PBKDF2WithHmacSHA256` + salt acak). Jangan pernah menyimpan plaintext, termasuk di seed.
- Jangan commit `.env`/kredensial. Hanya `.env.example` placeholder.
- Jangan menaruh data pribadi asli di seed/dokumen/test. Nomor HP disamarkan.
- Validasi input (jumlah > 0, nominal bayar ≥ total, stok cukup) dan tangani exception.
- Otorisasi **di service**, bukan di UI: `AkunResto` hanya boleh mengubah pesanan restonya sendiri.
- Realtime `pg_notify` hanya mengirim `kode_pesanan` + `kode_resto` + `status` (bukan data sensitif, bukan nomor HP).
- Halaman web: escape semua data dari server sebelum masuk DOM.

---

## 10. Verifikasi Sebelum Selesai

1. `./run.sh` berjalan (lihat `docs/setup-dev.md`).
2. Skenario kiosk: Layar Utama → tipe pesanan → menu lintas resto → keranjang (pajak 10%) → notifikasi → bayar → nomor antrean.
3. Skenario resto: login → pesanan masuk 3 kolom → terima → tandai siap → diambil.
4. Skenario web: buka `http://<ip>:8080` → pesan → tracking per resto → status live.
5. Skenario TV: buka `http://<ip>:8080/antrean` → nomor muncul saat `DIPROSES` dan `SIAP`.
6. Skenario admin: login → dashboard → kelola restoran/kiosk → pencairan.
7. Uji exception: stok habis, input salah, bayar kurang, akses lintas resto.
8. Uji realtime: buat pesanan di kiosk → muncul di panel resto tanpa refresh.
9. GUI konsisten dengan `docs/ui-design.md`.
10. Tidak ada SQL/logika bisnis di `view/` dan `api/`.

---

## 11. Cara Membantu Tim (untuk AI/agent)

- **Jangan mengerjakan seluruh tugas mahasiswa.** Berikan **arahan, penjelasan, contoh kecil, dan checklist**; biarkan tim menulis kode utama.
- Saat diminta kode, kerjakan **per bagian kecil** sesuai WBS dan jelaskan alasannya.
- Selalu tunjuk dokumen acuan (`docs/...`) agar keputusan bisa dilacak.
- Jika ada keputusan desain yang belum final, catat di `docs/open-decisions.md` — jangan diam-diam mengubah scope.

---

## 12. Larangan

- Jangan menambah dependency tanpa persetujuan/dicatat di `docs/open-decisions.md`.
- Jangan membuat folder dasar baru di luar struktur.
- Jangan menaruh logika di `Main` selain bootstrap.
- Jangan menambah kurir/delivery/multi-mall.
- Jangan menghapus nomor antrean atau menggantinya dengan kode pesanan di UI pelanggan.
- Jangan menyimpan password plaintext.
- Jangan menulis SQL di `view/`, `api/`, atau `service/`.
- Jangan mengirim nomor HP/total ke layar TV.
- Jangan hardcode `0.10` (pajak/komisi) di luar `AppConfig`.
