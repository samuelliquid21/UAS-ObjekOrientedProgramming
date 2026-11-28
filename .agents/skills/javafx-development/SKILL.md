---
name: javafx-development
description: "Apply this skill whenever writing, reviewing, or refactoring the JavaFX desktop UI of MallFood. Covers FXML layout, CSS styling, controllers, property binding, threading with Task/Platform.runLater, navigation between the 3 main screens, keeping business logic out of controllers, and consistency with docs/ui-design.md. Use when wiring FXML controls to @FXML handlers, building the resto/menu, checkout, or status screens, or integrating realtime updates into the UI."
license: MIT
metadata:
  author: uas-pbo
---

# JavaFX Development

Panduan menulis UI JavaFX untuk **MallFood** agar konsisten dan profesional.

## Prinsip Utama

1. **Pisahkan UI dan logika.** `.fxml` untuk layout, `.css` untuk gaya, `*Controller` untuk event. Logika bisnis ada di `service/`.
2. **Satu `Stage` utama, banyak layar.** Ganti `Scene`/root lewat navigator (mis. `ScreenManager`), jangan buka `Stage` baru per layar (kecuali layar **Monitor** untuk demo realtime).
3. **Ikuti `docs/ui-design.md`.** Warna, font, spacing, dan komponen harus sama di semua layar.
4. **Jangan blokir JavaFX Application Thread.** Operasi DB pakai `Task`/`Service` + `Platform.runLater`.

## Struktur

```
src/main/java/com/mallfood/view/
├── MainApp.java              # menginisialisasi Stage & Scene
├── ScreenManager.java        # navigasi antar layar
├── components/               # komponen reusable (kartu resto, baris menu, dll)
├── PilihRestoController.java
├── CheckoutController.java
├── StatusController.java
└── MonitorController.java    # bonus demo realtime

src/main/resources/com/mallfood/view/
├── pilih-resto.fxml
├── checkout.fxml
├── status.fxml
├── monitor.fxml
└── mallfood.css
```

## Controller yang Benar

```java
public class CheckoutController {
    @FXML private Label totalLabel;
    @FXML private TextField nominalField;
    private final OrderService orderService = AppContext.orderService();

    @FXML
    private void onBuatPesanan() {
        try {
            double nominal = Double.parseDouble(nominalField.getText());
            Pesanan p = orderService.checkout(AppContext.keranjang(), metode, nominal);
            ScreenManager.showStatus(p);
        } catch (NumberFormatException ex) {
            Dialog.error("Nominal harus berupa angka.");
        } catch (PembayaranKurangException | InputTidakValidException
                 | StokHabisException ex) {
            Dialog.error(ex.getMessage());
        }
    }
}
```

**Dilarang di controller:** menghitung total, mengecek stok, menyusun SQL, memutuskan status.

## FXML + CSS

- Gunakan `VBox`/`HBox`/`GridPane`/`BorderPane`; **hindari** absolute positioning.
- Beri `fx:id` hanya pada node yang dipakai controller.
- Terapkan gaya lewat class CSS (`.button-primary`, `.card`, `.badge-siap`), bukan `setStyle` bertebaran.
- `stylesheets` di-load sekali di root.

## Binding

- Gunakan `Bindings`/`ObservableList` untuk tabel:
  ```java
  menuTable.setItems(FXCollections.observableArrayList(resto.getDaftarMenu()));
  ```
- Untuk total, panggil service/model (`keranjang.hitungTotal()`) dan set label; jangan hitung manual di controller.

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

- `OrderNotifier` menerima event dari PostgreSQL (`LISTEN/NOTIFY`).
- Saat event masuk (bukan di FX thread), panggil `Platform.runLater(() -> refreshTable())`.
- Sediakan fallback polling (`Timeline`) bila notifikasi tidak tersedia.

## Validasi & Pesan

- Validasi format di controller (angka, tidak kosong).
- Validasi bisnis di service; tampilkan pesan exception dengan dialog ramah.
- Status ditampilkan sebagai badge berwarna (lihat `docs/ui-design.md`).

## Checklist Sebelum Selesai

- [ ] Tidak ada logika bisnis / SQL di controller.
- [ ] Semua layar memakai style dari CSS & design system.
- [ ] Operasi DB tidak memblokir FX thread.
- [ ] Error ditampilkan ramah, bukan stack trace.
- [ ] Realtime refresh berjalan di FX thread (`Platform.runLater`).
