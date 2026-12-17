# Database Design — MallFood

Rancangan database lengkap (tabel, kolom, relasi, aturan). **Ini dokumen arahan**, bukan file SQL siap pakai — **Anggota 2 yang menulis** `database/schema.sql` dan `database/seed.sql` mengikuti dokumen ini.

**Database:** PostgreSQL 14+
**Versi:** 4.0 — mengikuti desain Figma final
**Baseline:** `docs/prd.md` v4.0, `docs/technical-spec.md` v4.0

---

## 1. Prinsip

- Gunakan **PreparedStatement** di semua query aplikasi.
- Nama tabel/kolom `snake_case`.
- Nilai uang `NUMERIC`, **jangan** `FLOAT`.
- Waktu `TIMESTAMP` (default `now()`).
- **Satu grup pesanan = satu keranjang = satu nomor antrean = satu pembayaran.**
- **Satu `pesanan` = satu restoran.**
- Titik ambil = **counter restoran** (`restoran.counter`).
- **Tanpa PII asli.** Nomor HP di seed disamarkan (`0812-xxxx-0001`).

---

## 2. ERD

```mermaid
erDiagram
    RESTORAN ||--o{ MENU_ITEM : "memiliki"
    MENU_ITEM ||--o{ TAMBAHAN : "punya add-on"
    RESTORAN ||--o{ PESANAN : "menerima"
    RESTORAN ||--o{ PENGGUNA : "dikelola oleh"
    RESTORAN ||--o{ PENCAIRAN : "menerima"
    KIOSK ||--o{ GRUP_PESANAN : "melayani"
    GRUP_PESANAN ||--|{ PESANAN : "berisi"
    GRUP_PESANAN ||--|| PEMBAYARAN : "dibayar via"
    PESANAN ||--|{ ITEM_PESANAN : "terdiri dari"
    MENU_ITEM ||--o{ ITEM_PESANAN : "dipesan"
    PESANAN ||--o{ NOTIFIKASI : "mengirim"

    RESTORAN {
        varchar kode_resto PK
        varchar nama
        int counter
        varchar jam_buka
        varchar inisial
        boolean aktif
        timestamp created_at
    }
    MENU_ITEM {
        int id PK
        varchar kode_resto FK
        varchar nama
        numeric harga
        int stok
        varchar tipe
        varchar kategori
        int level_pedas
        varchar porsi
        varchar ukuran
        varchar suhu
        varchar gambar_url
        boolean tersedia
    }
    TAMBAHAN {
        int id PK
        int menu_item_id FK
        varchar nama
        numeric harga
    }
    PENGGUNA {
        int id PK
        varchar username UK
        varchar password_hash
        varchar nama
        varchar peran
        varchar kode_resto FK
        boolean aktif
    }
    KIOSK {
        varchar id PK
        varchar lokasi
        boolean status_online
        varchar versi
    }
    GRUP_PESANAN {
        int id PK
        varchar nomor_antrean UK
        varchar tipe_pesanan
        varchar sumber
        varchar no_hp
        varchar kiosk_id FK
        numeric subtotal
        numeric pajak
        numeric total
        varchar status_bayar
        timestamp created_at
    }
    PESANAN {
        varchar kode_pesanan PK
        int grup_id FK
        varchar kode_resto FK
        int counter
        varchar status
        timestamp created_at
        timestamp updated_at
    }
    ITEM_PESANAN {
        int id PK
        varchar kode_pesanan FK
        int menu_item_id FK
        int jumlah
        text catatan
        numeric harga_satuan
        numeric subtotal
    }
    PEMBAYARAN {
        int id PK
        int grup_id FK
        varchar metode
        numeric nominal
        numeric kembalian
        varchar status
        timestamp paid_at
    }
    NOTIFIKASI {
        int id PK
        varchar kode_pesanan FK
        varchar status
        varchar kanal
        boolean terkirim
        timestamp created_at
    }
    PENCAIRAN {
        int id PK
        varchar kode_resto FK
        date periode_mulai
        date periode_selesai
        numeric penjualan
        numeric komisi
        numeric dibayarkan
        varchar status
    }
```

---

## 3. Tabel

