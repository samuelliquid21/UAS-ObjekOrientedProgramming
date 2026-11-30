# Setup Development — MallFood

Panduan menyiapkan environment dari nol sampai aplikasi bisa di-build & dijalankan.
**Target:** JDK 17+, Maven, JavaFX, PostgreSQL.

> Dokumen ini **arahan**. `pom.xml` ditulis tim (A2) mengikuti bagian 5.

---

## 1. Prasyarat

| Tool | Versi | Keterangan |
|---|---|---|
| JDK | 17 (LTS) | **Bukan** JRE saja |
| Maven | 3.9+ | Build tool |
| JavaFX SDK | 21+ | Untuk menjalankan `javafx:run` |
| PostgreSQL | 14+ | Database |
| Git | terbaru | Kolaborasi |
| Browser HP | modern | Untuk klien mobile |

Cek versi:
```bash
java -version
mvn -version
psql --version
git --version
```

---

## 2. Install per OS

### Linux (Debian/Ubuntu)
```bash
sudo apt update
sudo apt install -y openjdk-17-jdk maven postgresql postgresql-contrib
# JavaFX: unduh SDK dari https://gluonhq.com/products/javafx/
```

### Windows
- JDK 17: https://adoptium.net
- Maven: https://maven.apache.org/download.cgi (set `MAVEN_HOME` + `PATH`)
- PostgreSQL: https://www.postgresql.org/download/windows/
- JavaFX SDK: https://gluonhq.com/products/javafx/

### macOS
```bash
brew install openjdk@17 maven postgresql@16
brew install --cask temurin@17
```

Set `JAVA_HOME` ke JDK 17. Verifikasi `echo $JAVA_HOME`.

---

## 3. PostgreSQL

### 3.1 Jalankan service
```bash
# Linux
sudo systemctl start postgresql
# macOS
brew services start postgresql@16
# Windows: lewat Services / pgAdmin
```

### 3.2 Buat database
```bash
sudo -u postgres psql        # Linux; Windows/macOS bisa via pgAdmin
```
```sql
CREATE DATABASE mallfood_db;
CREATE USER mallfood WITH PASSWORD 'ganti_password_lokal';
GRANT ALL PRIVILEGES ON DATABASE mallfood_db TO mallfood;
```

### 3.3 Buat tabel & seed (ditulis tim)
Setelah A2 menulis `database/schema.sql` dan `database/seed.sql`:
```bash
psql -U mallfood -d mallfood_db -f database/schema.sql
psql -U mallfood -d mallfood_db -f database/seed.sql
```
Verifikasi:
```bash
psql -U mallfood -d mallfood_db -c "\dt"
# harus ada 11 tabel: restoran, menu_item, tambahan, pengguna, kiosk,
#                     grup_pesanan, pesanan, item_pesanan, pembayaran,
#                     notifikasi, pencairan
```

> **Tanpa `database/*.sql`?** Buat tabel manual dari `docs/database.md` (bagian 3).

---

## 4. Konfigurasi `.env`

```bash
cp .env.example .env
```
Isi `.env`:
```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=mallfood_db
DB_USER=mallfood
DB_PASSWORD=ganti_password_lokal
DB_SSLMODE=prefer

# HTTP server untuk web HP + Layar Antrean TV
APP_HOST=0.0.0.0
APP_PORT=8080

# Pajak & komisi (dalam persen)
PAJAK_PERSEN=10
KOMISI_PERSEN=10
```

> `.env` **tidak** di-commit. Jangan taruh password asli di repo.
> `APP_HOST=0.0.0.0` wajib agar HP di jaringan yang sama bisa mengakses.

**Catatan O-04:** konfigurasi dibaca dari **environment variable** (bukan library dotenv). `AppConfig` membaca `System.getenv(...)` lalu, bila kosong, membaca `.env` sederhana buatan sendiri (parsing `key=value`, tanpa dependency).

---

## 5. `pom.xml` (ditulis A2)

Minimal memuat:
- `maven.compiler.release = 17`
- dependency: **`org.openjfx:javafx-controls`**, **`javafx-fxml`**
- dependency: **`org.postgresql:postgresql`**
- plugin: **`org.openjfx:javafx-maven-plugin`** dengan `mainClass` = `com.mallfood.app.Main`

**Tidak perlu** dependency HTTP/JSON — `com.sun.net.httpserver.HttpServer` sudah ada di JDK, dan JSON ditulis manual di `api/Json.java`.

Contoh kerangka (bukan final — sesuaikan versi):
```xml
<properties>
  <maven.compiler.release>17</maven.compiler.release>
  <javafx.version>21.0.2</javafx.version>
</properties>
<dependencies>
  <dependency><groupId>org.openjfx</groupId><artifactId>javafx-controls</artifactId><version>${javafx.version}</version></dependency>
  <dependency><groupId>org.openjfx</groupId><artifactId>javafx-fxml</artifactId><version>${javafx.version}</version></dependency>
  <dependency><groupId>org.postgresql</groupId><artifactId>postgresql</artifactId><version>42.7.3</version></dependency>
</dependencies>
```

> **Opsional (harus disepakati):** `junit-jupiter` dengan scope `test` untuk unit test. Catat di `docs/open-decisions.md` sebelum dipakai.

---

## 6. Build & Run

```bash
mvn -q clean compile
mvn -q javafx:run
```

Struktur yang diharapkan:
```
src/main/java/com/mallfood/app/Main.java
src/main/resources/com/mallfood/view/*.fxml
src/main/resources/com/mallfood/mobile/*.html
```

Setelah start, cek:
```bash
curl http://localhost:8080/api/resto
curl http://localhost:8080/api/antrean
```
Harus mengembalikan JSON daftar resto dan data antrean TV.

Buka di browser:
```
Web HP   : http://localhost:8080
Layar TV : http://localhost:8080/antrean
```

---

## 7. Troubleshooting

| Masalah | Solusi |
|---|---|
| `JavaFX runtime components are missing` | Jalankan via `mvn javafx:run`, atau set `--module-path` + `--add-modules` |
| `Unsupported class file major version` | `JAVA_HOME` bukan JDK 17 → perbaiki |
| `Connection refused` | PostgreSQL belum jalan / host/port salah |
| `password authentication failed` | Cek `DB_USER`/`DB_PASSWORD`; cek `pg_hba.conf` |
| `database does not exist` | Jalankan `CREATE DATABASE mallfood_db;` |
| FXML tidak ketemu | Cek path resource `com/mallfood/view/...` |
| Port 5432 dipakai | Ganti `DB_PORT` atau hentikan service lain |
| Port 8080 dipakai | Ganti `APP_PORT` di `.env` |
| HP tidak bisa akses | `APP_HOST` harus `0.0.0.0`; cek firewall |
| `Address already in use` saat start | Ada instance aplikasi lain → tutup dulu |

---

## 8. Checklist Setup

- [ ] `java -version` = 17+
- [ ] `mvn -version` OK
- [ ] PostgreSQL jalan & `mallfood_db` ada
- [ ] 11 tabel + seed terisi
- [ ] `.env` terisi (tidak di-commit)
- [ ] `mvn javafx:run` menampilkan jendela
- [ ] `curl http://localhost:8080/api/resto` mengembalikan JSON
- [ ] `curl http://localhost:8080/api/antrean` mengembalikan JSON
- [ ] HP bisa membuka `http://<IP>:8080`
- [ ] TV bisa membuka `http://<IP>:8080/antrean`
- [ ] Bisa `git pull` tanpa konflik
