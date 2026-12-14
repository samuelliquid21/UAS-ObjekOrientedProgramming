# Setup Development — MallFood

Panduan menyiapkan environment dari nol sampai aplikasi bisa di-build & dijalankan.
**Target:** JDK 17+ dan PostgreSQL 14+. GUI desktop memakai **Java Swing + FlatLaf** (bukan JavaFX, bukan Maven), web memakai **Tailwind CSS** yang di-build lokal.

> Dokumen ini **arahan**. Skrip build/run yang sebenarnya ada di `run.sh` dan `docs/deployment.md`.

---

## 1. Prasyarat

| Tool | Versi | Keterangan |
|---|---|---|
| JDK | 17 (LTS) atau lebih baru | **Bukan** JRE saja |
| PostgreSQL | 14+ | Database |
| Git | terbaru | Kolaborasi |
| FlatLaf | 3.x | `lib/flatlaf.jar` (tema Swing) |
| Driver PostgreSQL JDBC | 42.x | `lib/postgresql.jar` |
| Node.js + npx | 18+ | Hanya untuk rebuild `web/style.css` (Tailwind) |
| Browser HP | modern | Untuk klien mobile |

Cek versi:
```bash
java -version
psql --version
git --version
```

> Maven **tidak dipakai** di proyek ini. Build memakai `javac` langsung lewat `run.sh`.

---

## 2. Install per OS

### Linux (Debian/Ubuntu)
```bash
sudo apt update
sudo apt install -y openjdk-17-jdk postgresql postgresql-contrib libpostgresql-jdbc-java
```

### Windows
- JDK 17: https://adoptium.net
- PostgreSQL: https://www.postgresql.org/download/windows/
- Driver JDBC: https://jdbc.postgresql.org/download/
- FlatLaf: https://github.com/JFormDesigner/FlatLaf/releases

### macOS
```bash
brew install openjdk@17 postgresql@16
brew install --cask temurin@17
```

Set `JAVA_HOME` ke JDK 17. Verifikasi `echo $JAVA_HOME`.

---

## 3. Siapkan dependency `lib/`

`run.sh` memakai classpath `lib/flatlaf.jar:lib/postgresql.jar`. JAR tersebut
**tidak di-commit** karena berupa binary, tetapi tersedia script otomatis:

```bash
bash setup-lib.sh
ls lib
# flatlaf.jar       ← FlatLaf 3.5.4
# postgresql.jar    ← driver JDBC PostgreSQL 42.7.8
```

Script mengunduh dari Maven Central. Di Linux, `postgresql.jar` boleh memakai
driver sistem (`/usr/share/java/postgresql-jdbc.jar`).

> `run.sh` otomatis menjalankan `setup-lib.sh` bila JAR belum ada.

---

## 4. PostgreSQL

### 4.1 Jalankan service
```bash
# Linux
sudo systemctl start postgresql
# macOS
brew services start postgresql@16
# Windows: lewat Services / pgAdmin
```

### 4.2 Buat database
```bash
sudo -u postgres psql        # Linux; Windows/macOS bisa via pgAdmin
```
```sql
CREATE DATABASE mallfood_db;
CREATE USER mallfood WITH PASSWORD 'ganti_password_lokal';
GRANT ALL PRIVILEGES ON DATABASE mallfood_db TO mallfood;
```

### 4.3 Buat tabel & seed
```bash
psql -U mallfood -d mallfood_db -f database/schema.sql
psql -U mallfood -d mallfood_db -f database/seed.sql
```
Verifikasi:
```bash
psql -U mallfood -d mallfood_db -c "\dt"
psql -U mallfood -d mallfood_db -c "SELECT COUNT(*) FROM restoran;"
# 11 tabel; 20 restoran; 400 menu; 21 akun; 0 transaksi
```

---

## 5. Konfigurasi (environment variable)

Aplikasi membaca environment variable lewat `KoneksiDb` dan `AppUrl`
(tidak ada library dotenv; file `.env` tidak dibaca otomatis oleh `run.sh`).

| Variable | Default | Keterangan |
|---|---|---|
| `MALLFOOD_DB_URL` | `jdbc:postgresql://localhost:5432/mallfood_db` | URL JDBC |
| `MALLFOOD_DB_USER` | `sardenggan` | User PostgreSQL |
| `MALLFOOD_DB_PASSWORD` | `sardenggan` | Password PostgreSQL |
| `MALLFOOD_BASE_URL` | auto-deteksi IP LAN | URL yang ditampilkan ke pengguna |

