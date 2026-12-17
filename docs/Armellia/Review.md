# Review CTA MallFood

## Bukti tampilan

| File | Tampilan |
|---|---|
| [AdminPanel.png](AdminPanel.png) | Dashboard admin setelah login dengan menu Kiosk, Pencairan, dan Laporan Penjualan |
| [RestoPanel.png](RestoPanel.png) | Form login restoran dengan kolom username dan password yang sejajar |
| [KioskPanel.png](KioskPanel.png) | Tampilan awal kiosk yang dirender dengan katalog kosong |
| [Mobile.png](Mobile.png) | Tampilan awal pelacakan pesanan di Edge pada 390 × 844 |

Screenshot Admin dan Resto berasal dari tab [ss di Google Docs laporan](https://docs.google.com/document/d/1oE-zJhQDHSRx4ZVgxqbuX_f-9VOC6kUIDxXgSl0zHfk/edit?tab=t.rtdhcmp1nbp8). Resolusi kedua gambar 1920 × 1080.

## Hasil uji PostgreSQL

Uji manual MallFood dengan PostgreSQL lokal dikonfirmasi lulus untuk Kelola Kiosk, Pencairan, dan Laporan Penjualan. Hasil berikut mencakup uji ulang dialog validasi.

| No. | Fitur | Langkah uji | Hasil yang diharapkan | Hasil aktual |
|---|---|---|---|---|
| 1 | Kelola Kiosk | Login sebagai admin, buka **Kiosk**, lalu pilih **Muat ulang**. | Daftar unit dari database tampil dengan ID, lokasi, status online, versi, dan waktu terakhir aktif. | Lulus. Daftar kiosk tampil setelah dimuat ulang. |
| 2 | Kelola Kiosk | Pilih **Tambah kiosk**, isi ID baru, lokasi, status online, dan versi, lalu simpan dan muat ulang. | Unit baru tetap tampil setelah daftar dimuat ulang. | Lulus. Kiosk baru tampil setelah ditambahkan dan daftar dimuat ulang. |
| 3 | Kelola Kiosk | Edit lokasi, status online, dan versi unit yang sudah ada. Simpan, lalu muat ulang. | Nilai baru tersimpan. ID dan waktu terakhir aktif (`last_seen`) tetap sama selama pengujian tanpa pembaruan dari unit. | Lulus. Lokasi berhasil diubah dari lantai 2 ke lantai 1. Skenario edit kiosk dikonfirmasi lulus pada uji ulang. |
| 4 | Kelola Kiosk | Kosongkan lokasi saat menambah atau mengedit unit, lalu simpan. | Aplikasi menampilkan pesan validasi dan data sebelumnya tetap utuh. | Lulus. Dialog lokasi wajib diisi tampil dan lokasi sebelumnya tetap tersimpan. |
| 5 | Pencairan | Pilih periode yang memuat penjualan lunas dan belum dicairkan. Klik **Buat untuk periode**. | Pencairan dibuat per restoran yang memenuhi syarat dan muncul dengan status `MENUNGGU`. Jika penjualan Rp40.000, komisi Rp4.000 dan nilai bersih Rp36.000. | Lulus. Tiga pencairan dibuat. Penjualan R03 Rp54.000 menghasilkan komisi Rp5.400 dan nilai bersih Rp48.600. |
| 6 | Pencairan | Coba buat lagi pencairan untuk periode sama atau tumpang tindih. | Restoran yang sudah memiliki pencairan pada periode tumpang tindih dilewati. | Lulus. Periode yang sama tidak membuat pencairan tambahan dan dialog pemberitahuan tampil. |
| 7 | Pencairan | Pilih satu pencairan dan gunakan **Lanjutkan status** dua kali. Muat ulang daftar. | Status berubah dari `MENUNGGU` ke `DIPROSES`, lalu `TERKIRIM`, dan tetap tersimpan setelah dimuat ulang. | Lulus. Status pencairan berhasil dilanjutkan. Setelah dimuat ulang, pencairan R03 tampil sebagai TERKIRIM. |
| 8 | Laporan Penjualan | Buka **Laporan Penjualan**, isi tanggal awal dan akhir yang mencakup pesanan lunas, lalu klik **Muat ulang**. | Jumlah transaksi dan subtotal penjualan tampil per restoran untuk tanggal yang dipilih. Pesanan yang dibatalkan atau belum lunas dikecualikan. | Lulus. Rekap per restoran diperbarui setelah pesanan berubah dan laporan dimuat ulang. |
| 9 | Laporan Penjualan | Buat dan lunasi dua pesanan dari restoran berbeda, lalu muat ulang laporan. | Jumlah transaksi dan subtotal masing-masing restoran bertambah sesuai pesanan lunasnya. | Lulus. Dua pesanan lunas dari restoran berbeda masuk ke rekap setelah laporan dimuat ulang. R01 tampil dengan 5 transaksi dan Rp368.000, sedangkan R03 tampil dengan 2 transaksi dan Rp86.000. |
| 10 | Laporan Penjualan | Masukkan tanggal akhir sebelum tanggal awal, lalu klik **Muat ulang**. | Pesan validasi rentang tanggal muncul. | Lulus. Rentang 17 Desember sampai 1 Desember ditolak dan dialog validasi tampil pada uji ulang. |

Kompilasi Java dan uji layout Swing untuk form login Admin dan Resto lulus. Saat diuji manual, tombol putih **Cek status di web** pada layar sambutan kiosk juga sudah terlihat utuh.
