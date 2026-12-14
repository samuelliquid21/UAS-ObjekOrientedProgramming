package com.mallfood.view.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;

/**
 * Token desain bersama untuk seluruh tampilan desktop.
 * Warna & tipografi mengikuti docs/ui-design.md dan aset Figma.
 */
public final class UiTheme {
    public static final Color NAVY = new Color(0x12, 0x30, 0x6B);
    public static final Color NAVY_DARK = new Color(0x0B, 0x1E, 0x45);
    public static final Color PRIMARY = new Color(0x1F, 0x5F, 0xD0);
    public static final Color PRIMARY_SOFT = new Color(0xE8, 0xF0, 0xFE);
    public static final Color SUCCESS = new Color(0x1B, 0x7F, 0x4B);
    public static final Color SUCCESS_SOFT = new Color(0xE6, 0xF4, 0xEC);
    public static final Color WARNING = new Color(0xB8, 0x77, 0x0E);
    public static final Color WARNING_SOFT = new Color(0xFD, 0xF1, 0xD8);
    public static final Color DANGER = new Color(0xC0, 0x27, 0x1F);
    public static final Color DANGER_SOFT = new Color(0xFB, 0xE7, 0xE6);
    public static final Color BG = new Color(0xF4, 0xF6, 0xFA);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x14, 0x1B, 0x2D);
    public static final Color MUTED = new Color(0x60, 0x6B, 0x80);
    public static final Color BORDER = new Color(0xDD, 0xE3, 0xEC);

    private static final String FAMILY = pilihFont();

    private UiTheme() {
    }

    private static String pilihFont() {
        String[] kandidat = {"Inter", "Segoe UI", "SansSerif"};
        String[] tersedia = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String kandidatNama : kandidat) {
            for (String ada : tersedia) {
                if (ada.equalsIgnoreCase(kandidatNama)) {
                    return ada;
                }
            }
        }
        return "SansSerif";
    }

    public static Font font(float size) {
        return new Font(FAMILY, Font.PLAIN, Math.round(size));
    }

    public static Font bold(float size) {
        return new Font(FAMILY, Font.BOLD, Math.round(size));
    }

    public static JLabel label(String text, float size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(bold ? bold(size) : font(size));
        label.setForeground(color);
        return label;
    }

    public static JButton primaryButton(String text) {
        RoundedButton button = new RoundedButton(text, PRIMARY, Color.WHITE, 12);
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 28, 44));
        return button;
    }

    public static JButton navyButton(String text) {
        RoundedButton button = new RoundedButton(text, NAVY, Color.WHITE, 12);
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 28, 44));
        return button;
    }

    public static JButton softButton(String text) {
        RoundedButton button = new RoundedButton(text, PRIMARY_SOFT, PRIMARY, 12);
        button.setBorder(BorderFactory.createLineBorder(PRIMARY, 1, true));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 24, 40));
        return button;
    }

    public static JButton ghostButton(String text) {
        RoundedButton button = new RoundedButton(text, CARD, MUTED, 12);
        button.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 24, 40));
        return button;
    }

    public static JButton dangerButton(String text) {
        RoundedButton button = new RoundedButton(text, DANGER_SOFT, DANGER, 12);
        button.setBorder(BorderFactory.createLineBorder(DANGER, 1, true));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 24, 40));
        return button;
    }

    public static void styleInput(JComponent field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        field.setBackground(CARD);
        field.setFont(font(14));
    }

    public static RoundedPanel card() {
        RoundedPanel panel = new RoundedPanel(CARD, 16);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        return panel;
    }

    public static JTextField textField(String placeholder) {
        JTextField field = new PlaceholderField(placeholder);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        styleInput(field);
        return field;
    }

    private static class PlaceholderField extends JTextField {
        private final String placeholder;

        PlaceholderField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(MUTED);
                g2.setFont(font(13));
                java.awt.FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, getInsets().left + 2, y);
                g2.dispose();
            }
        }
    }

    public static JScrollPane scroll(JComponent view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.getVerticalScrollBar().setUnitIncrement(18);
        return pane;
    }

    public static JPanel statCard(String judul, String nilai, String catatan, Color aksen) {
        RoundedPanel card = new RoundedPanel(CARD, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel title = label(judul, 12, MUTED, false);
        JLabel value = label(nilai, 27, TEXT, true);
        JLabel note = label(catatan, 11, aksen, true);
        title.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        value.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        note.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(7));
        card.add(value);
        card.add(Box.createVerticalStrut(4));
        card.add(note);
        return card;
    }

    public static JLabel pill(String text, Color fg, Color bg) {
        return new Pill(text, fg, bg);
    }

    /** Logo MallFood tanpa file gambar: monogram pada badge membulat. */
    public static JComponent logoMark(int size, boolean onDark) {
        return new LogoMark(size, onDark);
    }

    /** Lockup logo + nama brand, dipakai di header/sidebar/login. */
    public static JPanel brandLockup(String subtitle, boolean onDark) {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.X_AXIS));
        JComponent mark = new LogoMark(34, onDark);
        mark.setAlignmentY(JComponent.CENTER_ALIGNMENT);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel nama = label("MallFood", 17, onDark ? Color.WHITE : NAVY, true);
        JLabel sub = label(subtitle, 9,
                onDark ? new Color(0xB9, 0xC8, 0xE2) : MUTED, true);
        nama.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        sub.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        teks.add(nama);
        teks.add(sub);
        teks.setAlignmentY(JComponent.CENTER_ALIGNMENT);
        wrap.add(mark);
        wrap.add(Box.createHorizontalStrut(10));
        wrap.add(teks);
        wrap.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return wrap;
    }

    /** Ikon metode pembayaran digambar vektor (tanpa emoji/file gambar). */
    public static JComponent paymentMark(String metode) {
        return new PaymentMark(metode);
    }

    public static Color statusColor(String status) {
        return switch (status) {
            case "BARU", "MENUNGGU_BAYAR" -> WARNING;
            case "DIPROSES" -> PRIMARY;
            case "SIAP", "LUNAS" -> SUCCESS;
            case "DIAMBIL" -> MUTED;
            case "DIBATALKAN", "GAGAL" -> DANGER;
            default -> MUTED;
        };
    }

    public static Color statusSoft(String status) {
        return switch (status) {
            case "BARU", "MENUNGGU_BAYAR" -> WARNING_SOFT;
            case "DIPROSES" -> PRIMARY_SOFT;
            case "SIAP", "LUNAS" -> SUCCESS_SOFT;
            case "DIBATALKAN", "GAGAL" -> DANGER_SOFT;
            default -> new Color(0xEE, 0xF1, 0xF5);
        };
    }

    public static String rupiah(java.math.BigDecimal nilai) {
        return "Rp" + String.format("%,.0f", nilai);
    }

    private static class LogoMark extends JComponent {
        private final int size;
        private final boolean onDark;

        LogoMark(int size, boolean onDark) {
            this.size = size;
            this.onDark = onDark;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int pad = 1;
            g2.setColor(onDark ? Color.WHITE : NAVY);
            g2.fillRoundRect(pad, pad, size - 2 * pad, size - 2 * pad,
                    size / 3, size / 3);
            g2.setColor(onDark ? NAVY : Color.WHITE);
            g2.setFont(bold(size * 0.54f));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            String m = "M";
            int x = (size - fm.stringWidth(m)) / 2;
            int y = (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(m, x, y);
            g2.setColor(PRIMARY);
            g2.fillOval(size - size / 3, size - size / 3, size / 7, size / 7);
            g2.dispose();
        }
    }

    private static class PaymentMark extends JComponent {
        private final String metode;

        PaymentMark(String metode) {
            this.metode = metode;
            setPreferredSize(new Dimension(46, 30));
            setMinimumSize(new Dimension(46, 30));
            setMaximumSize(new Dimension(46, 30));
            setOpaque(false);
            setAlignmentX(JComponent.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(PRIMARY_SOFT);
            g2.fillRoundRect(0, 0, w, h, 8, 8);
            g2.setStroke(new BasicStroke(1.4f));
            g2.setColor(PRIMARY);
            switch (metode) {
                case "KARTU" -> {
                    g2.fillRoundRect(7, 8, w - 14, h - 16, 4, 4);
                    g2.setColor(PRIMARY_SOFT);
                    g2.fillRect(7, 12, w - 14, 4);
                    g2.setColor(NAVY);
                    g2.fillRoundRect(w - 20, 19, 8, 5, 2, 2);
                }
                case "KASIR" -> {
                    g2.drawRoundRect(7, 8, w - 14, h - 16, 4, 4);
                    g2.drawOval(w / 2 - 4, h / 2 - 4, 8, 8);
                    g2.drawLine(12, h / 2, w / 2 - 6, h / 2);
                    g2.drawLine(w / 2 + 6, h / 2, w - 12, h / 2);
                }
                default -> {
                    int s = 7;
                    int[] xs = {8, w - 15, 8};
                    int[] ys = {7, 7, h - 14};
                    for (int i = 0; i < 3; i++) {
                        g2.drawRect(xs[i], ys[i], s, s);
                        g2.fillRect(xs[i] + 2, ys[i] + 2, s - 4, s - 4);
                    }
                    g2.fillRect(w / 2 + 2, h / 2 - 2, 3, 3);
                    g2.fillRect(w / 2 + 8, h / 2 + 3, 3, 3);
                    g2.fillRect(w / 2 + 2, h / 2 + 8, 3, 3);
                }
            }
            g2.dispose();
        }
    }

    /** Panel dengan sudut membulat dan latar solid. */
    public static class RoundedPanel extends JPanel {
        private Color fill;
        private final int arc;

        public RoundedPanel(Color fill, int arc) {
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }

        public void setFill(Color fill) {
            this.fill = fill;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Tombol rounded dengan efek hover sederhana. */
    public static class RoundedButton extends JButton {
        private final Color base;
        private final Color hover;
        private final int arc;

        public RoundedButton(String text, Color bg, Color fg, int arc) {
            super(text);
            this.base = bg;
            this.hover = campur(bg, Color.WHITE, 0.12);
            this.arc = arc;
            setForeground(fg);
            setBackground(base);
            setFont(bold(14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(hover);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(base);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Label kecil berbentuk pil untuk status. */
    public static class Pill extends JLabel {
        private final Color bg;

        public Pill(String text, Color fg, Color bg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(bold(12));
            setBorder(new EmptyBorder(4, 10, 4, 10));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Tombol navigasi sidebar gelap. */
    public static class NavButton extends JButton {
        private boolean aktif;

        public NavButton(String text) {
            super(text);
            setHorizontalAlignment(LEFT);
            setFont(bold(14));
            setForeground(new Color(0xCF, 0xD8, 0xE8));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(12, 18, 12, 18));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            setForeground(aktif ? Color.WHITE : new Color(0xCF, 0xD8, 0xE8));
            repaint();
        }

        public boolean isAktif() {
            return aktif;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (aktif) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** Kartu statistik dashboard. */
    public static class StatCard extends RoundedPanel {
        public StatCard(String judul, String nilai, Color aksen) {
            super(CARD, 16);
            setLayout(new java.awt.BorderLayout(0, 6));
            setBorder(new EmptyBorder(16, 18, 16, 18));
            JLabel label = label(judul, 13, MUTED, false);
            JLabel value = label(nilai, 26, aksen, true);
            add(label, java.awt.BorderLayout.NORTH);
            add(value, java.awt.BorderLayout.CENTER);
        }
    }

    /** Grafik batang sederhana tanpa library tambahan. */
    public static class BarChart extends JComponent {
        private final Map<String, Integer> data;
        private final Color warna;

        public BarChart(Map<String, Integer> data, Color warna) {
            this.data = data;
            this.warna = warna;
            setOpaque(false);
            setPreferredSize(new Dimension(420, 210));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int kiri = 10;
            int kanan = 10;
            int atas = 12;
            int bawah = 34;
            int areaH = Math.max(20, h - atas - bawah);
            int areaW = Math.max(20, w - kiri - kanan);
            int n = Math.max(1, data.size());
            int max = data.values().stream().max(Integer::compareTo).orElse(1);
            int slot = areaW / n;
            int barW = Math.max(12, Math.min(44, slot - 16));

            g2.setColor(new Color(0xEC, 0xEF, 0xF4));
            g2.setStroke(new BasicStroke(1f));
            for (int i = 0; i <= 3; i++) {
                int y = atas + areaH * i / 3;
                g2.drawLine(kiri, y, w - kanan, y);
            }

            int i = 0;
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int nilai = entry.getValue();
                int tinggi = Math.max(6, (int) Math.round(areaH * (nilai / (double) max)));
                int x = kiri + i * slot + (slot - barW) / 2;
                int y = atas + areaH - tinggi;
                g2.setColor(warna);
                g2.fillRoundRect(x, y, barW, tinggi, 8, 8);
                g2.setColor(TEXT);
                g2.setFont(bold(11));
                String angka = String.valueOf(nilai);
                int tw = g2.getFontMetrics().stringWidth(angka);
                g2.drawString(angka, x + (barW - tw) / 2, y - 6);
                g2.setColor(MUTED);
                g2.setFont(font(10));
                String label = entry.getKey();
                if (label.length() > 11) {
                    label = label.substring(0, 10) + "…";
                }
                int lw = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, x + (barW - lw) / 2, h - 12);
                i++;
            }
            g2.dispose();
        }
    }

    /** Garis pemisah tipis. */
    public static JComponent divider() {
        JPanel line = new JPanel();
        line.setBackground(BORDER);
        line.setPreferredSize(new Dimension(1, 1));
        return line;
    }

    public static JPanel garisHorizontal() {
        JPanel line = new JPanel();
        line.setBackground(BORDER);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return line;
    }

    public static void gambarGaris(Graphics2D g2, int width) {
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(BORDER);
        g2.drawLine(0, 0, width, 0);
    }

    private static Color campur(Color a, Color b, double rasio) {
        int r = (int) Math.round(a.getRed() * (1 - rasio) + b.getRed() * rasio);
        int g = (int) Math.round(a.getGreen() * (1 - rasio) + b.getGreen() * rasio);
        int bl = (int) Math.round(a.getBlue() * (1 - rasio) + b.getBlue() * rasio);
        return new Color(r, g, bl);
    }
}
