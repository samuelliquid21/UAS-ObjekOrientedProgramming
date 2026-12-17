package com.mallfood.api;

import com.mallfood.exception.InputTidakValidException;
import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.exception.StokHabisException;
import com.mallfood.model.GrupPesanan;
import com.mallfood.model.Makanan;
import com.mallfood.model.MetodePembayaran;
import com.mallfood.model.PembayaranKartu;
import com.mallfood.model.PembayaranKasir;
import com.mallfood.model.PembayaranQRIS;
import com.mallfood.model.enums.TipePesanan;
import com.mallfood.model.MenuItem;
import com.mallfood.model.Restoran;
import com.mallfood.repository.dto.AntreanRow;
import com.mallfood.repository.dto.TrackingRow;
import com.mallfood.service.MenuService;
import com.mallfood.service.OrderService;
import com.mallfood.service.TrackingService;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * HTTP server untuk web status & papan antrean TV.
 * Handler hanya: baca request -> panggil service -> tulis JSON.
 */
public final class ApiServer {
    private static final int MAX_FORM_BYTES = 16 * 1024;

    private final OrderService orderService;
    private final MenuService menuService;
    private final TrackingService trackingService;
    private final HttpServer server;
    private final Path webRoot;

    public ApiServer(MenuService menuService, TrackingService trackingService, OrderService orderService, int port)
            throws IOException {
        this.menuService = menuService;
        this.orderService = orderService;
        this.trackingService = trackingService;
        this.webRoot = Path.of("web").toAbsolutePath().normalize();
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.setExecutor(Executors.newFixedThreadPool(8));
        this.server.createContext("/api/resto", this::handleResto);
        this.server.createContext("/api/pesanan", this::handlePesanan);
        this.server.createContext("/api/antrean", this::handleAntrean);
        this.server.createContext("/", this::handleStatic);
    }

    public void start() {
        server.start();
        System.out.println("Web + API: http://localhost:" + server.getAddress().getPort());
    }

    public void stop() {
        server.stop(0);
    }

    private void handleResto(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        try {
            String[] parts = ex.getRequestURI().getPath().split("/");
            if (parts.length == 3) {
                sendJson(ex, 200, restoranJson(menuService.daftarRestoran()));
                return;
            }
            if (parts.length == 4) {
                sendJson(ex, 200, restoDetailJson(menuService.muatResto(parts[3])));
                return;
            }
            if (parts.length == 5 && "menu".equals(parts[4])) {
                sendJson(ex, 200, menuJson(menuService.menuResto(parts[3])));
                return;
            }
            sendJson(ex, 404, Json.error("Endpoint tidak ditemukan."));
        } catch (Exception e) {
            sendError(ex, e);
        }
    }

    private void handlePesanan(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        boolean root = "/api/pesanan".equals(path) || "/api/pesanan/".equals(path);
        boolean tracking = path.matches("/api/pesanan/[^/]+(?:/status)?/?");
        if (!root && !tracking) {
            sendJson(ex, 404, Json.error("Endpoint tidak ditemukan."));
            return;
        }
        String method = ex.getRequestMethod();
        if (root && "POST".equals(method)) {
            buatPesanan(ex);
            return;
        }
        if (!"GET".equals(method)) {
            ex.getResponseHeaders().set("Allow", root ? "GET, POST" : "GET");
            methodNotAllowed(ex);
            return;
        }
        try {
            String nomor = root ? queryParam(ex, "nomor") : path.split("/")[3];
            sendJson(ex, 200, trackingJson(trackingService.cariTracking(nomor)));
        } catch (Exception e) {
            sendError(ex, e);
        }
    }

    private void buatPesanan(HttpExchange ex) throws IOException {
        String contentType = ex.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !contentType.split(";", 2)[0].strip().toLowerCase(Locale.ROOT)
                .equals("application/x-www-form-urlencoded")) {
            sendJson(ex, 415, Json.error("Gunakan application/x-www-form-urlencoded."));
            return;
        }

