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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Panel admin: ringkasan food court, daftar resto, buka/tutup web per resto,
 * tambah restoran dan akun resto.
 */
public class AdminPanel extends JPanel {
    private final AuthService authService;
    private final MenuService menuService;
    private final AdminService adminService;
    private final CardLayout cards = new CardLayout();
    private final JPanel isi = new JPanel(cards);

    private final JLabel lblTotalResto = UiTheme.label("0", 26, UiTheme.NAVY, true);
    private final JLabel lblWebAktif = UiTheme.label("0", 26, UiTheme.SUCCESS, true);
    private final JLabel lblTotalMenu = UiTheme.label("0", 26, UiTheme.PRIMARY, true);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Kode", "Nama Resto", "Counter", "Resto", "Web", "Menu"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public AdminPanel(AuthService authService, MenuService menuService, AdminService adminService) {
        this.authService = authService;
        this.menuService = menuService;
        this.adminService = adminService;
        setLayout(new BorderLayout());
        isi.add(buildLogin(), "login");
        isi.add(buildDashboard(), "dashboard");
        add(isi, BorderLayout.CENTER);
        cards.show(isi, "login");
    }

    private JPanel buildLogin() {
        JPanel layar = new JPanel(new GridBagLayout());
        layar.setBackground(UiTheme.NAVY);
        JPanel kartu = UiTheme.card();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(30, 36, 30, 36));
        kartu.setPreferredSize(new Dimension(400, 340));

        JLabel brand = UiTheme.label("[NAMA FOOD COURT]", 14, UiTheme.PRIMARY, true);
        JLabel judul = UiTheme.label("Panel Admin", 28, UiTheme.NAVY, true);
        JLabel sub = UiTheme.label("Kelola restoran, akun, dan website resto.",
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

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(brand);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(22));
        JLabel lUser = UiTheme.label("Username", 13, UiTheme.MUTED, true);
        lUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lPass = UiTheme.label("Password", 13, UiTheme.MUTED, true);
        lPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(lUser);
        kartu.add(user);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(lPass);
        kartu.add(pass);
        kartu.add(Box.createVerticalStrut(20));
        kartu.add(masuk);
        JLabel hint = UiTheme.label("admin / admin123", 12, UiTheme.MUTED, false);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(hint);
        layar.add(kartu);
        return layar;
    }

    private JPanel buildDashboard() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.BG);
        layar.add(buildSidebar(), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(16, 24, 16, 24)));
        JPanel judulWrap = new JPanel();
        judulWrap.setOpaque(false);
        judulWrap.setLayout(new BoxLayout(judulWrap, BoxLayout.Y_AXIS));
        judulWrap.add(UiTheme.label("Dashboard Admin", 28, UiTheme.NAVY, true));
        judulWrap.add(UiTheme.label("Semua operasional food court dalam satu tempat.",
                13, UiTheme.MUTED, false));
        header.add(judulWrap, BorderLayout.WEST);
        JButton muat = UiTheme.ghostButton("Muat ulang");
        muat.addActionListener(e -> muat());
        header.add(muat, BorderLayout.EAST);
        kanan.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total restoran", lblTotalResto));
        stats.add(statCard("Website aktif", lblWebAktif));
        stats.add(statCard("Total menu", lblTotalMenu));
        body.add(stats, BorderLayout.NORTH);

        UiTheme.RoundedPanel tabel = UiTheme.card();
        tabel.setLayout(new BorderLayout(0, 12));
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        JButton tambahResto = UiTheme.primaryButton("Tambah resto");
        tambahResto.addActionListener(e -> tambahResto());
        JButton tambahAkun = UiTheme.softButton("Tambah akun resto");
        tambahAkun.addActionListener(e -> tambahAkun());
        JButton toggleWeb = UiTheme.ghostButton("Buka / tutup web");
        toggleWeb.addActionListener(e -> toggleWeb());
        JButton toggleResto = UiTheme.ghostButton("Aktif / nonaktif resto");
        toggleResto.addActionListener(e -> toggleResto());
        aksi.add(tambahResto);
        aksi.add(tambahAkun);
        aksi.add(toggleWeb);
        aksi.add(toggleResto);
        tabel.add(aksi, BorderLayout.NORTH);

        table.setRowHeight(36);
        table.setFont(UiTheme.font(13));
        table.getTableHeader().setFont(UiTheme.bold(12));
        tabel.add(new JScrollPane(table), BorderLayout.CENTER);
        body.add(tabel, BorderLayout.CENTER);
        kanan.add(body, BorderLayout.CENTER);
        layar.add(kanan, BorderLayout.CENTER);
        return layar;
    }

    private JPanel statCard(String judul, JLabel nilai) {
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.add(UiTheme.label(judul, 13, UiTheme.MUTED, false));
        card.add(Box.createVerticalStrut(6));
        card.add(nilai);
        return card;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(UiTheme.NAVY);
        side.setPreferredSize(new Dimension(250, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(24, 16, 20, 16));

        JLabel brand = UiTheme.label("[NAMA FOOD", 17, Color.WHITE, true);
        JLabel brand2 = UiTheme.label("COURT]", 17, Color.WHITE, true);
        JLabel panel = UiTheme.label("Panel Admin", 12, new Color(0xB9, 0xC8, 0xE2), false);
        JLabel admin = UiTheme.label("Administrator", 15, Color.WHITE, true);
        admin.setBorder(new EmptyBorder(18, 4, 18, 4));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand2.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        admin.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);
        side.add(brand2);
        side.add(panel);
        side.add(admin);
        UiTheme.NavButton dashboard = new UiTheme.NavButton("Dashboard & Restoran");
        dashboard.setAktif(true);
        dashboard.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(dashboard);
        side.add(Box.createVerticalGlue());
        JButton keluar = UiTheme.ghostButton("Keluar");
        keluar.setBackground(new Color(0x1B, 0x3D, 0x7B));
        keluar.setForeground(Color.WHITE);
        keluar.setBorder(BorderFactory.createLineBorder(new Color(0x4F, 0x6E, 0xA8), 1, true));
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.addActionListener(e -> cards.show(isi, "login"));
        side.add(keluar);
        return side;
    }

    private void login(String username, String password) {
        try {
            Pengguna pengguna = authService.login(username, password);
            if (!(pengguna instanceof Admin)) {
                error("Akun ini bukan admin.");
                return;
            }
            cards.show(isi, "dashboard");
            muat();
        } catch (AksesDitolakException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Kesalahan database: " + ex.getMessage());
        }
    }

    private Restoran restoTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Pilih restoran pada tabel terlebih dahulu.");
            return null;
        }
        String kode = (String) model.getValueAt(row, 0);
        try {
            return menuService.daftarRestoranSemua().stream()
                    .filter(r -> r.getKodeResto().equals(kode))
                    .findFirst().orElse(null);
        } catch (SQLException ex) {
            error("Gagal membaca restoran: " + ex.getMessage());
            return null;
        }
    }

    private void toggleWeb() {
        Restoran resto = restoTerpilih();
        if (resto == null) {
            return;
        }
        try {
            menuService.setWebAktif(resto.getKodeResto(), !resto.isWebAktif());
            muat();
        } catch (SQLException ex) {
            error("Gagal mengubah web resto: " + ex.getMessage());
        }
    }

    private void toggleResto() {
        Restoran resto = restoTerpilih();
        if (resto == null) {
            return;
        }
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
            List<Restoran> daftar = menuService.daftarRestoranSemua();
            model.setRowCount(0);
            int totalMenu = 0;
            int webAktif = 0;
            for (Restoran r : daftar) {
                List<MenuItem> menu = menuService.menuResto(r.getKodeResto());
                totalMenu += menu.size();
                if (r.isWebAktif()) {
                    webAktif++;
                }
                model.addRow(new Object[]{
                        r.getKodeResto(), r.getNama(), r.getCounter(),
                        r.isAktif() ? "Buka" : "Tutup",
                        r.isWebAktif() ? "Aktif" : "Nonaktif",
                        menu.size()});
            }
            lblTotalResto.setText(String.valueOf(daftar.size()));
            lblWebAktif.setText(String.valueOf(webAktif));
            lblTotalMenu.setText(String.valueOf(totalMenu));
        } catch (SQLException ex) {
            error("Gagal memuat dashboard: " + ex.getMessage());
        }
    }

    private void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }
}
