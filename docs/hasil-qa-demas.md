# Hasil QA MallFood — Demas

Uji 15 Desember 2026 pada `9f9f4fa` (`feat/a3-service`). Aplikasi desktop dijalankan dari build target Java 17. Kiosk, Panel Resto, Antrean, dan halaman web diuji dengan PostgreSQL 18 terpisah yang diisi `schema.sql` dan `seed.sql`. Pembayaran kasir memakai simulasi lokal.

**Ringkasan**

- **14 lulus** setelah uji ulang pembaruan otomatis di Panel Resto. Pemeriksaan di layar dilengkapi verifikasi database atau service untuk aturan yang tidak dapat dipanggil langsung dari layar.
- **1 lulus sebagian di layar** untuk kelola menu. Tambah dan ubah berhasil lewat Panel Resto. Hapus hanya diuji langsung lewat `MenuService` pada menu uji yang sama.

## Tabel pengujian

| No. | Skenario | Langkah dan hasil yang diharapkan | Hasil aktual |
|---|---|---|---|
| 1 | Tambah menu ke keranjang | Tambah satu Salmon Teriyaki dari Muyami Sushi. Nama dan jumlah tampil di keranjang. | **Lulus.** `1x Salmon Teriyaki` muncul dengan harga Rp45.000. |
| 2 | Checkout lintas restoran | Tambah Iced Oolong Tea dari Sakura Ramen ke keranjang yang sama dan bayar sekali. | **Lulus.** Kiosk menampilkan dua pesanan dari dua restoran untuk `A-001`. Database mencatat satu grup, dua pesanan, dan satu pembayaran. |
| 3 | Pajak 10% | Periksa subtotal, pajak, dan total di ringkasan Kiosk. | **Lulus.** Rp55.000 + Rp5.500 = Rp60.500. |
| 4 | Pembayaran kurang | Pilih Kasir, masukkan Rp60.499 untuk tagihan Rp60.500, lalu klik **Bayar sekarang**. | **Lulus.** Dialog menampilkan “Uang tunai kurang dari total pembayaran.” Nominal bisa dikoreksi pada keranjang yang sama dan tidak ada transaksi tambahan. |
| 5 | Stok kurang dan stok berubah sebelum checkout | Coba tambah dua `AAA Uji Stok` saat stok satu. Setelah satu masuk keranjang, ubah stok menu menjadi nol dari Panel Resto dan coba bayar. | **Lulus.** Penambahan kedua ditolak dengan sisa satu. Checkout membaca stok terbaru, menampilkan sisa nol, dan tidak membuat transaksi. |
| 6 | Checkout valid | Bayar pesanan lintas resto sebesar Rp60.500. Layar sukses harus menampilkan nomor antrean. | **Lulus.** Layar menampilkan `A-001`, total Rp60.500 dan dua pesanan. Database menunjukkan `LUNAS`. |
| 7 | Login restoran | Masuk dengan akun demo `resto01`. Dashboard harus menampilkan restoran dan counter yang sesuai. | **Lulus.** Dasbor menampilkan Muyami Sushi, Counter 1. |
| 8 | Hak akses antarrestoran | Lihat `A-001` sebagai R01, lalu periksa penolakan perubahan status pesanan R02 dengan akun yang sama di `OrderService`. | **Lulus.** Panel hanya menampilkan Salmon Teriyaki milik R01. Service melempar `AksesDitolakException` ketika akun R01 meminta perubahan pada bagian R02. |
| 9 | Transisi status tidak sah | Periksa aksi untuk status `BARU`, coba `BARU → SIAP` di service, lalu jalankan aksi yang sah di panel. | **Lulus.** Panel menampilkan **Terima** pada `BARU`. Service menolak lompatan langsung. `A-001` berpindah ke **Diproses** lalu **Siap diambil** melalui tombol panel. |
| 10 | Pesanan masuk otomatis | Biarkan sesi R01 di halaman **Pesanan Masuk**, lalu buat pesanan R01 dari proses checkout kedua. | **Lulus pada uji ulang.** Sebelum perbaikan, `A-002` baru muncul setelah diklik **Muat ulang**. Dengan polling tiga detik, `A-003` muncul sendiri di kolom **Baru**, lalu pindah ke **Diproses** saat diklik **Terima**. |
| 11 | Nomor di papan antrean | Tandai bagian R01 pada `A-001` siap, lalu buka tab **Antrean** untuk R01. | **Lulus.** `A-001` dan Counter 1 tampil di kolom **Siap diambil**. |
| 12 | Tracking per restoran | Buka `/status?nomor=A-001` setelah bagian R01 siap dan bagian R02 masih baru. | **Lulus.** Browser menampilkan Muyami Sushi, Counter 1, **Siap Diambil**, serta Sakura Ramen, Counter 2, **Pesanan Diterima**. |
| 13 | Website restoran tutup dan buka kembali | Klik **Tutup website** untuk R01 di Panel Resto. Buka halaman R01, aktifkan kembali, lalu muat ulang halaman web. | **Lulus.** Saat tutup, browser menampilkan “Website resto ditutup”. Setelah dibuka lagi, nama restoran dan daftar menu tampil kembali. |
| 14 | Tambah, ubah, dan hapus menu | Buat `AAA Uji Stok` dengan stok satu. Ubah stok menjadi nol, lalu hapus menu uji tanpa transaksi. | **Parsial di layar.** Tambah dan ubah berhasil lewat Panel Resto. Stok nol terverifikasi di database. Hapus lulus melalui `MenuService`; tombol **Hapus** belum diuji sampai konfirmasi di GUI. |
| 15 | Nomor antrean unik | Buat dua checkout berurutan pada hari yang sama. | **Lulus.** Kiosk menampilkan `A-001` dan `A-002`. Database hanya berisi dua grup tersebut. |

## Temuan untuk perbaikan UI dan backend

- **Panel Resto.** `RestoPanel` sekarang membaca daftar pesanan di background setiap tiga detik selama papan terlihat. Uji ulang memakai checkout simulasi di proses Java terpisah agar halaman **Pesanan Masuk** tetap terbuka selama pesanan dibuat.
- **Kiosk.** Di layar awal, label tombol **Cek status di web** tidak terbaca pada latar putih. Di layar pembayaran berhasil, simbol pada lingkaran hijau tampil sebagai kotak, sehingga perlu diganti dengan ikon yang dapat dirender pada Windows.

Acuan skenario mengikuti `docs/laporan.md` §6.2. Hasil ini menggantikan catatan awal yang dibuat sebelum perubahan checkout pada commit `3bd9a52`.
