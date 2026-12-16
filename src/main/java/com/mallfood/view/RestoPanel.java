package com.mallfood.view;

import com.mallfood.exception.AksesDitolakException;
import com.mallfood.exception.InputTidakValidException;
import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.exception.StokHabisException;
import com.mallfood.model.AkunResto;
import com.mallfood.model.ItemKeranjang;
import com.mallfood.model.MenuItem;
import com.mallfood.model.Pesanan;
import com.mallfood.model.Pengguna;
import com.mallfood.model.Restoran;
import com.mallfood.model.enums.StatusPesanan;
import com.mallfood.model.enums.SumberPesanan;
import com.mallfood.model.enums.TipePesanan;
import com.mallfood.repository.PesananRepository;
import com.mallfood.service.AuthService;
import com.mallfood.service.MenuService;
import com.mallfood.service.OrderService;
import com.mallfood.util.AppUrl;
import com.mallfood.view.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Panel resto: dashboard, pesanan masuk per resto, kasir POS, kelola menu,
 * dan kontrol website resto.
 */
public class RestoPanel extends JPanel {
    private static final int INTERVAL_PESANAN_MS = 3000;
    private static final List<StatusPesanan> STATUS_KANBAN =
            List.of(StatusPesanan.BARU, StatusPesanan.DIPROSES, StatusPesanan.SIAP);
    private final AuthService authService;
    private final PesananRepository pesananRepository;
    private final MenuService menuService;
    private final OrderService orderService;

    private final CardLayout cards = new CardLayout();
    private final JPanel isi = new JPanel(cards);
    private final CardLayout kontenCards = new CardLayout();
    private final JPanel konten = new JPanel(kontenCards);

    private final JLabel sidebarNama = UiTheme.label("", 15, Color.WHITE, true);
    private final JLabel sidebarInfo = UiTheme.label("", 12, new Color(0xB9, 0xC8, 0xE2), false);
    private final JLabel headerJudul = UiTheme.label("Dashboard", 28, UiTheme.TEXT, true);
    private final JLabel headerSub = UiTheme.label("", 13, UiTheme.MUTED, false);
    private final JLabel webStatus = UiTheme.label("Website ditutup", 13, Color.WHITE, true);
    private final JLabel webUrl = UiTheme.label("", 10, new Color(0x9F, 0xB3, 0xD4), false);
    private JButton webToggle;

    private final List<UiTheme.NavButton> navButtons = new ArrayList<>();
    private final Map<String, JLabel> statLabels = new LinkedHashMap<>();
    private final JPanel chartHost = new JPanel(new BorderLayout());
    private final JPanel recentHost = new JPanel();

    private final JPanel kolomBaru = kolomKanban();
    private final JPanel kolomDiproses = kolomKanban();
    private final JPanel kolomSiap = kolomKanban();
    private final JLabel jmlBaru = UiTheme.pill("0", UiTheme.WARNING, UiTheme.WARNING_SOFT);
    private final JLabel jmlDiproses = UiTheme.pill("0", UiTheme.PRIMARY, UiTheme.PRIMARY_SOFT);
    private final JLabel jmlSiap = UiTheme.pill("0", UiTheme.SUCCESS, UiTheme.SUCCESS_SOFT);
    private final JLabel notifBaru = UiTheme.label("", 14, UiTheme.WARNING, true);
    private final UiTheme.RoundedPanel banner = new UiTheme.RoundedPanel(UiTheme.CARD, 14);
    private SwingWorker<List<Pesanan>, Void> pekerjaPesanan;
    private List<StatusKartu> statusDitampilkan = List.of();
    private final Timer timerPesanan = new Timer(INTERVAL_PESANAN_MS, e -> {
        if (kolomBaru.isShowing() && pekerjaPesanan == null) {
            muatPesanan(false);
        }
    });

    private final List<MenuItem> menuData = new ArrayList<>();
    private final JPanel menuHost = new JPanel();
    private final JTextField cariMenu = UiTheme.textField("Cari menu…");

    private final List<MenuItem> menuKasir = new ArrayList<>();
    private final List<ItemKeranjang> kasirKeranjang = new ArrayList<>();
    private final JPanel kasirMenuHost = new JPanel();
    private final JPanel cartHost = new JPanel();
    private final JTextField cariKasir = UiTheme.textField("Cari menu…");
    private final JComboBox<String> kategoriKasir = new JComboBox<>();
    private final JLabel kasirTotal = UiTheme.label("Rp0", 27, UiTheme.TEXT, true);
    private final JComboBox<String> kasirTipe = new JComboBox<>(
            new String[]{"Makan di Sini", "Bawa Pulang"});

    private String kodeResto;
    private String namaResto;
    private Restoran restoran;
    private AkunResto akunAktif;

    public RestoPanel(AuthService authService, PesananRepository pesananRepository,
                      MenuService menuService, OrderService orderService) {
        this.authService = authService;
        this.pesananRepository = pesananRepository;
        this.menuService = menuService;
        this.orderService = orderService;
        setLayout(new BorderLayout());
        isi.add(buildLogin(), "login");
        isi.add(buildShell(), "panel");
        add(isi, BorderLayout.CENTER);
        cards.show(isi, "login");
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timerPesanan.start();
    }

    @Override
    public void removeNotify() {
        timerPesanan.stop();
        batalkanPemuatanPesanan();
        super.removeNotify();
    }

    private JPanel buildLogin() {
        JPanel layar = new JPanel(new GridBagLayout());
        layar.setBackground(UiTheme.NAVY);

        JPanel kartu = UiTheme.card();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(32, 38, 32, 38));
        kartu.setPreferredSize(new Dimension(410, 380));

        JPanel brand = UiTheme.brandLockup("FOOD COURT", false);
        JLabel judul = UiTheme.label("Panel Restoran", 29, UiTheme.TEXT, true);
        JLabel sub = UiTheme.label("Masuk dengan akun resto yang diberikan admin.",
                13, UiTheme.MUTED, false);
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        UiTheme.styleInput(user);
        UiTheme.styleInput(pass);
        user.putClientProperty("JTextField.placeholderText", "Username");
        pass.putClientProperty("JTextField.placeholderText", "Password");
        user.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton masuk = UiTheme.primaryButton("Masuk ke panel");
        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        masuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        masuk.addActionListener(e -> login(user.getText(), new String(pass.getPassword())));
        pass.addActionListener(e -> login(user.getText(), new String(pass.getPassword())));

