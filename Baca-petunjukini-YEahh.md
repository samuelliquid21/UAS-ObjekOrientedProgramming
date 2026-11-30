# 🚀 DOKUMEN PANDUAN KERJA TIM & ALOKASI MODUL
## Project Mall Food Court Management System

---

## 📌 1. PRINSIP UTAMA & PENYESUAIAN TIM

1. **Prioritas Fondasi:** Sardenggan (A2) dan Demaz (A3) memegang arsitektur & fondasi utama. Modul ini wajib selesai lebih awal agar modul visual/UI tidak *stuck*.
2. **Penyeimbangan Beban Kerja:** Layar Kiosk 7–10 **dipindahkan dari Amel ke Reyhan** untuk menyeimbangkan beban tugas pembuatan antarmuka (UI).
3. **Fleksibilitas Peran Database:** Jika Sardenggan kurang menguasai PostgreSQL/SQL, **segera tukar posisi dengan Demaz**. Modul A2 adalah kunci pertama; jika A2 terlambat, seluruh anggota tim (A1, A3, A4) tidak bisa bekerja.

---

## 📊 2. TABEL RINGKASAN ALOKASI BEBAN KERJA

| Nama Member | Peran & Kode | Scope Folder | Est. File | Est. Beban | Branch Git |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **Sardenggan** | **A2 — Database & API** | `database/`, `repository/`, `realtime/`, `api/`, `pom.xml` | ±29 | 13 | `feat/a2-database` |
| **Demaz** | **A3 — Service & Wiring** | `service/`, `exception/`, `app/` | ±13 | 10 | `feat/a3-service` |
| **Amel** | **A1 — Model & Kiosk/Web** | `model/`, `model/enums/`, `view/kiosk/` (Layar 1–6), `resources/.../mobile/` | ±45 | 12 | `feat/a1-model-kiosk` |
| **Reyhan** | **A4 — Desktop Resto/Admin** | `view/resto/`, `view/admin/`, `view/components/`, `view/kiosk/` (Layar 7–10), `resources/view/` | ±27 | 16 | `feat/a4-desktop` |

---

## 🎯 3. MATRIKS TITIK TEMU & MILESTONE HARIAN (WAJIB DIPEGANG)

| Target Hari | Penanggung Jawab | Bukti Selesai (*Definition of Done*) | Keterangan & Ketergantungan |
| :---: | :--- | :--- | :--- |
| **Hari 1** | **Sardenggan** | `mvn compile` HIJAU + DB 11 tabel terisi via PostgreSQL | Menentukan kelancaran build seluruh tim |
| **Hari 2** | **Sardenggan** | `curl localhost:8080/api/resto` mengembalikan data JSON 6 resto | Data REST API siap dikonsumsi |
| **Hari 3** | **Amel → Demaz** | Modul `model/` selesai 100%, `OrderService` bisa mulai ditulis | Demaz menunggu paket model dari Amel |
| **Hari 3** | **Demaz → Semua** | Fitur *Checkout* berhasil menghasilkan nomor antrean (misal: `A-001`) | Integrasi aliran transaksi dasar |
| **Hari 4** | **Sardenggan** | Repository lengkap, aplikasi sukses menyimpan pesanan permanen ke DB | Kestabilan persistence data |
| **Hari 5** | **Reyhan** | Layar Kiosk & Resto mampu menampilkan data riil dari database | Integrasi GUI ke Backend secara utuh |

⚠️ **PERINGATAN PENTING (GOLDEN RULE):**
> Jika pada **Hari Ke-3** fitur *checkout* belum berjalan, **STOP membuat layar baru!** Fokuskan seluruh tim untuk menyelesaikan integrasi lebih dulu. Kesalahan terbanyak tim adalah bekerja sendiri-sendiri dan baru sadar kode tidak menyambung pada Hari ke-12.

---

## 👤 4. RINCIAN TUGAS & ROADMAP KANG ANGGOTA

---

### 🗄️ 1. Sardenggan — A2 (Database & API)
* **Branch:** `feat/a2-database`
* **Interaksi Sistem:** Berbicara langsung ke **PostgreSQL**, dan menyediakan akses data ke semua anggota tim melalui layer **Repository**.
* **Daftar File:**
  * `pom.xml`
  * `database/schema.sql` (11 tabel + 2 trigger)
  * `database/seed.sql` (6 resto, 24 menu, 10 tambahan, 7 akun, 2 kiosk)
  * `repository/*.java` (9 interface)
  * `repository/impl/*.java` (9 Jdbc implementation)
  * `realtime/OrderNotifier.java`, `realtime/NotifikasiListener.java`
  * `api/ApiServer.java`, `api/Json.java`, `api/SseBroadcaster.java`
  * `api/handler/*.java` (5 handler)

