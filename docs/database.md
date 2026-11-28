# Database Design — MallFood

Dokumen ini menjelaskan **rancangan database** secara lengkap (tabel, kolom, relasi, aturan). **Ini dokumen arahan**, bukan file SQL siap pakai — **Anggota 2 yang menulis file SQL-nya** (`database/schema.sql`, `database/seed.sql`) mengikuti dokumen ini.

**Database:** PostgreSQL 14+.

---

## 1. Prinsip

- Gunakan **PreparedStatement** di semua query aplikasi.
- Nama tabel/kolom `snake_case`.
- Nilai uang `NUMERIC`, jangan `FLOAT`.
- Waktu `TIMESTAMP` (default `now()`).
- Satu pesanan = satu restoran.
- Titik ambil default **`Gate 1`**.

---

## 2. ERD

```mermaid
erDiagram
    RESTORAN ||--o{ MENU_ITEM : "memiliki"
    RESTORAN ||--o{ PESANAN : "menerima"
    PESANAN ||--|{ ITEM_PESANAN : "terdiri dari"
    MENU_ITEM ||--o{ ITEM_PESANAN : "dipesan"
    PESANAN ||--|| PEMBAYARAN : "dibayar via"

    RESTORAN {
        varchar kode_resto PK
        varchar nama
        int lantai
        text deskripsi
        timestamp created_at
    }
    MENU_ITEM {
        int id PK
        varchar kode_resto FK
        varchar nama
        numeric harga
        int stok
        varchar tipe
        int level_pedas
        varchar porsi
        varchar ukuran
        varchar suhu
        boolean tersedia
    }
    PESANAN {
        varchar kode_pesanan PK
        varchar kode_resto FK
        varchar titik_ambil
        varchar status
        numeric total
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
        varchar kode_pesanan FK
        varchar metode
        numeric nominal
        numeric kembalian
        varchar status
        timestamp paid_at
    }
```

---

## 3. Tabel

### 3.1 `restoran`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `kode_resto` | `VARCHAR(10)` | **PK** | Contoh `R01` |
| `nama` | `VARCHAR(100)` | NOT NULL | Nama resto |
| `lantai` | `INT` | NOT NULL | Lantai di mall |
| `deskripsi` | `TEXT` | — | Opsional |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

**Index:** PK `kode_resto`.

### 3.2 `menu_item`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `kode_resto` | `VARCHAR(10)` | **FK** → `restoran(kode_resto)` ON DELETE CASCADE | Pemilik menu |
| `nama` | `VARCHAR(120)` | NOT NULL | Nama menu |
| `harga` | `NUMERIC(12,2)` | NOT NULL, `>= 0` | Harga satuan |
| `stok` | `INT` | NOT NULL DEFAULT 0, `>= 0` | Sisa stok |
| `tipe` | `VARCHAR(20)` | NOT NULL, `IN ('MAKANAN','MINUMAN')` | Jenis item |
| `level_pedas` | `INT` | NULL | Khusus `MAKANAN` |
| `porsi` | `VARCHAR(30)` | NULL | Khusus `MAKANAN` |
| `ukuran` | `VARCHAR(30)` | NULL | Khusus `MINUMAN` |
| `suhu` | `VARCHAR(20)` | NULL | Khusus `MINUMAN` (`PANAS`/`DINGIN`) |
| `tersedia` | `BOOLEAN` | NOT NULL DEFAULT TRUE | Status jual |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |

**Index:** `idx_menu_resto (kode_resto)`.
**Catatan pemodelan:** kolom `level_pedas`, `porsi`, `ukuran`, `suhu` memetakan atribut subclass `Makanan`/`Minuman`. Alternatif: satu kolom `detail JSONB`. Pilih salah satu dan konsisten.

### 3.3 `pesanan`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `kode_pesanan` | `VARCHAR(20)` | **PK** | Contoh `MF-20261218-0001` |
| `kode_resto` | `VARCHAR(10)` | **FK** → `restoran(kode_resto)` | 1 pesanan = 1 resto |
| `titik_ambil` | `VARCHAR(50)` | NOT NULL DEFAULT `'Gate 1'` | Titik ambil seragam |
| `status` | `VARCHAR(20)` | NOT NULL DEFAULT `'DIPROSES'`, `IN ('DIPROSES','SIAP_GATE_1','SELESAI','DIBATALKAN')` | Status pesanan |
| `total` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | Total tagihan |
| `created_at` | `TIMESTAMP` | DEFAULT `now()` | — |
| `updated_at` | `TIMESTAMP` | DEFAULT `now()` | Diperbarui saat status berubah |

**Index:** `idx_pesanan_status (status)`, `idx_pesanan_resto (kode_resto)`.

