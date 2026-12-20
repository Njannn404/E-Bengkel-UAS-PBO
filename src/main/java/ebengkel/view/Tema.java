package ebengkel.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

/** Warna dan gaya bersama agar semua form mengikuti sketsa antarmuka (3.6). */
final class Tema {
    static final Color BIRU = new Color(0x1F4E79);
    static final Color MERAH = new Color(0xC0392B);
    static final Color ABU = new Color(0x787878);
    static final Color ABU_MUDA = new Color(0xF0F0F0);
    private static final Color GARIS = new Color(0x999999);

    private Tema() {
    }

    static JButton utama(String teks) {
        return tombol(teks, BIRU, Color.WHITE);
    }

    static JButton bahaya(String teks) {
        return tombol(teks, MERAH, Color.WHITE);
    }

    static JButton biasa(String teks) {
        return tombol(teks, ABU_MUDA, Color.BLACK);
    }

    private static JButton tombol(String teks, Color latar, Color huruf) {
        JButton b = new JButton(teks);
        b.setBackground(latar); // warna non-default membuat Metal menggambar datar, bukan gradasi
        b.setForeground(huruf);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS),
                new EmptyBorder(6, 16, 6, 16)));
        return b;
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
        h.setBackground(BIRU);
        h.setForeground(Color.WHITE);
        h.setFont(h.getFont().deriveFont(Font.BOLD));
        h.setReorderingAllowed(false);
        t.setRowHeight(24);
        t.setGridColor(GARIS);
        t.setShowGrid(true);
    }

    /** Kolom teks dengan petunjuk abu-abu saat kosong (Swing tidak punya placeholder bawaan). */
    static JTextField kolomHint(int lebar, String hint) {
        return new JTextField(lebar) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(ABU);
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    g2.drawString(hint, in.left + 2, (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 2);
                    g2.dispose();
                }
            }
        };
    }
}
