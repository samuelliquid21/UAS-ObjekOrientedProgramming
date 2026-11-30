# Technical Specification — MallFood

**Status:** Final untuk implementasi
**Versi:** 4.0 — mengikuti desain Figma final
**Owner:** Tim UAS PBO
**Baseline:** `docs/prd.md` v4.0
**Dokumen terkait:** `docs/prd.md`, `docs/database.md`, `docs/ui-design.md`, `docs/wbs.md`, `docs/deployment.md`

---

## 1. Scope

Sistem **self-order food court**: satu mall, banyak resto, **satu keranjang multi-resto**, **satu pembayaran**, **satu nomor antrean**, pengambilan di **counter resto**.

| Klien | Teknologi | Fungsi | Login |
|---|---|---|---|
| **Kiosk** | JavaFX | 10 layar, 5 langkah pemesanan | tidak |
| **Panel Resto** | JavaFX | Pesanan masuk, kasir POS, kelola menu | ya |
| **Panel Admin** | JavaFX | Dashboard, restoran, kiosk, pencairan | ya |
| **Web HP** | HTML/CSS/JS via `api/` | Tracking pesanan per resto | tidak |
| **Layar TV** | HTML/CSS/JS via `api/` | Antrean: disiapkan & siap diambil | tidak |

**In scope:** 5 tampilan, autentikasi resto/admin, pembayaran QRIS/Kartu/Kasir (simulasi), pajak 10%, status realtime, notifikasi WhatsApp (simulasi), komisi platform 10%, PostgreSQL.
**Out of scope:** kurir/delivery, payment gateway asli, WhatsApp API asli, aplikasi native, multi-mall.

---

## 2. Arsitektur

### 2.1 Bentuk

Satu proses JVM menjalankan tiga hal:

1. **JavaFX Application Thread** — kiosk / panel resto / panel admin.
2. **HTTP Server** (`com.sun.net.httpserver.HttpServer`) — halaman web HP + layar TV + API.
3. **Order Notifier** — thread yang `LISTEN pesanan_channel`.

Semua memakai **satu `AppContext`** dan **satu pool koneksi**.

```
┌────────────────────────────────────────────────────────────────────┐
│                          SATU PROSES JVM                           │
│                                                                    │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐    JavaFX                  │
│  │  Kiosk   │ │  Resto   │ │  Admin   │                            │
│  └────┬─────┘ └────┬─────┘ └────┬─────┘                            │
│       └────────────┴────────────┘                                  │
│                    │                                               │
│  ┌─────────────────▼─────────────────┐                             │
│  │            service/               │  Inti bisnis                │
│  │ OrderService · AuthService        │                             │
│  │ MenuService · LaporanService      │                             │
│  │ PencairanService                  │                             │
│  └─────────────────┬─────────────────┘                             │
│                    │                                               │
│  ┌─────────────────▼─────────────────┐                             │
│  │        repository/ (JDBC)         │                             │
│  └─────────────────┬─────────────────┘                             │
│                    │                                               │
│  ┌─────────────────▼─────────────────┐                             │
│  │      api/ (HttpServer)            │                             │
│  │  REST + SSE → web HP & TV         │                             │
│  └─────────────────┬─────────────────┘                             │
│                    │                                               │
│  ┌─────────────────▼─────────────────┐                             │
│  │   realtime/ (LISTEN/NOTIFY)       │                             │
│  └───────────────────────────────────┘                             │
└────────────────────────────┬───────────────────────────────────────┘
                             │ JDBC
                   ┌─────────▼──────────┐
                   │    PostgreSQL      │
                   │  trigger pg_notify │
                   └────────────────────┘
```

### 2.2 Kenapa satu proses

| Alasan | Penjelasan |
|---|---|
| Kesederhanaan demo | Cukup `mvn javafx:run`, tidak perlu deploy server |
| Satu sumber logika | Desktop, web HP, dan TV memakai service yang sama |
| Tanpa dependency baru | `HttpServer` sudah ada di JDK |
| Mudah dijelaskan | Satu diagram, satu alur data |

