package com.mallfood.view;

import com.mallfood.exception.InputTidakValidException;
import com.mallfood.exception.PembayaranKurangException;
import com.mallfood.exception.StokHabisException;
import com.mallfood.model.GrupPesanan;
import com.mallfood.model.ItemKeranjang;
import com.mallfood.model.MenuItem;
import com.mallfood.model.MetodePembayaran;
import com.mallfood.model.PembayaranKartu;
import com.mallfood.model.PembayaranKasir;
import com.mallfood.model.PembayaranQRIS;
import com.mallfood.model.Restoran;
import com.mallfood.model.enums.SumberPesanan;
import com.mallfood.model.enums.TipePesanan;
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
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Kiosk 5 langkah mengikuti alur Figma:
 * tipe pesanan -> pilih resto & menu -> keranjang -> pembayaran -> nomor antrean.
 */
public class KioskPanel extends JPanel {
    private static final String KARTU_WELCOME = "welcome";
    private static final String KARTU_TIPE = "tipe";
    private static final String KARTU_MENU = "menu";
    private static final String KARTU_KERANJANG = "keranjang";
    private static final String KARTU_BAYAR = "bayar";
    private static final String KARTU_SUKSES = "sukses";

    private final MenuService menuService;
    private final OrderService orderService;

    private final CardLayout cards = new CardLayout();
    private final JPanel isi = new JPanel(cards);
    private final JLabel langkahLabel = UiTheme.label("", 14, UiTheme.MUTED, false);

    private final List<Restoran> daftarResto = new ArrayList<>();
    private final List<MenuItem> menuAktif = new ArrayList<>();
    private final List<ItemKeranjang> keranjang = new ArrayList<>();

    private final JPanel restoGrid = new JPanel(new GridLayout(1, 0, 12, 0));
    private final JPanel sidebarResto = new JPanel();
    private final JPanel menuGrid = new JPanel(new GridLayout(0, 4, 16, 16));
    private final JLabel menuTitle = UiTheme.label("Pilih restoran", 26, UiTheme.NAVY, true);
    private final JLabel menuSubtitle = UiTheme.label("", 13, UiTheme.MUTED, false);
    private final JPanel chipBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

    private final JPanel cartRingkas = new JPanel();
    private final JLabel cartJumlah = UiTheme.label("0 item", 13, UiTheme.DARK_MUTED, false);
    private final JLabel cartTotal = UiTheme.label("Rp0", 24, Color.WHITE, true);
    private final JPanel cartDaftar = new JPanel();
    private final JLabel keranjangTotal = UiTheme.label("Rp0", 26, UiTheme.NAVY, true);
    private final JLabel keranjangSubtotal = UiTheme.label("Rp0", 14, UiTheme.TEXT, true);
    private final JLabel keranjangPajak = UiTheme.label("Rp0", 14, UiTheme.TEXT, true);

    private final JTextField tfNominal = new JTextField();
    private final JLabel bayarTotal = UiTheme.label("Rp0", 28, UiTheme.NAVY, true);
    private final JLabel bayarMetode = UiTheme.label("QRIS", 14, UiTheme.ACCENT_TEXT, true);

    private final JLabel suksesNomor = UiTheme.label("A-000", 66, UiTheme.NAVY, true);
    private final JLabel suksesTotal = UiTheme.label("", 16, UiTheme.MUTED, false);
    private final JLabel suksesRinci = UiTheme.label("", 14, UiTheme.MUTED, false);

    private Restoran restoDipilih;
    private String kategoriFilter = "Semua";
    private TipePesanan tipePesanan = TipePesanan.MAKAN_DI_SINI;
    private String metodeDipilih = "QRIS";
    private int nomorKios = 1;

    public KioskPanel(MenuService menuService, OrderService orderService) {
        this.menuService = menuService;
        this.orderService = orderService;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        isi.add(buildWelcome(), KARTU_WELCOME);
        isi.add(buildTipe(), KARTU_TIPE);
        isi.add(buildMenu(), KARTU_MENU);
        isi.add(buildKeranjang(), KARTU_KERANJANG);
        isi.add(buildBayar(), KARTU_BAYAR);
        isi.add(buildSukses(), KARTU_SUKSES);
        add(isi, BorderLayout.CENTER);
        tampil(KARTU_WELCOME, "Langkah 1 dari 5");
        muatRestoran();
    }

    private void tampil(String kartu, String langkah) {
        langkahLabel.setText(langkah);
        cards.show(isi, kartu);
    }

