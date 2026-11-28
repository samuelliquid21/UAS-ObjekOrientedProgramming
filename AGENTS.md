# AGENTS.md — Aturan Wajib untuk AI/Agent & Tim

Dokumen ini mengikat **semua** yang menyentuh kode proyek **MallFood**, termasuk AI/agent. Tujuannya: kode **konsisten, aman, jelas, dan tidak asal-asalan**.

> **Baca dulu:** `README.md` → `docs/prd.md` → `docs/technical-spec.md` → `docs/database.md` → `docs/ui-design.md` → `docs/wbs.md`.

---

## 1. Konteks Proyek (jangan salah paham)

- Aplikasi **desktop JavaFX** (FXML + CSS + Controller).
- Domain: **1 Mall, multi-resto, self-pickup di Gate 1**.
- **Tidak ada kurir. Tidak ada delivery. Tidak ada login/peran.**
- 1 pesanan = **1 restoran**.
- Status pesanan: `DIPROSES` → `SIAP_GATE_1` → `SELESAI`.
- Database **PostgreSQL**, realtime via `LISTEN/NOTIFY`.
- Ada **3 layar utama** + 1 layar **Monitor** (bonus demo realtime).

Jika permintaan bertentangan dengan ini (mis. menambah kurir), **berhenti dan tanyakan**.

---

## 2. Arsitektur Berlapis (WAJIB)

```
view (JavaFX) → service (bisnis) → repository (SQL) → PostgreSQL
                        ↑
                      model (OOP murni)
```

**Aturan keras:**

1. **Tidak ada logika bisnis di `view/`.** Controller hanya: baca input, panggil `service`, tampilkan hasil/error. Tidak menghitung total, tidak memutuskan status.
2. **Tidak ada SQL di `view/` maupun `service/`.** Semua akses database lewat `repository/`.
3. **Model (`model/`) tidak tahu database/JavaFX.** Hanya state + behavior.
4. **Service bergantung pada abstraksi** (`MetodePembayaran` interface, `MenuItem` abstract), bukan class konkret.

**Cara cepat mendeteksi pelanggaran:** jika `Controller` berisi `SELECT`/`INSERT` atau `for` menghitung total → salah. Jika `model` meng-import `javafx`/`java.sql` → salah.

---

## 3. Tanggung Jawab Tiap Folder

| Folder | Lapisan | Isi | Tidak boleh berisi |
|---|---|---|---|
| `app/` | Backend | `Main`, `DatabaseConfig`, `AppContext` (wiring) | Logika bisnis |
| `model/` | Backend | `MenuItem`, `Makanan`, `Minuman`, `Restoran`, `ItemKeranjang`, `Pesanan` | SQL, JavaFX |
| `model/enums/` | Backend | `StatusPesanan`, `TipeMenu`, `MetodeBayar` | Logika |
| `service/` | Backend | `OrderService` (alur pesanan, validasi) | SQL, JavaFX |
| `repository/` | Backend | interface + implementasi JDBC | Logika bisnis |
| `exception/` | Backend | `StokHabisException`, `InputTidakValidException`, `PembayaranKurangException` | — |
| `realtime/` | Backend | `OrderNotifier` (LISTEN/NOTIFY) | — |
| `view/` | Frontend | Controller JavaFX + komponen | Logika bisnis, SQL |
| `resources/.../view/` | Frontend | `.fxml`, `.css` | Kode Java |

---

## 4. Konvensi Java

- **Bahasa identifier**: Indonesia untuk domain (`Pesanan`, `hitungTotal`) atau Inggris untuk teknis (`OrderService`) — **pilih satu dan konsisten per lapisan**. Teks UI: **Indonesia**.
- Class: `PascalCase` (`ItemKeranjang`). Method/variabel: `camelCase` (`hitungTotal`). Konstanta: `UPPER_SNAKE_CASE`. Package: huruf kecil (`com.mallfood.service`).
- Semua method publik: tipe parameter & return eksplisit.
- Field `private` (encapsulation); akses lewat getter/setter + validasi.
- `final` untuk field yang tidak berubah.
- Tidak ada `System.out.println` untuk logika; gunakan exception + tampilkan di UI.
- Komentar hanya untuk logika rumit.

---

## 5. Aturan JavaFX (Frontend)