### 2.3 Lapisan

| Lapisan | Paket | Tanggung jawab | Boleh bergantung pada |
|---|---|---|---|
| Bootstrap | `app/` | `Main`, `AppContext`, `AppConfig`, `DatabaseConfig` | semua |
| Domain | `model/`, `model/enums/` | State + behavior OOP murni | **hanya JDK** |
| Bisnis | `service/` | Validasi, orkestrasi, transaksi, otorisasi | model, repository, exception |
| Data | `repository/` | SQL via `PreparedStatement` | model, exception |
| Realtime | `realtime/` | `LISTEN/NOTIFY` → callback | model, app |
| Klien desktop | `view/kiosk|resto|admin/` | FXML + Controller | service, model, exception |
| Klien web | `api/` + `resources/.../mobile/` | HTTP handler + aset web | service, model, exception |

**Aturan keras:** `model/` tidak boleh meng-import `javafx`, `java.sql`, atau `com.sun.net.httpserver`.

### 2.4 Struktur paket

```
com.mallfood
├── app/
│   ├── Main.java                 # start HTTP + notifier + JavaFX
│   ├── AppContext.java           # wiring repository → service
│   ├── AppConfig.java            # env / .env
│   └── DatabaseConfig.java       # DriverManager
├── model/
│   ├── MenuItem.java             # abstract
│   ├── Makanan.java
│   ├── Minuman.java
│   ├── Tambahan.java             # add-on (telur, keju)
│   ├── Restoran.java
│   ├── Kiosk.java
│   ├── ItemKeranjang.java
│   ├── GrupPesanan.java          # 1 keranjang = 1 grup = 1 nomor antrean
│   ├── Pesanan.java              # 1 grup berisi N pesanan (1 per resto)
│   ├── Pengguna.java             # abstract
│   ├── Admin.java
│   ├── AkunResto.java
│   ├── Pencairan.java
│   ├── MetodePembayaran.java     # interface
│   ├── PembayaranQRIS.java
│   ├── PembayaranKartu.java
│   ├── PembayaranKasir.java
│   └── enums/
│       ├── StatusPesanan.java    # MENUNGGU_BAYAR, BARU, DIPROSES, SIAP, DIAMBIL, DIBATALKAN
│       ├── StatusBayar.java      # MENUNGGU_BAYAR, LUNAS
│       ├── StatusPencairan.java  # MENUNGGU, DIPROSES, TERKIRIM
│       ├── TipePesanan.java      # MAKAN_DI_SINI, BAWA_PULANG
│       ├── TipeMenu.java         # MAKANAN, MINUMAN
│       ├── MetodeBayar.java      # QRIS, KARTU, KASIR
│       ├── PeranPengguna.java    # ADMIN, RESTO
│       └── SumberPesanan.java    # KIOSK, MOBILE, KASIR
├── service/
│   ├── OrderService.java
│   ├── AuthService.java
│   ├── MenuService.java
│   ├── LaporanService.java
│   └── PencairanService.java
├── repository/
│   ├── RestoranRepository.java
│   ├── MenuItemRepository.java
│   ├── GrupPesananRepository.java
│   ├── PesananRepository.java
│   ├── PembayaranRepository.java
│   ├── PenggunaRepository.java
│   ├── KioskRepository.java
│   ├── NotifikasiRepository.java
│   ├── PencairanRepository.java
│   └── impl/                     # Jdbc*Repository
├── exception/
│   ├── StokHabisException.java
│   ├── InputTidakValidException.java
│   ├── PembayaranKurangException.java
│   └── AksesDitolakException.java
├── realtime/
│   ├── OrderNotifier.java
│   └── NotifikasiListener.java   # interface
├── api/
│   ├── ApiServer.java
│   ├── SseBroadcaster.java
│   ├── Json.java
│   └── handler/
│       ├── KatalogHandler.java
│       ├── PesananHandler.java
│       ├── TrackingHandler.java
│       ├── AntreanHandler.java
│       └── EventHandler.java
└── view/
    ├── MainApp.java
    ├── ScreenManager.java
    ├── Sesi.java
    ├── kiosk/                    # 10 layar
    ├── resto/                    # 5 layar
    ├── admin/                    # 4 layar
    └── components/
```