        GrupPesanan grup;
        try (var input = ex.getRequestBody()) {
            byte[] data = input.readNBytes(MAX_FORM_BYTES + 1);
            if (data.length > MAX_FORM_BYTES) {
                sendJson(ex, 413, Json.error("Data pesanan terlalu besar."));
                return;
            }
            Map<String, String> form = new HashMap<>();
            List<OrderService.ItemMobile> items = new ArrayList<>();
            for (String pair : new String(data, StandardCharsets.UTF_8).split("&", -1)) {
                String[] field = pair.split("=", 2);
                if (field.length != 2) {
                    throw new IllegalArgumentException();
                }
                String key = URLDecoder.decode(field[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(field[1], StandardCharsets.UTF_8);
                if ("item".equals(key)) {
                    String[] item = value.split(":", -1);
                    if (item.length != 2) {
                        throw new IllegalArgumentException();
                    }
                    items.add(new OrderService.ItemMobile(Integer.parseInt(item[0]),
                            Integer.parseInt(item[1])));
                } else if (form.putIfAbsent(key, value) != null) {
                    throw new IllegalArgumentException();
                }
            }
            MetodePembayaran metode = switch (form.getOrDefault("metode", "")) {
                case "QRIS" -> new PembayaranQRIS();
                case "KARTU" -> new PembayaranKartu();
                case "KASIR" -> new PembayaranKasir();
                default -> throw new InputTidakValidException("Metode pembayaran tidak valid.");
            };
            String nominal = form.getOrDefault("nominal", "");
            if (!nominal.matches("[0-9]{1,12}(?:[.][0-9]{1,2})?")) {
                throw new InputTidakValidException("Nominal harus berupa angka dengan maksimal dua desimal.");
            }
            TipePesanan tipe = TipePesanan.valueOf(form.getOrDefault("tipe_pesanan", ""));
            grup = orderService.checkoutMobile(items, metode, new BigDecimal(nominal), tipe);
        } catch (IllegalArgumentException e) {
            sendJson(ex, 400, Json.error("Format data pesanan tidak valid."));
            return;
        } catch (InputTidakValidException | PembayaranKurangException e) {
            sendJson(ex, 400, Json.error(e.getMessage()));
            return;
        } catch (StokHabisException e) {
            sendJson(ex, 409, Json.error(e.getMessage()));
            return;
        } catch (SQLException e) {
            sendError(ex, e);
            return;
        }

        String nomor = grup.getNomorAntrean();
        ex.getResponseHeaders().set("Location", "/api/pesanan/" + nomor);
        sendJson(ex, 201, "{\"nomor_antrean\":" + Json.str(nomor)
                + ",\"total\":" + Json.num(grup.hitungTotal()) + "}");
    }

    private void handleAntrean(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        try {
            String[] parts = ex.getRequestURI().getPath().split("/");
            String kode = parts.length >= 4 && !parts[3].isBlank() ? parts[3]
                    : queryParam(ex, "resto");
            List<AntreanRow> rows = kode == null || kode.isBlank()
                    ? trackingService.daftarAntrean()
                    : trackingService.daftarAntreanResto(kode);
            StringBuilder disiapkan = new StringBuilder("[");
            StringBuilder siap = new StringBuilder("[");
            for (AntreanRow row : rows) {
                if ("SIAP".equals(row.status())) {
                    appendAntrean(siap, row);
                } else if ("DIPROSES".equals(row.status())) {
                    appendAntrean(disiapkan, row);
                }
            }
            String body = "{\"disiapkan\":" + disiapkan.append(']')
                    + ",\"siap\":" + siap.append(']') + "}";
            sendJson(ex, 200, body);
        } catch (Exception e) {
            sendError(ex, e);
        }
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        String path = ex.getRequestURI().getPath();
        if ("/".equals(path)) {
            path = "/index.html";
        } else if ("/antrean".equals(path) || path.startsWith("/antrean/")) {
            path = "/antrean.html";
        } else if (path.startsWith("/r/")) {
            path = "/resto.html";
        } else if ("/status".equals(path)) {
            path = "/status.html";
        }
        Path file = webRoot.resolve(path.substring(1)).normalize();
        if (!file.startsWith(webRoot)) {
            sendText(ex, 403, "Forbidden");
            return;
        }
        if (!Files.exists(file) || Files.isDirectory(file)) {
            Path alternatif = Path.of(file.toString() + ".html");
            if (Files.exists(alternatif)) {
                file = alternatif;
            } else {
                sendText(ex, 404, "Halaman tidak ditemukan");
                return;
            }
        }
        byte[] data = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", contentType(file.getFileName().toString()));
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(200, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    private String restoranJson(List<Restoran> daftar) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < daftar.size(); i++) {
            Restoran r = daftar.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('{')
                    .append("\"kode_resto\":").append(Json.str(r.getKodeResto())).append(',')
                    .append("\"nama\":").append(Json.str(r.getNama())).append(',')
                    .append("\"counter\":").append(Json.num(r.getCounter())).append(',')
                    .append("\"jam_buka\":").append(Json.str(r.getJamBuka())).append(',')
                    .append("\"inisial\":").append(Json.str(r.getInisial())).append(',')
                    .append("\"deskripsi\":").append(Json.str(r.getDeskripsi())).append(',')
                    .append("\"aktif\":").append(Json.bool(r.isAktif())).append(',')
                    .append("\"web_aktif\":").append(Json.bool(r.isWebAktif())).append(',')
                    .append("\"logo_url\":").append(Json.str("/assets/resto/" + r.getKodeResto() + ".jpg")).append(',')
                    .append("\"url\":").append(Json.str("/r/" + r.getKodeResto()))
                    .append('}');
        }
        return sb.append(']').toString();
    }

    private String restoDetailJson(Restoran r) {
        return new StringBuilder("{")
                .append("\"kode_resto\":").append(Json.str(r.getKodeResto())).append(',')
                .append("\"nama\":").append(Json.str(r.getNama())).append(',')
                .append("\"counter\":").append(Json.num(r.getCounter())).append(',')
                .append("\"jam_buka\":").append(Json.str(r.getJamBuka())).append(',')
                .append("\"inisial\":").append(Json.str(r.getInisial())).append(',')
                .append("\"deskripsi\":").append(Json.str(r.getDeskripsi())).append(',')
                .append("\"aktif\":").append(Json.bool(r.isAktif())).append(',')
                .append("\"web_aktif\":").append(Json.bool(r.isWebAktif())).append(',')
                .append("\"logo_url\":").append(Json.str("/assets/resto/" + r.getKodeResto() + ".jpg")).append(',')
                .append("\"menu\":").append(menuJson(r.getMenu()))
                .append('}').toString();
    }

    private String menuJson(List<MenuItem> daftar) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < daftar.size(); i++) {
            MenuItem m = daftar.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('{')
                    .append("\"id\":").append(Json.num(m.getId())).append(',')
                    .append("\"nama\":").append(Json.str(m.getNama())).append(',')
                    .append("\"harga\":").append(Json.num(m.hitungHarga())).append(',')
                    .append("\"stok\":").append(Json.num(m.getStok())).append(',')
                    .append("\"tipe\":").append(Json.str(m instanceof Makanan ? "MAKANAN" : "MINUMAN"))
                    .append(',')
                    .append("\"kategori\":").append(Json.str(m.getKategori())).append(',')
                    .append("\"deskripsi\":").append(Json.str(m.getDeskripsi())).append(',')
                    .append("\"gambar_url\":").append(Json.str("/assets/menu/" + m.getId() + ".jpg")).append(',')
                    .append("\"tersedia\":").append(Json.bool(m.isTersedia()))
                    .append('}');
        }
        return sb.append(']').toString();
    }

    private String trackingJson(List<TrackingRow> rows) {
        TrackingRow h = rows.get(0);
        StringBuilder sb = new StringBuilder("{")
                .append("\"nomor_antrean\":").append(Json.str(h.nomorAntrean())).append(',')
                .append("\"tipe_pesanan\":").append(Json.str(h.tipePesanan())).append(',')
                .append("\"subtotal\":").append(Json.num(h.subtotal())).append(',')
                .append("\"pajak\":").append(Json.num(h.pajak())).append(',')
                .append("\"total\":").append(Json.num(h.total())).append(',')
                .append("\"status_bayar\":").append(Json.str(h.statusBayar())).append(',')
                .append("\"resto\":[");
        for (int i = 0; i < rows.size(); i++) {
            TrackingRow r = rows.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('{')
                    .append("\"kode_resto\":").append(Json.str(r.kodeResto())).append(',')
                    .append("\"nama\":").append(Json.str(r.namaResto())).append(',')
                    .append("\"counter\":").append(Json.num(r.counter())).append(',')
                    .append("\"status\":").append(Json.str(r.status())).append(',')
                    .append("\"kode_pesanan\":").append(Json.str(r.kodePesanan()))
                    .append('}');
        }
        return sb.append("]}").toString();
    }

    private void appendAntrean(StringBuilder sb, AntreanRow row) {
        if (sb.length() > 1) {
            sb.append(',');
        }
        sb.append('{')
                .append("\"nomor_antrean\":").append(Json.str(row.nomorAntrean())).append(',')
                .append("\"kode_resto\":").append(Json.str(row.kodeResto())).append(',')
                .append("\"nama\":").append(Json.str(row.namaResto())).append(',')
                .append("\"counter\":").append(Json.num(row.counter()))
                .append('}');
    }

    private void sendJson(HttpExchange ex, int status, String body) throws IOException {
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        Headers headers = ex.getResponseHeaders();
        headers.set("Content-Type", "application/json; charset=utf-8");
        headers.set("Cache-Control", "no-store");
        headers.set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    private void sendText(HttpExchange ex, int status, String body) throws IOException {
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(status, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    private void methodNotAllowed(HttpExchange ex) throws IOException {
        sendJson(ex, 405, Json.error("Metode tidak diizinkan."));
    }

    private void sendError(HttpExchange ex, Exception e) throws IOException {
        if (e instanceof InputTidakValidException) {
            sendJson(ex, 404, Json.error(e.getMessage()));
        } else if (e instanceof SQLException) {
            System.err.println("API SQL error: " + e.getMessage());
            sendJson(ex, 500, Json.error("Gagal membaca database."));
        } else {
            System.err.println("API error: " + e.getMessage());
            sendJson(ex, 500, Json.error("Terjadi kesalahan server."));
        }
    }

    private static String queryParam(HttpExchange ex, String key) {
        String query = ex.getRequestURI().getRawQuery();
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            String name = idx >= 0 ? pair.substring(0, idx) : pair;
            if (name.equals(key)) {
                String value = idx >= 0 ? pair.substring(idx + 1) : "";
                return URLDecoder.decode(value, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static String contentType(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (n.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (n.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        if (n.endsWith(".json")) {
            return "application/json; charset=utf-8";
        }
        if (n.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (n.endsWith(".png")) {
            return "image/png";
        }
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (n.endsWith(".webp")) {
            return "image/webp";
        }
        if (n.endsWith(".ico")) {
            return "image/x-icon";
        }
        if (n.endsWith(".woff2")) {
            return "font/woff2";
        }
        return "application/octet-stream";
    }
}
