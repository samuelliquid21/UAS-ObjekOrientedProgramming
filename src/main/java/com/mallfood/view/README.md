# view/ — JavaFX Controller (Frontend)

Isi:
- `MainApp.java` — inisialisasi Stage/Scene.
- `ScreenManager.java` — navigasi 3 layar + Monitor.
- `PilihRestoController`, `CheckoutController`, `StatusController`, `MonitorController`.

Aturan:
- **Tidak ada logika bisnis/SQL.** Event handler hanya memanggil service.
- Validasi format boleh; validasi bisnis di service.
- Operasi DB jangan memblokir FX thread (`Task`/`Platform.runLater`).
- FXML/CSS ada di `resources/com/mallfood/view/`. Gaya: `docs/ui-design.md`.
