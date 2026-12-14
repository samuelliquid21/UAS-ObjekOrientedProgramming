# view/ — Frontend Desktop (Java Swing + FlatLaf)

Satu `JFrame` dengan `JTabbedPane` berisi **4 tab**:

- `KioskPanel.java` — kiosk self-order 5 langkah (welcome → tipe → menu → keranjang → bayar → sukses).
- `RestoPanel.java` — login, dashboard, pesanan masuk (kanban 3 kolom), kasir (POS), kelola menu, toggle website.
- `AdminPanel.java` — login, dashboard, daftar restoran, toggle web/aktif, tambah restoran/akun.
- `AntreanPanel.java` — papan antrean TV per resto (pilih resto, 2 kolom, auto-refresh 3 detik).
- `theme/UiTheme.java` — token warna/font + komponen reusable (`primaryButton`, `pill`, `statCard`, `BarChart`, `RoundedPanel`, `PlaceholderField`).

Folder `admin/`, `kiosk/`, `resto/`, `components/` hanya README lama; implementasi nyata ada di panel-panel di atas.

Aturan:
- **Tidak ada logika bisnis/SQL.** Event handler hanya memanggil service.
- Validasi format boleh; validasi bisnis di service.
- Operasi DB jangan memblokir Event Dispatch Thread (`SwingUtilities.invokeLater`; `javax.swing.Timer` untuk refresh).
- Gaya memakai `UiTheme` + `docs/ui-design.md`; jangan bikin style ad-hoc tersebar.
- URL web lewat `com.mallfood.util.AppUrl`, bukan `localhost` hardcoded.
- Jangan menghitung total/pajak di panel — panggil `GrupPesanan`/`OrderService`.
