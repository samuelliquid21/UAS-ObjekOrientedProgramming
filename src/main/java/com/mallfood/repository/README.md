# repository/ — Akses Data / JDBC (Backend)

Isi:
- Interface: `RestoranRepository`, `MenuItemRepository`, `GrupPesananRepository`, `PesananRepository`, `PembayaranRepository`, `PenggunaRepository`.
- Implementasi JDBC di `impl/` + mapping `ResultSet` → model.
- `KoneksiDb` — konfigurasi koneksi dari environment variable.
- `dto/AntreanRow` — data ringkas untuk papan antrean.

Aturan:
- **Selalu** `PreparedStatement` (anti SQL injection).
- Tanpa logika bisnis; hanya CRUD/query.
- Skema: `docs/database.md` (**11 tabel**).
- Query antrean (`DIPROSES`/`SIAP`) dan tracking (`nomor_antrean`) ada di sini, bukan di handler.
- `JdbcPesananRepository` memuat item pesanan (join `item_pesanan` + `menu_item`) agar kanban menampilkan ringkasan menu.
