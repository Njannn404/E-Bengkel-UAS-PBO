package ebengkel;

import javax.swing.SwingUtilities;

import ebengkel.view.FormLogin;

/** Titik masuk aplikasi GUI (Main tetap demo konsol Hari 1). */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}