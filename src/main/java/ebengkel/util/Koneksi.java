package ebengkel.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// [OOP: JDBC - Class Koneksi | Modularitas & Reusability]
// Satu pintu koneksi untuk semua DAO, jadi alamat atau password database cukup diubah di db.properties.
// final: class utilitas ini tidak dimaksudkan untuk diwariskan.
/** Membuka koneksi MySQL/MariaDB dengan konfigurasi dari db.properties (tanpa hardcode). */
public final class Koneksi {
    private static final String FILE_KONFIG = "db.properties";

    // [OOP: Access Modifier] Constructor private mencegah pembuatan object; Koneksi dipakai lewat method static.
    private Koneksi() {
    }

    // [OOP: Return Value] Mengembalikan object Connection untuk dipakai DAO.
    // [OOP: Exception Handling] Galat berkas konfigurasi dibungkus SQLException agar pemanggil cukup menangani satu jenis.
    /** Satu koneksi baru per pemanggilan; penutupnya tanggung jawab pemanggil (try-with-resources). */
    public static Connection getKoneksi() throws SQLException {
        Properties p = new Properties();
        // shortcut: dibaca dari folder kerja (root proyek), upgrade ke classpath bila dibuat JAR
        try (InputStream in = new FileInputStream(FILE_KONFIG)) {
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("File " + FILE_KONFIG + " tidak ditemukan di folder proyek.", e);
        }
        String url = p.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new SQLException("db.url belum diisi di " + FILE_KONFIG + ".");
        }
        try {
            return DriverManager.getConnection(url, p.getProperty("db.user", "root"), p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database. Pastikan MySQL di XAMPP aktif "
                    + "dan database db_ebengkel sudah diimport. (" + e.getMessage() + ")", e);
        }
    }
}