#### 📅 Roadmap Pengerjaan:
* **Hari 1 (Wajib Selesai Sebelum Pulang):**
  1. `pom.xml` disetup hingga `mvn compile` statusnya **HIJAU**.
  2. `schema.sql` selesai dan dapat dieksekusi: `psql -d mallfood_db -f database/schema.sql`.
  3. `seed.sql` diisi. Password wajib di-hash (DILARANG *plaintext*!).
* **Hari 2:**
  * Buat 9 interface repository + implementasi `JdbcRestoran`, `JdbcMenuItem`, dan `JdbcPengguna` (Ditunggu oleh Demaz).
* **Hari 3 dst:**
  * Selesaikan sisa implementasi repository, `ApiServer`, `handler`, dan `OrderNotifier`.

#### ✅ Kriteria Selesai & Pantangan:
* **Selesai Jika:** `psql -d mallfood_db -c "select count(*) from menu_item"` menghasilkan **24**, dan perintah `curl localhost:8080/api/resto` mengembalikan JSON berisi 6 restoran.
* 🚫 **DILARANG:** Menggunakan `Statement` biasa (wajib `PreparedStatement`), menyambung string SQL manual (mencegah SQL Injection), atau menyimpan password dalam bentuk *plaintext*.

---

### ⚙️ 2. Demaz — A3 (Service & Wiring)
* **Branch:** `feat/a3-service`
* **Interaksi Sistem:** Berbicara ke **Model** (Amel) dan **Repository** (Sardenggan). Tidak diperbolehkan menulis query SQL langsung.
* **Daftar File:**
  * `exception/StokHabisException.java`
  * `exception/InputTidakValidException.java`
  * `exception/PembayaranKurangException.java`
  * `exception/AksesDitolakException.java`
  * `service/OrderService.java`, `service/AuthService.java`, `service/MenuService.java`, `service/LaporanService.java`, `service/PencairanService.java`
  * `app/Main.java`, `app/AppContext.java`, `app/AppConfig.java`, `app/DatabaseConfig.java`

#### 📅 Roadmap Pengerjaan:
* **Hari 1:** Selesaikan 4 custom exception (bisa langsung dikerjakan, tidak bergantung anggota lain).
* **Hari 2:** Selesaikan `AppConfig` (baca file `.env`, `PAJAK_PERSEN`, `KOMISI_PERSEN`) + `DatabaseConfig` (menunggu `pom.xml` dari Sardenggan).
* **Hari 3:** Pengerjaan `OrderService.tambahKeKeranjang` + validasi stok.
* **Langkah Selanjutnya:** Selesaikan aliran `checkout` → `ubahStatusPesanan` → `AuthService` → service lainnya → `AppContext`.

#### ✅ Kriteria Selesai & Pantangan:
* **Selesai Jika:** Transaksi pesanan yang mencakup 2 resto berbeda dapat menghasilkan **1 grup pesanan**, **2 pesanan resto**, **1 bukti pembayaran**, nomor antrean format **A-001**, hitungan pajak = 10% subtotal, serta resto lain **tidak dapat** mengubah status resto tetangga.
* 🚫 **DILARANG:** Menulis hardcode `0.10` di kode program! Wajib mengambil nilai via `AppConfig.getPajakPersen()`.

---

### 📦 3. Amel — A1 (Model & Kiosk/Web)
* **Branch:** `feat/a1-model-kiosk`
* **Interaksi Sistem:** Berbicara ke seluruh anggota tim. Class `model` buatanmu dipakai oleh Demaz, Reyhan, serta tampilan Kiosk/Web milikmu.
* **Daftar File:**
  * `model/enums/*.java` (8 file enum)
  * `model/MenuItem.java` (abstract), `model/Makanan.java`, `model/Minuman.java`, `model/Tambahan.java`
  * `model/Pengguna.java` (abstract), `model/Admin.java`, `model/AkunResto.java`
  * `model/Restoran.java`, `model/Kiosk.java`, `model/ItemKeranjang.java`
  * `model/GrupPesanan.java` (Core), `model/Pesanan.java` (Core)
  * `model/MetodePembayaran.java` (interface), `model/PembayaranQRIS.java`, `model/PembayaranKartu.java`, `model/PembayaranKasir.java`, `model/Pencairan.java`
  * `view/kiosk/*.fxml` + `*Controller.java` (Layar 1–6)
  * `resources/com/mallfood/mobile/` (`index.html`, `status.html`, `antrean.html`, `app.js`, `antrean.js`, `style.css`)

