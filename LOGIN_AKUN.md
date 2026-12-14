# Akun Login, Database & Cara Run — MallFood

> Password disimpan sebagai **PBKDF2-SHA256** di database (bukan plaintext).
> Database berisi **20 restoran**, **400 menu** (20 per resto), **21 akun** — **tanpa transaksi dummy**.

## Akun Login

| Peran | Username | Password | Resto / Counter |
|---|---|---|---|
| Admin | `admin` | `admin123` | – |
| Resto | `resto01` | `resto123` | R01 — Muyami Sushi (counter 1) |
| Resto | `resto02` | `resto123` | R02 — Sakura Ramen (counter 2) |
| Resto | `resto03` | `resto123` | R03 — Seoul Garden (counter 3) |
| Resto | `resto04` | `resto123` | R04 — Tokyo Bento (counter 4) |
| Resto | `resto05` | `resto123` | R05 — Napoli Pizzeria (counter 5) |
| Resto | `resto06` | `resto123` | R06 — Burger Lab (counter 6) |
| Resto | `resto07` | `resto123` | R07 — Steak & Co (counter 7) |
| Resto | `resto08` | `resto123` | R08 — Pasta Fresca (counter 8) |
| Resto | `resto09` | `resto123` | R09 — Dim Sum Palace (counter 9) |
| Resto | `resto10` | `resto123` | R10 — Bangkok Street (counter 10) |
| Resto | `resto11` | `resto123` | R11 — Nusantara Kitchen (counter 11) |
| Resto | `resto12` | `resto123` | R12 — Sate Taichan (counter 12) |
| Resto | `resto13` | `resto123` | R13 — Bakmi Naga (counter 13) |
| Resto | `resto14` | `resto123` | R14 — Aroma Coffee (counter 14) |
| Resto | `resto15` | `resto123` | R15 — Tea Moment (counter 15) |
| Resto | `resto16` | `resto123` | R16 — Dessert Box (counter 16) |
| Resto | `resto17` | `resto123` | R17 — Frosty Dessert (counter 17) |
| Resto | `resto18` | `resto123` | R18 — Geprek Mafia (counter 18) |
| Resto | `resto19` | `resto123` | R19 — Martabak Boss (counter 19) |
| Resto | `resto20` | `resto123` | R20 — Salad Bar (counter 20) |

Pelanggan **tidak** punya akun (sesuai aturan domain MallFood).

## Info Database

| Item | Nilai |
|---|---|
| DBMS | PostgreSQL 18.4 (lokal) |
| Nama database | `mallfood_db` |
| Host / Port | `localhost` / `5432` |
| User | `sardenggan` |
| Password | `sardenggan` |
| JDBC URL | `jdbc:postgresql://localhost:5432/mallfood_db` |

Bisa dioverride lewat env: `MALLFOOD_DB_URL`, `MALLFOOD_DB_USER`, `MALLFOOD_DB_PASSWORD`.

> **Akses bareng tim:** pastikan tiap laptop punya PostgreSQL, lalu jalankan `bash database/setup-db.sh`.
> Kalau ingin **satu DB dipakai bareng lintas laptop**, pakai PostgreSQL cloud (Neon/Supabase) lalu set `MALLFOOD_DB_URL` (lihat `docs/open-decisions.md` O-06).

## Setup Database (sekali saja)

```bash
cd /home/sardenggan/Documents/KAMPUS/Kuliah/uas-pbo/UAS-ObjekOrientedProgramming
bash database/setup-db.sh
```

Script memuat `database/schema.sql` (11 tabel + trigger) lalu `database/seed.sql`
(20 resto, 400 menu, 21 akun, 3 kiosk — tanpa transaksi dummy).

## Cara Menjalankan (desktop + web sekaligus)

```bash
cd /home/sardenggan/Documents/KAMPUS/Kuliah/uas-pbo/UAS-ObjekOrientedProgramming
./run.sh
```

Perintah ini:
1. compile semua Java,
2. menyalakan **API + web di port 8080**,
3. membuka jendela desktop (4 tab: Kiosk, Panel Resto, Panel Admin, Layar Antrean).

Buka di browser:

| URL | Halaman |
|---|---|
| `http://localhost:8080/` | Katalog resto + cek status |
| `http://localhost:8080/r/R01` | Website satu resto (menu + antrean resto itu) |
| `http://localhost:8080/antrean/R01` | Papan antrean TV khusus resto R01 |
| `http://localhost:8080/status?nomor=A-001` | Tracking pesanan per resto |
| `http://localhost:8080/antrean` | Papan antrean gabungan (opsional admin) |

Tes API cepat: `curl http://localhost:8080/api/resto`.

## Alur Demo

1. **Tab Kiosk** — tanpa login. Pilih resto → menu → keranjang → bayar → dapat nomor antrean.
2. **Tab Panel Resto** — login `resto01` / `resto123` → Dashboard, Pesanan Masuk (kanban), Kasir POS, Kelola Menu, tombol **Web aktif / Web ditutup**.
3. **Tab Panel Admin** — login `admin` / `admin123` → ringkasan, tambah resto/akun, buka/tutup web per resto.
4. **Web per resto** — buka `/r/R01` (menu + antrean resto itu). Kalau resto menutup web, halaman menampilkan "Website resto ditutup".
5. **Web status** — masukkan nomor antrean tadi → lihat timeline per resto.
6. **Layar Antrean** — tab desktop atau `/antrean/R01`, nomor muncul saat `DIPROSES` dan `SIAP`.
