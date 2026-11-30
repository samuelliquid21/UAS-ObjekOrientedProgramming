# api/ — HTTP Server untuk Web HP & Layar TV (Backend)

Isi:
- `ApiServer.java` — start `com.sun.net.httpserver.HttpServer` di `APP_HOST:APP_PORT`.
- `SseBroadcaster.java` — kirim event perubahan status ke web HP & TV.
- `Json.java` — serializer JSON kecil (tanpa dependency).
- `handler/` — `KatalogHandler`, `PesananHandler`, `TrackingHandler`, `AntreanHandler`, `EventHandler`.

Aturan:
- Handler **hanya**: baca request → panggil service → tulis JSON.
- **Tidak ada** SQL dan **tidak ada** logika bisnis di sini.
- Semua teks dari DB di-escape sebelum masuk HTML/JSON.
- Layar TV hanya boleh menerima data publik: nomor antrean, nama resto, counter, status.
- Endpoint & format: `docs/technical-spec.md` bagian 6.
