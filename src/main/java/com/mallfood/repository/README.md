# repository/ — Akses Data / JDBC (Backend)

Isi:
- Interface: `RestoranRepository`, `MenuItemRepository`, `PesananRepository`, `PembayaranRepository`.
- Implementasi JDBC + mapping `ResultSet` → model.

Aturan:
- **Selalu** `PreparedStatement` (anti SQL injection).
- Tanpa logika bisnis; hanya CRUD/query.
- Skema: `docs/database.md`.
