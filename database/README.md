# database/ — Panduan Database

Folder ini **tidak** berisi SQL siap pakai. Anggota 2 menulis:
- `schema.sql` — DDL tabel, constraint, index, trigger `pg_notify`.
- `seed.sql` — data fiktif (tanpa PII).

Acuan lengkap: `docs/database.md`.

Aturan:
- Data seed fiktif; jangan taruh nama/email/telepon asli.
- Semua query aplikasi memakai PreparedStatement.