---

## 3. Domain Model

### 3.1 Class & tanggung jawab

| Class | State (private) | Behavior | Responsibility |
|---|---|---|---|
| `MenuItem` *(abstract)* | id, nama, harga, stok, kodeResto, kategori, gambarUrl, tersedia | `hitungHarga()`*, `getDeskripsi()`*, `kurangiStok(int)` | Kontrak item menu |
| `Makanan` | levelPedas, porsi | override keduanya | Item makanan |
| `Minuman` | ukuran, suhu | override keduanya | Item minuman |
| `Tambahan` | nama, harga | `getHarga()` | Add-on menu |
| `Restoran` | kodeResto, nama, counter, jamBuka, inisial, aktif, `List<MenuItem>` | `tambahMenu()`, `cariMenu()`, `bisaMelayani()` | Katalog resto |
| `Kiosk` | id, lokasi, statusOnline, versi | `isOnline()` | Unit kiosk |
| `ItemKeranjang` | item, jumlah, catatan, `List<Tambahan>` | `getSubtotal()`, `ubahJumlah(int)` | Satu baris keranjang |
| `GrupPesanan` | nomorAntrean, tipePesanan, sumber, noHp, kioskId, `List<Pesanan>` | `hitungSubtotal()`, `hitungPajak()`, `hitungTotal()`, `semuaSiap()`, `statusBayar()` | Satu sesi pesanan |
| `Pesanan` | kodePesanan, grup, resto, `List<ItemKeranjang>`, status, counter | `hitungSubtotal()`, `ubahStatus(StatusPesanan)` | Bagian satu resto |
| `Pengguna` *(abstract)* | id, username, passwordHash, nama, aktif | `getPeran()`*, `bolehUbahStatus()`* | Kontrak akun |
| `Admin` | — | override keduanya | Pengelola food court |
| `AkunResto` | `Restoran` resto | override keduanya | Pemilik resto |
| `Pencairan` | resto, periode, penjualan, komisi, dibayarkan, status | `hitungKomisi()`, `hitungDibayarkan()` | Pencairan dana |
| `MetodePembayaran` *(interface)* | — | `prosesBayar(total, nominal)`, `getNamaMetode()` | Kontrak pembayaran |
| `PembayaranQRIS` | — | implement, kembalian 0 | Bayar QRIS |
| `PembayaranKartu` | — | implement, kembalian 0 | Bayar kartu/EDC |
| `PembayaranKasir` | — | implement, hitung kembalian | Bayar tunai di kasir |

`*` = abstract / override (polymorphism).

### 3.2 Class Diagram

