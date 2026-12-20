package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import ebengkel.model.Petugas;

/** Menu utama (sketsa 2). Menu Item, Transaksi, dan Laporan menyusul di Hari 3-5. */
public class FormMenu extends JFrame {

    public FormMenu(Petugas petugas) {
        super("E-Bengkel - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel isi = new JPanel(new BorderLayout(20, 16));
        isi.setBackground(Color.WHITE);
        isi.setBorder(new EmptyBorder(18, 24, 24, 24));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JLabel judul = new JLabel("E-BENGKEL");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 14f));
        atas.add(judul, BorderLayout.WEST);
        atas.add(Tema.teksAbu("Petugas: " + petugas.getNama(), 11f), BorderLayout.EAST);
        isi.add(atas, BorderLayout.NORTH);

        JPanel kiri = new JPanel(new GridLayout(0, 1, 0, 14));
        kiri.setOpaque(false);
        kiri.setPreferredSize(new Dimension(230, 0));
        JButton btnPelanggan = Tema.biasa("Data Pelanggan");
        btnPelanggan.addActionListener(e -> new FormPelanggan().setVisible(true));
        kiri.add(btnPelanggan);
        JButton btnItem = Tema.biasa("Data Item Servis");
        btnItem.addActionListener(e -> new FormItem().setVisible(true));
        kiri.add(btnItem);
        kiri.add(belumTersedia("Transaksi Servis", "Hari 4"));
        kiri.add(belumTersedia("Laporan", "Hari 5"));
        JButton btnLogout = Tema.bahaya("Logout");
        btnLogout.addActionListener(e -> {
            new FormLogin().setVisible(true);
            dispose();
        });
        kiri.add(btnLogout);
        isi.add(kiri, BorderLayout.WEST);

        JPanel sambutan = new JPanel(new GridBagLayout());
        sambutan.setBackground(new Color(0xF8F8F8));
        sambutan.setBorder(BorderFactory.createLineBorder(new Color(0x999999)));
        JPanel teks = new JPanel(new GridLayout(0, 1, 0, 6));
        teks.setOpaque(false);
        JLabel selamat = new JLabel("Selamat datang", JLabel.CENTER);
        selamat.setFont(selamat.getFont().deriveFont(Font.BOLD, 17f));
        selamat.setForeground(Tema.BIRU);
        teks.add(selamat);
        JLabel petunjuk = Tema.teksAbu("Pilih menu di sebelah kiri", 12f);
        petunjuk.setHorizontalAlignment(JLabel.CENTER);
        teks.add(petunjuk);
        sambutan.add(teks);
        isi.add(sambutan, BorderLayout.CENTER);

        setContentPane(isi);
        setSize(680, 400);
        setLocationRelativeTo(null);
    }

    private JButton belumTersedia(String teks, String hari) {
        JButton b = Tema.biasa(teks);
        b.addActionListener(e -> JOptionPane.showMessageDialog(this, "Fitur ini dikerjakan di " + hari + ".",
                teks, JOptionPane.INFORMATION_MESSAGE));
        return b;
    }
}
