package ebengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ebengkel.model.Member;
import ebengkel.model.Pelanggan;
import ebengkel.model.Reguler;
import ebengkel.util.Koneksi;

/** Seluruh SQL tabel pelanggan. Kolom jenis menentukan subclass yang dibuat saat membaca. */
public class PelangganDao implements Dao<Pelanggan> {

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            pastikanHpUnik(c, p);
            String sql = "INSERT INTO pelanggan (nama, no_hp, jenis) VALUES (?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                isi(ps, p);
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k.next()) {
                        p.setIdPelanggan(k.getInt(1));
                    }
                }
            }
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            pastikanHpUnik(c, p);
            String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, jenis = ? WHERE id_pelanggan = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                isi(ps, p);
                ps.setInt(4, p.getIdPelanggan());
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Pelanggan tidak ditemukan.");
                }
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    // F1: overloading pencarian
    public List<Pelanggan> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    /** jenis null berarti semua jenis. */
    public List<Pelanggan> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT id_pelanggan, nama, no_hp, jenis FROM pelanggan WHERE (nama LIKE ? OR no_hp LIKE ?)"
                + (jenis == null ? "" : " AND jenis = ?") + " ORDER BY nama";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (jenis != null) {
                ps.setString(3, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dari(rs));
                }
            }
        }
        return hasil;
    }

    private static void isi(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoHp());
        ps.setString(3, p.getJenis());
    }

    private static Pelanggan dari(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pelanggan");
        String nama = rs.getString("nama");
        String hp = rs.getString("no_hp");
        return "MEMBER".equals(rs.getString("jenis")) ? new Member(id, nama, hp) : new Reguler(id, nama, hp);
    }

    // Tolak duplikat di kode, bukan hanya mengandalkan error database
    private static void pastikanHpUnik(Connection c, Pelanggan p) throws SQLException {
        if (p.getNoHp() == null) {
            return;
        }
        String sql = "SELECT 1 FROM pelanggan WHERE no_hp = ? AND id_pelanggan <> ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNoHp());
            ps.setInt(2, p.getIdPelanggan());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalArgumentException("No. HP sudah dipakai pelanggan lain.");
                }
            }
        }
    }
}
