# Panduan Kerja Tim — MallFood (UAS PBO)

> Dibaca semua anggota sebelum mulai. Isinya: pakai aplikasi apa, cara buka project, tugas tiap orang, dan cara menjalankan.
> Kode inti **sudah jalan**. Tugas tim = **memahami bagiannya** + menyelesaikan **laporan/slide/video + submit**.

---

## 0. Aplikasi ini apa? (30 detik)

MallFood = sistem **self-order food court** (1 mall, banyak restoran).

- Pelanggan pesan di **Kiosk** → satu keranjang bisa berisi menu beberapa resto → bayar sekali → dapat **satu nomor antrean**.
- Setiap resto menyiapkan pesanannya, pelanggan ambil di **counter resto** masing-masing.
- Resto & admin login; pelanggan **tidak** punya akun.
- Pajak **10%** dihitung di tingkat grup. Status: `MENUNGGU_BAYAR → BARU → DIPROSES → SIAP → DIAMBIL`.
- Tampilan: **Kiosk, Panel Resto, Panel Admin** (desktop Swing + FlatLaf) + **web status/papan TV** di `http://localhost:8080`.
- Data: **20 restoran** (Muyami Sushi, Sakura Ramen, dll.), **400 menu (20 per resto)**, **21 akun asli** — tanpa transaksi dummy.

---

## 1. Tools yang dipakai

| Kebutuhan | Yang dipakai di laptop ini | Catatan |
|---|---|---|
| Bahasa | **Java 25** (`javac 25.0.5.1`) | sudah terpasang |
| GUI desktop | **Java Swing + FlatLaf** | bukan JavaFX, bukan CSS |
| Database | **PostgreSQL 18** (`mallfood_db`) | sudah terpasang |
| Web | **HTML/CSS/JS di folder `web/`** | dibuka di `http://localhost:8080` |
| Editor | **VS Code** (`code`) | sudah terpasang |
| Build | **`javac` + `run.sh`** | tanpa Maven/pom.xml |
| Class diagram | draw.io / diagrams.net | untuk Amel |

### Buka project di VS Code (cara paling gampang)
1. Buka **VS Code**.
2. `File → Open Folder…`
3. Pilih folder: `Documents/KAMPUS/Kuliah/uas-pbo/UAS-ObjekOrientedProgramming`
4. Install extension **Extension Pack for Java** (ID: `vscjava.vscode-java-pack`) dari tab Extensions.
5. Tunggu VS Code selesai "Reading project". Klik ▶ di `src/main/java/com/mallfood/app/Main.java` untuk menjalankan.

> Kalau VS Code rewel soal classpath: tambahkan folder `lib` ke **Java Projects → Referenced Libraries**, atau cukup jalankan lewat terminal (`./run.sh`).

### Alternatif tanpa IDE
Cukup terminal:
```bash
cd ~/Documents/KAMPUS/Kuliah/uas-pbo/UAS-ObjekOrientedProgramming
./run.sh
```

---

## 2. Cara menjalankan (penting)

```bash
# 1) sekali saja: siapkan database (butuh password sudo)
bash database/setup-db.sh

# 2) jalankan aplikasi desktop
./run.sh
```

Aplikasi terbuka dengan **4 tab**: Kiosk, Panel Resto, Panel Admin, Layar Antrean. Web per resto: `http://localhost:8080/r/R01`, antrean: `/antrean/R01`.

### Akun login
| Akun | Password | Masuk sebagai |
|---|---|---|
| `admin` | `admin123` | Admin |
| `resto01` … `resto20` | `resto123` | Resto R01–R20 |

Detail lain: `LOGIN_AKUN.md`.

### Perintah bantu
```bash
# cek koneksi DB + login + baca menu
javac -cp "lib/*" -d out $(find src/main/java -name '*.java')
java -cp "out:lib/*" com.mallfood.app.SmokeTest

# tes alur checkout end-to-end
java -cp "out:lib/*" com.mallfood.app.E2ETest

# lihat isi DB
psql -U sardenggan -d mallfood_db -c "SELECT count(*) FROM restoran;"
```

---

## 3. Peta folder → siapa pegang

| Folder / file | Isi | PIC |
|---|---|---|
| `src/main/java/com/mallfood/model/` + `model/enums/` | 17 class + 8 enum domain (OOP murni) | **Amel (A1)** |
| `src/main/java/com/mallfood/view/KioskPanel.java` | GUI kiosk 5 langkah | **Amel (A1)** |
| `database/schema.sql`, `seed.sql`, `setup-db.sh` | 11 tabel + data awal | **Samuel (A2)** |
| `src/main/java/com/mallfood/repository/` + `impl/` | interface + JDBC (`PreparedStatement`) | **Samuel (A2)** |
| `src/main/java/com/mallfood/app/` | `Main`, config, `SmokeTest`, `E2ETest` | **Samuel (A2)** |
| `src/main/java/com/mallfood/service/` | `OrderService`, `AuthService`, `MenuService` | **Demas (A3)** |
| `src/main/java/com/mallfood/exception/` | 4 exception kustom | **Demas (A3)** |
| `src/main/java/com/mallfood/view/RestoPanel.java`, `AdminPanel.java`, `AntreanPanel.java` | GUI resto, admin, layar antrean | **Reyhan (A4)** |
| `web/` (HTML/CSS/JS) + `src/main/java/com/mallfood/api/` | web per resto (`/r/{kode}`) + papan TV per resto + API | **Samuel + Reyhan** |
| `view/theme/UiTheme.java` | token warna/font + komponen custom | **Samuel + Reyhan** |
| `docs/laporan.md`, `docs/slide-outline.md` | laporan & slide | semua |

