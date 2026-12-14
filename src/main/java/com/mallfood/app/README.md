# app/ — Bootstrap, Konfigurasi & Uji (Backend)

Isi:
- `Main.java` — entry point: setup FlatLaf, rakit repository → service, start `ApiServer` port 8080, lalu buka `JFrame` 4 tab (Kiosk, Panel Resto, Panel Admin, Antrean).
- `AppConfig.java` — konstanta tarif pajak & komisi dari model.
- `DatabaseConfig.java` — pembuka koneksi JDBC (delegasi ke `repository/KoneksiDb`).
- `KoneksiDb` (di `repository/`) — membaca `MALLFOOD_DB_URL`, `MALLFOOD_DB_USER`, `MALLFOOD_DB_PASSWORD`.
- `SmokeTest.java` — cek koneksi, login, daftar resto/menu.
- `E2ETest.java` — checkout → ubah status → bayar → selesai.

Aturan:
- Tidak ada logika bisnis di sini.
- Kredensial dari environment, bukan hardcode commit.
- `Main` hanya bootstrap + wiring; aturan pesanan tetap di `service/`.