### 3.1 `restoran`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `kode_resto` | `VARCHAR(10)` | **PK** | Contoh `R01` |
| `nama` | `VARCHAR(100)` | NOT NULL | Nama resto |
| `counter` | `INT` | NOT NULL, `BETWEEN 1 AND 99` | Counter pengambilan |
| `jam_buka` | `VARCHAR(20)` | NOT NULL DEFAULT `'10.00 - 21.00'` | Ditampilkan di kiosk |
| `inisial` | `VARCHAR(4)` | NOT NULL | `GB`, `MS`, `BK`, `KS`, `ES`, `MM` |
| `deskripsi` | `TEXT` | — | Opsional |
| `aktif` | `BOOLEAN` | NOT NULL DEFAULT TRUE | Tampil di kiosk/HP |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

**Index:** PK `kode_resto`, `idx_restoran_aktif (aktif)`.

> `aktif = false` menyembunyikan resto tanpa menghapus riwayat pesanannya. **Jangan** hapus resto yang sudah punya pesanan.

### 3.2 `menu_item`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `kode_resto` | `VARCHAR(10)` | **FK** → `restoran` ON DELETE CASCADE | Pemilik menu |
| `nama` | `VARCHAR(120)` | NOT NULL | Nama menu |
| `harga` | `NUMERIC(12,2)` | NOT NULL, `>= 0` | Harga satuan |
| `stok` | `INT` | NOT NULL DEFAULT 0, `>= 0` | Sisa stok |
| `tipe` | `VARCHAR(20)` | NOT NULL, `IN ('MAKANAN','MINUMAN')` | Jenis item |
| `kategori` | `VARCHAR(30)` | NOT NULL | `Populer`, `Ayam`, `Nasi`, `Minuman`, `Tambahan` |
| `level_pedas` | `INT` | NULL, `BETWEEN 0 AND 5` | Khusus `MAKANAN` |
| `porsi` | `VARCHAR(30)` | NULL | Khusus `MAKANAN` |
| `ukuran` | `VARCHAR(30)` | NULL | Khusus `MINUMAN` |
| `suhu` | `VARCHAR(20)` | NULL, `IN ('PANAS','DINGIN')` | Khusus `MINUMAN` |
| `gambar_url` | `VARCHAR(255)` | NULL | Path gambar lokal |
| `tersedia` | `BOOLEAN` | NOT NULL DEFAULT TRUE | Status jual |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

**Index:** `idx_menu_resto (kode_resto)`, `idx_menu_tersedia (tersedia, stok)`, `idx_menu_kategori (kategori)`.

**Constraint tambahan:**

```sql
CHECK (
  (tipe = 'MAKANAN' AND level_pedas IS NOT NULL)
  OR (tipe = 'MINUMAN' AND ukuran IS NOT NULL)
)
```

### 3.3 `tambahan` (add-on menu)

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `menu_item_id` | `INT` | **FK** → `menu_item` ON DELETE CASCADE | Menu induk |
| `nama` | `VARCHAR(60)` | NOT NULL | `Telur`, `Keju`, `Extra sambal` |
| `harga` | `NUMERIC(12,2)` | NOT NULL, `>= 0` | Tambahan harga |
| `aktif` | `BOOLEAN` | NOT NULL DEFAULT TRUE | — |

**Index:** `idx_tambahan_menu (menu_item_id)`.

### 3.4 `pengguna`

Akun **Admin** dan **Resto**. Pelanggan **tidak** punya akun.

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `username` | `VARCHAR(50)` | **UNIQUE**, NOT NULL | Login |
| `password_hash` | `VARCHAR(255)` | NOT NULL | PBKDF2 + salt, **bukan** plaintext |
| `nama` | `VARCHAR(100)` | NOT NULL | Nama tampilan |
| `peran` | `VARCHAR(20)` | NOT NULL, `IN ('ADMIN','RESTO')` | Jenis akun |
| `kode_resto` | `VARCHAR(10)` | FK → `restoran`, NULL | **Wajib** jika `RESTO`, **NULL** jika `ADMIN` |
| `aktif` | `BOOLEAN` | NOT NULL DEFAULT TRUE | Blokir akun |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

```sql
CHECK (
  (peran = 'ADMIN' AND kode_resto IS NULL)
  OR (peran = 'RESTO' AND kode_resto IS NOT NULL)
)
```

**Index:** `idx_pengguna_resto (kode_resto)`.