```mermaid
classDiagram
    class MenuItem {
        <<abstract>>
        -int id
        -String nama
        -double harga
        -int stok
        -String kodeResto
        -String kategori
        -boolean tersedia
        +hitungHarga()* double
        +getDeskripsi()* String
        +kurangiStok(int) void
    }
    class Makanan {
        -int levelPedas
        -String porsi
        +hitungHarga() double
        +getDeskripsi() String
    }
    class Minuman {
        -String ukuran
        -String suhu
        +hitungHarga() double
        +getDeskripsi() String
    }
    class Tambahan {
        -String nama
        -double harga
        +getHarga() double
    }
    class Restoran {
        -String kodeResto
        -String nama
        -int counter
        -String jamBuka
        -String inisial
        -boolean aktif
        -List~MenuItem~ daftarMenu
        +tambahMenu(MenuItem) void
        +cariMenu(String) MenuItem
        +bisaMelayani() boolean
    }
    class Kiosk {
        -String id
        -String lokasi
        -boolean statusOnline
        -String versi
    }
    class ItemKeranjang {
        -MenuItem item
        -int jumlah
        -String catatan
        -List~Tambahan~ tambahan
        +getSubtotal() double
        +ubahJumlah(int) void
    }
    class GrupPesanan {
        -String nomorAntrean
        -TipePesanan tipePesanan
        -SumberPesanan sumber
        -String noHp
        -List~Pesanan~ daftarPesanan
        +hitungSubtotal() double
        +hitungPajak() double
        +hitungTotal() double
        +semuaSiap() boolean
        +statusBayar() StatusBayar
    }
    class Pesanan {
        -String kodePesanan
        -Restoran resto
        -List~ItemKeranjang~ items
        -StatusPesanan status
        -int counter
        +hitungSubtotal() double
        +ubahStatus(StatusPesanan) void
    }
    class Pengguna {
        <<abstract>>
        -int id
        -String username
        -String passwordHash
        -String nama
        -boolean aktif
        +getPeran()* PeranPengguna
        +bolehUbahStatus()* boolean
    }
    class Admin
    class AkunResto {
        -Restoran resto
    }
    class Pencairan {
        -Restoran resto
        -LocalDate periodeMulai
        -LocalDate periodeSelesai
        -double penjualan
        -double komisi
        +hitungKomisi() double
        +hitungDibayarkan() double
    }
    class MetodePembayaran {
        <<interface>>
        +prosesBayar(double, double) double
        +getNamaMetode() String
    }
    class PembayaranQRIS
    class PembayaranKartu
    class PembayaranKasir
    class OrderService {
        +tambahKeKeranjang(ItemKeranjang) void
        +checkout(GrupPesanan, MetodePembayaran, double) GrupPesanan
        +ubahStatusPesanan(String, StatusPesanan, Pengguna) void
        +cariGrup(String) GrupPesanan
    }

    MenuItem <|-- Makanan
    MenuItem <|-- Minuman
    Pengguna <|-- Admin
    Pengguna <|-- AkunResto
    Restoran "1" *-- "0..*" MenuItem : composition
    Restoran "1" o-- "0..*" Pesanan : menerima
    Pesanan "1" *-- "1..*" ItemKeranjang : composition
    GrupPesanan "1" *-- "1..*" Pesanan : composition
    ItemKeranjang --> MenuItem : association
    ItemKeranjang --> Tambahan : association
    Pesanan --> Restoran : association
    AkunResto --> Restoran : association
    Pencairan --> Restoran : association
    OrderService --> GrupPesanan : aggregation
    OrderService --> Pesanan : aggregation
    MetodePembayaran <|.. PembayaranQRIS
    MetodePembayaran <|.. PembayaranKartu
    MetodePembayaran <|.. PembayaranKasir
```

### 3.3 Penjelasan relasi

- **Inheritance (2 hierarki):** `MenuItem` → `Makanan`/`Minuman`; `Pengguna` → `Admin`/`AkunResto`.
- **Composition:** `Restoran` memiliki `MenuItem`; `GrupPesanan` memiliki `Pesanan`; `Pesanan` memiliki `ItemKeranjang`. Anak tidak bermakna tanpa induk.
- **Aggregation:** `OrderService` menampung `GrupPesanan`/`Pesanan`.
- **Association:** `ItemKeranjang` → `MenuItem`/`Tambahan`; `Pesanan` → `Restoran`; `AkunResto` → `Restoran`; `Pencairan` → `Restoran`.
- **Realization:** `PembayaranQRIS`/`Kartu`/`Kasir` mengimplementasi `MetodePembayaran`.

> **Poin desain penting:** `GrupPesanan *-- Pesanan` adalah kunci "satu keranjang, banyak resto, satu pembayaran". Nomor antrean & pajak hidup di grup; status pemenuhan hidup di pesanan.

### 3.4 Enumerasi

