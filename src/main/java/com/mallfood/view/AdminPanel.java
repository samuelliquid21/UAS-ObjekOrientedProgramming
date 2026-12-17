package com.mallfood.view;

import com.mallfood.exception.AksesDitolakException;
import com.mallfood.exception.InputTidakValidException;
import com.mallfood.model.Admin;
import com.mallfood.model.MenuItem;
import com.mallfood.model.Pengguna;
import com.mallfood.model.Restoran;
import com.mallfood.service.AdminService;
import com.mallfood.service.AuthService;
import com.mallfood.service.MenuService;
import com.mallfood.view.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Panel admin: dashboard ringkas, kelola restoran, status web, dan akun resto.
 */
public class AdminPanel extends JPanel {
    private final AuthService authService;
    private final MenuService menuService;
    private final AdminService adminService;
    private final CardLayout cards = new CardLayout();
    private final JPanel isi = new JPanel(cards);

    private final CardLayout kontenCards = new CardLayout();
    private final java.util.Map<String,AdminOperasionalPanel> operasional = new java.util.LinkedHashMap<>();
    private final JPanel konten = new JPanel(kontenCards);
    private final JLabel pageTitle = UiTheme.label("Dashboard", 28, UiTheme.TEXT, true);
    private final JLabel pageSub = UiTheme.label("", 13, UiTheme.MUTED, false);
    private final List<UiTheme.NavButton> navs = new ArrayList<>();

    private final JLabel lblTotalResto = UiTheme.label("0", 27, UiTheme.TEXT, true);
    private final JLabel lblRestoAktif = UiTheme.label("0", 27, UiTheme.TEXT, true);
    private final JLabel lblWebAktif = UiTheme.label("0", 27, UiTheme.TEXT, true);
    private final JLabel lblTotalMenu = UiTheme.label("0", 27, UiTheme.TEXT, true);
    private final JPanel chartHost = new JPanel(new BorderLayout());
    private final JPanel recentHost = new JPanel();
    private final JPanel restoList = new JPanel();
    private final JTextField cari = UiTheme.textField("Cari nama atau kode restoran…");
    private final List<Restoran> data = new ArrayList<>();

    public AdminPanel(AuthService authService, MenuService menuService, AdminService adminService) {
        this.authService = authService;
        this.menuService = menuService;
        this.adminService = adminService;
        setLayout(new BorderLayout());
        isi.add(buildLogin(), "login");
        isi.add(buildShell(), "dashboard");
        add(isi, BorderLayout.CENTER);
        cards.show(isi, "login");
    }

    private JPanel buildLogin() {
        JPanel layar = new JPanel(new GridBagLayout());
        layar.setBackground(UiTheme.NAVY);
        JPanel kartu = UiTheme.card();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(32, 38, 32, 38));
        kartu.setPreferredSize(new Dimension(410, 370));

