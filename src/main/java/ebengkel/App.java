package ebengkel;

import javax.swing.SwingUtilities;

import ebengkel.view.FormLogin;

/** Titik masuk aplikasi GUI (Main tetap demo konsol Hari 1). */
public class App {
    /**
     * [OOP: Java GUI] invokeLater menjalankan pembuatan form pada Event Dispatch Thread milik Swing,
     * sehingga tampilan aman dari konflik thread. FormLogin::mulai adalah method reference.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(FormLogin::mulai);
    }
}