        JLabel contoh = UiTheme.label("Akun demo: resto01 / resto123", 12,
                UiTheme.MUTED, false);

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        contoh.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(brand);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(5));
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(24));
        kartu.add(labelField("USERNAME"));
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(user);
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(labelField("PASSWORD"));
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(pass);
        kartu.add(Box.createVerticalStrut(22));
        kartu.add(masuk);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(contoh);
        layar.add(kartu);
        return layar;
    }

    private JLabel labelField(String text) {
        JLabel label = UiTheme.label(text, 11, UiTheme.MUTED, true);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 0, 4, 0));
        return label;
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
        konten.add(buildPesanan(), "pesanan");
        konten.add(buildKasir(), "kasir");
        konten.add(buildMenu(), "menu");
        kanan.add(konten, BorderLayout.CENTER);
        layar.add(kanan, BorderLayout.CENTER);
        return layar;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(UiTheme.NAVY);
        side.setPreferredSize(new Dimension(256, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(24, 16, 20, 16));

        JPanel brand = UiTheme.brandLockup("PANEL RESTO", true);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        side.add(brand);
        side.add(Box.createVerticalStrut(26));

        UiTheme.RoundedPanel profil = new UiTheme.RoundedPanel(new Color(0x1B, 0x3D, 0x7B), 14);
        profil.setLayout(new BoxLayout(profil, BoxLayout.Y_AXIS));
        profil.setBorder(new EmptyBorder(12, 14, 12, 14));
        profil.setAlignmentX(Component.LEFT_ALIGNMENT);
        profil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        sidebarNama.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        profil.add(sidebarNama);
        profil.add(Box.createVerticalStrut(3));
        profil.add(sidebarInfo);
        side.add(profil);
        side.add(Box.createVerticalStrut(24));

        side.add(sectionLabel("MENU RESTO"));
        side.add(Box.createVerticalStrut(8));
        side.add(nav("Dashboard", "dashboard"));
        side.add(Box.createVerticalStrut(4));
        side.add(nav("Pesanan Masuk", "pesanan"));
        side.add(Box.createVerticalStrut(4));
        side.add(nav("Kasir (POS)", "kasir"));
        side.add(Box.createVerticalStrut(4));
        side.add(nav("Kelola Menu", "menu"));
        side.add(Box.createVerticalStrut(22));

        side.add(sectionLabel("WEBSITE RESTO"));
        side.add(Box.createVerticalStrut(8));
        UiTheme.RoundedPanel webCard = new UiTheme.RoundedPanel(new Color(0x1B, 0x3D, 0x7B), 14);
        webCard.setLayout(new BoxLayout(webCard, BoxLayout.Y_AXIS));
        webCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        webCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        webCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        webStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        webUrl.setAlignmentX(Component.LEFT_ALIGNMENT);
        webCard.add(webStatus);
        webCard.add(Box.createVerticalStrut(4));
        webCard.add(webUrl);
        webCard.add(Box.createVerticalStrut(10));
        webToggle = UiTheme.softButton("Tutup website");
        webToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        webToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        webToggle.addActionListener(e -> {
            if (restoran != null) {
                ubahWeb(!restoran.isWebAktif());
            }
        });
        webCard.add(webToggle);
        side.add(webCard);
        side.add(Box.createVerticalGlue());

        JButton keluar = UiTheme.ghostButton("Keluar");
        keluar.setBackground(new Color(0x1B, 0x3D, 0x7B));
        keluar.setForeground(Color.WHITE);
        keluar.setBorder(BorderFactory.createLineBorder(new Color(0x4F, 0x6E, 0xA8), 1, true));
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.addActionListener(e -> {
            cards.show(isi, "login");
            kodeResto = null;
            akunAktif = null;
            batalkanPemuatanPesanan();
        });
        side.add(keluar);
        return side;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = UiTheme.label(text, 10, new Color(0x8F, 0xA8, 0xD0), true);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 10, 0, 0));
        return label;
    }

    private UiTheme.NavButton nav(String text, String kartu) {
        UiTheme.NavButton button = new UiTheme.NavButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> {
            for (UiTheme.NavButton lain : navButtons) {
                lain.setAktif(false);
            }
            button.setAktif(true);
            kontenCards.show(konten, kartu);
            headerJudul.setText(text);
            headerSub.setText(namaResto + " · Counter " + restoran.getCounter());
            headerJudul.getParent().revalidate();
            refreshKartu(kartu);
        });
        navButtons.add(button);
        if (navButtons.size() == 1) {
            button.setAktif(true);
        }
        return button;
    }

    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiTheme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(18, 28, 18, 28)));
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(headerJudul);
        kiri.add(Box.createVerticalStrut(3));
        kiri.add(headerSub);
        bar.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        JLabel tanggal = UiTheme.label("Operasional hari ini", 11, UiTheme.MUTED, false);
        JButton refresh = UiTheme.ghostButton("Muat ulang");
        refresh.addActionListener(e -> refreshAktif());
        kanan.add(tanggal);
        kanan.add(refresh);
        bar.add(kanan, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildDashboard() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("Pesanan hari ini", "pesanan"));
        stats.add(statCard("Sedang dibuat", "diproses"));
        stats.add(statCard("Siap diambil", "siap"));
        stats.add(statCard("Menu habis", "habis"));
        body.add(stats, BorderLayout.NORTH);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));

        UiTheme.RoundedPanel chart = UiTheme.card();
        chart.setLayout(new BorderLayout(0, 8));
        chart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        JPanel judulChart = new JPanel();
        judulChart.setOpaque(false);
        judulChart.setLayout(new BoxLayout(judulChart, BoxLayout.Y_AXIS));
        judulChart.add(UiTheme.label("Status pesanan hari ini", 16, UiTheme.TEXT, true));
        judulChart.add(Box.createVerticalStrut(2));
        judulChart.add(UiTheme.label("Jumlah pesanan pada setiap tahap", 11,
                UiTheme.MUTED, false));
        chart.add(judulChart, BorderLayout.NORTH);
        chartHost.setOpaque(false);
        chart.add(chartHost, BorderLayout.CENTER);
        bawah.add(chart);
        bawah.add(Box.createVerticalStrut(16));

        UiTheme.RoundedPanel recent = UiTheme.card();
        recent.setLayout(new BorderLayout(0, 10));
        JPanel judulRecent = new JPanel(new BorderLayout());
        judulRecent.setOpaque(false);
        judulRecent.add(UiTheme.label("Pesanan terbaru", 16, UiTheme.TEXT, true),
                BorderLayout.WEST);
        JButton semua = UiTheme.ghostButton("Buka pesanan");
        semua.addActionListener(e -> navButtons.get(1).doClick());
        judulRecent.add(semua, BorderLayout.EAST);
        recent.add(judulRecent, BorderLayout.NORTH);
        recentHost.setOpaque(false);
        recentHost.setLayout(new BoxLayout(recentHost, BoxLayout.Y_AXIS));
        recent.add(recentHost, BorderLayout.CENTER);
        recent.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        bawah.add(recent);
        bawah.add(Box.createVerticalGlue());
        body.add(bawah, BorderLayout.CENTER);
        return body;
    }

    private JPanel statCard(String judul, String kunci) {
        UiTheme.StatCard card = new UiTheme.StatCard(judul, "0", UiTheme.TEXT);
        JLabel value = (JLabel) card.getComponent(1);
        value.setFont(UiTheme.bold(27));
        statLabels.put(kunci, value);
        return card;
    }

    private JPanel buildPesanan() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(22, 28, 24, 28));

        banner.setLayout(new BorderLayout());
        banner.setBorder(new EmptyBorder(11, 16, 11, 16));
        notifBaru.setText("Tidak ada pesanan baru.");
        banner.add(notifBaru, BorderLayout.WEST);
        JButton muat = UiTheme.softButton("Muat ulang");
        muat.addActionListener(e -> muatPesanan());
        banner.add(muat, BorderLayout.EAST);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JPanel bannerWrap = new JPanel(new BorderLayout());
        bannerWrap.setOpaque(false);
        bannerWrap.add(banner, BorderLayout.NORTH);
        body.add(bannerWrap, BorderLayout.NORTH);

        JPanel board = new JPanel(new GridLayout(1, 3, 16, 0));
        board.setOpaque(false);
        board.add(kolom("Baru", jmlBaru, kolomBaru));
        board.add(kolom("Diproses", jmlDiproses, kolomDiproses));
        board.add(kolom("Siap diambil", jmlSiap, kolomSiap));
        body.add(board, BorderLayout.CENTER);
        return body;
    }

    private JPanel kolom(String judul, JLabel jumlah, JPanel isiKolom) {
        UiTheme.RoundedPanel panel = new UiTheme.RoundedPanel(UiTheme.CARD, 16);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UiTheme.label(judul, 16, UiTheme.TEXT, true), BorderLayout.WEST);
        head.add(jumlah, BorderLayout.EAST);
        panel.add(head, BorderLayout.NORTH);
        panel.add(UiTheme.scroll(isiKolom), BorderLayout.CENTER);
        return panel;
    }

    private JPanel kolomKanban() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private JPanel buildKasir() {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(22, 28, 24, 28));

        UiTheme.RoundedPanel kiri = UiTheme.card();
        kiri.setLayout(new BorderLayout(0, 12));
        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.add(UiTheme.label("Pilih menu", 16, UiTheme.TEXT, true));
        judul.add(UiTheme.label("Klik menu untuk menambah ke keranjang.",
                11, UiTheme.MUTED, false));
        head.add(judul, BorderLayout.WEST);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filter.setOpaque(false);
        cariKasir.setPreferredSize(new Dimension(210, 36));
        kategoriKasir.setPreferredSize(new Dimension(160, 36));
        UiTheme.styleInput(kategoriKasir);
        filter.add(cariKasir);
        filter.add(kategoriKasir);
        head.add(filter, BorderLayout.EAST);
        kiri.add(head, BorderLayout.NORTH);

        kasirMenuHost.setOpaque(false);
        kasirMenuHost.setLayout(new GridLayout(0, 3, 12, 12));
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(kasirMenuHost, BorderLayout.NORTH);
        kiri.add(UiTheme.scroll(gridWrap), BorderLayout.CENTER);
        body.add(kiri, BorderLayout.CENTER);

        UiTheme.RoundedPanel kanan = UiTheme.card();
        kanan.setPreferredSize(new Dimension(350, 0));
        kanan.setLayout(new BorderLayout(0, 12));
        JPanel cartHead = new JPanel(new BorderLayout());
        cartHead.setOpaque(false);
        cartHead.add(UiTheme.label("Keranjang", 16, UiTheme.TEXT, true),
                BorderLayout.WEST);
        JButton kosong = UiTheme.ghostButton("Kosongkan");
        kosong.setPreferredSize(new Dimension(100, 32));
        kosong.addActionListener(e -> {
            kasirKeranjang.clear();
            perbaruiKasir();
        });
        cartHead.add(kosong, BorderLayout.EAST);
        kanan.add(cartHead, BorderLayout.NORTH);

        cartHost.setOpaque(false);
        cartHost.setLayout(new BoxLayout(cartHost, BoxLayout.Y_AXIS));
        JPanel cartWrap = new JPanel(new BorderLayout());
        cartWrap.setOpaque(false);
        cartWrap.add(cartHost, BorderLayout.NORTH);
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setOpaque(false);
        cartPanel.add(UiTheme.scroll(cartWrap), BorderLayout.CENTER);
        kanan.add(cartPanel, BorderLayout.CENTER);

        JPanel bayar = new JPanel();
        bayar.setOpaque(false);
        bayar.setLayout(new BoxLayout(bayar, BoxLayout.Y_AXIS));
        JLabel tipeLabel = UiTheme.label("Tipe pesanan", 11, UiTheme.MUTED, true);
        tipeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        kasirTipe.setAlignmentX(Component.LEFT_ALIGNMENT);
        kasirTipe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        kasirTipe.setFont(UiTheme.font(13));
        JLabel totalLabel = UiTheme.label("TOTAL", 11, UiTheme.MUTED, true);
        totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalLabel.setBorder(new EmptyBorder(12, 0, 0, 0));
        kasirTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton tombol = UiTheme.primaryButton("Bayar di kasir");
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tombol.addActionListener(e -> bayarKasir());
        bayar.add(tipeLabel);
        bayar.add(Box.createVerticalStrut(5));
        bayar.add(kasirTipe);
        bayar.add(totalLabel);
        bayar.add(Box.createVerticalStrut(3));
        bayar.add(kasirTotal);
        bayar.add(Box.createVerticalStrut(12));
        bayar.add(tombol);
        kanan.add(bayar, BorderLayout.SOUTH);
        body.add(kanan, BorderLayout.EAST);

        cariKasir.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                renderKasirMenu();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                renderKasirMenu();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                renderKasirMenu();
            }
        });
        kategoriKasir.addActionListener(e -> renderKasirMenu());
        return body;
    }

    private JPanel buildMenu() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        cariMenu.setPreferredSize(new Dimension(280, 38));
        toolbar.add(cariMenu, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton tambah = UiTheme.primaryButton("Tambah menu");
        tambah.addActionListener(e -> dialogMenu(null));
        aksi.add(tambah);
        toolbar.add(aksi, BorderLayout.EAST);
        body.add(toolbar, BorderLayout.NORTH);

        UiTheme.RoundedPanel list = UiTheme.card();
        list.setLayout(new BorderLayout(0, 6));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(0, 10, 4, 10));
        head.add(UiTheme.label("Menu restoran", 11, UiTheme.MUTED, true),
                BorderLayout.WEST);
        head.add(UiTheme.label("Harga · stok · status", 11, UiTheme.MUTED, true),
                BorderLayout.EAST);
        list.add(head, BorderLayout.NORTH);
        menuHost.setOpaque(false);
        menuHost.setLayout(new BoxLayout(menuHost, BoxLayout.Y_AXIS));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(menuHost, BorderLayout.NORTH);
        list.add(UiTheme.scroll(wrap), BorderLayout.CENTER);
        body.add(list, BorderLayout.CENTER);

        cariMenu.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                renderMenu();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                renderMenu();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                renderMenu();
            }
        });
        return body;
    }

    private void login(String username, String password) {
        try {
            Pengguna pengguna = authService.login(username, password);
            if (!(pengguna instanceof AkunResto akun) || akun.getResto() == null) {
                error("Akun ini bukan akun resto.");
                return;
            }
            akunAktif = akun;
            restoran = akun.getResto();
            kodeResto = restoran.getKodeResto();
            namaResto = restoran.getNama();
            sidebarNama.setText(namaResto);
            sidebarInfo.setText("Counter " + restoran.getCounter()
                    + " · " + restoran.getJamBuka());
            headerSub.setText(namaResto + " · Counter " + restoran.getCounter());
            perbaruiLabelWeb(restoran.isWebAktif());
            cards.show(isi, "panel");
            navButtons.get(0).doClick();
        } catch (AksesDitolakException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Kesalahan database: " + ex.getMessage());
        }
    }

    private void ubahWeb(boolean aktif) {
        if (kodeResto == null) {
            return;
        }
        try {
            menuService.setWebAktif(kodeResto, aktif);
            restoran.setWebAktif(aktif);
            perbaruiLabelWeb(aktif);
        } catch (SQLException ex) {
            error("Gagal mengubah status web: " + ex.getMessage());
        }
    }

    private void perbaruiLabelWeb(boolean aktif) {
        webStatus.setText(aktif ? "Website aktif" : "Website ditutup");
        webStatus.setForeground(aktif ? new Color(0x8F, 0xE6, 0xB8) : Color.WHITE);
        webUrl.setText("/r/" + kodeResto + " · /antrean/" + kodeResto);
        webToggle.setText(aktif ? "Tutup website" : "Buka website");
        webToggle.setToolTipText(AppUrl.base() + "/r/" + kodeResto);
    }

    private void refreshKartu(String kartu) {
        switch (kartu) {
            case "dashboard" -> muatDashboard();
            case "pesanan" -> muatPesanan();
            case "kasir" -> muatKasirMenu();
            case "menu" -> muatMenu();
            default -> {
            }
        }
    }

    private void refreshAktif() {
        for (int i = 0; i < navButtons.size(); i++) {
            if (navButtons.get(i).isAktif()) {
                refreshKartu(switch (i) {
                    case 0 -> "dashboard";
                    case 1 -> "pesanan";
                    case 2 -> "kasir";
                    default -> "menu";
                });
                return;
            }
        }
    }

    private List<Pesanan> pesananHariIni() throws SQLException {
        if (kodeResto == null) {
            return new ArrayList<>();
        }
        return pesananRepository.findByRestoDanStatus(kodeResto,
                List.of(StatusPesanan.BARU, StatusPesanan.DIPROSES, StatusPesanan.SIAP,
                        StatusPesanan.DIAMBIL, StatusPesanan.DIBATALKAN));
    }

    private void muatDashboard() {
        if (kodeResto == null) {
            return;
        }
        try {
            List<Pesanan> semua = pesananHariIni();
            int diproses = 0;
            int siap = 0;
            int baru = 0;
            Map<String, Integer> status = new LinkedHashMap<>();
            status.put("Baru", 0);
            status.put("Diproses", 0);
            status.put("Siap", 0);
            status.put("Diambil", 0);
            status.put("Batal", 0);
            for (Pesanan p : semua) {
                switch (p.getStatus()) {
                    case BARU -> {
                        baru++;
                        status.merge("Baru", 1, Integer::sum);
                    }
                    case DIPROSES -> {
                        diproses++;
                        status.merge("Diproses", 1, Integer::sum);
                    }
                    case SIAP -> {
                        siap++;
                        status.merge("Siap", 1, Integer::sum);
                    }
                    case DIAMBIL -> status.merge("Diambil", 1, Integer::sum);
                    case DIBATALKAN -> status.merge("Batal", 1, Integer::sum);
                }
            }
            int habis = 0;
            for (MenuItem item : menuService.menuResto(kodeResto)) {
                if (!item.isTersedia() || item.getStok() == 0) {
                    habis++;
                }
            }
            setStat("pesanan", String.valueOf(semua.size()));
            setStat("diproses", String.valueOf(diproses));
            setStat("siap", String.valueOf(siap));
            setStat("habis", String.valueOf(habis));

            chartHost.removeAll();
            if (semua.isEmpty()) {
                JPanel kosongChart = new JPanel(new GridBagLayout());
                kosongChart.setOpaque(false);
                JLabel note = UiTheme.label(
                        "Belum ada pesanan hari ini. Grafik muncul setelah transaksi pertama.",
                        12, UiTheme.MUTED, false);
                kosongChart.add(note);
                chartHost.add(kosongChart, BorderLayout.CENTER);
            } else {
                chartHost.add(new UiTheme.BarChart(status, UiTheme.PRIMARY),
                        BorderLayout.CENTER);
            }
            chartHost.revalidate();
            chartHost.repaint();

            recentHost.removeAll();
            int batas = Math.min(6, semua.size());
            for (int i = semua.size() - 1; i >= semua.size() - batas; i--) {
                recentHost.add(recentRow(semua.get(i)));
                if (i > semua.size() - batas) {
                    recentHost.add(UiTheme.garisHorizontal());
                }
            }
            if (semua.isEmpty()) {
                recentHost.add(emptyState("Belum ada pesanan hari ini",
                        "Pesanan dari kiosk dan kasir akan muncul di sini."));
            }
            recentHost.revalidate();
            recentHost.repaint();
        } catch (SQLException ex) {
            error("Gagal memuat dashboard: " + ex.getMessage());
        }
    }

    private JPanel recentRow(Pesanan pesanan) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 4, 10, 4));
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel nomor = UiTheme.label(nomorAntrean(pesanan), 15, UiTheme.TEXT, true);
        String ringkas = ringkasItem(pesanan);
        JLabel info = UiTheme.label(pesanan.getKodePesanan() + " · " + ringkas,
                11, UiTheme.MUTED, false);
        kiri.add(nomor);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(info);
        row.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        JLabel status = UiTheme.pill(pesanan.getStatus().name(),
                UiTheme.statusColor(pesanan.getStatus().name()),
                UiTheme.statusSoft(pesanan.getStatus().name()));
        status.setBorder(new EmptyBorder(5, 12, 5, 12));
        kanan.add(status);
        row.add(kanan, BorderLayout.EAST);
        return row;
    }

    private void setStat(String kunci, String nilai) {
        JLabel label = statLabels.get(kunci);
        if (label != null) {
            label.setText(nilai);
        }
    }

    private String nomorAntrean(Pesanan pesanan) {
        String nomor = pesanan.getNomorAntrean();
        return nomor == null || nomor.isBlank() ? "-" : nomor;
    }

    private String ringkasItem(Pesanan pesanan) {
        if (pesanan.getItems().isEmpty()) {
            return "Menunggu detail item";
        }
        StringBuilder sb = new StringBuilder();
        int batas = Math.min(2, pesanan.getItems().size());
        for (int i = 0; i < batas; i++) {
            ItemKeranjang ik = pesanan.getItems().get(i);
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(ik.getJumlah()).append("× ").append(ik.getItem().getNama());
        }
        if (pesanan.getItems().size() > batas) {
            sb.append(" +").append(pesanan.getItems().size() - batas).append(" lainnya");
        }
        return sb.toString();
    }

    private void muatPesanan() {
        muatPesanan(true);
    }

    private void batalkanPemuatanPesanan() {
        if (pekerjaPesanan != null) {
            SwingWorker<List<Pesanan>, Void> lama = pekerjaPesanan;
            pekerjaPesanan = null;
            lama.cancel(true);
        }
    }

    private void muatPesanan(boolean manual) {
        if (akunAktif == null) {
            return;
        }
        AkunResto akun = akunAktif;
        String kode = kodeResto;
        batalkanPemuatanPesanan();
        pekerjaPesanan = new SwingWorker<>() {
            @Override
            protected List<Pesanan> doInBackground() throws SQLException {
                return pesananRepository.findByRestoDanStatus(kode, STATUS_KANBAN);
            }

            @Override
            protected void done() {
                if (pekerjaPesanan != this) {
                    return;
                }
                pekerjaPesanan = null;
                if (akunAktif != akun) {
                    return;
                }
                try {
                    List<Pesanan> semua = get();
                    List<StatusKartu> status = semua.stream()
                            .map(p -> new StatusKartu(p.getKodePesanan(), p.getStatus())).toList();
                    if (manual || !statusDitampilkan.equals(status)) {
                        tampilkanPesanan(semua);
                        statusDitampilkan = status;
                    }
                } catch (ExecutionException ex) {
                    if (manual) {
                        error("Gagal memuat pesanan: " + ex.getCause().getMessage());
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        };
        pekerjaPesanan.execute();
    }

    private record StatusKartu(String kodePesanan, StatusPesanan status) {
    }

    private void tampilkanPesanan(List<Pesanan> semua) {
        kolomBaru.removeAll();
        kolomDiproses.removeAll();
        kolomSiap.removeAll();
        int baru = 0;
        int diproses = 0;
        int siap = 0;
        for (Pesanan p : semua) {
            switch (p.getStatus()) {
                case BARU -> {
                    kolomBaru.add(kartuPesanan(p, "Terima", StatusPesanan.DIPROSES));
                    kolomBaru.add(Box.createVerticalStrut(10));
                    baru++;
                }
                case DIPROSES -> {
                    kolomDiproses.add(kartuPesanan(p, "Tandai siap", StatusPesanan.SIAP));
                    kolomDiproses.add(Box.createVerticalStrut(10));
                    diproses++;
                }
                case SIAP -> {
                    kolomSiap.add(kartuPesanan(p, "Pesanan diambil", StatusPesanan.DIAMBIL));
                    kolomSiap.add(Box.createVerticalStrut(10));
                    siap++;
                }
                default -> {
                }
            }
        }
        if (baru == 0) {
            kolomBaru.add(emptyState("Belum ada pesanan baru",
                    "Pesanan kiosk akan masuk otomatis."));
        }
        if (diproses == 0) {
            kolomDiproses.add(emptyState("Dapur sedang kosong",
                    "Pesanan yang diterima akan tampil di sini."));
        }
        if (siap == 0) {
            kolomSiap.add(emptyState("Belum ada yang siap",
                    "Pesanan selesai akan menunggu diambil."));
        }
        jmlBaru.setText(String.valueOf(baru));
        jmlDiproses.setText(String.valueOf(diproses));
        jmlSiap.setText(String.valueOf(siap));
        notifBaru.setText(baru == 0 ? "Tidak ada pesanan baru."
                : baru + " pesanan baru masuk dari kiosk.");
        banner.setFill(baru == 0 ? UiTheme.CARD : UiTheme.WARNING_SOFT);
        notifBaru.setForeground(baru == 0 ? UiTheme.MUTED : UiTheme.WARNING);
        for (JPanel kolom : List.of(kolomBaru, kolomDiproses, kolomSiap)) {
            kolom.revalidate();
            kolom.repaint();
        }
    }

    private JPanel emptyState(String judul, String sub) {
        UiTheme.RoundedPanel panel = new UiTheme.RoundedPanel(new Color(0xF8, 0xFA, 0xFD), 12);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(22, 16, 22, 16));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JLabel t = UiTheme.label(judul, 13, UiTheme.TEXT, true);
        JLabel s = UiTheme.label(sub, 11, UiTheme.MUTED, false);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(t);
        panel.add(Box.createVerticalStrut(4));
        panel.add(s);
        return panel;
    }

    private JPanel kartuPesanan(Pesanan pesanan, String aksi, StatusPesanan tujuan) {
        UiTheme.RoundedPanel kartu = new UiTheme.RoundedPanel(new Color(0xF8, 0xFA, 0xFD), 14);
        kartu.setLayout(new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(13, 14, 13, 14));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(UiTheme.label(nomorAntrean(pesanan), 22, UiTheme.TEXT, true),
                BorderLayout.WEST);
        JLabel waktu = UiTheme.label("Counter " + pesanan.getCounter(),
                11, UiTheme.MUTED, false);
        atas.add(waktu, BorderLayout.EAST);
        kartu.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        JLabel kode = UiTheme.label(pesanan.getKodePesanan(), 11, UiTheme.MUTED, false);
        JLabel ringkas = UiTheme.label(ringkasItem(pesanan), 12, UiTheme.TEXT, false);
        JLabel total = UiTheme.label(UiTheme.rupiah(pesanan.hitungSubtotal()),
                12, UiTheme.TEXT, true);
        kode.setAlignmentX(Component.LEFT_ALIGNMENT);
        ringkas.setAlignmentX(Component.LEFT_ALIGNMENT);
        total.setAlignmentX(Component.LEFT_ALIGNMENT);
        tengah.add(kode);
        tengah.add(Box.createVerticalStrut(3));
        tengah.add(ringkas);
        tengah.add(Box.createVerticalStrut(3));
        tengah.add(total);
        kartu.add(tengah, BorderLayout.CENTER);

        JButton tombol = UiTheme.softButton(aksi);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tombol.addActionListener(e -> ubahStatus(pesanan, tujuan));
        kartu.add(tombol, BorderLayout.SOUTH);
        return kartu;
    }

    private void ubahStatus(Pesanan pesanan, StatusPesanan tujuan) {
        try {
            orderService.ubahStatusPesanan(pesanan, tujuan, akunAktif);
            muatPesanan();
            muatDashboard();
        } catch (InputTidakValidException | AksesDitolakException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Kesalahan database: " + ex.getMessage());
        }
    }

    private void muatMenu() {
        if (kodeResto == null) {
            return;
        }
        try {
            menuData.clear();
            menuData.addAll(menuService.menuResto(kodeResto));
            renderMenu();
        } catch (SQLException ex) {
            error("Gagal memuat menu: " + ex.getMessage());
        }
    }

    private void renderMenu() {
        if (menuHost == null) {
            return;
        }
        menuHost.removeAll();
        String q = cariMenu.getText() == null ? "" : cariMenu.getText().trim().toLowerCase();
        int tampil = 0;
        for (MenuItem item : menuData) {
            if (!q.isEmpty()
                    && !item.getNama().toLowerCase().contains(q)
                    && !item.getKategori().toLowerCase().contains(q)) {
                continue;
            }
            menuHost.add(menuRow(item));
            menuHost.add(UiTheme.garisHorizontal());
            tampil++;
        }
        if (tampil == 0) {
            JLabel kosong = UiTheme.label("Menu tidak ditemukan.", 13, UiTheme.MUTED, false);
            kosong.setBorder(new EmptyBorder(24, 10, 24, 10));
            menuHost.add(kosong);
        }
        menuHost.revalidate();
        menuHost.repaint();
    }

    private JPanel menuRow(MenuItem item) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(11, 10, 11, 10));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel nama = UiTheme.label(item.getNama(), 14, UiTheme.TEXT, true);
        JLabel info = UiTheme.label(item.getKategori() + " · stok " + item.getStok(),
                11, UiTheme.MUTED, false);
        kiri.add(nama);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(info);
        row.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        kanan.setOpaque(false);
        JLabel harga = UiTheme.label(UiTheme.rupiah(item.hitungHarga()), 14,
                UiTheme.TEXT, true);
        JLabel status = UiTheme.pill(item.isTersedia() && item.getStok() > 0
                ? "Aktif" : "Nonaktif",
                item.isTersedia() && item.getStok() > 0 ? UiTheme.SUCCESS : UiTheme.MUTED,
                item.isTersedia() && item.getStok() > 0
                        ? UiTheme.SUCCESS_SOFT : new Color(0xEE, 0xF1, 0xF5));
        status.setPreferredSize(new Dimension(80, 24));
        status.setHorizontalAlignment(JLabel.CENTER);
        JButton ubah = UiTheme.softButton("Ubah");
        ubah.setPreferredSize(new Dimension(76, 32));
        ubah.addActionListener(e -> dialogMenu(item));
        JButton toggle = UiTheme.softButton(item.isTersedia() ? "Nonaktifkan" : "Aktifkan");
        toggle.setPreferredSize(new Dimension(108, 32));
        toggle.addActionListener(e -> toggleMenu(item));
        JButton hapus = UiTheme.dangerButton("Hapus");
        hapus.setPreferredSize(new Dimension(76, 32));
        hapus.addActionListener(e -> hapusMenu(item));
        kanan.add(harga);
        kanan.add(status);
        kanan.add(ubah);
        kanan.add(toggle);
        kanan.add(hapus);
        row.add(kanan, BorderLayout.EAST);
        return row;
    }

    private void dialogMenu(MenuItem item) {
        JTextField nama = new JTextField(item == null ? "" : item.getNama());
        JTextField kategori = new JTextField(item == null ? "" : item.getKategori());
        JTextField harga = new JTextField(item == null ? ""
                : item.hitungHarga().toPlainString());
        JSpinner stok = new JSpinner(new SpinnerNumberModel(
                item == null ? 10 : item.getStok(), 0, 9999, 1));
        JComboBox<String> tipe = new JComboBox<>(new String[]{"Makanan", "Minuman"});
        JSpinner pedas = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));
        JTextField porsi = new JTextField("1 porsi");
        JTextField ukuran = new JTextField("Gelas");
        JComboBox<String> suhu = new JComboBox<>(new String[]{"DINGIN", "PANAS"});
        JCheckBox tersedia = new JCheckBox("Tersedia", item == null || item.isTersedia());
        if (item instanceof com.mallfood.model.Makanan m) {
            pedas.setValue(m.getLevelPedas());
            porsi.setText(m.getPorsi());
        } else if (item instanceof com.mallfood.model.Minuman d) {
            tipe.setSelectedItem("Minuman");
            ukuran.setText(d.getUkuran());
            suhu.setSelectedItem(d.getSuhu());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("Nama"));
        form.add(nama);
        form.add(new JLabel("Kategori"));
        form.add(kategori);
        form.add(new JLabel("Harga"));
        form.add(harga);
        form.add(new JLabel("Stok"));
        form.add(stok);
        form.add(new JLabel("Tipe"));
        form.add(tipe);
        form.add(new JLabel("Level pedas (makanan)"));
        form.add(pedas);
        form.add(new JLabel("Porsi (makanan)"));
        form.add(porsi);
        form.add(new JLabel("Ukuran (minuman)"));
        form.add(ukuran);
        form.add(new JLabel("Suhu (minuman)"));
        form.add(suhu);
        form.add(new JLabel(""));
        form.add(tersedia);

        int pilih = JOptionPane.showConfirmDialog(this, form,
                item == null ? "Tambah Menu" : "Ubah Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilih != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            boolean makanan = "Makanan".equals(tipe.getSelectedItem());
            BigDecimal nilai = new BigDecimal(harga.getText().trim());
            if (item == null) {
                menuService.tambahMenu(kodeResto, nama.getText(), kategori.getText(), nilai,
                        (Integer) stok.getValue(), makanan, (Integer) pedas.getValue(),
                        porsi.getText(), ukuran.getText(), (String) suhu.getSelectedItem());
            } else {
                menuService.ubahMenu(item.getId(), kodeResto, nama.getText(),
                        kategori.getText(), nilai, (Integer) stok.getValue(), makanan,
                        tersedia.isSelected(), (Integer) pedas.getValue(), porsi.getText(),
                        ukuran.getText(), (String) suhu.getSelectedItem());
            }
            muatMenu();
        } catch (NumberFormatException ex) {
            error("Harga harus berupa angka.");
        } catch (InputTidakValidException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Kesalahan database: " + ex.getMessage());
        }
    }

    private void hapusMenu(MenuItem item) {
        if (JOptionPane.showConfirmDialog(this,
                "Hapus menu " + item.getNama() + "?", "Hapus",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            menuService.hapusMenu(item.getId());
            muatMenu();
        } catch (SQLException ex) {
            error("Menu tidak bisa dihapus karena sudah dipakai pesanan. "
                    + "Nonaktifkan saja menunya.");
        }
    }

    private void toggleMenu(MenuItem item) {
        boolean makanan = item instanceof com.mallfood.model.Makanan;
        int pedas = makanan ? ((com.mallfood.model.Makanan) item).getLevelPedas() : 0;
        String porsi = makanan ? ((com.mallfood.model.Makanan) item).getPorsi() : "1 porsi";
        String ukuran = !makanan ? ((com.mallfood.model.Minuman) item).getUkuran() : "Gelas";
        String suhu = !makanan ? ((com.mallfood.model.Minuman) item).getSuhu() : "DINGIN";
        try {
            menuService.ubahMenu(item.getId(), kodeResto, item.getNama(), item.getKategori(),
                    item.getHarga(), item.getStok(), makanan, !item.isTersedia(),
                    pedas, porsi, ukuran, suhu);
            muatMenu();
        } catch (InputTidakValidException | SQLException ex) {
            error(ex.getMessage());
        }
    }

    private void muatKasirMenu() {
        if (kodeResto == null) {
            return;
        }
        try {
            menuKasir.clear();
            for (MenuItem item : menuService.menuResto(kodeResto)) {
                if (item.isTersedia() && item.getStok() > 0) {
                    menuKasir.add(item);
                }
            }
            String terpilih = (String) kategoriKasir.getSelectedItem();
            kategoriKasir.removeAllItems();
            kategoriKasir.addItem("Semua kategori");
            for (MenuItem item : menuKasir) {
                boolean ada = false;
                for (int i = 0; i < kategoriKasir.getItemCount(); i++) {
                    if (kategoriKasir.getItemAt(i).equals(item.getKategori())) {
                        ada = true;
                        break;
                    }
                }
                if (!ada) {
                    kategoriKasir.addItem(item.getKategori());
                }
            }
            if (terpilih != null) {
                kategoriKasir.setSelectedItem(terpilih);
            }
            renderKasirMenu();
            perbaruiKasir();
        } catch (SQLException ex) {
            error("Gagal memuat menu kasir: " + ex.getMessage());
        }
    }

    private void renderKasirMenu() {
        if (kasirMenuHost == null) {
            return;
        }
        String q = cariKasir.getText() == null ? "" : cariKasir.getText().trim().toLowerCase();
        String kategori = (String) kategoriKasir.getSelectedItem();
        kasirMenuHost.removeAll();
        int tampil = 0;
        for (MenuItem item : menuKasir) {
            if (!q.isEmpty() && !item.getNama().toLowerCase().contains(q)) {
                continue;
            }
            if (kategori != null && !"Semua kategori".equals(kategori)
                    && !kategori.equals(item.getKategori())) {
                continue;
            }
            kasirMenuHost.add(menuCard(item));
            tampil++;
        }
        if (tampil == 0) {
            JLabel kosong = UiTheme.label("Tidak ada menu yang cocok.", 13,
                    UiTheme.MUTED, false);
            kosong.setBorder(new EmptyBorder(24, 10, 24, 10));
            kasirMenuHost.add(kosong);
        }
        kasirMenuHost.revalidate();
        kasirMenuHost.repaint();
    }

    private JPanel menuCard(MenuItem item) {
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(new Color(0xF8, 0xFA, 0xFD), 14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(12, 13, 12, 13));
        JLabel kategori = UiTheme.pill(item.getKategori(), UiTheme.PRIMARY, UiTheme.PRIMARY_SOFT);
        kategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nama = UiTheme.label(item.getNama(), 14, UiTheme.TEXT, true);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel info = UiTheme.label("Stok " + item.getStok(), 11, UiTheme.MUTED, false);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel harga = UiTheme.label(UiTheme.rupiah(item.hitungHarga()), 15,
                UiTheme.NAVY, true);
        harga.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton tambah = UiTheme.softButton("Tambah");
        tambah.setAlignmentX(Component.LEFT_ALIGNMENT);
        tambah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        tambah.addActionListener(e -> tambahKasir(item));
        card.add(kategori);
        card.add(Box.createVerticalStrut(7));
        card.add(nama);
        card.add(Box.createVerticalStrut(2));
        card.add(info);
        card.add(Box.createVerticalStrut(7));
        card.add(harga);
        card.add(Box.createVerticalStrut(7));
        card.add(tambah);
        return card;
    }

    private void tambahKasir(MenuItem item) {
        ItemKeranjang ada = null;
        for (ItemKeranjang ik : kasirKeranjang) {
            if (ik.getItem().getId() == item.getId()) {
                ada = ik;
                break;
            }
        }
        int total = (ada == null ? 0 : ada.getJumlah()) + 1;
        if (total > item.getStok()) {
            error("Stok tidak cukup (sisa " + item.getStok() + ").");
            return;
        }
        if (ada != null) {
            ada.ubahJumlah(total);
        } else {
            kasirKeranjang.add(new ItemKeranjang(item, 1, null));
        }
        perbaruiKasir();
    }

    private void perbaruiKasir() {
        if (cartHost == null) {
            return;
        }
        cartHost.removeAll();
        for (ItemKeranjang ik : kasirKeranjang) {
            cartHost.add(cartRow(ik));
            cartHost.add(UiTheme.garisHorizontal());
        }
        if (kasirKeranjang.isEmpty()) {
            cartHost.add(emptyState("Keranjang kosong",
                    "Pilih menu di sebelah kiri untuk mulai transaksi."));
        }
        BigDecimal total = orderService.ringkasan(kasirKeranjang)[2];
        kasirTotal.setText(UiTheme.rupiah(total));
        cartHost.revalidate();
        cartHost.repaint();
    }

    private JPanel cartRow(ItemKeranjang ik) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(9, 2, 9, 2));
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel nama = UiTheme.label(ik.getItem().getNama(), 13, UiTheme.TEXT, true);
        JLabel sub = UiTheme.label(UiTheme.rupiah(ik.getSubtotal()), 11,
                UiTheme.MUTED, false);
        kiri.add(nama);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(sub);
        row.add(kiri, BorderLayout.CENTER);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        kanan.setOpaque(false);
        JButton minus = miniButton("-");
        minus.addActionListener(e -> ubahJumlah(ik, -1));
        JLabel jumlah = UiTheme.label(String.valueOf(ik.getJumlah()), 13,
                UiTheme.TEXT, true);
        jumlah.setPreferredSize(new Dimension(20, 26));
        jumlah.setHorizontalAlignment(JLabel.CENTER);
        JButton plus = miniButton("+");
        plus.addActionListener(e -> ubahJumlah(ik, 1));
        kanan.add(minus);
        kanan.add(jumlah);
        kanan.add(plus);
        row.add(kanan, BorderLayout.EAST);
        return row;
    }

    private JButton miniButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UiTheme.bold(13));
        button.setForeground(UiTheme.PRIMARY);
        button.setBackground(UiTheme.PRIMARY_SOFT);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER, 1, true));
        button.setPreferredSize(new Dimension(28, 26));
        return button;
    }

    private void ubahJumlah(ItemKeranjang ik, int delta) {
        int baru = ik.getJumlah() + delta;
        if (baru <= 0) {
            kasirKeranjang.remove(ik);
            perbaruiKasir();
            return;
        }
        if (baru > ik.getItem().getStok()) {
            error("Stok tidak cukup (sisa " + ik.getItem().getStok() + ").");
            return;
        }
        ik.ubahJumlah(baru);
        perbaruiKasir();
    }

    private void bayarKasir() {
        if (kasirKeranjang.isEmpty()) {
            error("Keranjang kasir masih kosong.");
            return;
        }
        try {
            TipePesanan tipe = kasirTipe.getSelectedIndex() == 0
                    ? TipePesanan.MAKAN_DI_SINI : TipePesanan.BAWA_PULANG;
            BigDecimal total = orderService.ringkasan(kasirKeranjang)[2];
            var grup = orderService.checkout(kasirKeranjang,
                    new com.mallfood.model.PembayaranKasir(), total, null, tipe,
                    SumberPesanan.KASIR, "KASIR-" + restoran.getCounter());
            JOptionPane.showMessageDialog(this,
                    "Pembayaran kasir berhasil.\nNomor antrean: " + grup.getNomorAntrean(),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            kasirKeranjang.clear();
            perbaruiKasir();
            muatKasirMenu();
            muatDashboard();
        } catch (InputTidakValidException | StokHabisException
                 | PembayaranKurangException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Kesalahan database: " + ex.getMessage());
        }
    }

    private void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }
}
