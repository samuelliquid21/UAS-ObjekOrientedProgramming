# resources/com/mallfood/mobile/ — dipindah ke `web/`

Aset web sekarang ada di **folder `web/`** di root proyek (lihat `STRUKTUR_PROYEK.md`),
supaya jelas terpisah dari source Java desktop.

- `web/index.html` — katalog resto + cek status
- `web/status.html` — tracking per resto
- `web/antrean.html` — papan antrean TV
- `web/style.css`, `web/app.js`, `web/antrean.js`

Dilayani oleh `api/ApiServer.java`:

- `http://localhost:8080/` → katalog + cek status
- `http://localhost:8080/status?nomor=A-001` → tracking
- `http://localhost:8080/antrean` → papan TV

Folder ini hanya menyimpan README lama; **jangan** menambah file web di sini.