Contoh menjalankan dengan database lain:
```bash
export MALLFOOD_DB_URL="jdbc:postgresql://localhost:5432/mallfood_db"
export MALLFOOD_DB_USER="mallfood"
export MALLFOOD_DB_PASSWORD="ganti_password_lokal"
./run.sh
```

> Jangan commit kredensial asli. `.env.example` masih ada sebagai referensi,
> tetapi nilai yang benar-benar dipakai adalah environment variable di atas.

---

## 6. Build & Run

```bash
./run.sh
```

`run.sh` melakukan:
```bash
CP="lib/flatlaf.jar:lib/postgresql.jar"
find src/main/java -name '*.java' > out/sources.txt
javac --add-modules jdk.httpserver -encoding UTF-8 -cp "$CP" -d out @out/sources.txt
java --add-modules jdk.httpserver -cp "out:$CP" com.mallfood.app.Main
```

Perintah setara tanpa `run.sh`:
```bash
./run.sh
```

Struktur utama:
```
src/main/java/com/mallfood/app/Main.java        ← bootstrap + 4 tab Swing
src/main/java/com/mallfood/view/KioskPanel.java
src/main/java/com/mallfood/view/RestoPanel.java
src/main/java/com/mallfood/view/AdminPanel.java
src/main/java/com/mallfood/view/AntreanPanel.java
web/index.html, resto.html, status.html, antrean.html, style.css
```

Setelah start:
- Jendela Swing muncul dengan **4 tab**: Kiosk, Panel Resto, Panel Admin, Antrean.
- HTTP server aktif di port **8080**.

Cek API:
```bash
curl http://localhost:8080/api/resto
curl http://localhost:8080/api/antrean/R01
```

Buka di browser:
```
Katalog web : http://localhost:8080/
Web resto   : http://localhost:8080/r/R01
Papan TV    : http://localhost:8080/antrean/R01
Status      : http://localhost:8080/status?nomor=A-001
```

---

## 7. Build ulang CSS web (opsional)

`web/style.css` sudah ter-build. Jika mengubah markup/kelas Tailwind atau `tailwind-input.css`:
```bash
npx --yes tailwindcss@3.4.17 -c tailwind.config.js \
  -i web/tailwind-input.css -o web/style.css --minify
```

---

## 8. Uji cepat

```bash
CP="out:lib/flatlaf.jar:lib/postgresql.jar"
java --add-modules jdk.httpserver -cp "$CP" com.mallfood.app.SmokeTest
java --add-modules jdk.httpserver -cp "$CP" com.mallfood.app.E2ETest
```
Keduanya harus berakhir `SMOKE OK` / `E2E OK`.

---

## 9. Troubleshooting

| Masalah | Solusi |
|---|---|
| `ClassNotFoundException com.formdev.flatlaf...` | `lib/flatlaf.jar` belum ada |
| `No suitable driver` / `postgresql.jar` | `lib/postgresql.jar` belum ada / symlink salah |
| `Unsupported class file major version` | `JAVA_HOME` bukan JDK 17+ |
| `Connection refused` | PostgreSQL belum jalan / URL salah |
| `password authentication failed` | Cek `MALLFOOD_DB_USER` / `MALLFOOD_DB_PASSWORD` |
| `database does not exist` | Jalankan `CREATE DATABASE mallfood_db;` |
| Port 8080 dipakai | Hentikan instance lain (`pgrep -af com.mallfood.app.Main`) |
| HP tidak bisa akses | Pastikan satu Wi-Fi; firewall izinkan 8080 |
| Web tampil tanpa style | Jalankan ulang build Tailwind (bagian 7) |

---

## 10. Checklist Setup

- [ ] `java -version` = 17+
- [ ] PostgreSQL jalan & `mallfood_db` ada
- [ ] 11 tabel + seed terisi (20 resto, 400 menu)
- [ ] `lib/flatlaf.jar` & `lib/postgresql.jar` ada
- [ ] `./run.sh` menampilkan jendela 4 tab
- [ ] `curl http://localhost:8080/api/resto` mengembalikan JSON
- [ ] `curl http://localhost:8080/api/antrean/R01` mengembalikan JSON
- [ ] HP bisa membuka `http://<IP>:8080/r/R01`
- [ ] `SmokeTest` & `E2ETest` lulus
- [ ] Bisa `git pull` tanpa konflik
