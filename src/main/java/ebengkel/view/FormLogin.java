package ebengkel.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import ebengkel.dao.PetugasDao;
import ebengkel.model.Petugas;

/** Form login (sketsa 1). Tidak berisi SQL: autentikasi didelegasikan ke PetugasDao. */
public class FormLogin extends JFrame {
    private final PetugasDao dao = new PetugasDao();
    private final JTextField txtUsername = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);

    public FormLogin() {
        super("E-Bengkel - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(30, 50, 30, 50));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(2, 0, 2, 0);

        JLabel judul = new JLabel("E-BENGKEL", JLabel.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 32f));
        judul.setForeground(Tema.BIRU);
        p.add(judul, g);
        JLabel sub = Tema.teksAbu("Sistem Informasi Servis Motor", 12f);
        sub.setHorizontalAlignment(JLabel.CENTER);
        g.insets = new Insets(2, 0, 22, 0);
        p.add(sub, g);

        g.insets = new Insets(2, 0, 2, 0);
        p.add(Tema.label("Username"), g);
        g.insets = new Insets(0, 0, 10, 0);
        txtUsername.setPreferredSize(new java.awt.Dimension(260, 28));
        p.add(txtUsername, g);
        g.insets = new Insets(2, 0, 2, 0);
        p.add(Tema.label("Password"), g);
        g.insets = new Insets(0, 0, 18, 0);
        txtPassword.setPreferredSize(new java.awt.Dimension(260, 28));
        p.add(txtPassword, g);

        JButton btnLogin = Tema.utama("Login");
        g.insets = new Insets(0, 0, 0, 0);
        p.add(btnLogin, g);

        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin); // Enter = Login
        setContentPane(p);
        pack();
        setLocationRelativeTo(null);
    }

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
