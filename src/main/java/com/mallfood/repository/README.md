# repository/ — Akses Data / JDBC (Backend)

Isi:
- Interface: `RestoranRepository`, `MenuItemRepository`, `GrupPesananRepository`, `PesananRepository`, `PembayaranRepository`, `PenggunaRepository`, `KioskRepository`, `NotifikasiRepository`, `PencairanRepository`.
- Implementasi JDBC di `impl/` + mapping `ResultSet` → model.

Aturan:
- **Selalu** `PreparedStatement` (anti SQL injection).
- Tanpa logika bisnis; hanya CRUD/query.
- Skema: `docs/database.md` (**11 tabel**).
- Query TV (`DIPROSES`/`SIAP`) dan tracking (`nomor_antrean`) ada di sini, bukan di handler.
