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
import com.mallfood.view.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Panel resto: login, dashboard, pesanan masuk per resto, kasir POS,
 * kelola menu, dan tombol buka/tutup web resto.
 */
public class RestoPanel extends JPanel {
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
    private final JLabel headerJudul = UiTheme.label("Dashboard", 28, UiTheme.NAVY, true);
    private final JLabel headerSub = UiTheme.label("", 13, UiTheme.MUTED, false);
    private final JToggleButton toggleWeb = new JToggleButton("Web aktif");

    private final List<UiTheme.NavButton> navButtons = new ArrayList<>();
    private final Map<String, JLabel> statLabels = new LinkedHashMap<>();

    private final DefaultTableModel recentModel = new DefaultTableModel(
            new Object[]{"Antrean", "Kode", "Counter", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable recentTable = new JTable(recentModel);

    private final JPanel kolomBaru = kolomKanban();
    private final JPanel kolomDiproses = kolomKanban();
    private final JPanel kolomSiap = kolomKanban();
    private final JLabel notifBaru = UiTheme.label("", 14, UiTheme.WARNING, true);

    private final DefaultTableModel menuModel = new DefaultTableModel(
            new Object[]{"Nama", "Kategori", "Harga", "Stok", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable menuTable = new JTable(menuModel);
    private final List<MenuItem> menuData = new ArrayList<>();

    private final JComboBox<MenuItem> kasirMenu = new JComboBox<>();
    private final JSpinner kasirQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final DefaultTableModel kasirModel = new DefaultTableModel(
            new Object[]{"Menu", "Qty", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable kasirTable = new JTable(kasirModel);
    private final List<ItemKeranjang> kasirKeranjang = new ArrayList<>();
    private final JLabel kasirTotal = UiTheme.label("Rp0", 26, UiTheme.NAVY, true);
    private final JComboBox<String> kasirTipe = new JComboBox<>(
            new String[]{"Makan di Sini", "Bawa Pulang"});

    private String kodeResto;
    private String namaResto;
    private Restoran restoran;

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

    private JPanel buildLogin() {
        JPanel layar = new JPanel(new GridBagLayout());
        layar.setBackground(UiTheme.NAVY);

        JPanel kartu = UiTheme.card();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(30, 36, 30, 36));
        kartu.setPreferredSize(new Dimension(400, 360));

        JLabel brand = UiTheme.label("[NAMA FOOD COURT]", 14, UiTheme.PRIMARY, true);
        JLabel judul = UiTheme.label("Panel Restoran", 28, UiTheme.NAVY, true);
        JLabel sub = UiTheme.label("Masuk dengan akun resto yang diberikan admin.",
                13, UiTheme.MUTED, false);
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        UiTheme.styleInput(user);
        UiTheme.styleInput(pass);
        user.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton masuk = UiTheme.primaryButton("Masuk");
        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        masuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        masuk.addActionListener(e -> login(user.getText(), new String(pass.getPassword())));
        pass.addActionListener(e -> login(user.getText(), new String(pass.getPassword())));

        JLabel contoh = UiTheme.label("Contoh akun: resto01 / resto123", 12,
                UiTheme.MUTED, false);

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(brand);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(20));
        kartu.add(labelField("Username"));
        kartu.add(user);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(labelField("Password"));
        kartu.add(pass);
        kartu.add(Box.createVerticalStrut(20));
        kartu.add(masuk);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(contoh);
        layar.add(kartu);
        return layar;
    }

    private JLabel labelField(String text) {
        JLabel label = UiTheme.label(text, 13, UiTheme.MUTED, true);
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
        side.setPreferredSize(new Dimension(250, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(24, 16, 20, 16));

        JLabel brand = UiTheme.label("[NAMA FOOD", 17, Color.WHITE, true);
        JLabel brand2 = UiTheme.label("COURT]", 17, Color.WHITE, true);
        JLabel panel = UiTheme.label("Panel Restoran", 12, new Color(0xB9, 0xC8, 0xE2), false);
        sidebarNama.setBorder(new EmptyBorder(18, 4, 0, 4));
        sidebarInfo.setBorder(new EmptyBorder(2, 4, 18, 4));

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand2.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);
        side.add(brand2);
        side.add(panel);
        side.add(sidebarNama);
        side.add(sidebarInfo);

        side.add(nav("Dashboard", "dashboard"));
        side.add(Box.createVerticalStrut(4));
        side.add(nav("Pesanan Masuk", "pesanan"));
        side.add(Box.createVerticalStrut(4));
        side.add(nav("Kasir (POS)", "kasir"));
        side.add(Box.createVerticalStrut(4));
        side.add(nav("Kelola Menu", "menu"));
        side.add(Box.createVerticalStrut(20));

        JLabel webLabel = UiTheme.label("WEBSITE RESTO", 11, new Color(0x9F, 0xB3, 0xD4), true);
        webLabel.setBorder(new EmptyBorder(0, 6, 6, 0));
        webLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(webLabel);
        toggleWeb.setAlignmentX(Component.LEFT_ALIGNMENT);
        toggleWeb.setFont(UiTheme.bold(12));
        toggleWeb.setFocusPainted(false);
        toggleWeb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        toggleWeb.addActionListener(e -> ubahWeb(toggleWeb.isSelected()));
        side.add(toggleWeb);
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
        });
        side.add(keluar);
        return side;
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
                new EmptyBorder(16, 24, 16, 24)));
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(headerJudul);
        kiri.add(headerSub);
        bar.add(kiri, BorderLayout.WEST);

        JButton refresh = UiTheme.ghostButton("Muat ulang");
        refresh.addActionListener(e -> refreshAktif());
        bar.add(refresh, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildDashboard() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("Pesanan hari ini", "pesanan"));
        stats.add(statCard("Sedang dibuat", "diproses"));
        stats.add(statCard("Siap diambil", "siap"));
        stats.add(statCard("Menu habis", "habis"));
        body.add(stats, BorderLayout.NORTH);

        JPanel bawah = UiTheme.card();
        bawah.setLayout(new BorderLayout(0, 10));
        bawah.add(UiTheme.label("Pesanan terbaru", 18, UiTheme.NAVY, true),
                BorderLayout.NORTH);
        recentTable.setRowHeight(34);
        recentTable.setFont(UiTheme.font(13));
        recentTable.getTableHeader().setFont(UiTheme.bold(12));
        bawah.add(new JScrollPane(recentTable), BorderLayout.CENTER);
        body.add(bawah, BorderLayout.CENTER);
        return body;
    }