### 3.5 `kiosk` (unit kiosk)

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `VARCHAR(20)` | **PK** | `KIOSK-01` |
| `lokasi` | `VARCHAR(100)` | NOT NULL | `Lobby Utara`, `Depan Lift` |
| `status_online` | `BOOLEAN` | NOT NULL DEFAULT TRUE | Dipantau admin |
| `versi` | `VARCHAR(20)` | NOT NULL DEFAULT `'1.0.0'` | Versi aplikasi |
| `last_seen` | `TIMESTAMP` | DEFAULT `now()` | Heartbeat |

**Index:** `idx_kiosk_online (status_online)`.

### 3.6 `grup_pesanan` (satu keranjang, satu nomor antrean)

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `nomor_antrean` | `VARCHAR(10)` | **UNIQUE**, NOT NULL | `A-024` |
| `tipe_pesanan` | `VARCHAR(20)` | NOT NULL, `IN ('MAKAN_DI_SINI','BAWA_PULANG')` | — |
| `sumber` | `VARCHAR(10)` | NOT NULL, `IN ('KIOSK','MOBILE','KASIR')` | — |
| `no_hp` | `VARCHAR(20)` | NULL | Untuk notifikasi; disamarkan di seed |
| `kiosk_id` | `VARCHAR(20)` | FK → `kiosk`, NULL | Terisi bila dari kiosk |
| `subtotal` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | Jumlah semua item |
| `pajak` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | 10% dari subtotal |
| `total` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | subtotal + pajak |
| `status_bayar` | `VARCHAR(20)` | NOT NULL DEFAULT `'MENUNGGU_BAYAR'`, `IN ('MENUNGGU_BAYAR','LUNAS')` | — |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

**Index:** `idx_grup_nomor (nomor_antrean)`, `idx_grup_waktu (created_at)`, `idx_grup_bayar (status_bayar)`.

> **`nomor_antrean` unik per hari**, bukan unik global. Unique index parsial:
> ```sql
> CREATE UNIQUE INDEX uq_nomor_antrean_harian
>   ON grup_pesanan (nomor_antrean, created_at::date);
> ```
> (Atau simpan kolom `tanggal DATE NOT NULL DEFAULT CURRENT_DATE` dan buat `UNIQUE (nomor_antrean, tanggal)` — **disarankan** karena lebih mudah.)

### 3.7 `pesanan` (bagian satu resto)

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `kode_pesanan` | `VARCHAR(20)` | **PK** | `MF-20261218-0001-A` |
| `grup_id` | `INT` | **FK** → `grup_pesanan` ON DELETE CASCADE | Induk grup |
| `kode_resto` | `VARCHAR(10)` | **FK** → `restoran` | 1 pesanan = 1 resto |
| `counter` | `INT` | NOT NULL | Snapshot `restoran.counter` saat pesan |
| `status` | `VARCHAR(20)` | NOT NULL DEFAULT `'MENUNGGU_BAYAR'`, `IN (...)` | Lihat daftar status |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |
| `updated_at` | `TIMESTAMP` | DEFAULT `now()` | Diperbarui saat status berubah |

**Nilai `status` yang sah:**

```
MENUNGGU_BAYAR | BARU | DIPROSES | SIAP | DIAMBIL | DIBATALKAN
```

**Index:** `idx_pesanan_status (status)`, `idx_pesanan_resto (kode_resto)`, `idx_pesanan_grup (grup_id)`, `idx_pesanan_waktu (created_at)`.

> `counter` disimpan sebagai **snapshot** supaya riwayat tidak berubah saat admin memindahkan counter resto.

### 3.8 `item_pesanan`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `kode_pesanan` | `VARCHAR(20)` | **FK** → `pesanan` ON DELETE CASCADE | Induk pesanan |
| `menu_item_id` | `INT` | **FK** → `menu_item` | Menu yang dipesan |
| `jumlah` | `INT` | NOT NULL, `> 0` | Qty |
| `catatan` | `TEXT` | NULL | Catatan pelanggan |
| `harga_satuan` | `NUMERIC(12,2)` | NOT NULL | Snapshot harga + tambahan |
| `subtotal` | `NUMERIC(14,2)` | NOT NULL | `harga_satuan * jumlah` |

**Index:** `idx_item_pesanan (kode_pesanan)`.

> `harga_satuan` snapshot supaya riwayat tidak berubah saat harga dinaikkan.

