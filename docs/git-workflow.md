# Git Workflow — MallFood

Panduan kolaborasi agar 4 orang bisa kerja paralel tanpa saling merusak.

---

## 1. Aturan Emas

1. **Selalu `git pull` sebelum mulai kerja** dan sebelum push.
2. **Satu task = satu commit** yang jelas.
3. **Jangan commit** `.env`, `target/`, file IDE.
4. **Jangan force-push** ke `main`.
5. Selesaikan konflik **bersama pemilik file** — jangan asal timpa.

---

## 2. Branch

| Branch | Fungsi |
|---|---|
| `main` | Selalu bisa di-build |
| `feat/<nama>-<fitur>` | Fitur baru (mis. `feat/a4-checkout-ui`) |
| `fix/<nama>-<bug>` | Perbaikan |

Alur singkat:
```bash
git checkout main
git pull origin main
git checkout -b feat/a4-checkout-ui
# ... kerja ...
git add .
git commit -m "feat(checkout): tambah validasi nominal"
git push -u origin feat/a4-checkout-ui
# buka Pull Request → review → merge ke main
```

> Untuk proyek kecil, boleh commit langsung ke `main` **hanya** jika tim sepakat; tetap wajib `pull` dulu.

---

## 3. Konvensi Commit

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
feat(model): tambah class Makanan dan Minuman
feat(service): checkout dengan validasi pembayaran
fix(view): perbaiki navigasi ke layar status
docs(database): lengkapi schema pembayaran
```

---

## 4. Rutinitas Harian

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

## 5. Menyelesaikan Konflik

```bash
git pull origin main
# buka file konflik, pilih/gabungkan perubahan
git add <file>
git commit
```
Jika ragu, tanya pemilik bagian file tersebut.

---

## 6. Yang Tidak Boleh Masuk Repo

- `.env` / kredensial / token.
- `target/`, `*.class`, `*.jar` hasil build.
- Folder IDE (`.idea/`, `.vscode/`) kecuali disepakati.
- Data pribadi asli (nama/email/telepon nyata) di seed/dokumen.

Sudah dicek oleh `.gitignore`.

---

## 7. Review Pull Request

- Minimal **1 reviewer** dari anggota lain.
- Cek: tidak ada SQL di `view/`, tidak ada logika bisnis di controller, nama sesuai konvensi.
- Merge setelah CI/lokal `mvn clean compile` sukses.

---

## 8. Checklist sebelum Push

- [ ] `git pull` sudah dilakukan
- [ ] Hanya file terkait yang di-`add`
- [ ] Tidak ada `.env`/secret
- [ ] `mvn -q clean compile` sukses
- [ ] Pesan commit jelas
