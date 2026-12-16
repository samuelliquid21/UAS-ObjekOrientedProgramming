package com.mallfood.view;

import com.mallfood.model.Restoran;
import com.mallfood.repository.dto.AntreanRow;
import com.mallfood.service.MenuService;
import com.mallfood.service.TrackingService;
import com.mallfood.util.AppUrl;
import com.mallfood.view.theme.UiTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Layar antrean per resto untuk TV. Tidak menggabungkan semua resto:
 * operator memilih satu resto, lalu layar menampilkan antrean resto itu.
 */
public class AntreanPanel extends JPanel {
    private final MenuService menuService;
    private final TrackingService trackingService;
    private final JComboBox<Restoran> pilihResto = new JComboBox<>();
    private final JLabel judul = UiTheme.label("Antrean", 32, Color.WHITE, true);
    private final JLabel info = UiTheme.label("", 13, UiTheme.DARK_MUTED, false);
    private final JLabel urlWeb = UiTheme.label("", 12, UiTheme.DARK_MUTED, false);
    private final JPanel kolomDisiapkan = new JPanel();
    private final JPanel kolomSiap = new JPanel();
    private final Timer timer;

    public AntreanPanel(MenuService menuService, TrackingService trackingService) {
        this.menuService = menuService;
        this.trackingService = trackingService;
        setLayout(new BorderLayout());
        setBackground(UiTheme.NAVY_DARK);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        pilihResto.addActionListener(e -> muat());
        muatResto();
        timer = new Timer(3000, e -> muat());
        timer.start();
    }

    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiTheme.NAVY);
        bar.setBorder(new EmptyBorder(18, 28, 18, 28));
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(judul);
        kiri.add(info);
        bar.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        JLabel labelResto = UiTheme.label("PILIH RESTO", 10,
                UiTheme.DARK_MUTED, true);
        labelResto.setAlignmentX(RIGHT_ALIGNMENT);
        pilihResto.setFont(UiTheme.font(13));
        pilihResto.setMaximumSize(new Dimension(300, 38));
        pilihResto.setPreferredSize(new Dimension(300, 38));
        kanan.add(labelResto);
        kanan.add(pilihResto);
        bar.add(kanan, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new GridLayout(1, 2, 22, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(22, 28, 22, 28));
        body.add(kolom("Sedang disiapkan", kolomDisiapkan, UiTheme.CARD,
                UiTheme.TEXT, UiTheme.MUTED));
        body.add(kolom("Siap diambil", kolomSiap, UiTheme.PRIMARY, UiTheme.NAVY,
                UiTheme.SUCCESS));
        return body;
    }

    private JPanel kolom(String judul, JPanel isi, Color bg, Color judulWarna,
                         Color angkaWarna) {
        UiTheme.RoundedPanel panel = new UiTheme.RoundedPanel(bg, 22);
        panel.setLayout(new BorderLayout(0, 14));
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));
        JLabel label = UiTheme.label(judul, 22, judulWarna, true);
        panel.add(label, BorderLayout.NORTH);
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        panel.add(isi, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UiTheme.NAVY_DARK);
        footer.setBorder(new EmptyBorder(10, 28, 16, 28));
        footer.add(urlWeb, BorderLayout.WEST);
        JLabel hint = UiTheme.label("TV antrean · diperbarui otomatis tiap 3 detik",
                11, UiTheme.DARK_MUTED, false);
        footer.add(hint, BorderLayout.EAST);
        return footer;
    }

    private void muatResto() {
        try {
            pilihResto.removeAllItems();
            for (Restoran resto : menuService.daftarRestoran()) {
                pilihResto.addItem(resto);
            }
        } catch (SQLException ex) {
            info.setText("Gagal memuat resto: " + ex.getMessage());
        }
    }

    private void muat() {
        Restoran resto = (Restoran) pilihResto.getSelectedItem();
        if (resto == null) {
            return;
        }
        judul.setText(resto.getNama());
        info.setText("Antrean counter " + resto.getCounter() + " · " + resto.getJamBuka());
        urlWeb.setText(AppUrl.resto(resto.getKodeResto()) + "  ·  "
                + (resto.isWebAktif() ? "website aktif" : "website ditutup"));
        try {
            List<AntreanRow> rows = trackingService.daftarAntreanResto(resto.getKodeResto());
            List<AntreanRow> disiapkan = new ArrayList<>();
            List<AntreanRow> siap = new ArrayList<>();
            for (AntreanRow row : rows) {
                if ("SIAP".equals(row.status())) {
                    siap.add(row);
                } else {
                    disiapkan.add(row);
                }
            }
            isiKolom(kolomDisiapkan, disiapkan, UiTheme.BG,
                    UiTheme.TEXT, "Belum ada pesanan disiapkan.");
            isiKolom(kolomSiap, siap, UiTheme.BG, UiTheme.NAVY,
                    "Belum ada pesanan siap diambil.");
        } catch (SQLException ex) {
            info.setText("Gagal memuat antrean: " + ex.getMessage());
        }
    }

    private void isiKolom(JPanel kolom, List<AntreanRow> rows, Color kartuBg,
                          Color teks, String kosong) {
        kolom.removeAll();
        boolean terang = kartuBg.getRed() > 180 && kartuBg.getGreen() > 180;
        if (rows.isEmpty()) {
            kolom.add(Box.createVerticalGlue());
            JPanel kosongPanel = new JPanel();
            kosongPanel.setOpaque(false);
            kosongPanel.setLayout(new BoxLayout(kosongPanel, BoxLayout.Y_AXIS));
            JLabel label = UiTheme.label(kosong, 18,
                    terang ? UiTheme.MUTED : UiTheme.DARK_MUTED, false);
            label.setAlignmentX(CENTER_ALIGNMENT);
            kosongPanel.add(label);
            kolom.add(kosongPanel);
            kolom.add(Box.createVerticalGlue());
        }
        for (AntreanRow row : rows) {
            UiTheme.RoundedPanel kartu = new UiTheme.RoundedPanel(kartuBg, 18);
            kartu.setLayout(new BorderLayout());
            kartu.setBorder(new EmptyBorder(18, 24, 18, 24));
            kartu.setPreferredSize(new Dimension(0, 104));
            kartu.setMinimumSize(new Dimension(0, 104));
            kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
            kartu.setAlignmentX(LEFT_ALIGNMENT);
            JLabel nomor = UiTheme.label(row.nomorAntrean(), 46, teks, true);
            kartu.add(nomor, BorderLayout.WEST);
            JLabel ket = UiTheme.label("Counter " + row.counter(), 14,
                    terang ? UiTheme.MUTED : UiTheme.DARK_MUTED,
                    false);
            ket.setHorizontalAlignment(SwingConstants.RIGHT);
            kartu.add(ket, BorderLayout.EAST);
            kolom.add(kartu);
            kolom.add(Box.createVerticalStrut(12));
        }
        kolom.revalidate();
        kolom.repaint();
    }
}
