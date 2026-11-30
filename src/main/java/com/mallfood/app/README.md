# app/ — Bootstrap & Wiring (Backend)

Isi:
- `Main.java` — entry point: start `AppContext`, `ApiServer`, `OrderNotifier`, lalu JavaFX.
- `AppConfig.java` — baca `DB_*`, `APP_HOST`, `APP_PORT` dari environment / `.env`.
- `DatabaseConfig.java` — buka koneksi JDBC.
- `AppContext.java` — merakit objek: repository → service → controller/handler (manual DI).

Aturan:
- Tidak ada logika bisnis di sini.
- Semua kredensial dari `.env`/environment, bukan hardcode.
- `Main` hanya bootstrap: tidak ada `if` aturan pesanan di sini.
