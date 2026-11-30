# view/admin/ — Layar Panel Admin (Frontend, 4 layar)

| Layar | Controller | FXML |
|---|---|---|
| A1 Login | `AdminLoginController` | `admin-login.fxml` |
| A2 Dashboard | `AdminDashboardController` | `admin-dashboard.fxml` |
| A3 Kelola Restoran & Kiosk | `AdminRestoranController`, `AdminKioskController` | `admin-restoran.fxml`, `admin-kiosk.fxml` |
| A4 Pencairan Dana | `AdminPencairanController` | `admin-pencairan.fxml` |

Aturan:
- Admin **tidak** mengubah status pesanan (itu hak resto).
- CRUD resto/menu lewat `MenuService`; rekap lewat `LaporanService`; pencairan lewat `PencairanService`.
- Jangan menghitung omzet/komisi di controller — ambil dari service.
- Komisi platform 10% berasal dari `AppConfig.KOMISI_PERSEN`, bukan angka di controller.
