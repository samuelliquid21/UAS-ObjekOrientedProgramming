# Contributing — MallFood

Terima kasih sudah ikut mengerjakan MallFood. Aturan ini dibuat agar kerja tim
rapi, tidak saling menimpa, dan history Git mudah dibaca.

## 1. Persiapan

1. Pastikan sudah punya akses ke repository.
2. Ikuti setup environment di [`README.md`](README.md) dan [`docs/setup-dev.md`](docs/setup-dev.md).
3. Pastikan `./run.sh` berjalan sebelum mulai mengubah kode.

## 2. Branch

Jangan bekerja langsung di `main`. Buat branch dari `main` terbaru:

```bash
git checkout main
git pull origin main
git checkout -b feat/<kode>-<nama>
```

Contoh nama branch:

| Tugas | Branch |
|---|---|
| Amel — model/OOP/kiosk | `feat/a1-amel` |
| Samuel — database/API/web | `feat/a2-samuel` |
| Demas — service/exception | `feat/a3-demas` |
| Reyhan — GUI/deliverable | `feat/a4-reyhan` |
| Perbaikan kecil | `fix/<deskripsi-singkat>` |
| Dokumentasi | `docs/<deskripsi-singkat>` |

## 3. Commit

Gunakan pesan yang jelas dengan format **Conventional Commits**:

```
<tipe>(<scope>): <deskripsi singkat>
```

Tipe yang dipakai: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`.

Contoh:

```bash
git commit -m "feat(model): tambah class diagram OOP"
git commit -m "fix(api): validasi stok saat checkout"
git commit -m "docs(team): rapikan pembagian tugas"
```

Aturan:

- Satu commit = satu perubahan logis.
- Jangan commit file build (`out/`), JAR (`lib/*.jar`), `.env`, atau file pribadi.
- Jangan commit secret produksi atau file `.env`; kredensial demo resmi ada di [`AKUN_BARU.md`](AKUN_BARU.md).

## 4. Pull Request

1. Push branch: `git push -u origin <nama-branch>`.
2. Buka Pull Request ke `main` dan isi template yang tersedia.
3. Minta minimal satu anggota lain untuk review.
4. Setelah disetujui dan tidak ada konflik, baru merge.

Jangan force-push ke `main` dan jangan merge PR milik sendiri tanpa review.

## 5. Aturan Kode

- Bahasa identifier domain: Indonesia (`Pesanan`, `hitungTotal`); teknis: Inggris (`OrderService`).
- Tidak ada SQL di `view/`, `api/`, atau `service/` — semua lewat `repository/`.
- Tidak ada logika bisnis di panel/handler — panggil `service/`.
- Selalu gunakan `PreparedStatement`; password wajib di-hash (PBKDF2).
- Jangan hardcode pajak/komisi (`0.10`) — gunakan `AppConfig`.
- Jangan mengubah aturan domain: nomor antrean, pajak 10%, 1 grup = 1 pembayaran.
- Ikuti [`docs/technical-spec.md`](docs/technical-spec.md) untuk aturan arsitektur lengkap.

## 6. Verifikasi Sebelum Push

```bash
./run.sh
```

Pastikan aplikasi desktop + web berjalan, lalu uji alur utama:

- Kiosk: pilih menu → keranjang → bayar → nomor antrean.
- Panel Resto: login → pesanan masuk → ubah status.
- Web/TV: `/r/R01`, `/antrean/R01`, `/status?nomor=A-001`.

Jika relevan, jalankan `SmokeTest` dan `E2ETest` (lihat [`docs/team.md`](docs/team.md)).

## 7. Dokumentasi

- Dokumentasi tim: [`docs/team.md`](docs/team.md).
- Spesifikasi: [`docs/technical-spec.md`](docs/technical-spec.md).
- Jangan menambah file Markdown baru di root tanpa alasan jelas; taruh di `docs/`.
- Perbarui dokumentasi terkait bila ada perubahan perilaku atau konfigurasi.