| Enum | Nilai |
|---|---|
| `StatusPesanan` | `MENUNGGU_BAYAR`, `BARU`, `DIPROSES`, `SIAP`, `DIAMBIL`, `DIBATALKAN` |
| `StatusBayar` | `MENUNGGU_BAYAR`, `LUNAS` |
| `StatusPencairan` | `MENUNGGU`, `DIPROSES`, `TERKIRIM` |
| `TipePesanan` | `MAKAN_DI_SINI`, `BAWA_PULANG` |
| `TipeMenu` | `MAKANAN`, `MINUMAN` |
| `MetodeBayar` | `QRIS`, `KARTU`, `KASIR` |
| `PeranPengguna` | `ADMIN`, `RESTO` |
| `SumberPesanan` | `KIOSK`, `MOBILE`, `KASIR` |

---

## 4. Penerapan SOLID

| Prinsip | Class/contoh | Bukti nyata |
|---|---|---|
| **S** | `Pesanan` (data & subtotal), `GrupPesanan` (nomor antrean, pajak), `Pembayaran*` (aturan bayar), `OrderService` (alur), Controller (tampilan) | Kiosk & web memanggil `checkout()` yang sama |
| **O** | `MenuItem` → `Makanan`/`Minuman`; `MetodePembayaran` → QRIS/Kartu/Kasir | Tambah `PembayaranDompetDigital` tanpa mengubah `OrderService` |
| **L** | `Makanan`/`Minuman` sebagai `MenuItem`; `Admin`/`AkunResto` sebagai `Pengguna` | Service menerima `MenuItem`, bukan tipe konkret |
| **I** | `MetodePembayaran` 2 method; `NotifikasiListener` 1 method | Tidak memaksa implementasi kosong |
| **D** | `OrderService` bergantung pada `PesananRepository` (interface) | Repository bisa diganti tanpa mengubah service |

**Bukti DIP paling kuat:** lima tampilan (kiosk, resto, admin, web HP, TV) memakai `OrderService` yang sama.

---

## 5. Alur Kunci

| Alur | Langkah |
|---|---|
| **Tambah keranjang** | Controller → `OrderService.tambahKeKeranjang(item)` → validasi jumlah & stok → simpan di keranjang aktif |
| **Checkout** | `OrderService.checkout(grup, metode, nominal)` → hitung subtotal per resto → pajak 10% → `metode.prosesBayar()` → buat `GrupPesanan` + N `Pesanan` (`BARU`) → repository → NOTIFY |
| **Ubah status** | `OrderService.ubahStatusPesanan(kode, status, pengguna)` → cek `pengguna.bolehUbahStatus()` → cek transisi sah → cek `AkunResto.kodeResto == pesanan.kodeResto` → repository → NOTIFY |
| **Resto lihat pesanan** | `PesananRepository.cariByResto(kodeResto, status)` → hanya pesanan sendiri |
| **TV antrean** | `OrderService.daftarAntrean()` → `DIPROSES` + `SIAP` (nomor, resto, counter) |
| **Tracking HP** | `GET /api/pesanan/{nomor}` → `OrderService.cariGrup()` → JSON per resto |
| **Pencairan** | `PencairanService.hitung(resto, periode)` → penjualan `DIAMBIL` → komisi 10% |

### 5.1 Aturan transisi status (wajib divalidasi di service)

```java
private static final Map<StatusPesanan, Set<StatusPesanan>> TRANSISI_SAH = Map.of(
    MENUNGGU_BAYAR, Set.of(BARU, DIBATALKAN),
    BARU,           Set.of(DIPROSES, DIBATALKAN),
    DIPROSES,       Set.of(SIAP, DIBATALKAN),
    SIAP,           Set.of(DIAMBIL),
    DIAMBIL,        Set.of(),
    DIBATALKAN,     Set.of()
);
```

Jika transisi tidak ada di map → lempar `InputTidakValidException`.

### 5.2 Aturan nomor antrean

