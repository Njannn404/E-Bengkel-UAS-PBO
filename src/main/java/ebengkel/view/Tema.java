package ebengkel.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.sql.SQLException;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// [OOP: Reusability & Maintainability] Gaya GUI terpusat, tampilan semua form diubah dari satu class.
/** Warna dan gaya bersama agar semua form mengikuti mockup antarmuka (biru tua, kartu putih, tombol membulat). */
final class Tema {
    static final Color NAVY = new Color(0x0D2B5E);
    static final Color BIRU = new Color(0x1F5FBF);
    static final Color MERAH = new Color(0xD9423A);
    static final Color ABU = new Color(0x6B7A90);
    static final Color ABU_MUDA = new Color(0xE6ECF5);
    static final Color LATAR = new Color(0xF3F6FB);
    private static final Color GARIS = new Color(0xD5DDE9);

    // [OOP: Access Modifier] Class utilitas, tidak perlu dibuat objectnya.
    private Tema() {
    }

    /** Dipanggil sekali di App sebelum form dibuat: font dan border kolom teks berlaku untuk semua form. */
    static void pasang() {
        for (Object k : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(k) instanceof FontUIResource) {
                UIManager.put(k, new FontUIResource("Segoe UI", Font.PLAIN, 13));
            }
        }
        for (String k : new String[] {"TextField.border", "PasswordField.border", "FormattedTextField.border"}) {
            UIManager.put(k, BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS),
                    new EmptyBorder(5, 8, 5, 8)));
        }
    }

    static JButton utama(String teks) {
        return new Tombol(teks, BIRU, Color.WHITE);
    }

    static JButton bahaya(String teks) {
        return new Tombol(teks, MERAH, Color.WHITE);
    }

    static JButton biasa(String teks) {
        return new Tombol(teks, ABU_MUDA, NAVY);
    }

    // [OOP: Inheritance] Mewarisi JButton lalu hanya mengubah cara menggambar. Nested class private.
    /** Tombol datar dengan sudut membulat dan efek tekan. */
    private static final class Tombol extends JButton {
        private final Color latar;

        Tombol(String teks, Color latar, Color huruf) {
            super(teks);
            this.latar = latar;
            setForeground(huruf);
            setFont(getFont().deriveFont(Font.BOLD));
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 18, 8, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? latar.darker() : getModel().isRollover() ? latar.brighter() : latar);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // [OOP: Inheritance & Encapsulation] Tombol menu dengan status aktif yang diatur lewat setAktif().
    /** Item menu samping: biru terang saat aktif, sedikit terang saat disorot. */
    static final class Nav extends JButton {
        private boolean aktif;

        Nav(String teks) {
            super(teks);
            setForeground(Color.WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 18, 11, 18));
        }

        void setAktif(boolean a) {
            aktif = a;
            setFont(getFont().deriveFont(a ? Font.BOLD : Font.PLAIN));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (aktif || getModel().isRollover()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(aktif ? BIRU : new Color(255, 255, 255, 28));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** Kartu putih berbingkai tipis: pembungkus untuk form dan tabel. */
    static void kartu(JPanel p, int atas, int kiri, int bawah, int kanan) {
        p.setOpaque(true);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS),
                new EmptyBorder(atas, kiri, bawah, kanan)));
    }

    // [OOP: Exception Handling terpusat | Debugging] Galat validasi dan database ditangkap di sini.
    // catch paling spesifik ditulis sebelum SQLException umum.
    /** Jalankan aksi form; kesalahan input dan database ditampilkan sebagai dialog ramah, bukan stack trace. */
    static void jalankan(Component induk, Aksi a) {
        try {
            a.jalankan();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(induk, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(induk, "Data masih dipakai transaksi servis atau melanggar aturan database.",
                    "Tidak dapat diproses", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(induk, ex.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }

    static JScrollPane gulir(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Satu baris form: label bold di kiri, komponen isian di kanan. */
    static void baris(JPanel form, GridBagConstraints g, int y, String teks, Component isi) {
        g.gridx = 0;
        g.gridy = y;
        g.weightx = 0;
        form.add(label(teks), g);
        g.gridx = 1;
        g.weightx = 1;
        form.add(isi, g);
    }

    static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        l.setForeground(NAVY);
        return l;
    }

    static JLabel teksAbu(String teks, float ukuran) {
        JLabel l = new JLabel(teks);
        l.setForeground(ABU);
        l.setFont(l.getFont().deriveFont(Font.PLAIN, ukuran));
        return l;
    }

    static void tabel(JTable t) {
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(0xE3ECF9));
        h.setForeground(NAVY);
        h.setFont(h.getFont().deriveFont(Font.BOLD));
        h.setReorderingAllowed(false);
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xE8EDF5));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(0xCFE0FA));
        t.setSelectionForeground(Color.BLACK);
        // Baris selang-seling agar mudah dibaca
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean fok, int r,
                    int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                boolean[] kanan = (boolean[]) tb.getClientProperty("rataKanan"); // diisi form laporan
                l.setHorizontalAlignment(kanan != null && c < kanan.length && kanan[c] ? SwingConstants.RIGHT
                        : SwingConstants.LEFT);
                if (!sel) {
                    l.setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF7FAFE));
                }
                return l;
            }
        });
    }

    // [OOP: Anonymous Class & Overriding] Subclass JTextField sekali pakai untuk teks petunjuk.
    /** Kolom teks dengan petunjuk abu-abu saat kosong (Swing tidak punya placeholder bawaan). */
    static JTextField kolomHint(int lebar, String hint) {
        return new JTextField(lebar) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0x9AA7B8));
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    g2.drawString(hint, in.left, (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 2);
                    g2.dispose();
                }
            }
        };
    }

    /** Logo roda gigi, digambar dengan Java2D (tanpa file gambar). */
    static JComponent logo(int d, Color warna) {
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warna);
                double m = getWidth() / 2.0;
                for (int i = 0; i < 8; i++) {
                    AffineTransform at = g2.getTransform();
                    g2.rotate(Math.PI / 4 * i, m, m);
                    g2.fillRoundRect((int) (m - d * 0.075), (int) (m - d * 0.48), (int) (d * 0.15), (int) (d * 0.22), 4, 4);
                    g2.setTransform(at);
                }
                double r = d * 0.34;
                g2.setStroke(new BasicStroke((float) (d * 0.13)));
                g2.drawOval((int) (m - r), (int) (m - r), (int) (2 * r), (int) (2 * r));
                double t = d * 0.09;
                g2.fillOval((int) (m - t), (int) (m - t), (int) (2 * t), (int) (2 * t));
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(d, d));
        return c;
    }

    /** Lingkaran berisi huruf awal nama petugas. */
    static JComponent avatar(String nama, int d) {
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(BIRU);
                g2.fillOval(0, 0, d - 1, d - 1);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont().deriveFont(Font.BOLD, d * 0.45f));
                String s = nama == null || nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase();
                int w = g2.getFontMetrics().stringWidth(s);
                g2.drawString(s, (d - w) / 2, (d + g2.getFontMetrics().getAscent()) / 2 - 2);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(d, d));
        return c;
    }
}
