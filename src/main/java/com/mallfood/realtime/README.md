# realtime/ — LISTEN/NOTIFY (Backend)

Isi: `OrderNotifier.java`
- `LISTEN pesanan_channel`, baca `PGConnection.getNotifications()`.
- Teruskan event ke UI via callback; callback UI memakai `Platform.runLater`.
- Sediakan fallback polling (Timeline 2 detik).

Aturan: payload notifikasi hanya `kode_pesanan` + `status`. Detail: `docs/deployment.md`.
