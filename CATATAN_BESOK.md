# Catatan Besok — Lanjutan MallFood

> Semua kode & database tersimpan di disk. Backend inti + web sudah jalan.

## Status Sekarang

- **Database:** 20 restoran, 400 menu (20 per resto), 21 akun, 3 kiosk, **0 transaksi dummy**.
- **Backend A2:** repository + query tracking/antrean + `TrackingService` + `api/ApiServer` + `api/Json`.
- **Web:** `web/` — index, **resto.html per resto** (`/r/R01`), status, antrean TV per resto (`/antrean/R01`).
- **Desktop:** 4 tab (Kiosk 5 langkah, Panel Resto: dashboard/kanban/kasir/kelola menu + toggle web, Panel Admin, Layar Antrean).
- **Fitur baru:** web_aktif per resto, menu CRUD, 20 menu/resto, kasir POS, notifikasi pesanan baru.
- **Build:** `./run.sh` → compile OK, desktop + API port 8080 jalan.
- **Teruji:** login 20 akun, 400 menu, checkout E2E, tracking, antrean per resto, web toggle, menu CRUD, UI smoke headless.

## Prioritas Berikut (urut)

1. **Class diagram + tabel state/behavior/responsibility** — Amel.
2. **Laporan** — narasi kode, OOP, 5 SOLID, ERD, pembagian tugas.
3. **Slide + video** — Reyhan; semua anggota tampil.
4. **Update tracker** `CTA_Tracker_PBO.xlsx` (masih stale).
5. **Review UI di layar asli** (font/ukuran) + koreksi teks laporan yang masih menyebut JavaFX.
6. **Submit LeADS** — sebelum 18/12/2026 23.59 WIB.

## Cara Lanjut (command)

```bash
cd /home/sardenggan/Documents/KAMPUS/Kuliah/uas-pbo/UAS-ObjekOrientedProgramming

# jalankan desktop + web (port 8080)
./run.sh

# cek database
PGPASSWORD=sardenggan psql -h localhost -U sardenggan -d mallfood_db -c "select count(*) from restoran;"

# tes koneksi + login + menu (tanpa GUI)
java -cp "out:lib/flatlaf.jar:lib/postgresql.jar" com.mallfood.app.SmokeTest

# tes alur checkout
java -cp "out:lib/flatlaf.jar:lib/postgresql.jar" com.mallfood.app.E2ETest
```

## Akun

- Admin: `admin` / `admin123`
- Resto: `resto01` … `resto20` / `resto123`

Detail: `LOGIN_AKUN.md`. Struktur folder: `STRUKTUR_PROYEK.md`.