    private JPanel buildWelcome() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.PRIMARY);

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setBorder(new EmptyBorder(30, 36, 18, 22));

        JPanel brand = UiTheme.brandLockup("FOOD COURT", false);
        JLabel judul = UiTheme.label("Lagi", 97, UiTheme.TEXT, true);
        JLabel judul2 = UiTheme.label("lapar?", 97, UiTheme.TEXT, true);
        JLabel sub = UiTheme.label("Yuk, pilih makanan favoritmu!", 18, UiTheme.TEXT, true);
        JLabel ringkas = UiTheme.label("Satu keranjang, satu kali bayar.", 15, UiTheme.TEXT, false);
        JButton mulai = UiTheme.navyButton("Mulai pesan   →");
        mulai.setFont(UiTheme.bold(18));
        mulai.setPreferredSize(new Dimension(230, 58));
        mulai.addActionListener(e -> tampil(KARTU_TIPE, "Langkah 1 dari 5 · Tipe pesanan"));
        JButton web = UiTheme.ghostButton("Cek status di web");
        web.addActionListener(e -> info("Buka " + AppUrl.base() + "/status lalu masukkan nomor antrean."));

        JPanel aksi = new JPanel(new java.awt.GridLayout(0, 1, 0, 8));
        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksi.setPreferredSize(new Dimension(245, 110));
        aksi.setMaximumSize(new Dimension(245, 110));
        aksi.setOpaque(false);
        aksi.add(mulai);
        aksi.add(web);

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiri.add(brand);
        kiri.add(Box.createVerticalStrut(18));
        kiri.add(judul);
        kiri.add(judul2);
        kiri.add(Box.createVerticalStrut(14));
        kiri.add(sub);
        kiri.add(ringkas);
        kiri.add(Box.createVerticalStrut(34));
        kiri.add(aksi);

        javax.swing.ImageIcon maskot = new javax.swing.ImageIcon(UiTheme.asset("maskot.png").toString());
        JPanel ilustrasi = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                int sisi = Math.min(getWidth(), getHeight());
                if (maskot.getIconWidth() > 0 && sisi > 0) {
                    java.awt.Graphics2D grafis = (java.awt.Graphics2D) g.create();
                    grafis.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                            java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    grafis.drawImage(maskot.getImage(), (getWidth() - sisi) / 2,
                            (getHeight() - sisi) / 2, sisi, sisi, this);
                    grafis.dispose();
                }
            }
        };
        ilustrasi.setOpaque(false);

        JPanel tengah = new JPanel(new BorderLayout(12, 4));
        tengah.setOpaque(false);
        tengah.add(kiri, BorderLayout.WEST);
        tengah.add(ilustrasi, BorderLayout.CENTER);
        layar.add(tengah, BorderLayout.CENTER);
        restoGrid.setOpaque(false);
        JScrollPane shortcut = new JScrollPane(restoGrid,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        shortcut.getHorizontalScrollBar().setUnitIncrement(24);
        shortcut.getViewport().setBackground(UiTheme.PRIMARY);
        shortcut.setPreferredSize(new Dimension(0, 133));
        shortcut.setBorder(new EmptyBorder(4, 36, 14, 36));
        layar.add(shortcut, BorderLayout.SOUTH);
        layar.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                boolean potret = layar.getWidth() < 760 && layar.getHeight() > layar.getWidth();
                BorderLayout layout = (BorderLayout) tengah.getLayout();
                String posisi = potret ? BorderLayout.SOUTH : BorderLayout.WEST;
                if (!posisi.equals(layout.getConstraints(kiri))) {
                    judul.setText(potret ? "Lagi lapar?" : "Lagi");
                    judul2.setVisible(!potret);
                    if (potret) {
                        brand.setBorder(new EmptyBorder(18, 36, 0, 16));
                        tengah.add(brand, BorderLayout.NORTH);
                    } else {
                        brand.setBorder(null);
                        kiri.add(brand, 0);
                    }
                    tengah.add(kiri, posisi);
                }

                int ukuranJudul = potret ? 58 : 97;
                int tinggiHero = layar.getHeight() - shortcut.getPreferredSize().height;
                // Kecilkan judul jika ruang di atas daftar restoran tidak cukup untuk kedua tombol.
                do {
                    judul.setFont(UiTheme.display(ukuranJudul));
                    judul2.setFont(UiTheme.display(ukuranJudul));
                    ((BoxLayout) kiri.getLayout()).invalidateLayout(kiri);
                    if (kiri.getPreferredSize().height <= tinggiHero || ukuranJudul == 24) {
                        break;
                    }
                    ukuranJudul = Math.max(24, ukuranJudul - 4);
                } while (true);
                tengah.revalidate();
            }
        });
        return layar;
    }

    private JPanel buildTipe() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.BG);
        layar.add(header("Langkah 1 dari 5"), BorderLayout.NORTH);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setBorder(new EmptyBorder(56, 96, 24, 96));

        JLabel judul = UiTheme.label("Makan di sini atau bawa pulang?", 36, UiTheme.TEXT, true);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);
        tengah.add(judul);
        tengah.add(Box.createVerticalStrut(36));

        JPanel pilihan = new JPanel(new GridLayout(1, 2, 28, 0));
        pilihan.setOpaque(false);
        pilihan.add(kartuTipe("Makan di Sini", "Nikmati pesanan di area food court",
                TipePesanan.MAKAN_DI_SINI, UiTheme.PRIMARY_SOFT, UiTheme.PRIMARY));
        pilihan.add(kartuTipe("Bawa Pulang", "Pesanan dikemas untuk dibawa",
                TipePesanan.BAWA_PULANG, UiTheme.WARNING_SOFT, UiTheme.WARNING));
        pilihan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        tengah.add(pilihan);
        layar.add(tengah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(UiTheme.CARD);
        bawah.setBorder(new EmptyBorder(14, 28, 14, 28));
        JButton kembali = UiTheme.ghostButton("Kembali");
        kembali.addActionListener(e -> tampil(KARTU_WELCOME, "Langkah 1 dari 5"));
        JButton lanjut = UiTheme.primaryButton("Lanjut");
        lanjut.addActionListener(e -> {
            tampil(KARTU_MENU, "Langkah 2 dari 5 · " + labelTipe());
            pilihResto(restoDipilih);
        });
        bawah.add(kembali, BorderLayout.WEST);
        bawah.add(lanjut, BorderLayout.EAST);
        layar.add(bawah, BorderLayout.SOUTH);
        return layar;
    }

    private JPanel kartuTipe(String judul, String sub, TipePesanan tipe, Color bg, Color aksen) {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(bg);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(aksen, 2, true),
                new EmptyBorder(36, 24, 36, 24)));
        kartu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel ikon = new JLabel("●", SwingConstants.CENTER);
        ikon.setFont(UiTheme.font(44));
        ikon.setForeground(aksen);
        ikon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel nama = UiTheme.label(judul, 24, UiTheme.TEXT, true);
        nama.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel ket = UiTheme.label(sub, 14, UiTheme.MUTED, false);
        ket.setAlignmentX(Component.CENTER_ALIGNMENT);

        kartu.add(ikon);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(nama);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(ket);
        kartu.add(Box.createVerticalStrut(18));
        JButton pilih = UiTheme.primaryButton("Pilih " + judul);
        pilih.setAlignmentX(Component.CENTER_ALIGNMENT);
        pilih.addActionListener(e -> {
            tipePesanan = tipe;
            tampil(KARTU_MENU, "Langkah 2 dari 5 · " + labelTipe());
            pilihResto(restoDipilih);
        });
        kartu.add(pilih);
        return kartu;
    }

    private JPanel buildMenu() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.BG);
        layar.add(header("Langkah 2 dari 5"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);

        sidebarResto.setLayout(new BoxLayout(sidebarResto, BoxLayout.Y_AXIS));
        sidebarResto.setBackground(UiTheme.CARD);
        sidebarResto.setBorder(new EmptyBorder(12, 10, 12, 10));
        JScrollPane sidebarScroll = new JScrollPane(sidebarResto);
        sidebarScroll.setBorder(null);
        sidebarScroll.setPreferredSize(new Dimension(238, 0));
        sidebarScroll.getViewport().setBackground(UiTheme.CARD);
        body.add(sidebarScroll, BorderLayout.WEST);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.setBorder(new EmptyBorder(18, 22, 12, 18));
        JPanel judulWrap = new JPanel();
        judulWrap.setOpaque(false);
        judulWrap.setLayout(new BoxLayout(judulWrap, BoxLayout.Y_AXIS));
        judulWrap.add(menuTitle);
        menuSubtitle.setBorder(new EmptyBorder(4, 0, 10, 0));
        judulWrap.add(menuSubtitle);
        chipBar.setOpaque(false);
        JScrollPane kategoriScroll = new JScrollPane(chipBar, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        kategoriScroll.setBorder(null);
        kategoriScroll.setOpaque(false);
        kategoriScroll.getViewport().setOpaque(false);
        kategoriScroll.setPreferredSize(new Dimension(0, 65));
        kategoriScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        judulWrap.add(kategoriScroll);
        tengah.add(judulWrap, BorderLayout.NORTH);

        menuGrid.setOpaque(false);
        JPanel gridWrap = new UiTheme.VerticalScrollPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(menuGrid, BorderLayout.NORTH);
        JScrollPane menuScroll = new JScrollPane(gridWrap);
        menuScroll.setBorder(null);
        menuScroll.getViewport().setBackground(UiTheme.BG);
        menuScroll.getVerticalScrollBar().setUnitIncrement(18);
        tengah.add(menuScroll, BorderLayout.CENTER);
        body.add(tengah, BorderLayout.CENTER);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.setPreferredSize(new Dimension(330, 0));
        kanan.setBorder(new EmptyBorder(18, 0, 12, 20));
        kanan.add(buildRingkasanKanan(), BorderLayout.CENTER);
        body.add(kanan, BorderLayout.EAST);
        body.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                boolean ringkas = body.getWidth() < 1050;
                boolean potret = body.getWidth() < 760;
                BorderLayout layout = (BorderLayout) body.getLayout();
                String posisiRingkasan = ringkas ? BorderLayout.SOUTH : BorderLayout.EAST;
                String posisiResto = potret ? BorderLayout.NORTH : BorderLayout.WEST;
                if (!posisiRingkasan.equals(layout.getConstraints(kanan))) {
                    kanan.setPreferredSize(ringkas ? new Dimension(0, 174) : new Dimension(330, 0));
                    kanan.setBorder(ringkas ? new EmptyBorder(4, 18, 8, 18) : new EmptyBorder(18, 0, 12, 20));
                    body.add(kanan, posisiRingkasan);
                }
                if (!posisiResto.equals(layout.getConstraints(sidebarScroll))) {
                    sidebarResto.setLayout(new BoxLayout(sidebarResto, potret ? BoxLayout.X_AXIS : BoxLayout.Y_AXIS));
                    sidebarScroll.setPreferredSize(potret ? new Dimension(0, 94) : new Dimension(238, 0));
                    sidebarScroll.setHorizontalScrollBarPolicy(potret
                            ? JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED : JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                    sidebarScroll.setVerticalScrollBarPolicy(potret
                            ? JScrollPane.VERTICAL_SCROLLBAR_NEVER : JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                    body.add(sidebarScroll, posisiResto);
                }
                int lebarKatalog = body.getWidth() - (ringkas ? 0 : 330) - (potret ? 0 : 238);
                int kolom = Math.max(2, Math.min(4, (lebarKatalog - 40) / 205));
                GridLayout grid = (GridLayout) menuGrid.getLayout();
                if (grid.getColumns() != kolom) {
                    grid.setColumns(kolom);
                    menuGrid.revalidate();
                }
                body.revalidate();
            }
        });

        layar.add(body, BorderLayout.CENTER);
        layar.add(bottomMenu(), BorderLayout.SOUTH);
        return layar;
    }

    private JPanel buildRingkasanKanan() {
        JPanel kartu = new UiTheme.RoundedPanel(UiTheme.NAVY, 22);
        kartu.setBorder(new EmptyBorder(14, 16, 14, 16));
        kartu.setLayout(new BorderLayout(0, 10));
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.add(UiTheme.label("Pesananmu", 25, Color.WHITE, true));
        atas.add(cartJumlah);
        kartu.add(atas, BorderLayout.NORTH);

        cartRingkas.setOpaque(false);
        cartRingkas.setLayout(new BoxLayout(cartRingkas, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(cartRingkas);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        kartu.add(scroll, BorderLayout.CENTER);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.add(UiTheme.label("Total", 18, UiTheme.DARK_MUTED, true), BorderLayout.WEST);
        totalRow.add(cartTotal, BorderLayout.EAST);
        bawah.add(totalRow);
        bawah.add(Box.createVerticalStrut(10));
        JButton lihat = UiTheme.primaryButton("Lihat pesanan");
        lihat.setAlignmentX(Component.LEFT_ALIGNMENT);
        lihat.addActionListener(e -> tampilKeranjang());
        bisaPenuh(lihat);
        bawah.add(lihat);
        JButton batal = UiTheme.ghostButton("Batal");
        batal.setBackground(UiTheme.DARK_PANEL);
        batal.setForeground(Color.WHITE);
        batal.setAlignmentX(Component.LEFT_ALIGNMENT);
        batal.addActionListener(e -> {
            if (keranjang.isEmpty() || konfirmasi("Kosongkan keranjang?")) {
                kosongkan();
                tampil(KARTU_WELCOME, "Langkah 1 dari 5");
            }
        });
        bisaPenuh(batal);
        bawah.add(Box.createVerticalStrut(8));
        bawah.add(batal);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel bottomMenu() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(UiTheme.CARD);
        bawah.setBorder(new EmptyBorder(12, 24, 12, 24));
        JButton kembali = UiTheme.ghostButton("Kembali");
        kembali.addActionListener(e -> tampil(KARTU_TIPE, "Langkah 1 dari 5"));
        JButton lanjut = UiTheme.primaryButton("Lanjut");
        lanjut.addActionListener(e -> tampilKeranjang());
        bawah.add(kembali, BorderLayout.WEST);
        bawah.add(lanjut, BorderLayout.EAST);
        return bawah;
    }

    private JPanel buildKeranjang() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.BG);
        layar.add(header("Langkah 3 dari 5 · Periksa pesanan"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 12, 24));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel judul = UiTheme.label("Periksa pesananmu", 34, UiTheme.NAVY, true);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(12));

        cartDaftar.setOpaque(false);
        cartDaftar.setLayout(new BoxLayout(cartDaftar, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(cartDaftar);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UiTheme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        kiri.add(scroll);

        JLabel catatan = UiTheme.label(
                "Satu pembayaran untuk semua restoran. Tiap restoran menyiapkan pesanannya sendiri.",
                13, UiTheme.MUTED, false);
        catatan.setBorder(new EmptyBorder(10, 0, 0, 0));
        catatan.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiri.add(catatan);
        body.add(kiri, BorderLayout.CENTER);

        JPanel kanan = UiTheme.card();
        kanan.setPreferredSize(new Dimension(320, 0));
        kanan.setLayout(new BorderLayout());
        JPanel isiRingkas = new JPanel();
        isiRingkas.setOpaque(false);
        isiRingkas.setLayout(new BoxLayout(isiRingkas, BoxLayout.Y_AXIS));
        isiRingkas.add(UiTheme.label("Ringkasan", 22, UiTheme.NAVY, true));
        isiRingkas.add(Box.createVerticalStrut(14));
        isiRingkas.add(barisRingkas("Subtotal", keranjangSubtotal));
        isiRingkas.add(Box.createVerticalStrut(6));
        isiRingkas.add(barisRingkas("Pajak 10%", keranjangPajak));
        isiRingkas.add(Box.createVerticalStrut(20));
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.add(UiTheme.label("Total", 20, UiTheme.TEXT, true), BorderLayout.WEST);
        keranjangTotal.setName("total");
        totalRow.add(keranjangTotal, BorderLayout.EAST);
        isiRingkas.add(totalRow);
        kanan.add(isiRingkas, BorderLayout.NORTH);

        JButton lanjut = UiTheme.primaryButton("Lanjut ke pembayaran");
        lanjut.addActionListener(e -> tampilBayar());
        kanan.add(lanjut, BorderLayout.SOUTH);
        aturRingkasanResponsif(body, kanan);

        layar.add(body, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(UiTheme.CARD);
        bawah.setBorder(new EmptyBorder(12, 24, 12, 24));
        JButton tambah = UiTheme.ghostButton("Tambah menu");
        tambah.addActionListener(e -> tampil(KARTU_MENU, "Langkah 2 dari 5 · " + labelTipe()));
        JButton lanjut2 = UiTheme.primaryButton("Lanjut");
        lanjut2.addActionListener(e -> tampilBayar());
        bawah.add(tambah, BorderLayout.WEST);
        bawah.add(lanjut2, BorderLayout.EAST);
        layar.add(bawah, BorderLayout.SOUTH);
        return layar;
    }

    private void aturRingkasanResponsif(JPanel body, JPanel ringkasan) {
        Dimension ukuranLebar = ringkasan.getPreferredSize();
        body.add(ringkasan, BorderLayout.EAST);
        body.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                boolean sempit = body.getWidth() < 760;
                String posisi = sempit ? BorderLayout.SOUTH : BorderLayout.EAST;
                BorderLayout layout = (BorderLayout) body.getLayout();
                if (!posisi.equals(layout.getConstraints(ringkasan))) {
                    ringkasan.setPreferredSize(sempit ? null : ukuranLebar);
                    body.add(ringkasan, posisi);
                    body.revalidate();
                }
            }
        });
    }

    private JPanel barisRingkas(String label, JLabel nilai) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(UiTheme.label(label, 14, UiTheme.MUTED, false), BorderLayout.WEST);
        row.add(nilai, BorderLayout.EAST);
        return row;
    }

    private JPanel buildBayar() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.BG);
        layar.add(header("Langkah 4 dari 5 · Pembayaran"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(24, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(28, 48, 20, 48));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(UiTheme.label("Pilih metode pembayaran", 28, UiTheme.NAVY, true));
        kiri.add(Box.createVerticalStrut(18));

        JPanel metodeBar = new JPanel(new GridLayout(1, 3, 14, 0));
        metodeBar.setOpaque(false);
        metodeBar.add(kartuMetode("QRIS", "Scan kode QR di layar"));
        metodeBar.add(kartuMetode("KARTU", "Kartu debit / kredit"));
        metodeBar.add(kartuMetode("KASIR", "Bayar tunai di kasir"));
        metodeBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        kiri.add(metodeBar);
        kiri.add(Box.createVerticalStrut(24));

        JPanel nominalCard = UiTheme.card();
        nominalCard.setLayout(new BorderLayout(10, 8));
        nominalCard.add(UiTheme.label("Nominal bayar (kosongkan untuk uang pas)",
                14, UiTheme.MUTED, false), BorderLayout.NORTH);
        tfNominal.setFont(UiTheme.font(16));
        UiTheme.styleInput(tfNominal);
        nominalCard.add(tfNominal, BorderLayout.CENTER);
        JLabel metodeNow = UiTheme.label("Metode: QRIS", 13, UiTheme.ACCENT_TEXT, true);
        metodeNow.setName("metodeNow");
        nominalCard.add(metodeNow, BorderLayout.SOUTH);
        nominalCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        kiri.add(nominalCard);
        body.add(kiri, BorderLayout.CENTER);

        JPanel kanan = UiTheme.card();
        kanan.setPreferredSize(new Dimension(330, 0));
        kanan.setLayout(new BorderLayout());
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        bayarTotal.setMinimumSize(new Dimension(260, 46));
        bayarTotal.setPreferredSize(new Dimension(260, 46));
        bayarTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        bayarTotal.setHorizontalAlignment(SwingConstants.LEFT);
        info.add(UiTheme.label("Total tagihan", 16, UiTheme.MUTED, false));
        info.add(Box.createVerticalStrut(4));
        info.add(bayarTotal);
        info.add(Box.createVerticalStrut(12));
        info.add(bayarMetode);
        kanan.add(info, BorderLayout.NORTH);
        JButton bayar = UiTheme.primaryButton("Bayar sekarang");
        bayar.addActionListener(e -> bayar());
        kanan.add(bayar, BorderLayout.SOUTH);
        aturRingkasanResponsif(body, kanan);

        layar.add(body, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(UiTheme.CARD);
        bawah.setBorder(new EmptyBorder(12, 24, 12, 24));
        JButton kembali = UiTheme.ghostButton("Kembali");
        kembali.addActionListener(e -> tampilKeranjang());
        bawah.add(kembali, BorderLayout.WEST);
        layar.add(bawah, BorderLayout.SOUTH);
        return layar;
    }

    private JPanel kartuMetode(String nama, String ket) {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(nama.equals(metodeDipilih) ? UiTheme.PRIMARY_SOFT : UiTheme.CARD);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(nama.equals(metodeDipilih)
                        ? UiTheme.PRIMARY : UiTheme.BORDER, 2, true),
                new EmptyBorder(14, 16, 14, 16)));
        kartu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JComponent ikon = UiTheme.paymentMark(nama);
        ikon.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel judul = UiTheme.label(nama, 18, UiTheme.NAVY, true);
        JLabel sub = UiTheme.label(ket, 12, UiTheme.MUTED, false);
        kartu.add(ikon);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(sub);
        kartu.setName(nama);
        kartu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                metodeDipilih = nama;
                bayarMetode.setText(nama);
                perbaruiKartuMetode(kartu.getParent(), nama);
            }
        });
        return kartu;
    }

    private void perbaruiKartuMetode(Component parent, String nama) {
        if (!(parent instanceof JPanel panel)) {
            return;
        }
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel kartu) {
                boolean aktif = nama.equals(kartu.getName());
                kartu.setBackground(aktif ? UiTheme.PRIMARY_SOFT : UiTheme.CARD);
                kartu.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(aktif ? UiTheme.PRIMARY : UiTheme.BORDER,
                                2, true),
                        new EmptyBorder(14, 16, 14, 16)));
                for (Component anak : kartu.getComponents()) {
                    if (anak instanceof JLabel label
                            && kartu.getName().equals(label.getText())) {
                        label.setForeground(UiTheme.NAVY);
                    }
                }
            }
        }
        for (Component comp : this.getComponents()) {
            perbaruiLabelMetode(comp, nama);
        }
    }

    private void perbaruiLabelMetode(Component comp, String nama) {
        if (comp instanceof JLabel label && "metodeNow".equals(label.getName())) {
            label.setText("Metode: " + nama);
        }
        if (comp instanceof JPanel panel) {
            for (Component anak : panel.getComponents()) {
                perbaruiLabelMetode(anak, nama);
            }
        }
    }

    private JPanel buildSukses() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.setBackground(UiTheme.PRIMARY_SOFT);
        layar.add(header("Langkah 5 dari 5 · Selesai"), BorderLayout.NORTH);

        JPanel kartu = UiTheme.card();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(32, 40, 32, 40));

        JLabel judul = UiTheme.label("Pembayaran berhasil!", 38, UiTheme.NAVY, true);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel ket = UiTheme.label("Simpan nomor ini untuk mengambil pesananmu.",
                15, UiTheme.MUTED, false);
        ket.setAlignmentX(Component.CENTER_ALIGNMENT);
        suksesNomor.setAlignmentX(Component.CENTER_ALIGNMENT);
        suksesTotal.setAlignmentX(Component.CENTER_ALIGNMENT);
        suksesRinci.setAlignmentX(Component.CENTER_ALIGNMENT);
        suksesNomor.setPreferredSize(new Dimension(620, 90));
        suksesTotal.setPreferredSize(new Dimension(620, 28));
        suksesRinci.setPreferredSize(new Dimension(620, 24));
        suksesNomor.setMaximumSize(new Dimension(620, 90));
        suksesTotal.setMaximumSize(new Dimension(620, 28));
        suksesRinci.setMaximumSize(new Dimension(620, 24));
        suksesNomor.setHorizontalAlignment(SwingConstants.CENTER);
        suksesTotal.setHorizontalAlignment(SwingConstants.CENTER);
        suksesRinci.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel notif = new JPanel(new BorderLayout());
        notif.setBackground(UiTheme.WARNING_SOFT);
        notif.setBorder(new EmptyBorder(12, 16, 12, 16));
        notif.setMaximumSize(new Dimension(660, 60));
        notif.add(UiTheme.label("Pantau pesanan di web atau lihat nomor di layar antrean.",
                14, UiTheme.WARNING, true), BorderLayout.CENTER);

        JButton selesai = UiTheme.primaryButton("Selesai dan pesan lagi");
        selesai.setAlignmentX(Component.CENTER_ALIGNMENT);
        selesai.addActionListener(e -> {
            kosongkan();
            tampil(KARTU_WELCOME, "Langkah 1 dari 5");
        });

        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(ket);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(suksesNomor);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(suksesTotal);
        kartu.add(Box.createVerticalStrut(2));
        kartu.add(suksesRinci);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(notif);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(selesai);

        JPanel bungkus = new JPanel(new java.awt.GridBagLayout());
        bungkus.setOpaque(false);
        bungkus.setBorder(new EmptyBorder(20, 20, 20, 20));
        bungkus.add(kartu);
        layar.add(bungkus, BorderLayout.CENTER);
        return layar;
    }

    private JPanel header(String langkah) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiTheme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(14, 24, 14, 24)));
        JPanel brand = UiTheme.brandLockup("SELF-ORDER FOOD COURT", false);
        langkahLabel.setText(langkah);
        bar.add(brand, BorderLayout.WEST);
        bar.add(langkahLabel, BorderLayout.EAST);
        return bar;
    }

    private void muatRestoran() {
        try {
            daftarResto.clear();
            daftarResto.addAll(menuService.daftarRestoran());
            restoGrid.removeAll();
            for (Restoran resto : daftarResto) {
                restoGrid.add(kartuRestoWelcome(resto));
            }
            isiSidebar();
        } catch (SQLException ex) {
            error("Gagal memuat restoran: " + ex.getMessage());
        }
    }

    private JPanel kartuRestoWelcome(Restoran resto) {
        UiTheme.RoundedPanel kartu = new UiTheme.RoundedPanel(UiTheme.PRIMARY_SOFT, 22);
        kartu.setLayout(new GridBagLayout());
        kartu.setBorder(new EmptyBorder(6, 6, 6, 6));
        kartu.setPreferredSize(new Dimension(156, 108));
        kartu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        java.awt.image.BufferedImage logo = UiTheme.bacaGambar("resto/" + resto.getKodeResto() + ".jpg");
        if (logo != null) {
            double skala = Math.min(144.0 / logo.getWidth(), 96.0 / logo.getHeight());
            int lebar = Math.max(1, (int) Math.round(logo.getWidth() * skala));
            int tinggi = Math.max(1, (int) Math.round(logo.getHeight() * skala));
            JLabel gambar = new JLabel(new javax.swing.ImageIcon(
                    logo.getScaledInstance(lebar, tinggi, java.awt.Image.SCALE_SMOOTH)));
            kartu.add(gambar);
        } else {
            JPanel isiKartu = new JPanel();
            isiKartu.setOpaque(false);
            isiKartu.setLayout(new BoxLayout(isiKartu, BoxLayout.Y_AXIS));
            JLabel inisial = UiTheme.label(resto.getInisial(), 30, UiTheme.NAVY, true);
            inisial.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel nama = UiTheme.label(resto.getNama(), 13, UiTheme.NAVY, true);
            nama.setAlignmentX(Component.CENTER_ALIGNMENT);
            isiKartu.add(inisial);
            isiKartu.add(Box.createVerticalStrut(4));
            isiKartu.add(nama);
            kartu.add(isiKartu);
        }
        kartu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihResto(resto);
                tampil(KARTU_MENU, "Langkah 2 dari 5 · " + labelTipe());
            }
        });
        return kartu;
    }

    private void isiSidebar() {
        sidebarResto.removeAll();
        JLabel judul = UiTheme.label("Restoran", 12, UiTheme.MUTED, true);
        judul.setBorder(new EmptyBorder(4, 10, 10, 10));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarResto.add(judul);
        for (Restoran resto : daftarResto) {
            java.awt.image.BufferedImage logo = UiTheme.bacaGambar("resto/" + resto.getKodeResto() + ".jpg");
            JButton tombol = new JButton(logo != null ? resto.getNama()
                    : resto.getInisial() + "   " + resto.getNama());
            if (logo != null) {
                tombol.setIcon(new javax.swing.ImageIcon(
                        logo.getScaledInstance(30, 30, java.awt.Image.SCALE_SMOOTH)));
                tombol.setIconTextGap(8);
            }
            tombol.setHorizontalAlignment(SwingConstants.LEFT);
            tombol.setFont(UiTheme.bold(13));
            boolean aktif = restoDipilih != null
                    && restoDipilih.getKodeResto().equals(resto.getKodeResto());
            tombol.setForeground(UiTheme.TEXT);
            tombol.setBackground(aktif ? UiTheme.PRIMARY_SOFT : UiTheme.CARD);
            tombol.setOpaque(true);
            tombol.setBorder(new EmptyBorder(10, 14, 10, 14));
            tombol.setFocusPainted(false);
            tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
            tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
            tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tombol.addActionListener(e -> pilihResto(resto));
            sidebarResto.add(tombol);
            sidebarResto.add(Box.createVerticalStrut(4));
        }
        sidebarResto.add(Box.createVerticalGlue());
        sidebarResto.revalidate();
        sidebarResto.repaint();
    }

    private void pilihResto(Restoran resto) {
        if (resto == null && !daftarResto.isEmpty()) {
            resto = daftarResto.get(0);
        }
        if (resto == null) {
            return;
        }
        restoDipilih = resto;
        kategoriFilter = "Semua";
        try {
            menuAktif.clear();
            menuAktif.addAll(menuService.menuResto(resto.getKodeResto()));
        } catch (SQLException ex) {
            error("Gagal memuat menu: " + ex.getMessage());
            return;
        }
        menuTitle.setText(resto.getNama());
        menuSubtitle.setText("Buka " + resto.getJamBuka() + " · counter " + resto.getCounter());
        isiSidebar();
        isiChip();
        renderMenu();
    }

    private void isiChip() {
        chipBar.removeAll();
        Set<String> kategori = new LinkedHashSet<>();
        kategori.add("Semua");
        for (MenuItem item : menuAktif) {
            kategori.add(item.getKategori());
        }
        for (String k : kategori) {
            boolean aktif = k.equals(kategoriFilter);
            JButton chip = aktif ? UiTheme.primaryButton(k) : UiTheme.ghostButton(k);
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.addActionListener(e -> {
                kategoriFilter = k;
                isiChip();
                renderMenu();
            });
            chipBar.add(chip);
        }
        chipBar.revalidate();
        chipBar.repaint();
    }

    private void renderMenu() {
        menuGrid.removeAll();
        for (MenuItem item : menuAktif) {
            if (!"Semua".equals(kategoriFilter) && !item.getKategori().equals(kategoriFilter)) {
                continue;
            }
            menuGrid.add(kartuMenu(item));
        }
        if (menuGrid.getComponentCount() == 0) {
            JLabel kosong = UiTheme.label("Belum ada menu pada kategori ini.", 14,
                    UiTheme.MUTED, false);
            menuGrid.add(kosong);
        }
        menuGrid.revalidate();
        menuGrid.repaint();
        perbaruiKeranjang();
    }

    private JPanel kartuMenu(MenuItem item) {
        UiTheme.RoundedPanel kartu = new UiTheme.RoundedPanel(UiTheme.CARD, 16);
        kartu.setLayout(new BorderLayout(0, 8));
        kartu.setBorder(new EmptyBorder(14, 14, 12, 14));
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel kategori = UiTheme.label(item.getKategori(), 11, UiTheme.MUTED, true);
        JLabel nama = UiTheme.label("<html><div style='width:150px'>" + item.getNama()
                + "</div></html>", 14, UiTheme.TEXT, true);
        nama.setBorder(new EmptyBorder(4, 0, 0, 0));
        atas.add(kategori);
        atas.add(nama);
        kartu.add(atas, BorderLayout.NORTH);

        java.awt.image.BufferedImage foto = UiTheme.bacaGambar("menu/" + item.getId() + ".jpg");
        if (foto != null) {
            JLabel gambar = new JLabel(new javax.swing.ImageIcon(
                    foto.getScaledInstance(176, 112, java.awt.Image.SCALE_SMOOTH)));
            gambar.setHorizontalAlignment(SwingConstants.CENTER);
            kartu.add(gambar, BorderLayout.CENTER);
        }

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JLabel harga = UiTheme.label(UiTheme.rupiah(item.hitungHarga()), 15,
                UiTheme.ACCENT_TEXT, true);
        bawah.add(harga, BorderLayout.WEST);
        JLabel stok = UiTheme.label("stok " + item.getStok(), 11, UiTheme.MUTED, false);
        stok.setHorizontalAlignment(SwingConstants.RIGHT);
        bawah.add(stok, BorderLayout.NORTH);
        JButton tambah = UiTheme.softButton("+");
        tambah.setFont(UiTheme.bold(18));
        tambah.setForeground(UiTheme.ACCENT_TEXT);
        tambah.setBackground(UiTheme.PRIMARY_SOFT);
        tambah.setFocusPainted(false);
        tambah.setPreferredSize(new Dimension(56, 56));
        tambah.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tambah.setEnabled(item.getStok() > 0 && item.isTersedia());
        tambah.addActionListener(e -> tambahItem(item, 1));
        tambah.getAccessibleContext().setAccessibleName("Tambah " + item.getNama());
        JButton detail = UiTheme.ghostButton("Detail");
        detail.addActionListener(e -> tampilDetailMenu(item));
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        aksi.setOpaque(false);
        aksi.add(detail);
        aksi.add(tambah);
        bawah.add(aksi, BorderLayout.SOUTH);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    private void tampilDetailMenu(MenuItem item) {
        JPanel isiDetail = new JPanel(new BorderLayout(0, 12));
        java.awt.image.BufferedImage foto = UiTheme.bacaGambar("menu/" + item.getId() + ".jpg");
        if (foto != null) {
            isiDetail.add(new JLabel(new javax.swing.ImageIcon(
                    foto.getScaledInstance(320, 200, java.awt.Image.SCALE_SMOOTH))), BorderLayout.NORTH);
        }
        javax.swing.JTextArea deskripsi = new javax.swing.JTextArea(item.getDeskripsi(), 3, 28);
        deskripsi.setEditable(false);
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);
        deskripsi.setFont(UiTheme.font(15));
        deskripsi.setOpaque(false);
        isiDetail.add(deskripsi, BorderLayout.CENTER);
        isiDetail.add(UiTheme.label(UiTheme.rupiah(item.hitungHarga()) + "  ·  Stok " + item.getStok(),
                15, UiTheme.TEXT, true), BorderLayout.SOUTH);

        if (!item.isTersedia() || item.getStok() <= 0) {
            JOptionPane.showMessageDialog(this, isiDetail, item.getNama(), JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Object[] opsi = {"Tambah ke keranjang", "Tutup"};
        int pilihan = JOptionPane.showOptionDialog(this, isiDetail, item.getNama(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[0]);
        if (pilihan == 0) {
            tambahItem(item, 1);
        }
    }

    private void tambahItem(MenuItem item, int qty) {
        if (!item.isTersedia() || item.getStok() <= 0) {
            error("Menu " + item.getNama() + " sedang habis.");
            return;
        }
        ItemKeranjang ada = null;
        for (ItemKeranjang ik : keranjang) {
            if (ik.getItem().getId() == item.getId()) {
                ada = ik;
                break;
            }
        }
        int totalQty = (ada == null ? 0 : ada.getJumlah()) + qty;
        if (totalQty > item.getStok()) {
            error("Stok tidak cukup (sisa " + item.getStok() + ").");
            return;
        }
        if (ada != null) {
            ada.ubahJumlah(totalQty);
        } else {
            keranjang.add(new ItemKeranjang(item, qty, null));
        }
        perbaruiKeranjang();
    }

    private void ubahJumlah(ItemKeranjang item, int delta) {
        int baru = item.getJumlah() + delta;
        if (baru <= 0) {
            keranjang.remove(item);
        } else if (baru > item.getItem().getStok()) {
            error("Stok tidak cukup.");
            return;
        } else {
            item.ubahJumlah(baru);
        }
        perbaruiKeranjang();
    }

    private void perbaruiKeranjang() {
        BigDecimal[] ring = orderService.ringkasan(keranjang);
        cartTotal.setText(UiTheme.rupiah(ring[2]));
        keranjangTotal.setText(UiTheme.rupiah(ring[2]));
        keranjangSubtotal.setText(UiTheme.rupiah(ring[0]));
        keranjangPajak.setText(UiTheme.rupiah(ring[1]));
        int jumlah = 0;
        for (ItemKeranjang ik : keranjang) {
            jumlah += ik.getJumlah();
        }
        cartJumlah.setText(jumlah + " item · " + restoUnik() + " restoran");

        cartRingkas.removeAll();
        Map<String, List<ItemKeranjang>> perResto = kelompokResto();
        for (Map.Entry<String, List<ItemKeranjang>> entry : perResto.entrySet()) {
            JLabel namaResto = UiTheme.label(entry.getKey(), 12, UiTheme.ACCENT_TEXT, true);
            namaResto.setBorder(new EmptyBorder(8, 0, 2, 0));
            namaResto.setForeground(UiTheme.PRIMARY);
            cartRingkas.add(namaResto);
            for (ItemKeranjang ik : entry.getValue()) {
                cartRingkas.add(barisCartRingkas(ik));
            }
        }
        cartRingkas.revalidate();
        cartRingkas.repaint();

        renderKeranjangPenuh();
    }

    private JPanel barisCartRingkas(ItemKeranjang ik) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(3, 0, 3, 0));
        row.add(UiTheme.label(ik.getJumlah() + "x " + ik.getItem().getNama(), 12,
                Color.WHITE, false), BorderLayout.WEST);
        row.add(UiTheme.label(UiTheme.rupiah(ik.getSubtotal()), 12,
                Color.WHITE, true), BorderLayout.EAST);
        return row;
    }

    private void renderKeranjangPenuh() {
        if (cartDaftar == null) {
            return;
        }
        cartDaftar.removeAll();
        Map<String, List<ItemKeranjang>> perResto = kelompokResto();
        for (Map.Entry<String, List<ItemKeranjang>> entry : perResto.entrySet()) {
            JLabel judul = UiTheme.label(entry.getKey(), 16, UiTheme.ACCENT_TEXT, true);
            judul.setBorder(new EmptyBorder(8, 0, 6, 0));
            judul.setAlignmentX(Component.LEFT_ALIGNMENT);
            cartDaftar.add(judul);
            for (ItemKeranjang ik : entry.getValue()) {
                cartDaftar.add(kartuKeranjang(ik));
                cartDaftar.add(Box.createVerticalStrut(8));
            }
        }
        if (keranjang.isEmpty()) {
            JLabel kosong = UiTheme.label("Keranjang masih kosong.", 14, UiTheme.MUTED, false);
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            cartDaftar.add(kosong);
        }
        cartDaftar.revalidate();
        cartDaftar.repaint();
    }

    private JPanel kartuKeranjang(ItemKeranjang ik) {
        JPanel kartu = UiTheme.card();
        kartu.setLayout(new BorderLayout(10, 0));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(UiTheme.label(ik.getItem().getNama(), 16, UiTheme.TEXT, true));
        info.add(UiTheme.label(UiTheme.rupiah(ik.getItem().hitungHarga()) + " / item",
                12, UiTheme.MUTED, false));
        kartu.add(info, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        aksi.setOpaque(false);
        JButton minus = UiTheme.ghostButton("−");
        minus.setPreferredSize(new Dimension(38, 34));
        minus.addActionListener(e -> ubahJumlah(ik, -1));
        JLabel qty = UiTheme.label(String.valueOf(ik.getJumlah()), 15, UiTheme.TEXT, true);
        JButton plus = UiTheme.softButton("+");
        plus.setPreferredSize(new Dimension(38, 34));
        plus.addActionListener(e -> ubahJumlah(ik, 1));
        JLabel subtotal = UiTheme.label(UiTheme.rupiah(ik.getSubtotal()), 15,
                UiTheme.NAVY, true);
        JButton hapus = UiTheme.dangerButton("Hapus");
        hapus.setPreferredSize(new Dimension(72, 32));
        hapus.addActionListener(e -> {
            keranjang.remove(ik);
            perbaruiKeranjang();
        });
        aksi.add(minus);
        aksi.add(qty);
        aksi.add(plus);
        aksi.add(Box.createHorizontalStrut(10));
        aksi.add(subtotal);
        aksi.add(Box.createHorizontalStrut(10));
        aksi.add(hapus);
        kartu.add(aksi, BorderLayout.EAST);
        return kartu;
    }

    private Map<String, List<ItemKeranjang>> kelompokResto() {
        Map<String, List<ItemKeranjang>> hasil = new LinkedHashMap<>();
        for (ItemKeranjang ik : keranjang) {
            String kode = ik.getItem().getKodeResto();
            String nama = kode;
            for (Restoran r : daftarResto) {
                if (r.getKodeResto().equals(kode)) {
                    nama = r.getNama();
                    break;
                }
            }
            hasil.computeIfAbsent(nama, k -> new ArrayList<>()).add(ik);
        }
        return hasil;
    }

    private int restoUnik() {
        Set<String> set = new LinkedHashSet<>();
        for (ItemKeranjang ik : keranjang) {
            set.add(ik.getItem().getKodeResto());
        }
        return set.size();
    }

    private void tampilKeranjang() {
        if (keranjang.isEmpty()) {
            error("Keranjang masih kosong. Pilih menu terlebih dahulu.");
            return;
        }
        perbaruiKeranjang();
        tampil(KARTU_KERANJANG, "Langkah 3 dari 5 · Periksa pesanan");
    }

    private void tampilBayar() {
        if (keranjang.isEmpty()) {
            error("Keranjang masih kosong.");
            return;
        }
        BigDecimal total = orderService.ringkasan(keranjang)[2];
        bayarTotal.setText(UiTheme.rupiah(total));
        bayarMetode.setText(metodeDipilih);
        tampil(KARTU_BAYAR, "Langkah 4 dari 5 · Pembayaran");
    }

    private void bayar() {
        if (keranjang.isEmpty()) {
            error("Keranjang masih kosong.");
            return;
        }
        try {
            MetodePembayaran metode = switch (metodeDipilih) {
                case "KARTU" -> new PembayaranKartu();
                case "KASIR" -> new PembayaranKasir();
                default -> new PembayaranQRIS();
            };
            BigDecimal total = orderService.ringkasan(keranjang)[2];
            String teks = tfNominal.getText() == null ? "" : tfNominal.getText().trim();
            BigDecimal nominal = teks.isEmpty() ? total : new BigDecimal(teks.replace(".", "")
                    .replace(",", "."));
            GrupPesanan grup = orderService.checkout(keranjang, metode, nominal, null,
                    tipePesanan, SumberPesanan.KIOSK, String.format("KIOSK-%02d", nomorKios));
            suksesNomor.setText(grup.getNomorAntrean());
            suksesTotal.setText("Total dibayar " + UiTheme.rupiah(grup.hitungTotal()));
            suksesRinci.setText(grup.getDaftarPesanan().size()
                    + " pesanan dari " + restoUnik() + " restoran · " + labelTipe());
            tfNominal.setText("");
            tampil(KARTU_SUKSES, "Langkah 5 dari 5 · Selesai");
            muatRestoran();
        } catch (NumberFormatException ex) {
            error("Nominal harus berupa angka.");
        } catch (InputTidakValidException | StokHabisException | PembayaranKurangException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Kesalahan database: " + ex.getMessage());
        }
    }

    private void kosongkan() {
        keranjang.clear();
        tfNominal.setText("");
        perbaruiKeranjang();
    }

    private void bisaPenuh(JButton tombol) {
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
    }

    private String labelTipe() {
        return tipePesanan == TipePesanan.MAKAN_DI_SINI ? "Makan di sini" : "Bawa pulang";
    }

    private boolean konfirmasi(String pesan) {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            return true;
        }
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void info(String pesan) {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.out.println("[INFO] " + pesan);
            return;
        }
        JOptionPane.showMessageDialog(this, pesan, "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String pesan) {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println("[ERROR] " + pesan);
            return;
        }
        JOptionPane.showMessageDialog(this, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }
}