---

## 4. Tugas konkret tiap orang

### Amel — A1 (Model/OOP + Kiosk + Class Diagram)
- [ ] Baca `model/MenuItem.java`, `Makanan.java`, `Minuman.java`, `GrupPesanan.java`, `Pesanan.java`.
- [ ] Buat **class diagram** (draw.io) untuk minimal 6 class inti.
- [ ] Buat tabel **state / behavior / responsibility** tiap class.
- [ ] Tulis bagian laporan: encapsulation, inheritance, abstract, polymorphism.
- [ ] Siap presentasi: jelaskan `hitungHarga()` / `getDeskripsi()` dioverride di `Makanan` & `Minuman`.

### Samuel — A2 (Database/Repository + Integrasi + Submit)
- [ ] Pastikan DB hidup: `bash database/setup-db.sh` lalu `SmokeTest`.
- [ ] Buat **ERD** dari 11 tabel (`database/schema.sql`).
- [ ] Tulis bagian laporan: relasi tabel, `PreparedStatement` (anti SQL injection), PBKDF2.
- [ ] Pastikan `./run.sh` jalan, alur Kiosk → Resto → Admin lengkap.
- [ ] **Submit ke LeADS** sebelum 18 Des 23.59 WIB.

### Demas — A3 (Service/Exception + SOLID)
- [ ] Baca `service/OrderService.java` (alur checkout, pajak 10%, nomor antrean).
- [ ] Tulis bagian laporan: **5 prinsip SOLID** + contoh file nyata.
- [ ] Tulis bagian exception: `StokHabisException`, `PembayaranKurangException`, dll.
- [ ] Siap presentasi: kenapa semua tampilan memakai `OrderService` yang sama.

### Reyhan — A4 (GUI Resto/Admin + Slide + Video)
- [ ] Baca `view/RestoPanel.java`, `AdminPanel.java`, `AntreanPanel.java` (login role, kanban, kasir, kelola menu).
- [ ] Rapikan tampilan (FlatLaf) bila perlu.
- [ ] Susun **slide** (`docs/slide-outline.md`).
- [ ] **Rekam video demo** (semua anggota tampil, tunjukkan alur lengkap).

### Semua
- [ ] Pahami bagian sendiri (bisa jelaskan tanpa baca).
- [ ] Ikut slide + video.
- [ ] Jangan ubah aturan domain: nomor antrean, pajak 10%, 1 grup = 1 pembayaran.

---

## 5. Deadline & target harian

| Tanggal | Target |
|---|---|
| 14 Des | ✅ Baseline UI + web per resto + 400 menu di-push (`c6c3cad`) |
| 15 Des | Class diagram (Amel) + ERD (Samuel) + screenshot |
| 16 Des | Laporan lengkap + slide |
| 17 Des | Video + uji akhir + review UI di layar asli |
| **18 Des (23.59 WIB)** | **Submit LeADS** + buffer |

---

## 6. Checklist harian (tempel di grup)

- [ ] `git pull` / ambil versi terbaru
- [ ] `./run.sh` berhasil
- [ ] Tes alur: Kiosk bayar → muncul di Panel Resto → ubah status
- [ ] Update `CTA_Tracker_PBO.xlsx`
- [ ] Catat progress/kesulitan di grup

---

## 7. Troubleshooting cepat

| Gejala | Penyebab | Solusi |
|---|---|---|
| `Connection refused` | PostgreSQL mati | `sudo systemctl start postgresql` |
| `password authentication failed` | salah user/pass | cek `LOGIN_AKUN.md` / env DB |
| `relation ... does not exist` | DB belum di-setup | `bash database/setup-db.sh` |
| `ClassNotFoundException` | jar kurang di classpath | pastikan `lib/flatlaf.jar`, `lib/postgresql.jar` |
| `Address already in use` (port 8080) | API web sudah jalan | tutup proses lama / app yang masih terbuka |
| VS Code banyak error merah | belum import project | install Extension Pack for Java, reload window |

---

## 8. Aturan main (ringkas dari `AGENTS.md`)

1. **Tidak ada SQL** di `view/`, `service/`, `api/` — semua lewat `repository/`.
2. **Tidak ada logika bisnis** di controller/handler — panggil `service`.
3. **Selalu `PreparedStatement`**, password selalu di-hash (PBKDF2).
4. **Jangan hardcode `0.10`** — pajak di `AppConfig`.
5. Jangan hapus nomor antrean, jangan tambah kurir/delivery.
6. Dependency baru harus dicatat di `docs/open-decisions.md`.
7. Web hanya baca data publik (nomor antrean, resto, counter, status) — **jangan kirim nomor HP/total ke layar TV**.

---

## 9. File acuan

- `README.md` — gambaran umum
- `STRUKTUR_PROYEK.md` — peta **desktop vs web** (baca ini kalau bingung folder)
- `LOGIN_AKUN.md` — akun & cara setup DB
- `docs/prd.md`, `docs/technical-spec.md`, `docs/database.md` — spesifikasi
- `docs/laporan.md`, `docs/slide-outline.md` — kerangka deliverable
- `PEMBAGIAN_TUGAS.md` — ringkasan pembagian (versi singkat)