    private JPanel statCard(String judul, String kunci) {
        UiTheme.StatCard card = new UiTheme.StatCard(judul, "0", UiTheme.NAVY);
        JLabel value = (JLabel) card.getComponent(1);
        statLabels.put(kunci, value);
        return card;
    }

    private JPanel buildPesanan() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(UiTheme.WARNING_SOFT);
        banner.setBorder(new EmptyBorder(12, 16, 12, 16));
        notifBaru.setText("Tidak ada pesanan baru.");
        banner.add(notifBaru, BorderLayout.WEST);
        JButton terimaSemua = UiTheme.softButton("Muat ulang");
        terimaSemua.addActionListener(e -> muatPesanan());
        banner.add(terimaSemua, BorderLayout.EAST);
        body.add(banner, BorderLayout.NORTH);

        JPanel board = new JPanel(new GridLayout(1, 3, 16, 0));
        board.setOpaque(false);
        board.add(kolom("Baru", kolomBaru));
        board.add(kolom("Diproses", kolomDiproses));
        board.add(kolom("Siap diambil", kolomSiap));
        body.add(board, BorderLayout.CENTER);
        return body;
    }

    private JPanel kolom(String judul, JPanel isiKolom) {
        UiTheme.RoundedPanel panel = new UiTheme.RoundedPanel(UiTheme.CARD, 16);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel label = UiTheme.label(judul, 16, UiTheme.NAVY, true);
        panel.add(label, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(isiKolom);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel kolomKanban() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private JPanel buildKasir() {
        JPanel body = new JPanel(new BorderLayout(18, 12));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        UiTheme.RoundedPanel kiri = UiTheme.card();
        kiri.setLayout(new BorderLayout(0, 12));
        kiri.add(UiTheme.label("Pilih menu", 18, UiTheme.NAVY, true), BorderLayout.NORTH);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        kasirMenu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        kasirMenu.setFont(UiTheme.font(13));
        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qtyRow.setOpaque(false);
        qtyRow.add(UiTheme.label("Qty", 13, UiTheme.MUTED, true));
        qtyRow.add(kasirQty);
        JButton tambah = UiTheme.primaryButton("Tambah ke keranjang");
        tambah.addActionListener(e -> tambahKasir());
        qtyRow.add(tambah);
        form.add(kasirMenu);
        form.add(Box.createVerticalStrut(10));
        form.add(qtyRow);
        kiri.add(form, BorderLayout.CENTER);
        body.add(kiri, BorderLayout.NORTH);

        UiTheme.RoundedPanel tengah = UiTheme.card();
        tengah.setLayout(new BorderLayout(0, 10));
        tengah.add(UiTheme.label("Keranjang kasir", 18, UiTheme.NAVY, true), BorderLayout.NORTH);
        kasirTable.setRowHeight(32);
        kasirTable.setFont(UiTheme.font(13));
        tengah.add(new JScrollPane(kasirTable), BorderLayout.CENTER);
        JButton kosong = UiTheme.ghostButton("Kosongkan");
        kosong.addActionListener(e -> {
            kasirKeranjang.clear();
            perbaruiKasir();
        });
        tengah.add(kosong, BorderLayout.SOUTH);
        body.add(tengah, BorderLayout.CENTER);

        UiTheme.RoundedPanel kanan = UiTheme.card();
        kanan.setPreferredSize(new Dimension(280, 0));
        kanan.setLayout(new BorderLayout(0, 12));
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(UiTheme.label("Tipe pesanan", 13, UiTheme.MUTED, true));
        info.add(kasirTipe);
        info.add(Box.createVerticalStrut(16));
        info.add(UiTheme.label("Total", 13, UiTheme.MUTED, true));
        info.add(kasirTotal);
        kanan.add(info, BorderLayout.NORTH);
        JButton bayar = UiTheme.primaryButton("Bayar di kasir");
        bayar.addActionListener(e -> bayarKasir());
        kanan.add(bayar, BorderLayout.SOUTH);
        body.add(kanan, BorderLayout.EAST);
        return body;
    }

    private JPanel buildMenu() {
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        JButton tambah = UiTheme.primaryButton("Tambah menu");
        tambah.addActionListener(e -> dialogMenu(null));
        JButton ubah = UiTheme.softButton("Ubah");
        ubah.addActionListener(e -> {
            MenuItem item = menuTerpilih();
            if (item != null) {
                dialogMenu(item);
            }
        });
        JButton hapus = UiTheme.dangerButton("Hapus");
        hapus.addActionListener(e -> hapusMenu());
        JButton toggle = UiTheme.ghostButton("Aktif / Nonaktif");
        toggle.addActionListener(e -> toggleMenu());
        aksi.add(tambah);
        aksi.add(ubah);
        aksi.add(hapus);
        aksi.add(toggle);
        body.add(aksi, BorderLayout.NORTH);

        UiTheme.RoundedPanel tabel = UiTheme.card();
        tabel.setLayout(new BorderLayout());
        menuTable.setRowHeight(38);
        menuTable.setFont(UiTheme.font(13));
        menuTable.getTableHeader().setFont(UiTheme.bold(12));
        tabel.add(new JScrollPane(menuTable), BorderLayout.CENTER);
        body.add(tabel, BorderLayout.CENTER);
        return body;
    }

    private void login(String username, String password) {
        try {
            Pengguna pengguna = authService.login(username, password);
            if (!(pengguna instanceof AkunResto akun) || akun.getResto() == null) {
                error("Akun ini bukan akun resto.");
                return;
            }
            restoran = akun.getResto();
            kodeResto = restoran.getKodeResto();
            namaResto = restoran.getNama();
            sidebarNama.setText(namaResto);
            sidebarInfo.setText("Counter " + restoran.getCounter()
                    + " · " + restoran.getJamBuka());
            headerSub.setText(namaResto + " · counter " + restoran.getCounter());
            toggleWeb.setSelected(restoran.isWebAktif());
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
            toggleWeb.setSelected(!aktif);
        }
    }

    private void perbaruiLabelWeb(boolean aktif) {
        toggleWeb.setText(aktif ? "Web aktif ✓" : "Web ditutup");
        toggleWeb.setBackground(aktif ? UiTheme.SUCCESS_SOFT : UiTheme.DANGER_SOFT);
        toggleWeb.setForeground(aktif ? UiTheme.SUCCESS : UiTheme.DANGER);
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
        boolean dash = navButtons.get(0).isAktif();
        boolean pesan = navButtons.get(1).isAktif();
        boolean kasir = navButtons.get(2).isAktif();
        boolean menu = navButtons.get(3).isAktif();
        if (dash) {
            muatDashboard();
        } else if (pesan) {
            muatPesanan();
        } else if (kasir) {
            muatKasirMenu();
        } else if (menu) {
            muatMenu();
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
            for (Pesanan p : semua) {
                if (p.getStatus() == StatusPesanan.DIPROSES) {
                    diproses++;
                } else if (p.getStatus() == StatusPesanan.SIAP) {
                    siap++;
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

            recentModel.setRowCount(0);
            int batas = Math.min(10, semua.size());
            for (int i = semua.size() - 1; i >= semua.size() - batas; i--) {
                Pesanan p = semua.get(i);
                recentModel.addRow(new Object[]{nomorAntrean(p), p.getKodePesanan(),
                        p.getCounter(), p.getStatus()});
            }
        } catch (SQLException ex) {
            error("Gagal memuat dashboard: " + ex.getMessage());
        }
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

    private void muatPesanan() {
        if (kodeResto == null) {
            return;
        }
        try {
            List<Pesanan> semua = pesananHariIni();
            kolomBaru.removeAll();
            kolomDiproses.removeAll();
            kolomSiap.removeAll();
            int baru = 0;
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
                    }
                    case SIAP -> {
                        kolomSiap.add(kartuPesanan(p, "Pesanan diambil", StatusPesanan.DIAMBIL));
                        kolomSiap.add(Box.createVerticalStrut(10));
                    }
                    default -> {
                    }
                }
            }
            if (kolomBaru.getComponentCount() == 0) {
                kolomBaru.add(kosong("Belum ada pesanan baru."));
            }
            if (kolomDiproses.getComponentCount() == 0) {
                kolomDiproses.add(kosong("Tidak ada pesanan diproses."));
            }
            if (kolomSiap.getComponentCount() == 0) {
                kolomSiap.add(kosong("Belum ada pesanan siap."));
            }
            notifBaru.setText(baru == 0 ? "Tidak ada pesanan baru."
                    : baru + " pesanan baru masuk dari kiosk.");
            for (JPanel kolom : List.of(kolomBaru, kolomDiproses, kolomSiap)) {
                kolom.revalidate();
                kolom.repaint();
            }
        } catch (SQLException ex) {
            error("Gagal memuat pesanan: " + ex.getMessage());
        }
    }

    private JLabel kosong(String text) {
        JLabel label = UiTheme.label(text, 13, UiTheme.MUTED, false);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel kartuPesanan(Pesanan pesanan, String aksi, StatusPesanan tujuan) {
        UiTheme.RoundedPanel kartu = new UiTheme.RoundedPanel(new Color(0xF8, 0xFA, 0xFD), 14);
        kartu.setLayout(new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(12, 12, 12, 12));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(UiTheme.label(nomorAntrean(pesanan), 20, UiTheme.NAVY, true),
                BorderLayout.WEST);
        atas.add(UiTheme.label("counter " + pesanan.getCounter(), 12, UiTheme.MUTED, false),
                BorderLayout.EAST);
        kartu.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.add(UiTheme.label(pesanan.getKodePesanan(), 12, UiTheme.MUTED, false));
        JLabel pill = UiTheme.pill(pesanan.getStatus().name(),
                UiTheme.statusColor(pesanan.getStatus().name()),
                UiTheme.statusSoft(pesanan.getStatus().name()));
        pill.setAlignmentX(Component.LEFT_ALIGNMENT);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(pill);
        kartu.add(tengah, BorderLayout.CENTER);

        JButton tombol = UiTheme.softButton(aksi);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tombol.addActionListener(e -> ubahStatus(pesanan, tujuan));
        kartu.add(tombol, BorderLayout.SOUTH);
        return kartu;
    }

    private void ubahStatus(Pesanan pesanan, StatusPesanan tujuan) {
        try {
            pesanan.ubahStatus(tujuan);
            pesananRepository.updateStatus(pesanan.getKodePesanan(), tujuan);
            muatPesanan();
            muatDashboard();
        } catch (InputTidakValidException ex) {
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
            menuModel.setRowCount(0);
            for (MenuItem item : menuData) {
                menuModel.addRow(new Object[]{
                        item.getNama(),
                        item.getKategori(),
                        UiTheme.rupiah(item.hitungHarga()),
                        item.getStok() == 0 ? "Habis" : "Tersedia",
                        item.isTersedia() && item.getStok() > 0 ? "Aktif" : "Nonaktif"});
            }
        } catch (SQLException ex) {
            error("Gagal memuat menu: " + ex.getMessage());
        }
    }

    private MenuItem menuTerpilih() {
        int row = menuTable.getSelectedRow();
        if (row < 0 || row >= menuData.size()) {
            error("Pilih menu terlebih dahulu.");
            return null;
        }
        return menuData.get(row);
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

    private void hapusMenu() {
        MenuItem item = menuTerpilih();
        if (item == null) {
            return;
        }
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

    private void toggleMenu() {
        MenuItem item = menuTerpilih();
        if (item == null) {
            return;
        }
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
            kasirMenu.removeAllItems();
            for (MenuItem item : menuService.menuResto(kodeResto)) {
                if (item.isTersedia() && item.getStok() > 0) {
                    kasirMenu.addItem(item);
                }
            }
            perbaruiKasir();
        } catch (SQLException ex) {
            error("Gagal memuat menu kasir: " + ex.getMessage());
        }
    }

    private void tambahKasir() {
        MenuItem item = (MenuItem) kasirMenu.getSelectedItem();
        if (item == null) {
            error("Pilih menu terlebih dahulu.");
            return;
        }
        int qty = (Integer) kasirQty.getValue();
        ItemKeranjang ada = null;
        for (ItemKeranjang ik : kasirKeranjang) {
            if (ik.getItem().getId() == item.getId()) {
                ada = ik;
                break;
            }
        }
        int total = (ada == null ? 0 : ada.getJumlah()) + qty;
        if (total > item.getStok()) {
            error("Stok tidak cukup (sisa " + item.getStok() + ").");
            return;
        }
        if (ada != null) {
            ada.ubahJumlah(total);
        } else {
            kasirKeranjang.add(new ItemKeranjang(item, qty, null));
        }
        perbaruiKasir();
    }

    private void perbaruiKasir() {
        kasirModel.setRowCount(0);
        for (ItemKeranjang ik : kasirKeranjang) {
            kasirModel.addRow(new Object[]{ik.getItem().getNama(), ik.getJumlah(),
                    UiTheme.rupiah(ik.getSubtotal())});
        }
        BigDecimal total = orderService.ringkasan(kasirKeranjang)[2];
        kasirTotal.setText(UiTheme.rupiah(total));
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
