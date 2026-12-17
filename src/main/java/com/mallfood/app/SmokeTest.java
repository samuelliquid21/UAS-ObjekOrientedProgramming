package com.mallfood.app;

import com.mallfood.model.MenuItem;
import com.mallfood.model.Pengguna;
import com.mallfood.model.Restoran;
import com.mallfood.repository.impl.JdbcMenuItemRepository;
import com.mallfood.repository.impl.JdbcPenggunaRepository;
import com.mallfood.repository.impl.JdbcRestoranRepository;
import com.mallfood.service.AuthService;
import com.mallfood.service.MenuService;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class SmokeTest {
    public static void main(String[] args) throws Exception {
        System.out.println("=== KONEKSI ===");
        try (Connection c = DatabaseConfig.getConnection()) {
            System.out.println("URL      : " + c.getMetaData().getURL());
            System.out.println("restoran : " + count(c, "restoran"));
            System.out.println("menu_item: " + count(c, "menu_item"));
            System.out.println("pengguna : " + count(c, "pengguna"));
        }

        System.out.println("\n=== LOGIN (PBKDF2) ===");
        AuthService auth = new AuthService(new JdbcPenggunaRepository());
        Pengguna admin = auth.login("admin_mallfood", "mymallfoodappweb123");
        System.out.println("admin_mallfood    -> " + admin.getPeran() + " (" + admin.getNama() + ")");
        Pengguna resto = auth.login("muyami_sushi", "muyami_sushi12345678");
        System.out.println("muyami_sushi      -> " + resto.getPeran() + " (" + resto.getNama() + ")");

        System.out.println("\n=== MENU ===");
        MenuService menuService = new MenuService(
                new JdbcRestoranRepository(), new JdbcMenuItemRepository());
        List<Restoran> daftar = menuService.daftarRestoran();
        System.out.println("restoran aktif: " + daftar.size());
        for (Restoran r : daftar) {
            System.out.println("  [" + r.getKodeResto() + "] " + r.getNama()
                    + " (counter " + r.getCounter() + ")");
        }
        System.out.println("menu R01:");
        for (MenuItem m : menuService.menuResto("R01")) {
            System.out.println("  - " + m.getDeskripsi() + " = Rp" + m.hitungHarga());
        }
        System.out.println("\nSMOKE OK");
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT count(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
