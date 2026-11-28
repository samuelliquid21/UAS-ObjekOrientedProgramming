# Technical Specification — MallFood

**Status:** Draft untuk approval
**Versi:** 2.0
**Owner:** Tim UAS PBO
**Baseline:** `docs/prd.md` v2.0
**Dokumen terkait:** `docs/prd.md`, `docs/database.md`, `docs/ui-design.md`, `docs/wbs.md`, `docs/deployment.md`

---

## 1. Scope

Aplikasi **desktop JavaFX** untuk **1 mall, multi-resto, self-pickup Gate 1**. Fitur: daftar resto, menu, keranjang, checkout, pembayaran (Tunai/Transfer), status + riwayat, dan realtime untuk demo.

**In scope:** 3 layar utama + 1 layar Monitor, pemisahan lapisan, PostgreSQL, realtime `LISTEN/NOTIFY`.
**Out of scope:** kurir, delivery, login/peran, web/mobile, payment gateway asli.

---

## 2. Arsitektur

### 2.1 Bentuk
Satu aplikasi desktop JavaFX. Satu database PostgreSQL. Tanpa server API terpisah.

```
┌──────────────────────────────┐
│ view/ (JavaFX FXML + CSS)    │  Controller: event → service
└───────────────┬──────────────┘
                │
┌───────────────▼──────────────┐
│ service/ (OrderService)      │  validasi & orkestrasi
└───────────────┬──────────────┘
                │
┌───────────────▼──────────────┐
│ repository/ (JDBC)           │  satu-satunya akses DB
└───────────────┬──────────────┘
                │
┌───────────────▼──────────────┐
│ PostgreSQL                   │  tabel + trigger LISTEN/NOTIFY
└──────────────────────────────┘

model/ (OOP murni) dipakai semua lapisan
realtime/ (OrderNotifier) mendengarkan perubahan pesanan
```

### 2.2 Lapisan

| Lapisan | Folder | Tanggung jawab |
|---|---|---|
| Frontend | `view/` + `resources/.../view/` | FXML, CSS, Controller; hanya tampil & panggil service |
| Backend | `service/` | Aturan bisnis: keranjang, checkout, bayar, ubah status |
| Backend | `repository/` | Query JDBC (PreparedStatement) |
| Backend | `model/` | Class domain OOP |
| Backend | `realtime/` | Terima notifikasi DB → callback UI |
| Backend | `exception/` | Exception kustom |
| Backend | `app/` | Bootstrap, `DatabaseConfig`, `AppContext` (wiring) |

### 2.3 Struktur paket
```
com.mallfood
├── app/           Main, DatabaseConfig, AppContext
├── model/         MenuItem, Makanan, Minuman, Restoran, ItemKeranjang, Pesanan
│   └── enums/     StatusPesanan, TipeMenu, MetodeBayar
├── service/       OrderService
├── repository/    RestoranRepository, MenuItemRepository, PesananRepository (+ interface)
├── exception/     StokHabisException, InputTidakValidException, PembayaranKurangException
├── realtime/      OrderNotifier
└── view/          MainApp, ScreenManager, *Controller, components/
```

---

## 3. Domain Model

### 3.1 Class & tanggung jawab