#### 📅 Roadmap Pengerjaan:
* **Hari 1:** Selesaikan 8 enum → `MenuItem` + `Makanan` + `Minuman` + `Tambahan`.
* **Hari 2:** Selesaikan class `Restoran`, `Kiosk`, `ItemKeranjang`, `Pengguna`, `Admin`, `AkunResto`.
* **Hari 3:** Selesaikan `GrupPesanan` + `Pesanan` + 3 class pembayaran. (Ditunggu oleh Demaz, jangan terlambat!).
* **Langkah Selanjutnya:** Kerjakan UI Kiosk layar 1–6, dilanjutkan tampilan Web Mobile + Web TV.

#### ✅ Kriteria Selesai & Pantangan:
* **Selesai Jika:** Package `model/` **TIDAK MEMILIKI** import dari `javafx.*`, `java.sql.*`, maupun `com.sun.net.httpserver.*`. Adanya satu saja import tersebut dapat merusak arsitektur.
* 💡 **Prinsip Utama Data:** Satu `GrupPesanan` berisi banyak `Pesanan`. Satu `Pesanan` = spesifik untuk satu resto. Jangan sampai terbalik!

---

### 💻 4. Reyhan — A4 (Desktop Resto/Admin)
* **Branch:** `feat/a4-desktop`
* **Interaksi Sistem:** Berbicara ke **JavaFX UI**. Mengelola 9 layar UI + Design System aplikasi.
* **Daftar File:**
  * `view/MainApp.java`, `view/ScreenManager.java`, `view/Sesi.java`
  * `view/resto/*.fxml` + `*Controller.java` (5 layar)
  * `view/admin/*.fxml` + `*Controller.java` (4 layar)
  * `view/kiosk/*.fxml` + `*Controller.java` (Layar 7–10, limpahan dari Amel)
  * `view/components/*.java`
  * `resources/com/mallfood/view/mallfood.css`

#### 📅 Roadmap Pengerjaan:
* **Hari 1 (Wajib Selesai):** Buat `mallfood.css` secara lengkap — warna Navy `#12306B`, Primary `#1F5FD0`, border radius, shadow, dan badge status. Kerjakan CSS ini dulu agar UI tidak perlu dirombak ulang di pertengahan jalan.
* **Hari 2:** Selesaikan `MainApp` + `ScreenManager` + `Sesi` (menunggu `pom.xml` dari Sardenggan).
* **Hari 3:** Selesaikan layar Login Resto + Login Admin.
* **Langkah Selanjutnya:** Papan resto 3 kolom → konfirmasi pesanan siap → kasir POS → kelola menu → 4 layar Admin.

#### ✅ Kriteria Selesai & Pantangan:
* **Selesai Jika:** Login resto masuk ke papan 3 kolom, tombol "Tandai Siap" memanggil method dari `OrderService` (bukan query SQL langsung), dan tabel pencairan menampilkan hitungan komisi 10% yang didapat dari `LaporanService`.
* 🚫 **DILARANG:** Menghitung total harga/pajak di dalam Controller, serta DILARANG menjalankan query `SELECT` di Controller!

---

## 🚫 5. REGULASI FILE KONFLIK (GIT MERGE LOCK)

Untuk mencegah terjadinya *merge conflict* pada Git setiap hari, **3 file inti di bawah ini hanya boleh diakses/diubah oleh 1 orang pemilik**:

| File Terkunci | Pemilik Tunggal | Prosedur Jika Butuh Perubahan |
| :--- | :--- | :--- |
| `pom.xml` | **Sardenggan** | Ajukan permintaan penambahan dependency ke Sardenggan. |
| `resources/.../mallfood.css` | **Reyhan** | Ajukan penambahan styling / class CSS baru ke Reyhan. |
| `app/AppContext.java` | **Demaz** | Ajukan pendaftaran instance service/repository baru ke Demaz. |

> ⚠️ **HURT RULE:** Jangan sekali-kali mengedit file milik anggota lain tanpa konfirmasi!