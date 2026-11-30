# realtime/ — LISTEN/NOTIFY (Backend)

Isi:
- `OrderNotifier.java` — `LISTEN pesanan_channel`, baca `PGConnection.getNotifications()` di thread sendiri.
- `NotifikasiListener.java` — interface callback satu method (`onPesananBerubah`).

Aturan:
- Payload notifikasi hanya `kode_pesanan` + `kode_resto` + `status` (tanpa PII, tanpa nomor HP).
- Callback UI wajib dibungkus `Platform.runLater`.
- Sediakan fallback polling (Timeline 3 detik) untuk panel resto dan layar TV.
- Detail: `docs/deployment.md` bagian 7.
