# view/kiosk/ — digabung ke `KioskPanel.java`

Folder ini bukan implementasi aktif. Kiosk ada di
`src/main/java/com/mallfood/view/KioskPanel.java` dengan alur **5 langkah**:

1. Layar utama
2. Tipe pesanan (Makan di Sini / Bawa Pulang)
3. Pilih resto & menu (keranjang boleh lintas resto)
4. Keranjang + pembayaran (QRIS / KARTU / KASIR)
5. Nomor antrean / selesai

Aturan: target sentuh ≥56 px, nomor antrean besar, tanpa perhitungan total/pajak
di panel (panggil `OrderService`).
