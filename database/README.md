# database/ — Panduan Database

Folder ini berisi SQL implementasi database:
- `schema.sql` — DDL **11 tabel**, constraint, index, trigger `pg_notify`, trigger `updated_at`.
- `seed.sql` — data fiktif (tanpa PII), password **sudah di-hash**.
- `setup-db.sh` — helper pembuatan role, database, schema, dan seed.

Tabel: `restoran`, `menu_item`, `tambahan`, `pengguna`, `kiosk`, `grup_pesanan`, `pesanan`, `item_pesanan`, `pembayaran`, `notifikasi`, `pencairan`.

Acuan lengkap: `docs/database.md` (v4.0).

Aturan:
- Data seed fiktif; jangan taruh nama/email/telepon asli.
- Password seed wajib di-hash PBKDF2, bukan plaintext.
- Semua query aplikasi memakai PreparedStatement.
- `restoran → pesanan` memakai `ON DELETE RESTRICT` (jangan hapus riwayat).
- `grup_pesanan → pesanan` memakai `ON DELETE CASCADE` (composition).
- Nomor antrean unik **per hari**: `UNIQUE (nomor_antrean, tanggal)`.