### 3.4 `item_pesanan`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `kode_pesanan` | `VARCHAR(20)` | **FK** → `pesanan(kode_pesanan)` ON DELETE CASCADE | Induk pesanan |
| `menu_item_id` | `INT` | **FK** → `menu_item(id)` | Menu yang dipesan |
| `jumlah` | `INT` | NOT NULL, `> 0` | Qty |
| `catatan` | `TEXT` | NULL | Catatan pelanggan |
| `harga_satuan` | `NUMERIC(12,2)` | NOT NULL | Snapshot harga saat pesan |
| `subtotal` | `NUMERIC(14,2)` | NOT NULL | `harga_satuan * jumlah` |

**Index:** `idx_item_pesanan (kode_pesanan)`.

### 3.5 `pembayaran`

| Kolom | Tipe | Aturan | Keterangan |
|---|---|---|---|
| `id` | `SERIAL` | **PK** | — |
| `kode_pesanan` | `VARCHAR(20)` | **FK** UNIQUE → `pesanan(kode_pesanan)` ON DELETE CASCADE | 1 pesanan 1 pembayaran |
| `metode` | `VARCHAR(20)` | NOT NULL, `IN ('TUNAI','TRANSFER')` | Metode bayar |
| `nominal` | `NUMERIC(14,2)` | NOT NULL, `>= 0` | Uang dibayar |
| `kembalian` | `NUMERIC(14,2)` | NOT NULL DEFAULT 0, `>= 0` | Kembalian |
| `status` | `VARCHAR(20)` | NOT NULL DEFAULT `'LUNAS'` | Status bayar |
| `paid_at` | `TIMESTAMP` | DEFAULT `now()` | — |

---

## 4. Relasi & Aturan Integritas

| Relasi | Tipe | Aturan |
|---|---|---|
| `restoran → menu_item` | 1 : N (composition) | Hapus resto → menu ikut terhapus (CASCADE) |
| `restoran → pesanan` | 1 : N | Satu pesanan hanya untuk satu resto |
| `pesanan → item_pesanan` | 1 : N (composition) | Hapus pesanan → item ikut terhapus |
| `menu_item → item_pesanan` | 1 : N | Snapshot `harga_satuan` disimpan |
| `pesanan → pembayaran` | 1 : 1 | `kode_pesanan` UNIQUE di `pembayaran` |

---

## 5. Rencana Seed Data (tanpa PII)

Tulis `database/seed.sql` dengan data **fiktif**:
- **4 restoran** (`R01`–`R04`) di lantai berbeda (mis. 1, 2, 3, 4).
- **±15 menu** campuran `MAKANAN` dan `MINUMAN` per resto.
- **Tanpa** nama/email/telepon orang asli.
- Kode pesanan dibuat aplikasi saat checkout.

---

## 6. Realtime (LISTEN/NOTIFY)

Tujuan: pesanan baru atau perubahan status **langsung** tampil di layar Status/Monitor tanpa refresh.

### 6.1 Trigger (tulis di file SQL kalian)
Saat `INSERT`/`UPDATE` pada `pesanan`, panggil `pg_notify` pada channel `pesanan_channel` dengan payload **minimal**:

```sql
-- CONTOH ARAHAN (tulis sendiri di database/schema.sql)
CREATE OR REPLACE FUNCTION notify_pesanan() RETURNS trigger AS $$
BEGIN
  PERFORM pg_notify('pesanan_channel',
    json_build_object(
      'kode_pesanan', NEW.kode_pesanan,
      'status', NEW.status
    )::text);
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_pesanan_notify
AFTER INSERT OR UPDATE ON pesanan
FOR EACH ROW EXECUTE FUNCTION notify_pesanan();
```

> Payload **hanya** `kode_pesanan` + `status` (tanpa data sensitif).

### 6.2 Sisi Java
- `OrderNotifier` membuka koneksi, menjalankan `LISTEN pesanan_channel;`
- Membaca `PGConnection.getNotifications()`.
- Meneruskan event ke UI via `Platform.runLater(...)`.
- **Fallback:** polling `Timeline` 2 detik.

Detail cara demo: `docs/deployment.md` bagian realtime.

---

## 7. Kode Pesanan

Format yang disarankan: `MF-YYYYMMDD-XXXX` (contoh `MF-20261218-0001`).
Bisa dibuat di `OrderService` (counter harian) atau via sequence PostgreSQL. Pilih satu dan catat di `open-decisions.md`.

---

## 8. Checklist Database

- [ ] 5 tabel dibuat sesuai dokumen ini.
- [ ] Foreign key & ON DELETE sesuai aturan.
- [ ] Check constraint status/metode/tipe terpasang.
- [ ] Index dibuat.
- [ ] Trigger `pg_notify` aktif.
- [ ] Seed data fiktif (tanpa PII).
- [ ] Query di repository memakai PreparedStatement.
