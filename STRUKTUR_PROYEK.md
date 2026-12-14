# Struktur Proyek — Desktop vs Web

Biar tidak bingung dan tidak tabrakan saat kerja bareng.

## Peta folder

```
UAS-ObjekOrientedProgramming/
├── src/main/java/com/mallfood/     ← APLIKASI DESKTOP (Java Swing + FlatLaf)
│   ├── app/          Main, config, SmokeTest, E2ETest
│   ├── model/        class domain OOP (17) + enums (8)
│   ├── exception/    4 exception kustom
│   ├── repository/   interface + impl JDBC
│   ├── service/      OrderService, AuthService, MenuService, TrackingService
│   ├── api/          ApiServer + Json (server web)
│   └── view/         KioskPanel, RestoPanel, AdminPanel, AntreanPanel + theme/UiTheme
│
├── web/                            ← WEB (HTML/CSS/JS)
│   ├── index.html    katalog 20 resto + cek status
│   ├── resto.html    website per resto (/r/R01)
│   ├── status.html   tracking per resto
│   ├── antrean.html  papan antrean TV per resto (/antrean/R01)
│   ├── style.css     tampilan (design system)
│   ├── app.js        logika index/resto/status
│   └── antrean.js    logika papan TV
│
├── database/                       ← DATABASE
│   ├── schema.sql    11 tabel + trigger
│   ├── seed.sql      20 resto, 400 menu, 21 akun (tanpa dummy transaksi)
│   └── setup-db.sh   setup database
│
├── lib/                            ← JAR
│   ├── flatlaf.jar
│   └── postgresql.jar
│
├── docs/                           ← DOKUMEN
├── run.sh                          ← compile + jalankan desktop & web
└── LOGIN_AKUN.md, STRUKTUR_PROYEK.md, PANDUAN_KERJA_TIM.md
```

## Jawaban singkat

| Pertanyaan | Jawaban |
|---|---|
| **Kode desktop di mana?** | `src/main/java/com/mallfood/` |
| **Kode web di mana?** | `web/` |
| **Database di mana?** | `database/` |
| **Cara run?** | `./run.sh` (desktop + web sekaligus) |
| **Web dibuka di?** | `http://localhost:8080/` |
| **Papan TV?** | `http://localhost:8080/antrean/R01` (per resto) |
| **Web per resto?** | `http://localhost:8080/r/R01` |

## Kenapa Java tetap satu folder per lapisan?

Kode Java saling `import` (mis. `view` → `service` → `repository` → `model`).
Kalau dipisah fisik per orang, **package/import akan rusak**.
Jadi pemisahan kerja dilakukan lewat:

1. **Folder per lapisan** (di atas) — jelas siapa pegang apa.
2. **Branch git per orang** (`a1-amel`, `a2-samuel`, `a3-demas`, `a4-reyhan`).
3. **Checklist di `docs/tim/`** (dibuat saat mulai kerja tim).

Web sengaja dipisah ke `web/` supaya **tidak tercampur** dengan source Java.
