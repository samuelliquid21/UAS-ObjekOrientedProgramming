package com.mallfood.app;

import com.formdev.flatlaf.FlatLightLaf;
import com.mallfood.api.ApiServer;
import com.mallfood.repository.GrupPesananRepository;
import com.mallfood.repository.JdbcTransaksiCheckout;
import com.mallfood.repository.MenuItemRepository;
import com.mallfood.repository.PembayaranRepository;
import com.mallfood.repository.PenggunaRepository;
import com.mallfood.repository.PesananRepository;
import com.mallfood.repository.RestoranRepository;
import com.mallfood.repository.impl.JdbcGrupPesananRepository;
import com.mallfood.repository.impl.JdbcMenuItemRepository;
import com.mallfood.repository.impl.JdbcPembayaranRepository;
import com.mallfood.repository.impl.JdbcPenggunaRepository;
import com.mallfood.repository.impl.JdbcPesananRepository;
import com.mallfood.repository.impl.JdbcRestoranRepository;
import com.mallfood.service.AdminService;
import com.mallfood.service.AuthService;
import com.mallfood.service.MenuService;
import com.mallfood.service.OrderService;
import com.mallfood.service.TrackingService;
import com.mallfood.view.AdminPanel;
import com.mallfood.view.AntreanPanel;
import com.mallfood.view.KioskPanel;
import com.mallfood.view.RestoPanel;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();

        RestoranRepository restoranRepo = new JdbcRestoranRepository();
        MenuItemRepository menuRepo = new JdbcMenuItemRepository();
        PenggunaRepository penggunaRepo = new JdbcPenggunaRepository();
        GrupPesananRepository grupRepo = new JdbcGrupPesananRepository();
        PesananRepository pesananRepo = new JdbcPesananRepository();
        PembayaranRepository pembayaranRepo = new JdbcPembayaranRepository();

        MenuService menuService = new MenuService(restoranRepo, menuRepo);
        AuthService authService = new AuthService(penggunaRepo);
        AdminService adminService = new AdminService(restoranRepo, penggunaRepo);
        OrderService orderService = new OrderService(
                grupRepo, pesananRepo, pembayaranRepo, restoranRepo, menuRepo, new JdbcTransaksiCheckout());
        TrackingService trackingService = new TrackingService(pesananRepo);

        try {
            new ApiServer(menuService, trackingService, orderService, 8080).start();
        } catch (IOException e) {
            System.err.println("Gagal menyalakan web/API: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            javax.swing.UIManager.put("Component.arc", 12);
            javax.swing.UIManager.put("Button.arc", 12);
            javax.swing.UIManager.put("TextComponent.arc", 10);
            javax.swing.UIManager.put("Component.focusWidth", 1);

            JFrame frame = new JFrame("MallFood - Sistem Self-Order");
            java.awt.image.BufferedImage logo = com.mallfood.view.theme.UiTheme.bacaGambar("brand/logo-mark.png");
            if (logo != null) {
                frame.setIconImage(logo);
            }
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1360, 860);
            frame.setMinimumSize(new java.awt.Dimension(620, 720));

            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(com.mallfood.view.theme.UiTheme.bold(14));
            tabs.addTab("Kiosk", new KioskPanel(menuService, orderService));
            tabs.addTab("Panel Resto", new RestoPanel(authService, pesananRepo, menuService, orderService));
            tabs.addTab("Panel Admin", new AdminPanel(authService, menuService, adminService));
            tabs.addTab("Antrean", new AntreanPanel(menuService, trackingService));

            frame.add(tabs);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