        JPanel brand = UiTheme.brandLockup("FOOD COURT", false);
        JLabel judul = UiTheme.label("Panel Admin", 29, UiTheme.TEXT, true);
        JLabel sub = UiTheme.label("Kelola restoran, akun, dan website resto.",
                13, UiTheme.MUTED, false);
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        UiTheme.styleInput(user);
        UiTheme.styleInput(pass);
        user.putClientProperty("JTextField.placeholderText", "Username");
        pass.putClientProperty("JTextField.placeholderText", "Password");
        user.setAlignmentX(Component.LEFT_ALIGNMENT);
        pass.setAlignmentX(Component.LEFT_ALIGNMENT);
        user.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton masuk = UiTheme.primaryButton("Masuk ke panel");
        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        masuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        masuk.addActionListener(e -> login(user.getText(), new String(pass.getPassword())));
        pass.addActionListener(e -> login(user.getText(), new String(pass.getPassword())));

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(brand);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(5));
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(24));
        JLabel lUser = UiTheme.label("USERNAME", 11, UiTheme.MUTED, true);
        lUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(lUser);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(user);
        kartu.add(Box.createVerticalStrut(14));
        JLabel lPass = UiTheme.label("PASSWORD", 11, UiTheme.MUTED, true);
        lPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(lPass);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(pass);
        kartu.add(Box.createVerticalStrut(22));
        kartu.add(masuk);
        JLabel hint = UiTheme.label("Gunakan akun admin MallFood.", 12, UiTheme.MUTED, false);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(hint);
        layar.add(kartu);
        return layar;
    }

    private JPanel buildShell() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.BG);
        layar.add(buildSidebar(), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(buildHeader(), BorderLayout.NORTH);

        konten.setOpaque(false);
        konten.add(buildDashboard(), "dashboard");
        konten.add(buildKelolaResto(), "resto");
        for (String nama : java.util.List.of("Kiosk","Pencairan","Laporan Penjualan")) {
            AdminOperasionalPanel panel = new AdminOperasionalPanel(nama);
            operasional.put(nama,panel);
            konten.add(panel,nama);
        }
        kanan.add(konten, BorderLayout.CENTER);
        layar.add(kanan, BorderLayout.CENTER);
        return layar;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(UiTheme.NAVY);
        side.setPreferredSize(new Dimension(252, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(24, 16, 20, 16));

        JPanel brand = UiTheme.brandLockup("PANEL ADMIN", true);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        side.add(brand);
        side.add(Box.createVerticalStrut(28));

        JPanel profil = new JPanel();
        profil.setOpaque(false);
        profil.setLayout(new BoxLayout(profil, BoxLayout.Y_AXIS));
        profil.setAlignmentX(Component.LEFT_ALIGNMENT);
        profil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        profil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.DARK_BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        JLabel peer = UiTheme.label("Administrator", 14, Color.WHITE, true);
        JLabel akses = UiTheme.label("Akses penuh food court", 11,
                UiTheme.DARK_MUTED, false);
        peer.setAlignmentX(Component.LEFT_ALIGNMENT);
        akses.setAlignmentX(Component.LEFT_ALIGNMENT);
        profil.add(peer);
        profil.add(Box.createVerticalStrut(3));
        profil.add(akses);
        side.add(profil);
        side.add(Box.createVerticalStrut(26));

        side.add(sectionLabel("MENU UTAMA"));
        side.add(Box.createVerticalStrut(8));
        side.add(nav("Dashboard", "dashboard", true));
        side.add(Box.createVerticalStrut(4));
        side.add(nav("Restoran & Website", "resto", false));
        for (String nama : java.util.List.of("Kiosk","Pencairan","Laporan Penjualan")) side.add(nav(nama,nama,false));
        side.add(Box.createVerticalGlue());

        JPanel bantuan = UiTheme.RoundedPanel.class.cast(new UiTheme.RoundedPanel(
                UiTheme.DARK_PANEL, 14));
        bantuan.setLayout(new BoxLayout(bantuan, BoxLayout.Y_AXIS));
        bantuan.setBorder(new EmptyBorder(14, 14, 14, 14));
        bantuan.setAlignmentX(Component.LEFT_ALIGNMENT);
        bantuan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JLabel b1 = UiTheme.label("Butuh bantuan?", 12, Color.WHITE, true);
        JLabel b2 = UiTheme.label("Pantau web dan akun resto.",
                11, UiTheme.DARK_MUTED, false);
        b1.setAlignmentX(Component.LEFT_ALIGNMENT);
        b2.setAlignmentX(Component.LEFT_ALIGNMENT);
        bantuan.add(b1);
        bantuan.add(Box.createVerticalStrut(5));
        bantuan.add(b2);
        side.add(bantuan);
        side.add(Box.createVerticalStrut(12));

        JButton keluar = UiTheme.ghostButton("Keluar");
        keluar.setBackground(UiTheme.DARK_PANEL);
        keluar.setForeground(Color.WHITE);
        keluar.setBorder(BorderFactory.createLineBorder(UiTheme.DARK_BORDER, 1, true));
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.addActionListener(e -> cards.show(isi, "login"));
        side.add(keluar);
        return side;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = UiTheme.label(text, 10, UiTheme.DARK_MUTED, true);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 10, 0, 0));
        return label;
    }

    private UiTheme.NavButton nav(String text, String kartu, boolean aktif) {
        UiTheme.NavButton button = new UiTheme.NavButton(text);
        button.setAktif(aktif);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> tampilkan(kartu));
        navs.add(button);
        return button;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(18, 28, 18, 28)));
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(pageTitle);
        kiri.add(Box.createVerticalStrut(3));
        kiri.add(pageSub);
        header.add(kiri, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton muat = UiTheme.ghostButton("Muat ulang");
        muat.addActionListener(e -> muat());
        JButton tambah = UiTheme.primaryButton("Tambah restoran");
        tambah.addActionListener(e -> tambahResto());
        aksi.add(muat);
        aksi.add(tambah);
        header.add(aksi, BorderLayout.EAST);
        return header;
    }

    private JPanel buildDashboard() {
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        stats.add(stat("Total restoran", lblTotalResto, "Unit terdaftar"));
        stats.add(stat("Restoran aktif", lblRestoAktif, "Sedang beroperasi"));
        stats.add(stat("Website aktif", lblWebAktif, "Web resto terbuka"));
        stats.add(stat("Total menu", lblTotalMenu, "Seluruh kategori"));
        body.add(stats);
        body.add(Box.createVerticalStrut(16));

        JPanel tengah = new JPanel(new GridLayout(1, 2, 16, 0));
        tengah.setOpaque(false);
        tengah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        tengah.add(buildChartCard());
        tengah.add(buildQuickCard());
        body.add(tengah);
        body.add(Box.createVerticalStrut(16));

        UiTheme.RoundedPanel bawah = UiTheme.card();
        bawah.setLayout(new BorderLayout(0, 12));
        JPanel judul = new JPanel(new BorderLayout());
        judul.setOpaque(false);
        judul.add(UiTheme.label("Restoran terbaru", 16, UiTheme.TEXT, true),
                BorderLayout.WEST);
        JButton semua = UiTheme.ghostButton("Lihat semua");
        semua.addActionListener(e -> tampilkan("resto"));
        judul.add(semua, BorderLayout.EAST);
        bawah.add(judul, BorderLayout.NORTH);
        recentHost.setOpaque(false);
        recentHost.setLayout(new BoxLayout(recentHost, BoxLayout.Y_AXIS));
        bawah.add(recentHost, BorderLayout.CENTER);
        body.add(bawah);
        bungkus.add(body, BorderLayout.NORTH);
        return bungkus;
    }

    private JPanel stat(String judul, JLabel nilai, String catatan) {
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel label = UiTheme.label(judul, 12, UiTheme.MUTED, false);
        JLabel note = UiTheme.label(catatan, 11, UiTheme.ACCENT_TEXT, true);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(label);
        card.add(Box.createVerticalStrut(7));
        card.add(nilai);
        card.add(Box.createVerticalStrut(3));
        card.add(note);
        return card;
    }

    private JPanel buildChartCard() {
        UiTheme.RoundedPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 10));
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.add(UiTheme.label("Menu per kategori", 16, UiTheme.TEXT, true));
        judul.add(Box.createVerticalStrut(2));
        judul.add(UiTheme.label("Sebaran menu dari seluruh restoran",
                11, UiTheme.MUTED, false));
        card.add(judul, BorderLayout.NORTH);
        chartHost.setOpaque(false);
        card.add(chartHost, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickCard() {
        UiTheme.RoundedPanel card = UiTheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel judul = UiTheme.label("Aksi cepat", 16, UiTheme.TEXT, true);
        JLabel sub = UiTheme.label("Operasional yang sering dipakai admin.",
                11, UiTheme.MUTED, false);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(judul);
        card.add(Box.createVerticalStrut(3));
        card.add(sub);
        card.add(Box.createVerticalStrut(16));

        JButton resto = UiTheme.primaryButton("Tambah restoran baru");
        resto.setAlignmentX(Component.LEFT_ALIGNMENT);
        resto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        resto.addActionListener(e -> tambahResto());
        JButton akun = UiTheme.softButton("Buat akun resto");
        akun.setAlignmentX(Component.LEFT_ALIGNMENT);
        akun.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        akun.addActionListener(e -> tambahAkun());
        JButton kelola = UiTheme.softButton("Kelola status & website");
        kelola.setAlignmentX(Component.LEFT_ALIGNMENT);
        kelola.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kelola.addActionListener(e -> tampilkan("resto"));
        card.add(resto);
        card.add(Box.createVerticalStrut(9));
        card.add(akun);
        card.add(Box.createVerticalStrut(9));
        card.add(kelola);
        card.add(Box.createVerticalStrut(14));
        JLabel catatan = UiTheme.label(
                "Perubahan status langsung berlaku pada kiosk dan web resto.",
                11, UiTheme.MUTED, false);
        catatan.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(catatan);
        return card;
    }

    private JPanel buildKelolaResto() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JPanel cariWrap = new JPanel();
        cariWrap.setOpaque(false);
        cariWrap.setLayout(new BoxLayout(cariWrap, BoxLayout.Y_AXIS));
        JLabel cariLabel = UiTheme.label("CARI RESTORAN", 10, UiTheme.MUTED, true);
        cariLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cari.setPreferredSize(new Dimension(320, 38));
        cari.setMaximumSize(new Dimension(320, 38));
        cari.setAlignmentX(Component.LEFT_ALIGNMENT);
        cariWrap.add(cariLabel);
        cariWrap.add(Box.createVerticalStrut(5));
        cariWrap.add(cari);
        toolbar.add(cariWrap, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton akun = UiTheme.softButton("Tambah akun resto");
        akun.addActionListener(e -> tambahAkun());
        aksi.add(akun);
        toolbar.add(aksi, BorderLayout.EAST);
        body.add(toolbar, BorderLayout.NORTH);

        UiTheme.RoundedPanel list = UiTheme.card();
        list.setLayout(new BorderLayout(0, 8));
        JPanel head = new JPanel(new BorderLayout(10, 0));
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(0, 10, 6, 10));
        head.add(UiTheme.label("Restoran", 11, UiTheme.MUTED, true), BorderLayout.WEST);
        JPanel statusHead = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        statusHead.setOpaque(false);
        JLabel web = UiTheme.label("WEBSITE", 11, UiTheme.MUTED, true);
        JLabel aktif = UiTheme.label("STATUS", 11, UiTheme.MUTED, true);
        web.setPreferredSize(new Dimension(86, 16));
        aktif.setPreferredSize(new Dimension(74, 16));
        statusHead.add(web);
        statusHead.add(aktif);
        head.add(statusHead, BorderLayout.EAST);
        list.add(head, BorderLayout.NORTH);

        restoList.setOpaque(false);
        restoList.setLayout(new BoxLayout(restoList, BoxLayout.Y_AXIS));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(restoList, BorderLayout.NORTH);
        list.add(UiTheme.scroll(wrap), BorderLayout.CENTER);
        body.add(list, BorderLayout.CENTER);

        cari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                renderResto();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                renderResto();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                renderResto();
            }
        });
        return body;
    }

    private void tampilkan(String kartu) {
        kontenCards.show(konten, kartu);
        boolean dashboard = "dashboard".equals(kartu);
        String judul = dashboard ? "Dashboard" : kartu.equals("resto") ? "Restoran & Website" : kartu;
        pageTitle.setText(judul);
        if (operasional.containsKey(kartu)) operasional.get(kartu).buka();
        pageSub.setText(dashboard
                ? "Ringkasan operasional food court hari ini."
                : kartu.equals("resto") ? "Kelola resto, status buka, dan akses website." : "");
        pageTitle.getParent().revalidate();
        for (int i = 0; i < navs.size(); i++) {
            navs.get(i).setAktif(navs.get(i).getText().equals(judul));
        }
    }

    private void login(String username, String password) {
        try {
            Pengguna pengguna = authService.login(username, password);
            if (!(pengguna instanceof Admin)) {
                error("Akun ini bukan admin.");
                return;
            }
            cards.show(isi, "dashboard");
            tampilkan("dashboard");
            muat();
        } catch (AksesDitolakException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Kesalahan database: " + ex.getMessage());
        }
    }

    private void ubahWeb(Restoran resto) {
        try {
            menuService.setWebAktif(resto.getKodeResto(), !resto.isWebAktif());
            muat();
        } catch (SQLException ex) {
            error("Gagal mengubah web resto: " + ex.getMessage());
        }
    }

    private void ubahAktif(Restoran resto) {
        try {
            menuService.setRestoAktif(resto.getKodeResto(), !resto.isAktif());
            muat();
        } catch (SQLException ex) {
            error("Gagal mengubah status resto: " + ex.getMessage());
        }
    }

    private void tambahResto() {
        JTextField kode = new JTextField();
        JTextField nama = new JTextField();
        JTextField counter = new JTextField();
        JTextField jam = new JTextField("10.00 - 21.00");
        JTextField inisial = new JTextField();
        JTextField deskripsi = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("Kode (mis. R21)"));
        form.add(kode);
        form.add(new JLabel("Nama restoran"));
        form.add(nama);
        form.add(new JLabel("Counter (1-99)"));
        form.add(counter);
        form.add(new JLabel("Jam buka"));
        form.add(jam);
        form.add(new JLabel("Inisial (maks 4)"));
        form.add(inisial);
        form.add(new JLabel("Deskripsi"));
        form.add(deskripsi);

        int pilih = JOptionPane.showConfirmDialog(this, form, "Tambah Restoran",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilih != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            adminService.tambahResto(kode.getText(), nama.getText(),
                    Integer.parseInt(counter.getText().trim()), jam.getText(),
                    inisial.getText(), deskripsi.getText());
            muat();
            info("Restoran berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            error("Counter harus berupa angka.");
        } catch (InputTidakValidException | SQLException ex) {
            error(ex.getMessage());
        }
    }

    private void tambahAkun() {
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JTextField nama = new JTextField();
        JTextField kodeResto = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Password (min. 6)"));
        form.add(password);
        form.add(new JLabel("Nama tampilan"));
        form.add(nama);
        form.add(new JLabel("Kode resto (mis. R01)"));
        form.add(kodeResto);

        int pilih = JOptionPane.showConfirmDialog(this, form, "Tambah Akun Resto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilih != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            adminService.tambahAkunResto(username.getText(), new String(password.getPassword()),
                    nama.getText(), kodeResto.getText());
            info("Akun resto berhasil dibuat.");
        } catch (InputTidakValidException | SQLException ex) {
            error(ex.getMessage());
        }
    }

    private void muat() {
        try {
            data.clear();
            data.addAll(menuService.daftarRestoranSemua());
            data.sort(Comparator.comparing(Restoran::getKodeResto));
            int totalMenu = 0;
            int webAktif = 0;
            int aktif = 0;
            Map<String, Integer> kategori = new LinkedHashMap<>();
            for (Restoran r : data) {
                List<MenuItem> menu = menuService.menuResto(r.getKodeResto());
                totalMenu += menu.size();
                if (r.isWebAktif()) {
                    webAktif++;
                }
                if (r.isAktif()) {
                    aktif++;
                }
                for (MenuItem item : menu) {
                    kategori.merge(item.getKategori(), 1, Integer::sum);
                }
            }
            lblTotalResto.setText(String.valueOf(data.size()));
            lblRestoAktif.setText(String.valueOf(aktif));
            lblWebAktif.setText(String.valueOf(webAktif));
            lblTotalMenu.setText(String.valueOf(totalMenu));

            chartHost.removeAll();
            Map<String, Integer> teratas = new LinkedHashMap<>();
            kategori.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(8)
                    .forEach(e -> teratas.put(e.getKey(), e.getValue()));
            chartHost.add(new UiTheme.BarChart(teratas, UiTheme.PRIMARY), BorderLayout.CENTER);
            chartHost.revalidate();
            chartHost.repaint();

            renderResto();
            renderRecent();
        } catch (SQLException ex) {
            error("Gagal memuat dashboard: " + ex.getMessage());
        }
    }

    private void renderRecent() {
        recentHost.removeAll();
        int mulai = Math.max(0, data.size() - 4);
        for (int i = mulai; i < data.size(); i++) {
            Restoran r = data.get(i);
            recentHost.add(recentRow(r));
            if (i < data.size() - 1) {
                recentHost.add(UiTheme.garisHorizontal());
            }
        }
        recentHost.revalidate();
        recentHost.repaint();
    }

    private JPanel recentRow(Restoran r) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(9, 4, 9, 4));
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(UiTheme.label(r.getNama(), 13, UiTheme.TEXT, true));
        kiri.add(UiTheme.label(r.getKodeResto() + " · Counter " + r.getCounter(),
                11, UiTheme.MUTED, false));
        row.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(statusPill("Web " + (r.isWebAktif() ? "aktif" : "nonaktif"),
                r.isWebAktif()));
        kanan.add(statusPill(r.isAktif() ? "Buka" : "Tutup", r.isAktif()));
        row.add(kanan, BorderLayout.EAST);
        return row;
    }

    private void renderResto() {
        if (restoList == null) {
            return;
        }
        restoList.removeAll();
        String q = cari.getText() == null ? "" : cari.getText().trim().toLowerCase();
        int tampil = 0;
        for (Restoran r : data) {
            if (!q.isEmpty()
                    && !r.getNama().toLowerCase().contains(q)
                    && !r.getKodeResto().toLowerCase().contains(q)) {
                continue;
            }
            restoList.add(restoRow(r));
            restoList.add(UiTheme.garisHorizontal());
            tampil++;
        }
        if (tampil == 0) {
            JLabel kosong = UiTheme.label("Restoran tidak ditemukan.", 13,
                    UiTheme.MUTED, false);
            kosong.setBorder(new EmptyBorder(26, 12, 26, 12));
            restoList.add(kosong);
        }
        restoList.revalidate();
        restoList.repaint();
    }

    private JPanel restoRow(Restoran r) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(11, 10, 11, 10));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel nama = UiTheme.label(r.getNama(), 14, UiTheme.TEXT, true);
        JLabel info = UiTheme.label(r.getKodeResto() + " · Counter " + r.getCounter()
                + " · " + r.getJamBuka(), 11, UiTheme.MUTED, false);
        kiri.add(nama);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(info);
        row.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        kanan.setOpaque(false);
        JLabel web = statusPill(r.isWebAktif() ? "Aktif" : "Nonaktif", r.isWebAktif());
        web.setPreferredSize(new Dimension(86, 24));
        web.setHorizontalAlignment(JLabel.CENTER);
        JLabel aktif = statusPill(r.isAktif() ? "Buka" : "Tutup", r.isAktif());
        aktif.setPreferredSize(new Dimension(74, 24));
        aktif.setHorizontalAlignment(JLabel.CENTER);
        JButton btnWeb = UiTheme.ghostButton(r.isWebAktif() ? "Tutup web" : "Buka web");
        btnWeb.setPreferredSize(new Dimension(104, 32));
        btnWeb.addActionListener(e -> ubahWeb(r));
        JButton btnAktif = UiTheme.softButton(r.isAktif() ? "Nonaktifkan" : "Aktifkan");
        btnAktif.setPreferredSize(new Dimension(112, 32));
        btnAktif.addActionListener(e -> ubahAktif(r));
        kanan.add(web);
        kanan.add(aktif);
        kanan.add(btnWeb);
        kanan.add(btnAktif);
        row.add(kanan, BorderLayout.EAST);
        return row;
    }

    private JLabel statusPill(String text, boolean positif) {
        return UiTheme.pill(text, positif ? UiTheme.SUCCESS : UiTheme.MUTED,
                positif ? UiTheme.SUCCESS_SOFT : UiTheme.BG);
    }

    private void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }
}