### 3.9 `pembayaran`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `grup_id` | `INT` | **FK UNIQUE** → `grup_pesanan` ON DELETE CASCADE | 1 grup 1 pembayaran |
| `metode` | `VARCHAR(20)` | NOT NULL, `IN ('QRIS','KARTU','KASIR')` | Metode bayar |
| `nominal` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | Uang dibayar |
| `kembalian` | `NUMERIC(14,2)` | NOT NULL DEFAULT 0, `>= 0` | Kembalian (khusus KASIR) |
| `status` | `VARCHAR(20)` | NOT NULL DEFAULT `'LUNAS'`, `IN ('LUNAS','GAGAL')` | Status bayar |
| `paid_at` | `TIMESTAMP` | DEFAULT `now()` | — |

### 3.10 `notifikasi`

Catatan audit pengiriman notifikasi. Berguna saat demo: membuktikan notifikasi benar-benar "terkirim", bukan hanya terlihat di layar.

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `kode_pesanan` | `VARCHAR(20)` | **FK** → `pesanan` ON DELETE CASCADE | Pesanan terkait |
| `status` | `VARCHAR(20)` | NOT NULL | Status yang memicu notifikasi |
| `kanal` | `VARCHAR(20)` | NOT NULL, `IN ('WHATSAPP','DESKTOP','TV','WEB')` | Tujuan |
| `terkirim` | `BOOLEAN` | NOT NULL DEFAULT FALSE | Sukses/gagal |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

**Index:** `idx_notifikasi_pesanan (kode_pesanan)`.

### 3.11 `pencairan`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `kode_resto` | `VARCHAR(10)` | **FK** → `restoran` | Resto penerima |
| `periode_mulai` | `DATE` | NOT NULL | Awal periode |
| `periode_selesai` | `DATE` | NOT NULL, `>= periode_mulai` | Akhir periode |
| `penjualan` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | Total `DIAMBIL` |
| `komisi` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | 10% dari penjualan |
| `dibayarkan` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | penjualan − komisi |
| `status` | `VARCHAR(20)` | NOT NULL DEFAULT `'MENUNGGU'`, `IN ('MENUNGGU','DIPROSES','TERKIRIM')` | — |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

**Index:** `idx_pencairan_resto (kode_resto)`, `idx_pencairan_status (status)`.

```sql
CHECK (dibayarkan = penjualan - komisi)
CHECK (periode_selesai >= periode_mulai)
```

---

## 4. Relasi & Aturan Integritas

| Relasi | Tipe | Aturan |
|---|---|---|
| `restoran → menu_item` | 1 : N (composition) | Hapus resto → menu ikut terhapus (CASCADE) |
| `menu_item → tambahan` | 1 : N (composition) | Hapus menu → add-on ikut terhapus |
| `restoran → pesanan` | 1 : N | **RESTRICT** hapus jika ada pesanan |
| `restoran → pengguna` | 1 : N | Akun resto terikat satu resto |
| `kiosk → grup_pesanan` | 1 : N | Kiosk boleh NULL (pesanan dari HP) |
| `grup_pesanan → pesanan` | 1 : N (composition) | Hapus grup → pesanan ikut terhapus |
| `pesanan → item_pesanan` | 1 : N (composition) | Hapus pesanan → item ikut terhapus |
| `menu_item → item_pesanan` | 1 : N | Snapshot `harga_satuan`; **RESTRICT** hapus menu yang pernah dipesan |
| `grup_pesanan → pembayaran` | 1 : 1 | `grup_id` UNIQUE |
| `pesanan → notifikasi` | 1 : N | Log pengiriman |
| `restoran → pencairan` | 1 : N | Riwayat pencairan |

> **Penting:** `restoran → pesanan` memakai `ON DELETE RESTRICT`. Menghapus resto tidak boleh menghapus riwayat transaksi.

---

## 5. Rencana Seed Data (tanpa PII)

`database/seed.sql` harus berisi:

| Data | Jumlah | Contoh |
|---|---|---|
| Restoran | 6 | `R01` Geprek Bu Rina (counter 2), `R02` Mie Sedap (counter 3), `R03` Bakso Kita (counter 4), `R04` Kopi Senja (counter 5), `R05` Es Teler Segar (counter 6), `R06` Martabak Manis (counter 7) |
| Menu | ±24 | 4 menu per resto, campuran `MAKANAN` & `MINUMAN` |
| Tambahan | ±10 | Telur +4.000, Keju +5.000, Extra sambal +2.000 |
| Akun admin | 1 | `admin_mallfood` / password di-hash |
| Akun resto | 20 | `muyami_sushi`–`salad_bar` (lihat `AKUN_BARU.md`), masing-masing terikat satu resto |
| Unit kiosk | 2 | `KIOSK-01` Lobby Utara, `KIOSK-02` Depan Lift |
| Grup pesanan contoh | 3 | Mengisi dashboard, panel resto, TV |
| Pencairan contoh | 2 | Periode 1–7 Nov |

