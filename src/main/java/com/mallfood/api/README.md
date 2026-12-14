# api/ — HTTP Server untuk Web HP & Papan TV (Backend)

Isi:
- `ApiServer.java` — start `com.sun.net.httpserver.HttpServer` di port **8080**, menyajikan API JSON + file statis dari folder `web/`.
- `Json.java` — serializer JSON kecil (tanpa dependency).

Endpoint utama:
- `GET /api/resto` — daftar resto + URL web.
- `GET /api/resto/{kode}` — detail resto + menu.
- `GET /api/resto/{kode}/menu` — menu resto.
- `GET /api/antrean/{kode}` — antrean TV per resto (`disiapkan` + `siap`).
- `GET /api/pesanan?nomor=...` — tracking pesanan per nomor.
- `POST /api/pesanan` — checkout dari web.
- Statis: `/`, `/r/{kode}`, `/antrean/{kode}`, `/status?nomor=...`.

Aturan:
- Handler **hanya**: baca request → panggil service → tulis JSON.
- **Tidak ada** SQL dan **tidak ada** logika bisnis di sini.
- Semua teks dari DB di-escape sebelum masuk HTML/JSON.
- Papan TV hanya menerima data publik: nomor antrean, nama resto, counter, status.
- Tidak ada SSE/websocket; web memakai polling ±3 detik.