- UI dipisah: **`.fxml` di `resources/.../view/`**, **gaya di `.css`**, **logika di `*Controller`**.
- Controller memakai `@FXML` untuk binding; event handler hanya memanggil service.
- **Threading**: operasi lambat (DB) tidak boleh memblokir JavaFX Application Thread. Gunakan `Task`/`Service` JavaFX atau jalankan lalu `Platform.runLater(...)` untuk update UI.
- Validasi format input **boleh** di controller; validasi bisnis **wajib** di service.
- Error ditampilkan lewat dialog/label ramah (bukan `printStackTrace`).
- Ikuti `docs/ui-design.md` (palet, font, spacing, komponen) — jangan bikin gaya sendiri.

Contoh pola benar:

```java
@FXML private void onBuatPesanan() {
    try {
        Pesanan pesanan = orderService.checkout(
            keranjang, metodeTerpilih, nominalInput);
        tampilkanStatus(pesanan);
    } catch (PembayaranKurangException | InputTidakValidException | StokHabisException ex) {
        tampilkanError(ex.getMessage());
    }
}
```

Contoh salah:

```java
@FXML private void onBuatPesanan() {
    double total = 0;                       // SALAH: bisnis di controller
    for (ItemKeranjang i : keranjang) total += i.getSubtotal();
    // ... SQL ...                          // SALAH: SQL di controller
}
```

---

## 6. Prinsip OOP yang Harus Terlihat

- **Encapsulation**: field `private`, akses tervalidasi.
- **Inheritance**: `MenuItem` → `Makanan`, `Minuman`; `MetodePembayaran` → `PembayaranTunai`, `PembayaranTransfer`.
- **Polymorphism**: `hitungHarga()` / `getDeskripsi()` di-override; `prosesBayar()` beda per metode.
- **Abstract class**: `MenuItem`.
- **Interface**: `MetodePembayaran`.
- **Collection**: `List<MenuItem>`, `List<ItemKeranjang>`, `List<Pesanan>`.
- **Exception**: `StokHabisException`, `InputTidakValidException`, `PembayaranKurangException`.

---

## 7. SOLID yang Wajib Terlihat

| Prinsip | Bukti |
|---|---|
| **S** | `Pesanan`/`ItemKeranjang` urus data & total; `Pembayaran*` urus aturan bayar; `OrderService` urus alur; `Controller` urus tampilan |
| **O** | Tambah `PaketHemat` atau `PembayaranQRIS` cukup class baru, tanpa ubah `Pesanan`/`OrderService` |
| **L** | `Makanan`/`Minuman` bisa menggantikan `MenuItem` |
| **I** | Interface `MetodePembayaran` kecil & fokus |
| **D** | `OrderService`/`Pesanan` bergantung pada interface/abstract, bukan konkret |

---

## 8. Keamanan (WAJIB)

- **Selalu** `PreparedStatement`; jangan menyusun SQL dengan konkatenasi string (anti SQL injection).
- Jangan commit `.env`/kredensial. Hanya `.env.example` placeholder.
- Jangan menaruh data pribadi asli di seed/dokumen/test.
- Validasi input (jumlah > 0, nominal bayar ≥ total) dan tangani exception.
- Realtime `pg_notify` hanya mengirim `kode_pesanan` + `status` (bukan data sensitif).

---

## 9. Verifikasi Sebelum Selesai

1. `mvn -q clean javafx:run` berjalan (setelah `pom.xml` dibuat tim dari `docs/setup-dev.md`).
2. Skenario: pilih resto → menu → keranjang → checkout → bayar → status → selesai.
3. Uji exception: stok habis, input salah, bayar kurang.
4. Uji realtime: buat pesanan di satu jendela → muncul di Monitor.
5. GUI konsisten dengan `docs/ui-design.md`.
6. Tidak ada SQL/logika bisnis di `view/`.

---

## 10. Cara Membantu Tim (untuk AI/agent)

- **Jangan mengerjakan seluruh tugas mahasiswa.** Berikan **arahan, penjelasan, contoh kecil, dan checklist**; biarkan tim menulis kode utama.
- Saat diminta kode, kerjakan **per bagian kecil** sesuai WBS dan jelaskan alasannya.
- Selalu tunjuk dokumen acuan (`docs/...`) agar keputusan bisa dilacak.
- Jika ada keputusan desain yang belum final, catat di `docs/open-decisions.md` — jangan diam-diam mengubah scope.

---

## 11. Larangan

- Jangan menambah dependency tanpa persetujuan/dicatat.
- Jangan membuat folder dasar baru di luar struktur.
- Jangan menaruh logika di `Main` selain bootstrap.
- Jangan menambah kurir/delivery/login tanpa keputusan di `open-decisions.md`.
