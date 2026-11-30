# view/ — JavaFX Controller (Frontend Desktop)

Isi:
- `MainApp.java` — inisialisasi Stage/Scene, pemilih mode (Kiosk / Resto / Admin).
- `ScreenManager.java` — navigasi antar layar per mode.
- `Sesi.java` — pengguna yang sedang login (resto/admin).
- `kiosk/` — 10 layar pelanggan.
- `resto/` — 5 layar panel resto.
- `admin/` — 4 layar panel admin.
- `components/` — komponen reusable.

Aturan:
- **Tidak ada logika bisnis/SQL.** Event handler hanya memanggil service.
- Validasi format boleh; validasi bisnis di service.
- Operasi DB jangan memblokir FX thread (`Task`/`Platform.runLater`).
- FXML/CSS ada di `resources/com/mallfood/view/`. Gaya: `docs/ui-design.md`.
- Resto/admin wajib mengecek `Sesi` sebelum aksi, tapi **otorisasi final tetap di service**.
- Jangan menghitung total/pajak di controller — panggil `GrupPesanan`/`OrderService`.
