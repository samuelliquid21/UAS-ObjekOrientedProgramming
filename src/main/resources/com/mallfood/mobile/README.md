# resources/com/mallfood/mobile/ — dipindah ke `web/`

Aset web sekarang ada di **folder `web/`** di root proyek.

- `web/index.html` — katalog resto + cek status
- `web/resto.html` — menu + antrean per resto
- `web/status.html` — tracking per pesanan
- `web/antrean.html` — papan antrean TV per resto
- `web/style.css` (hasil build Tailwind), `web/tailwind-input.css`, `web/tailwind.config.js`
- `web/app.js`, `web/antrean.js`

Dilayani oleh `api/ApiServer.java`:

- `http://localhost:8080/` → katalog + cek status
- `http://localhost:8080/r/R01` → resto
- `http://localhost:8080/status?nomor=A-001` → tracking
- `http://localhost:8080/antrean/R01` → papan TV per resto

Folder ini hanya menyimpan README lama; **jangan** menambah file web di sini.
