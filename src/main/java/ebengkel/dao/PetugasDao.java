package ebengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ebengkel.model.Petugas;
import ebengkel.util.Koneksi;

// [OOP: Modularitas | JDBC] Autentikasi terpisah dari GUI.
/** Query login. Password di tabel disimpan SHA-256, dibandingkan di sisi database. */
public class PetugasDao {

    // [OOP: Parameter & Return Value] Menerima kredensial, mengembalikan object Petugas atau null.
    /** @return petugas bila username dan password cocok, null bila tidak. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id_petugas, username, password, nama FROM petugas "
                + "WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                        rs.getString("password"), rs.getString("nama"));
            }
        }
    }
}
