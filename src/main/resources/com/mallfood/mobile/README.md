# resources/com/mallfood/mobile/ — Web HP & Layar TV (Frontend)

Dilayani oleh `api/ApiServer.java`:

- `http://<IP>:8080/` → web HP
- `http://<IP>:8080/antrean` → Layar Antrean TV

Isi:
- `index.html` — katalog resto, menu, keranjang, checkout (M1 + M2).
- `status.html` — tracking pesanan per resto (M3).
- `antrean.html` — Layar Antrean TV (T1).
- `app.js` — fetch API, render, SSE, Web Notification.
- `antrean.js` — auto-refresh layar TV.
- `style.css` — mengikuti `docs/ui-design.md` bagian 9.

Aturan:
- **Tanpa logika bisnis.** Semua aturan (subtotal, pajak 10%, stok, pembayaran) dihitung server.
- Jangan memakai `innerHTML` untuk data dari server — pakai `textContent` (anti XSS).
- Notifikasi: minta izin `Notification.requestPermission()` saat checkout.
- Wajib ada fallback polling 3 detik jika SSE putus.
- Tanpa CDN wajib — harus tetap jalan offline di jaringan lokal.
- **Satu kartu per resto** di `status.html` — status tiap resto bisa berbeda.
- Layar TV **tidak** menampilkan nomor HP atau total.
