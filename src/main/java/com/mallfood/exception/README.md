# exception/ — Exception Kustom (Backend)

- `StokHabisException.java` — stok tidak cukup.
- `InputTidakValidException.java` — input tidak valid (qty ≤ 0, transisi status liar).
- `PembayaranKurangException.java` — nominal < total.
- `AksesDitolakException.java` — resto mencoba mengubah pesanan resto lain, atau peran tidak berhak.

Aturan: pesan error jelas & ramah; ditangkap controller/handler untuk ditampilkan ke UI.