Format `<HURUF>-<3 digit>` (mis. `A-024`). Huruf = prefix harian (bisa `A` saja untuk demo; `A/B` untuk makan di sini / bawa pulang).

```sql
SELECT count(*) + 1 FROM grup_pesanan WHERE created_at::date = CURRENT_DATE;
```

Dibungkus transaksi dengan `LOCK TABLE grup_pesanan IN SHARE ROW EXCLUSIVE MODE` untuk menghindari duplikat saat dua kiosk checkout bersamaan.

### 5.3 Aturan pajak & komisi

- **Pajak 10%** (`PAJAK_PERSEN` di `AppConfig`) dihitung di `GrupPesanan.hitungPajak()` dari subtotal grup, dibulatkan ke rupiah.
- **Komisi platform 10%** (`KOMISI_PERSEN`) dihitung di `Pencairan.hitungKomisi()` dari penjualan resto pada periode.
- Keduanya **konstanta konfigurasi**, bukan angka ajaib di controller.

---

## 6. Lapisan API (Web HP & TV)

### 6.1 Prinsip

- **Tipis.** Handler hanya: baca request → panggil service → tulis JSON.
- **Tanpa dependency.** JSON manual lewat `api/Json.java`.
- **Read-heavy + 1 endpoint tulis** (checkout dari HP).
- **Tanpa session cookie.** Tracking cukup nomor antrean.

### 6.2 Endpoint

| Method | Path | Fungsi | Auth |
|---|---|---|---|
| `GET` | `/` | Halaman pesan/tracking (HTML) | — |
| `GET` | `/antrean` | Layar Antrean TV (HTML) | — |
| `GET` | `/assets/*` | CSS/JS | — |
| `GET` | `/api/resto` | Daftar resto aktif | — |
| `GET` | `/api/resto/{kode}/menu` | Menu resto | — |
| `POST` | `/api/pesanan` | Checkout dari HP → nomor antrean | — |
| `GET` | `/api/pesanan/{nomor}` | Detail grup + status per resto | — |
| `GET` | `/api/pesanan/{nomor}/status` | Status ringkas (polling) | — |
| `GET` | `/api/antrean` | Data TV: disiapkan + siap | — |
| `GET` | `/api/events` | **SSE** perubahan status | — |

### 6.3 Format respons

```json
{
  "nomor_antrean": "A-024",
  "tipe_pesanan": "BAWA_PULANG",
  "total": 71500,
  "pajak": 6500,
  "status_bayar": "LUNAS",
  "resto": [
    {
      "kode_resto": "R01",
      "nama": "Geprek Bu Rina",
      "counter": 2,
      "status": "SIAP",
      "estimasi_menit": 5,
      "items": [
        {"nama": "Nasi Ayam Geprek", "jumlah": 1, "subtotal": 29000}
      ]
    }
  ]
}
```

### 6.4 Contoh handler (pola yang harus diikuti)

```java
// api/handler/TrackingHandler.java
public void handle(HttpExchange ex) {
    String nomor = ambilPathParam(ex, 3);          // baca input
    try {
        GrupPesanan g = orderService.cariGrup(nomor); // panggil service
        kirimJson(ex, 200, Json.grup(g));           // tampilkan hasil
    } catch (InputTidakValidException e) {
        kirimJson(ex, 404, Json.error(e.getMessage()));
    }
}
```

**Dilarang di handler:** menghitung total/pajak, mengecek stok, menulis SQL.

### 6.5 Aset web

Disimpan di `src/main/resources/com/mallfood/mobile/`:

```
index.html      # katalog + keranjang + checkout (M1/M2)
status.html     # tracking per resto (M3)
antrean.html    # Layar Antrean TV (T1)
app.js          # fetch API, render, SSE
antrean.js      # auto-refresh layar TV
style.css       # mengikuti docs/ui-design.md
```

---

## 7. Desain Realtime & Notifikasi

### 7.1 Alur

