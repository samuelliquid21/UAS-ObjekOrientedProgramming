# Git Workflow — MallFood

Panduan kolaborasi agar 4 orang bisa kerja paralel tanpa saling merusak.

---

## 1. Aturan Emas

1. **Selalu `git pull` sebelum mulai kerja** dan sebelum push.
2. **Satu task = satu commit** yang jelas.
3. **Jangan commit** `.env`, `target/`, file IDE.
4. **Jangan force-push** ke `main`.
5. Selesaikan konflik **bersama pemilik file** — jangan asal timpa.
6. **Satu folder = satu pemilik.** Lihat matriks di bagian 2.

---

## 2. Kepemilikan Folder (anti-konflik)

| Folder | Pemilik | Yang boleh menyentuh |
|---|---|---|
| `model/`, `model/enums/` | **A1** | A1 saja |
| `view/kiosk/` | **A1** | A1 saja |
| `resources/.../mobile/` | **A1** | A1 saja |
| `database/`, `repository/`, `realtime/`, `api/` | **A2** | A2 saja |
| `service/`, `exception/`, `app/` | **A3** | A3 saja |
| `view/resto/`, `view/admin/`, `view/components/` | **A4** | A4 saja |
| `view/` (panel Swing + `theme/UiTheme`) | **A4** | A4 saja |
| `docs/resources/figma/` | **A4** | A4 saja |
| `pom.xml` | **A2** | hanya A2 |
| `AppContext.java` | **A3** | hanya A3 |
| `MainApp.java`, `ScreenManager.java`, `Sesi.java` | **A4** | hanya A4 |
| `docs/`, `README.md`, `AGENTS.md` | Semua | per bagian, koordinasi dulu |

**File rawan konflik** (hanya 1 pemilik): `pom.xml`, `AppContext.java`, `MainApp.java`, `mallfood.css`, `Json.java`.

> Jika butuh mengubah file milik orang lain: **buat issue/chat dulu**, jangan langsung commit.

---

## 3. Branch

| Branch | Fungsi |
|---|---|
| `main` | Selalu bisa di-build |
| `feat/a1-model` | A1: model + mobile |
| `feat/a2-data` | A2: database + repository + realtime + api |
| `feat/a3-service` | A3: service + exception + wiring |
| `feat/a4-ui` | A4: Swing UI + Figma |
| `fix/<nama>-<bug>` | Perbaikan |

Alur singkat:
```bash
git checkout main
git pull origin main
git checkout -b feat/a4-ui
# ... kerja ...
git add .
git commit -m "feat(kiosk): tambah layar pembayaran"
git push -u origin feat/a4-ui
# buka Pull Request → review → merge ke main
```

> Untuk proyek kecil, boleh commit langsung ke `main` **hanya** jika tim sepakat; tetap wajib `pull` dulu.

---

## 4. Konvensi Commit

Format: `tipe(scope): pesan singkat`

| Tipe | Arti |
|---|---|
| `feat` | Fitur baru |
| `fix` | Perbaikan bug |
| `refactor` | Rapi kode tanpa ubah perilaku |
| `docs` | Dokumentasi |
| `style` | Format/CSS |
| `test` | Test |
| `chore` | Setup/build |

Contoh:
```
feat(model): tambah hierarki Pengguna, Admin, AkunResto
feat(service): checkout dengan validasi pembayaran
feat(api): endpoint status pesanan + SSE
feat(kiosk): layar kode pesanan dengan QR
fix(resto): batasi pesanan sesuai kode resto
docs(database): tambah tabel pengguna dan notifikasi
```

---

## 5. Rutinitas Harian

```bash
# pagi
git checkout main
git pull origin main

# kerja di branch fitur
git checkout -b feat/<...>
# ... edit ...
git add <file-terkait>
git commit -m "feat(...): ..."

# sebelum push
git pull --rebase origin main
git push -u origin feat/<...>
```

---

## 6. Menyelesaikan Konflik

```bash
git pull origin main
# buka file konflik, pilih/gabungkan perubahan
git add <file>
git commit
```
Jika ragu, tanya pemilik bagian file tersebut.

---

## 7. Yang Tidak Boleh Masuk Repo

- `.env` / kredensial / token.
- `target/`, `*.class`, `*.jar` hasil build.
- Folder IDE (`.idea/`, `.vscode/`) kecuali disepakati.
- Data pribadi asli (nama/email/telepon nyata) di seed/dokumen.
- Password plaintext di seed.

Sudah dicek oleh `.gitignore`.

---

## 8. Review Pull Request

- Minimal **1 reviewer** dari anggota lain.
- Cek daftar ini:

| Cek | Salah kalau |
|---|---|
| SQL di luar `repository/` | ada `SELECT`/`INSERT` di `view/`, `api/`, `service/` |
| Logika bisnis di UI | controller menghitung total sendiri |
| `model/` kotor | meng-import `javax.swing`/`java.sql`/`com.sun.net.httpserver` |
| Password | ada plaintext di seed/kode |
| Aturan bisnis ganda | handler API memvalidasi ulang dengan cara berbeda |
| Build | `mvn -q clean compile` gagal |

- Merge setelah lokal `mvn clean compile` sukses.

---

## 9. Checklist sebelum Push

- [ ] `git pull` sudah dilakukan
- [ ] Hanya file terkait yang di-`add`
- [ ] Tidak ada `.env`/secret
- [ ] Tidak menyentuh file milik orang lain tanpa izin
- [ ] `mvn -q clean compile` sukses
- [ ] Pesan commit jelas
