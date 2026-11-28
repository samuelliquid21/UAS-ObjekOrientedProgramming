# app/ — Bootstrap & Wiring (Backend)

Isi:
- `Main.java` — entry point JavaFX (bootstrap saja, tanpa logika bisnis).
- `DatabaseConfig.java` — baca `DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD`, buka koneksi.
- `AppContext.java` — merakit objek: repository → service → controller (manual DI).

Aturan:
- Tidak ada logika bisnis di sini.
- Semua kredensial dari `.env`/environment, bukan hardcode.