```
[Kiosk/HP checkout] ──INSERT──► [grup_pesanan + pesanan]
                                      │ TRIGGER (UPDATE OF status)
                                      ▼
                            pg_notify('pesanan_channel', {kode, nomor, resto, status})
                                      │
        ┌─────────────────────────────┼─────────────────────────────┐
        ▼                             ▼                             ▼
[Panel Resto LISTEN]          [SseBroadcaster]              [TV /antrean]
Platform.runLater             ├─ web HP tracking             auto-refresh
        │                     └─ WhatsApp (simulasi, dicatat)
        ▼
UI refresh kolom status
```

### 7.2 Aturan

1. Payload `pg_notify` **hanya** `kode_pesanan`, `nomor_antrean`, `kode_resto`, `status`. Tidak ada nama pelanggan, total, atau nomor HP.
2. `OrderNotifier` berjalan di thread sendiri (bukan FX thread).
3. Semua update UI JavaFX dibungkus `Platform.runLater(...)`.
4. **Fallback:** SSE putus → polling `/api/pesanan/{nomor}/status` tiap 3 detik.
5. **Fallback 2:** notifier mati → `Timeline` refresh 3 detik di panel resto & TV.
6. **WhatsApp:** disimulasikan — `NotifikasiRepository.simpan(...)` + log. Tidak memanggil API eksternal.

### 7.3 Kontrak callback

```java
public interface NotifikasiListener {
    void onPesananBerubah(String kodePesanan, String nomorAntrean,
                          String kodeResto, StatusPesanan status);
}
```

`SseBroadcaster` dan setiap controller mengimplementasi interface ini — contoh **Interface Segregation**.

---

## 8. Keamanan

| Ancaman | Kontrol |
|---|---|
| SQL injection | `PreparedStatement` di semua repository |
| Password bocor | PBKDF2WithHmacSHA256 + salt acak (`SecureRandom`) |
| Akses lintas resto | `OrderService.ubahStatusPesanan` menolak jika `AkunResto.kodeResto != pesanan.kodeResto` |
| Kredensial di repo | `.env` di-`.gitignore`; hanya `.env.example` |
| PII | Nomor HP disamarkan di seed; tidak dikirim di payload notifikasi; TV hanya nomor antrean |
| XSS di web | Semua teks dari server di-escape (`textContent`, bukan `innerHTML`) |
| Handler disalahgunakan | Endpoint tulis divalidasi service; rate limit sederhana per IP (opsional) |

---

## 9. Threading

| Proses | Thread | Aturan |
|---|---|---|
| UI JavaFX | FX Application Thread | Tidak boleh query DB langsung |
| Query DB dari UI | `Task` / `Service` | Update UI via `Platform.runLater` |
| HTTP request | Executor `HttpServer` | Boleh query DB |
| LISTEN/NOTIFY | Thread `OrderNotifier` | Tidak menyentuh UI langsung |
| Broadcast SSE | Thread notifier | Antrian per klien, hindari blocking |

---

## 10. Traceability ke Rubrik

| Konsep | Bukti |
|---|---|
| Encapsulation | Field private + getter/setter tervalidasi di semua model |
| Inheritance | `MenuItem`→`Makanan`/`Minuman`; `Pengguna`→`Admin`/`AkunResto` |
| Polymorphism | `hitungHarga()`, `getDeskripsi()`, `prosesBayar()`, `bolehUbahStatus()` |
| Abstract class | `MenuItem`, `Pengguna` |
| Interface | `MetodePembayaran`, `NotifikasiListener`, `*Repository` |
| Exception | 4 exception kustom |
| Collection | `List<MenuItem>`, `List<Pesanan>`, `List<ItemKeranjang>`, `Map<StatusPesanan, Set<...>>` |
| Relasi | composition, aggregation, association |
| SOLID | 5 prinsip (bagian 4) |
| GUI | Kiosk 10 + Resto 5 + Admin 4 + Web 2 + TV 1 |
| Event handling tanpa logika bisnis | Semua controller memanggil service |