**Aturan seed:**
- Nomor HP fiktif: `0812-0000-0001` dst.
- Password seed **wajib di-hash** dengan PBKDF2, bukan plaintext.
- **Tanpa** nama/email/telepon orang asli.
- Nomor antrean contoh: `A-021`, `A-023`, `A-024`.

---

## 6. Realtime (LISTEN/NOTIFY)

### 6.1 Trigger

```sql
CREATE OR REPLACE FUNCTION notify_pesanan() RETURNS trigger AS $$
BEGIN
  PERFORM pg_notify('pesanan_channel',
    json_build_object(
      'kode_pesanan', NEW.kode_pesanan,
      'kode_resto',   NEW.kode_resto,
      'status',       NEW.status
    )::text);
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_pesanan_notify
AFTER INSERT OR UPDATE OF status ON pesanan
FOR EACH ROW EXECUTE FUNCTION notify_pesanan();
```

**Perhatikan `UPDATE OF status`** — trigger hanya menyala saat status berubah.

### 6.2 Trigger `updated_at`

```sql
CREATE OR REPLACE FUNCTION set_updated_at() RETURNS trigger AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_pesanan_updated
BEFORE UPDATE ON pesanan
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
```

### 6.3 Sisi Java

- `OrderNotifier` membuka koneksi, menjalankan `LISTEN pesanan_channel;`
- Membaca `PGConnection.getNotifications()` di thread sendiri.
- Meneruskan event ke UI (`Platform.runLater`), `SseBroadcaster`, dan layar TV.
- **Fallback:** polling `Timeline` 3 detik di panel resto & TV.

### 6.4 Nomor antrean

**Keputusan D-02:** dibuat di `OrderService` dengan format `<HURUF>-<3 digit>`, counter harian.

```sql
SELECT count(*) + 1 FROM grup_pesanan
WHERE tanggal = CURRENT_DATE;
```

Dibungkus transaksi dengan `LOCK TABLE grup_pesanan IN SHARE ROW EXCLUSIVE MODE`.

---

## 7. Query Penting

| Kebutuhan | Pendekatan |
|---|---|
| Daftar resto aktif | `WHERE aktif = true ORDER BY counter` |
| Menu tersedia | `WHERE kode_resto = ? AND tersedia = true AND stok > 0` |
| Pesanan masuk resto | `WHERE kode_resto = ? AND status IN ('BARU','DIPROSES','SIAP') ORDER BY created_at` |
| Detail grup + pesanan | join `grup_pesanan` + `pesanan` + `item_pesanan` + `menu_item` |
| Layar TV — disiapkan | `WHERE status = 'DIPROSES' ORDER BY updated_at` |
| Layar TV — siap | `WHERE status = 'SIAP' ORDER BY updated_at` |
| Rekap harian | `GROUP BY kode_resto` dengan `SUM(total)` filter `status = 'DIAMBIL'` |
| Pencairan | `SUM(grup.total * pesanan.subtotal/grup.subtotal)` filter `DIAMBIL` per periode |
| Login | `SELECT * FROM pengguna WHERE username = ? AND aktif = true` |

Semua memakai `PreparedStatement` dengan parameter `?`.

---

## 8. Checklist Database

- [ ] 11 tabel dibuat (`restoran`, `menu_item`, `tambahan`, `pengguna`, `kiosk`, `grup_pesanan`, `pesanan`, `item_pesanan`, `pembayaran`, `notifikasi`, `pencairan`)
- [ ] Foreign key & `ON DELETE` sesuai aturan (CASCADE vs RESTRICT)
- [ ] CHECK constraint status/tipe/metode/peran/tahap
- [ ] CHECK khusus: `pengguna.peran` ↔ `kode_resto`
- [ ] UNIQUE `(nomor_antrean, tanggal)`
- [ ] Index dibuat sesuai daftar
- [ ] Trigger `pg_notify` aktif (`UPDATE OF status`)
- [ ] Trigger `updated_at` aktif
- [ ] Seed data fiktif (tanpa PII)
- [ ] Password seed di-hash
- [ ] Query repository memakai `PreparedStatement`
