package ebengkel.view;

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

/** Form login. Tidak berisi SQL: autentikasi didelegasikan ke PetugasDao. */
public class FormLogin extends JFrame {
    private final PetugasDao dao = new PetugasDao();
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);

    public FormLogin() {
        super("E-Bengkel - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(24, 32, 24, 32));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.gridx = 0;
        g.gridwidth = 2;
        JLabel judul = new JLabel("E-BENGKEL", JLabel.CENTER);
        judul.setFont(judul.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        p.add(judul, g);
        g.gridy = 1;
        p.add(new JLabel("Sistem Informasi Servis Motor", JLabel.CENTER), g);

        g.gridwidth = 1;
        g.gridy = 2;
        p.add(new JLabel("Username"), g);
        g.gridx = 1;
        p.add(txtUsername, g);
        g.gridx = 0;
        g.gridy = 3;
        p.add(new JLabel("Password"), g);
        g.gridx = 1;
        p.add(txtPassword, g);

        JButton btnLogin = new JButton("Login");
        g.gridx = 0;
        g.gridy = 4;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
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
