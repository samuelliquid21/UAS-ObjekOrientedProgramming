# Open Decisions — MallFood

Catatan keputusan desain yang **sudah final** maupun **belum final**. Tujuannya: tidak ada perubahan scope diam-diam, dan setiap keputusan bisa dilacak.

**Cara pakai:** setiap keputusan baru ditambahkan di sini sebelum diimplementasi. Status: `DIPUTUSKAN`, `TERBUKA`, `DITOLAK`.

---

## 1. Keputusan Final

| ID | Keputusan | Status | Alasan |
|---|---|---|---|
| D-01 | **Tanpa login/peran** | DIPUTUSKAN | Aplikasi self-service; fokus ke OOP & GUI |
| D-02 | **1 pesanan = 1 restoran** | DIPUTUSKAN | Menghindari keranjang lintas resto yang rumit |
| D-03 | **Titik ambil seragam "Gate 1"** | DIPUTUSKAN | Menyederhanakan alur & status |
| D-04 | **Tanpa kurir/delivery** | DIPUTUSKAN | Sesuai scope PRD |
| D-05 | Metode bayar **Tunai & Transfer** | DIPUTUSKAN | Bukti interface + polymorphism |
| D-06 | Status: `DIPROSES → SIAP_GATE_1 → SELESAI` (+`DIBATALKAN`) | DIPUTUSKAN | Alur jelas untuk demo |
| D-07 | Realtime **LISTEN/NOTIFY + fallback polling** | DIPUTUSAN | Sesuai spesifikasi; fallback aman saat demo |
| D-08 | Teks UI **Bahasa Indonesia** | DIPUTUSAN | Konsisten & mudah dinilai |
| D-09 | Package dasar `com.mallfood` | DIPUTUSAN | Konsisten di semua kelas |
| D-10 | 3 layar utama + **Monitor** (bonus) | DIPUTUSAN | Memenuhi ≥3 layar + nilai tambah realtime |
| D-11 | Nama class domain **Indonesia**, teknis **Inggris** | DIPUTUSAN | Mengikuti contoh `AGENTS.md` |

---

## 2. Keputusan Terbuka

| ID | Pertanyaan | Opsi | Rekomendasi | Dampak |
|---|---|---|---|---|
| O-01 | Detail subclass Makanan/Minuman di DB | (a) kolom nullable `level_pedas/porsi/ukuran/suhu`; (b) satu kolom `JSONB` | **(a)** simpel & mudah di-query | Perlu keputusan sebelum `schema.sql` |
| O-02 | Cara membuat `kode_pesanan` | (a) counter harian di `OrderService`; (b) `SEQUENCE` PostgreSQL | **(a)** mudah dibaca saat demo | Pengaruh ke repository |
| O-03 | Pengurangan stok | (a) saat checkout di `OrderService`; (b) trigger DB | **(a)** logika bisnis terlihat OOP | Butuh transaksi DB |
| O-04 | Sumber konfigurasi | (a) `.env` + library dotenv; (b) environment variable sistem | **(b)** tanpa dependency baru | Kemudahan setup |
| O-05 | Layar Monitor | (a) jendela terpisah; (b) tab di aplikasi | **(a)** lebih meyakinkan saat demo | Sedikit menambah kompleksitas |
| O-06 | DB saat demo | (a) lokal; (b) cloud (Neon/Supabase) | **(a)** bila satu laptop; **(b)** bila lintas mesin | Setup & koneksi |
| O-07 | `DIBATALKAN` dipakai? | (a) ya; (b) tidak | **(a)** melengkapi state diagram | Tambah tombol/aksi |

---

## 3. Keputusan yang Ditolak

| ID | Usulan | Alasan ditolak |
|---|---|---|
| X-01 | Menambah kurir/delivery | Di luar scope PRD; menyulitkan |
| X-02 | Login merchant/admin | Tidak perlu untuk rubric; menyita waktu |
| X-03 | Aplikasi web/mobile | Target tugas = desktop JavaFX |

---

## 4. Format Menambah Keputusan

```
### O-XX — <judul>
- Tanggal: <yyyy-mm-dd>
- Pengusul: <nama>
- Konteks: <kenapa perlu diputuskan>
- Opsi: <a/b/c>
- Keputusan: <pilihan> (DIPUTUSKAN) / belum
- Konsekuensi: <dampak ke kode/dokumen>
```
