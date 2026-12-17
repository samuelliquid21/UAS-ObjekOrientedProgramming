# MallFood · Implementasi redesign

Branch `feature/ui-redesign`. Acuan visual adalah file desain Figma MallFood, terutama halaman *Design System*, *Kiosk*, *Varian 2*, *Mobile*, *Resto*, *Admin*, dan *TV Display*. Implementasi memakai Java Swing/FlatLaf dan HTML/CSS/JavaScript yang sudah ada.

## Pemetaan frame

| Area Figma | Layar aplikasi | Cakupan dan selisih |
| --- | --- | --- |
| Kiosk 01–05 dan Varian 2 01–05 | Welcome, tipe pesanan, katalog restoran/menu, detail produk, keranjang | Kiosk memiliki layout lanskap dan adaptasi potret. Dialog detail memakai produk, deskripsi, harga, dan stok dari model dan tombolnya memakai aksi tambah yang sama. Shortcut restoran dari layar awal tetap tersedia. Kategori berasal dari menu. Foto contoh dan promosi di Figma tidak dipasangkan ke produk database. |
| Kiosk 06–14 dan Varian 2 06–14 | Pembayaran dan layar berhasil | Metode QRIS, kartu, dan kasir memakai pilihan pada layar pembayaran existing. Error tetap memakai dialog. Checkout simulasi existing belum memiliki layar scan QR/kartu atau status pemrosesan terpisah. Alur notifikasi pelanggan dan pencetakan struk belum tersedia sebagai layar aplikasi. |
| Varian 2 15 | Admin > Dashboard | Memakai dashboard Admin dan angka existing. Frame potret ini bukan mode admin tambahan. |
| Mobile 01, 04, 05, 07, 08 | `/status`, `/`, `/r/{kode}` | Pelacakan, jelajah restoran, menu dan antrean restoran, status ketika memuat, dan saat gagal. Total, pajak, status bayar, dan progres tiap resto berasal dari API. |
| Mobile 02, 03, 06 | Pelacakan | Bukti transaksi yang sudah tersedia tetap tampil di ringkasan. Riwayat notifikasi, notifikasi kosong, dan halaman bukti pesanan terpisah belum tersedia. |
| Resto 01–05 dan 08 | Login Resto, Pesanan Masuk, Kasir POS, Kelola Menu, Dashboard | Alur dan data existing memakai tema yang sama. Pembayaran POS tetap memakai formulir existing. Frame konfirmasi siap terpisah belum memiliki layar sendiri. |
| Resto 06, 07, 09 | Pesanan Masuk | Status siap dan diproses ditampilkan dalam kolom Kanban. Pesanan selesai tercatat melalui aksi diambil. Filter dan daftar selesai khusus pada Figma belum tersedia. |
| Admin 01, 02, 08, 10, 11 | Login Admin, Dashboard, Restoran & Website | Dashboard memakai jumlah restoran/menu dan grafik menu per kategori. Pengelolaan status, web restoran, tambah restoran, dan tambah akun mengikuti alur existing. Detail dan persetujuan restoran khusus belum tersedia. |
| Admin 03–07, 09, 12, 13 | — | Perangkat kiosk, pencairan, transaksi platform, laporan penjualan, dan dashboard per restoran belum tersedia sebagai halaman Admin. |
| TV 01–02 | `/antrean`, `/antrean/{kode}`, tab Antrean desktop | Kolom disiapkan/siap, nomor, counter, jam TV, dan polling existing. Banner pemanggilan khusus belum tersedia. |

## Sistem visual

`UiTheme.java` mengatur tema desktop. `web/mallfood.css` memuat token dan tema web di atas CSS dasar existing sehingga dapat dipakai tanpa membangun ulang Tailwind. Fon Fredoka dan Plus Jakarta Sans disertakan dengan lisensinya. Ilustrasi maskot disusun dari lapisan vektor Figma dan disimpan sebagai aset gambar dekoratif, sementara kontrol dan data tetap dirender oleh aplikasi.

## Perlindungan dan menjalankan aplikasi

- Database, migration, seeder, konfigurasi koneksi, model, repository, service, autentikasi, otorisasi, dan kontrak API tidak berubah. `Main.java` berubah pada dimensi minimum jendela saja.
- Jalankan `./run.sh` dari root repository menggunakan Git Bash atau Bash dengan JDK dan konfigurasi PostgreSQL existing. Lihat [panduan setup](setup-dev.md) untuk langkah PowerShell dan dependency JAR.
- Jendela desktop menyediakan Kiosk, Panel Resto, Panel Admin, dan Antrean. Web tersedia di `http://localhost:8080/`, pelacakan di `/status`, dan TV di `/antrean`.
- Untuk database yang sudah tersedia, langsung jalankan aplikasi. Pengujian redesign memakai database pengujian yang terisolasi.

## Verifikasi

- Build baseline dan redesign berhasil dengan JDK 26, FlatLaf 3.5.4, dan PostgreSQL JDBC 42.7.8. Aplikasi desktop dan server web berhasil dijalankan.
- `SmokeTest` dan `E2ETest` lulus sebelum dan sesudah redesign. Skenario E2E membaca menu nyata dari seed, melakukan checkout, memeriksa hasil total dan stok, lalu memindahkan pesanan dari baru ke diproses, siap, dan diambil.
- Pengujian Swing memakai database uji untuk tambah produk dari detail, perubahan jumlah keranjang, checkout kiosk, login Resto/Admin, perubahan ketersediaan menu, pembayaran POS, perpindahan status pesanan, serta navigasi dashboard dan antrean.
- Pengujian Edge mencakup direktori restoran, detail resto/menu, pelacakan nomor dan total, error pelacakan, navigasi pada viewport ponsel, dan antrean global serta per resto.
- Perbandingan `pg_dump --schema-only` untuk baseline dan redesign identik. Git diff area backend, database, dan konfigurasi koneksi kosong. Data yang dipakai pengujian berasal dari database PostgreSQL sementara.

### Uji ulang alur pada branch redesign

Acuan skenario adalah [Hasil QA MallFood — Demas](hasil-qa-demas.md). Build dengan target Java 17, `SmokeTest`, `E2ETest`, otomasi Swing, dan otomasi Edge lulus. Seluruh transaksi baru dijalankan di PostgreSQL uji terpisah.

- **Kiosk dan pesanan.** Tambah menu dari dialog detail, ubah jumlah, checkout, dan tampilan nomor diuji di Swing. Checkout lintas restoran lewat service menghasilkan subtotal Rp55.000, pajak Rp5.500, dan total Rp60.500. Database mencatat satu pembayaran untuk dua pesanan. Nominal kurang dan stok yang berubah ditolak tanpa membuat grup tambahan.
- **Resto dan antrean.** Akun R01 masuk, mengubah status lewat tombol panel, dan melihat pesanan baru tanpa menekan Muat ulang. Service menolak aksi lintas restoran dan transisi langsung dari Baru ke Siap. Edge menampilkan status R01 dan R02 yang berbeda untuk nomor yang sama. Papan global dan papan per restoran ikut diperiksa.
- **Menu dan website.** Penambahan dan perubahan stok diuji lewat service. Pembatalan dan konfirmasi hapus diuji lewat dialog Swing. Tombol tutup dan buka website diuji di Swing, dan hasilnya diperiksa melalui flag di API.
- **Batas uji ulang.** Pemeriksaan memakai otomasi UI, service, API, dan PostgreSQL. Skenario nominal kurang, stok berubah, serta tambah/ubah menu belum diulang lewat formulir manual. Tampilan browser saat website restoran ditutup belum diulang pada putaran ini.

