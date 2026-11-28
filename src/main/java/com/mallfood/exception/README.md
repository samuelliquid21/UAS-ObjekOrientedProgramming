# exception/ — Exception Kustom (Backend)

- `StokHabisException.java` — stok tidak cukup.
- `InputTidakValidException.java` — input tidak valid (mis. qty ≤ 0).
- `PembayaranKurangException.java` — nominal < total.

Aturan: pesan error jelas & ramah; ditangkap controller untuk ditampilkan ke UI.
