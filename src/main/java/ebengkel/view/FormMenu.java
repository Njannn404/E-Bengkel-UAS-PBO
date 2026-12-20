package ebengkel.view;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import ebengkel.model.Petugas;

/** Menu utama. Menu Item, Transaksi, dan Laporan menyusul di Hari 3-5. */
public class FormMenu extends JFrame {

    public FormMenu(Petugas petugas) {
        super("E-Bengkel - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridLayout(0, 1, 8, 8));
        p.setBorder(new EmptyBorder(20, 30, 20, 30));
        p.add(new JLabel("Petugas: " + petugas.getNama(), JLabel.CENTER));

        JButton btnPelanggan = new JButton("Data Pelanggan");
        btnPelanggan.addActionListener(e -> new FormPelanggan().setVisible(true));
        p.add(btnPelanggan);
        p.add(belumTersedia("Data Item Servis", "Hari 3"));
        p.add(belumTersedia("Transaksi Servis", "Hari 4"));
        p.add(belumTersedia("Laporan", "Hari 5"));

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new FormLogin().setVisible(true);
            dispose();
        });
        p.add(btnLogout);

        setContentPane(p);
        setSize(340, 360);
        setLocationRelativeTo(null);
    }

    private JButton belumTersedia(String teks, String hari) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> JOptionPane.showMessageDialog(this, "Fitur ini dikerjakan di " + hari + ".",
                teks, JOptionPane.INFORMATION_MESSAGE));
        return b;
    }
}
