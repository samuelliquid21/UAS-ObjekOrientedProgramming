# view/resto/ — digabung ke `RestoPanel.java`

Folder ini bukan implementasi aktif. Panel resto ada di
`src/main/java/com/mallfood/view/RestoPanel.java`:

- Login resto
- Dashboard (stat pesanan, grafik status, pesanan terbaru)
- Pesanan masuk (kanban: Baru / Diproses / Siap diambil)
- Kasir (POS): pilih menu, keranjang, tipe pesanan, bayar
- Kelola menu (tambah/ubah/nonaktifkan/hapus)
- Toggle website resto (`/r/{kode}`, `/antrean/{kode}`)

Aturan: hanya pesanan restonya (otorisasi di service), ubah status lewat
`OrderService`, refresh berkala ±3 detik.
