package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import ebengkel.dao.PetugasDao;
import ebengkel.model.Petugas;

// [OOP: Java GUI - Inheritance] Antarmuka login mewarisi JFrame.
/** Form login (sketsa 1). Tidak berisi SQL: autentikasi didelegasikan ke PetugasDao. */
public class FormLogin extends JFrame {
    private final PetugasDao dao = new PetugasDao();
    private final JTextField txtUsername = Tema.kolomHint(22, "Masukkan username");
    private final JPasswordField txtPassword = new JPasswordField(22);

    /** Pasang tema dulu (harus sebelum komponen dibuat), lalu tampilkan login. */
    public static void mulai() {
        Tema.pasang();
        new FormLogin().setVisible(true);
    }

    public FormLogin() {
        super("E-Bengkel - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // [OOP: Anonymous Class & Overriding] paintComponent diganti untuk latar gradasi.
        // Sisi kiri: branding dengan latar gradasi biru
        JPanel kiri = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.NAVY, getWidth(), getHeight(), Tema.BIRU));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.insets = new Insets(6, 0, 6, 0);
        kiri.add(Tema.logo(120, Color.WHITE), k);
        JLabel merek = new JLabel("E-BENGKEL");
        merek.setFont(merek.getFont().deriveFont(Font.BOLD, 34f));
        merek.setForeground(Color.WHITE);
        kiri.add(merek, k);
        JLabel sub = new JLabel("Sistem Informasi Servis Motor");
        sub.setForeground(Color.WHITE);
        sub.setFont(sub.getFont().deriveFont(15f));
        kiri.add(sub, k);
        JLabel moto = new JLabel("\"Servis Lebih Mudah, Data Lebih Teratur\"");
        moto.setForeground(new Color(0xB9CDEE));
        moto.setFont(moto.getFont().deriveFont(Font.ITALIC, 13f));
        k.insets = new Insets(40, 0, 0, 0);
        kiri.add(moto, k);

        // Sisi kanan: kartu login
        JPanel kartu = new JPanel(new GridBagLayout());
        Tema.kartu(kartu, 28, 32, 28, 32);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        JLabel judul = new JLabel("Login Admin");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 24f));
        judul.setForeground(Tema.NAVY);
        g.insets = new Insets(0, 0, 2, 0);
        kartu.add(judul, g);
        g.insets = new Insets(0, 0, 22, 0);
        kartu.add(Tema.teksAbu("Masuk untuk mengakses sistem", 13f), g);
        g.insets = new Insets(0, 0, 4, 0);
        kartu.add(Tema.label("Username"), g);
        g.insets = new Insets(0, 0, 12, 0);
        kartu.add(txtUsername, g);
        g.insets = new Insets(0, 0, 4, 0);
        kartu.add(Tema.label("Password"), g);
        g.insets = new Insets(0, 0, 20, 0);
        kartu.add(txtPassword, g);
        JButton btnLogin = Tema.utama("Login");
        g.insets = new Insets(0, 0, 0, 0);
        kartu.add(btnLogin, g);
        kartu.setPreferredSize(new Dimension(340, 340));

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Tema.LATAR);
        kanan.add(kartu);

        JPanel isi = new JPanel(new GridLayout(1, 2));
        isi.add(kiri);
        isi.add(kanan);

        // [OOP: Event Handling] Lambda menghubungkan tombol dengan method login().
        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin); // Enter = Login
        setContentPane(isi);
        setSize(860, 500);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // [OOP: Validasi Input & Interaksi Object] Cek isian, panggil PetugasDao, buka FormMenu dengan object Petugas.
    private void login() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Petugas petugas = dao.login(user, pass);
            if (petugas == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.", "Login gagal",
                        JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                return;
            }
            new FormMenu(petugas).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