| Class | State (private) | Behavior | Responsibility |
|---|---|---|---|
| `MenuItem` *(abstract)* | id, nama, harga, stok, namaResto, lokasiLantai | `hitungHarga()`*, `getDeskripsi()`*, `kurangiStok(int)` | Kontrak item menu |
| `Makanan` | levelPedas, porsi | override `hitungHarga()`, `getDeskripsi()` | Item makanan |
| `Minuman` | ukuran, suhu | override `hitungHarga()`, `getDeskripsi()` | Item minuman |
| `Restoran` | kodeResto, namaResto, lantai, `List<MenuItem>` | `tambahMenu()`, `cariMenu()` | Katalog resto |
| `ItemKeranjang` | item, jumlah, catatan | `getSubtotal()` | Satu baris keranjang |
| `Pesanan` | kodePesanan, resto, `List<ItemKeranjang>`, titikAmbil, `StatusPesanan`, `MetodePembayaran` | `hitungTotal()`, `updateStatus()` | Transaksi pesanan |
| `OrderService` | `List<Restoran>`, `List<ItemKeranjang>`, `List<Pesanan>` | `tambahKeKeranjang()`, `checkout()`, `ubahStatusPesanan()` | Logika & collection |
| `MetodePembayaran` *(interface)* | — | `prosesBayar(total, nominal)`, `getNamaMetode()` | Kontrak pembayaran |
| `PembayaranTunai` | — | implement `prosesBayar()` | Bayar tunai |
| `PembayaranTransfer` | — | implement `prosesBayar()` | Bayar transfer |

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
        -String namaResto
        -int lokasiLantai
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
    class Restoran {
        -String kodeResto
        -String namaResto
        -int lantai
        -List~MenuItem~ daftarMenu
        +tambahMenu(MenuItem) void
        +cariMenu(String) MenuItem
    }
    class ItemKeranjang {
        -MenuItem item
        -int jumlah
        -String catatan
        +getSubtotal() double
    }
    class Pesanan {
        -String kodePesanan
        -Restoran resto
        -List~ItemKeranjang~ items
        -String titikAmbil
        -StatusPesanan status
        -MetodePembayaran pembayaran
        +hitungTotal() double
        +updateStatus(StatusPesanan) void
    }
    class OrderService {
        -List~Restoran~ daftarResto
        -List~ItemKeranjang~ keranjangAktif
        -List~Pesanan~ riwayatPesanan
        +tambahKeKeranjang(ItemKeranjang) void
        +checkout(Restoran, MetodePembayaran, double) Pesanan
        +ubahStatusPesanan(String, StatusPesanan) void
    }
    class MetodePembayaran {
        <<interface>>
        +prosesBayar(double, double) double
        +getNamaMetode() String
    }
    class PembayaranTunai
    class PembayaranTransfer

    MenuItem <|-- Makanan
    MenuItem <|-- Minuman
    Restoran "1" *-- "0..*" MenuItem : composition
    Pesanan "1" *-- "1..*" ItemKeranjang : composition
    ItemKeranjang --> MenuItem : association
    Pesanan --> Restoran : association
    OrderService --> Restoran : aggregation
    OrderService --> Pesanan : aggregation
    OrderService --> ItemKeranjang : aggregation
    Pesanan --> MetodePembayaran : association
    MetodePembayaran <|.. PembayaranTunai
    MetodePembayaran <|.. PembayaranTransfer
