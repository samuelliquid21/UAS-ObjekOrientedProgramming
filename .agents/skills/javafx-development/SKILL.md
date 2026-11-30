---
name: javafx-development
description: "Apply this skill whenever writing, reviewing, or refactoring the JavaFX desktop UI of MallFood. Covers FXML layout, CSS styling, controllers, property binding, threading with Task/Platform.runLater, navigation between the Kiosk (4 screens), Resto (4 screens) and Admin (5 screens) clients, keeping business logic out of controllers, and consistency with docs/ui-design.md. Use when wiring FXML controls to @FXML handlers, building kiosk/resto/admin screens, or integrating realtime updates into the UI."
license: MIT
metadata:
  author: uas-pbo
---

# JavaFX Development

Panduan menulis UI JavaFX untuk **MallFood** agar konsisten dan profesional.

> **Konteks v3:** ada **3 klien desktop** (Kiosk, Resto, Admin) + 1 klien mobile (halaman web di `api/`).
> Baca `docs/technical-spec.md` bagian 2 & 9 dan `docs/ui-design.md` sebelum menulis kode.

## Prinsip Utama

1. **Pisahkan UI dan logika.** `.fxml` untuk layout, `.css` untuk gaya, `*Controller` untuk event. Logika bisnis ada di `service/`.
2. **Satu `Stage` per mode.** Kiosk, Resto, dan Admin adalah mode berbeda; navigasi layar di dalam mode lewat `ScreenManager` — jangan buka `Stage` baru per layar.
3. **Ikuti `docs/ui-design.md`.** Warna, font, spacing, dan komponen harus sama di semua layar.
4. **Jangan blokir JavaFX Application Thread.** Operasi DB pakai `Task`/`Service` + `Platform.runLater`.
5. **Tiga klien, satu service.** Jangan menulis aturan bisnis baru di controller — kalau butuh aturan, tambahkan di `service/`.

## Struktur

```
src/main/java/com/mallfood/view/
├── MainApp.java              # inisialisasi Stage & pemilih mode
├── ScreenManager.java        # navigasi antar layar
├── Sesi.java                 # pengguna login (resto/admin)
├── components/               # kartu resto, kartu menu, badge status, dialog
├── kiosk/                    # K1 pilih resto, K2 menu, K3 bayar, K4 kode
├── resto/                    # R1 login, R2 pesanan, R3 detail, R4 menu
└── admin/                    # A1 login, A2 dashboard, A3 kelola, A4 pesanan, A5 rekap

src/main/resources/com/mallfood/view/
├── kiosk-*.fxml              # 4 file
├── resto-*.fxml              # 4 file
├── admin-*.fxml              # 5 file
└── mallfood.css
```

## Controller yang Benar

```java
public class KioskBayarController {
    @FXML private Label totalLabel;
    @FXML private TextField nominalField;
    private final OrderService orderService = AppContext.orderService();

    @FXML
    private void onBayar() {
        try {
            double nominal = Double.parseDouble(nominalField.getText());
            GrupPesanan grup = orderService.checkout(
                AppContext.keranjang(), metodeTerpilih, nominal, noHp,
                TipePesanan.BAWA_PULANG, SumberPesanan.KIOSK);
            ScreenManager.showKioskBerhasil(grup);
        } catch (NumberFormatException ex) {
            Dialog.error("Nominal harus berupa angka.");
        } catch (PembayaranKurangException | InputTidakValidException
                 | StokHabisException ex) {
            Dialog.error(ex.getMessage());
        }
    }
}
```

Contoh controller resto (butuh sesi):

```java
@FXML
private void onTandaiSiap() {
    try {
        orderService.ubahStatusPesanan(
            pesananTerpilih.getKodePesanan(), StatusPesanan.SIAP, Sesi.getPengguna());
        muatUlangTabel();
    } catch (AksesDitolakException | InputTidakValidException ex) {
        Dialog.error(ex.getMessage());
    }
}
```

**Dilarang di controller:** menghitung total, mengecek stok, menyusun SQL, memutuskan status, memeriksa `kodeResto` sendiri (otorisasi di service).

## FXML + CSS

- Gunakan `VBox`/`HBox`/`GridPane`/`BorderPane`; **hindari** absolute positioning.
- Beri `fx:id` hanya pada node yang dipakai controller.
- Terapkan gaya lewat class CSS (`.button-primary`, `.card`, `.badge-siap`, `.button-kiosk`), bukan `setStyle` bertebaran.
- `stylesheets` di-load sekali di root.
- **Kiosk:** target sentuh minimal 56 px, font besar (lihat tabel tipografi kiosk), tanpa efek hover.

## Binding

- Gunakan `Bindings`/`ObservableList` untuk tabel:
  ```java
  menuTable.setItems(FXCollections.observableArrayList(menuService.daftarMenu(kodeResto)));
  ```
- Untuk total, panggil service/model (`pesanan.hitungTotal()`) dan set label; jangan hitung manual di controller.
- Badge status pakai `cellFactory` + `getStyleClass().add(badgeClass(status))`.

## Threading

```java
Task<List<Pesanan>> task = new Task<>() {
    @Override protected List<Pesanan> call() {
        return orderService.riwayat();     // operasi lambat
    }
};
task.setOnSucceeded(e -> table.setItems(FXCollections.observableArrayList(task.getValue())));
new Thread(task).start();
```

## Realtime ke UI

- `OrderNotifier` menerima event dari PostgreSQL (`LISTEN/NOTIFY`) di thread sendiri.
- Saat event masuk (bukan FX thread), panggil `Platform.runLater(() -> refreshTable())`.
- Sediakan fallback polling (`Timeline` 3 detik) bila notifikasi tidak tersedia.
- Payload hanya `kode_pesanan` + `status` — jangan berharap data lain di event.

## Validasi & Pesan

- Validasi format di controller (angka, tidak kosong).
- Validasi bisnis di service; tampilkan pesan exception dengan dialog ramah.
- Status ditampilkan sebagai badge berwarna (lihat `docs/ui-design.md` bagian 3.5).
- Login gagal → pesan generik *"Username atau password salah"* (jangan bocorkan mana yang salah).

## Checklist Sebelum Selesai

- [ ] Tidak ada logika bisnis / SQL di controller.
- [ ] Semua layar memakai style dari CSS & design system.
- [ ] Operasi DB tidak memblokir FX thread.
- [ ] Error ditampilkan ramah, bukan stack trace.
- [ ] Realtime refresh berjalan di FX thread (`Platform.runLater`).
- [ ] Aksi resto mengirim `Sesi.getPengguna()` ke service (otorisasi).
- [ ] Kiosk punya reset sesi setelah idle.