```

### 3.3 Penjelasan relasi
- **Inheritance**: `MenuItem` → `Makanan`, `Minuman`.
- **Composition** (`*--`): `Restoran` memiliki `MenuItem`; `Pesanan` memiliki `ItemKeranjang`. Anak tidak bermakna tanpa induk.
- **Aggregation** (`o--`): `OrderService` menampung `Restoran`/`Pesanan`/`ItemKeranjang` sebagai koleksi kelolaan.
- **Association** (`-->`): `ItemKeranjang` merujuk `MenuItem`; `Pesanan` merujuk `Restoran` & `MetodePembayaran`.
- **Realization** (`..|>`): `PembayaranTunai`/`PembayaranTransfer` mengimplementasi `MetodePembayaran`.

---

## 4. Penerapan SOLID

| Prinsip | Class/contoh | Alasan |
|---|---|---|
| **S** | `Pesanan` (data & total), `Pembayaran*` (aturan bayar), `OrderService` (alur), Controller (tampilan) | Tanggung jawab terpisah |
| **O** | `MenuItem` → `Makanan`/`Minuman`; `MetodePembayaran` → Tunai/Transfer | Tambah tipe/menu/metode baru tanpa ubah class lama |
| **L** | `Makanan`/`Minuman` sebagai `MenuItem` | Subclass dapat menggantikan induk |
| **I** | Interface `MetodePembayaran` kecil & fokus | Tidak memaksa method yang tidak perlu |
| **D** | `Pesanan`/`OrderService` bergantung pada `MetodePembayaran` & `MenuItem` (abstrak) | Bergantung pada abstraksi |

---

## 5. Enumerasi

| Enum | Nilai |
|---|---|
| `StatusPesanan` | `DIPROSES`, `SIAP_GATE_1`, `SELESAI`, `DIBATALKAN` |
| `TipeMenu` | `MAKANAN`, `MINUMAN` |
| `MetodeBayar` | `TUNAI`, `TRANSFER` |

---

## 6. Database (ringkas)

Schema lengkap ada di `docs/database.md`. Ringkasnya:

| Tabel | Fungsi |
|---|---|
| `restoran` | Data resto (kode, nama, lantai) |
| `menu_item` | Menu per resto (harga, stok, tipe, detail) |
| `pesanan` | Transaksi (kode, resto, titik ambil, status, total) |
| `item_pesanan` | Baris pesanan (menu, jumlah, subtotal) |
| `pembayaran` | Pembayaran (metode, nominal, kembalian, status) |

```mermaid
erDiagram
    RESTORAN ||--o{ MENU_ITEM : memiliki
    RESTORAN ||--o{ PESANAN : menerima
    PESANAN ||--|{ ITEM_PESANAN : terdiri_dari
    MENU_ITEM ||--o{ ITEM_PESANAN : dipesan
    PESANAN ||--|| PEMBAYARAN : dibayar_via

    RESTORAN {
        varchar kode_resto PK
        varchar nama
        int lantai
    }
    MENU_ITEM {
        int id PK
        varchar kode_resto FK
        varchar nama
        numeric harga
        int stok
        varchar tipe
    }
    PESANAN {
        varchar kode_pesanan PK
        varchar kode_resto FK
        varchar titik_ambil
        varchar status
        numeric total
    }
    ITEM_PESANAN {
        int id PK
        varchar kode_pesanan FK
        int menu_item_id FK
        int jumlah
        numeric subtotal
    }
    PEMBAYARAN {
        int id PK
        varchar kode_pesanan FK
        varchar metode
        numeric nominal
        numeric kembalian
    }
```

---

## 7. Desain Realtime

```
[App: buat pesanan] --INSERT/UPDATE--> [pesanan] --TRIGGER--> pg_notify('pesanan_channel')
                                                                   │
                                              ┌────────────────────┴───────────────────┐
                                              ▼                                        ▼
                                     [Layar Status] LISTEN                   [Layar Monitor] LISTEN
                                     refresh status otomatis                 refresh daftar pesanan
```

- Trigger DB memanggil `pg_notify('pesanan_channel', json)` saat `INSERT`/`UPDATE` pada `pesanan`.
- `OrderNotifier` memakai `PGConnection.getNotifications()`.
- Callback UI dijalankan lewat `Platform.runLater(...)`.
- **Fallback:** polling `Timeline` tiap 2 detik.
- **Prasyarat:** semua jendela aplikasi terhubung ke **DB yang sama** (lihat `docs/deployment.md`).

---

## 8. Alur Kunci

| Alur | Langkah |
|---|---|
| **Tambah keranjang** | Controller → `OrderService.tambahKeKeranjang(item)` → validasi jumlah/stok → simpan di `keranjangAktif` |
| **Checkout** | `OrderService.checkout(resto, metode, nominal)` → hitung total → `metode.prosesBayar()` → buat `Pesanan` (DIPROSES) → `PesananRepository.simpan()` → NOTIFY |
| **Ubah status** | `OrderService.ubahStatusPesanan(kode, status)` → `Pesanan.updateStatus()` → repository → NOTIFY |
| **Riwayat** | Controller → `OrderService.riwayat()` → tampil di tabel |

---

## 9. Security

| Ancaman | Kontrol |
|---|---|
| SQL injection | PreparedStatement di semua repository |
| Kebocoran kredensial | `.env` tidak di-commit; `.env.example` placeholder |
| PII di repo | Seed & dokumen data fiktif |
| Input tidak valid | Validasi di service + exception |
| Data sensitif di realtime | `pg_notify` hanya `kode_pesanan` + `status` |

---

## 10. Traceability ke Rubrik

| Konsep | Bukti |
|---|---|
| Encapsulation | field private + getter/setter |
| Inheritance | `MenuItem`→`Makanan`/`Minuman` |
| Polymorphism | `hitungHarga()`/`getDeskripsi()`/`prosesBayar()` |
| Abstract class | `MenuItem` |
| Interface | `MetodePembayaran` |
| Exception | 3 exception kustom |
| Collection | `List<MenuItem>`, `List<ItemKeranjang>`, `List<Pesanan>` |
| Relasi | composition, aggregation, association |
| SOLID | 5 prinsip (bagian 4) |
| GUI | 3 layar + Monitor (bagian `ui-design.md`) |
