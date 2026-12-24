package ebengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ebengkel.model.ItemServis;
import ebengkel.model.Jasa;
import ebengkel.model.Sparepart;
import ebengkel.util.Koneksi;

// [OOP: Implements, CRUD berbasis OOP, Modularitas] Lapisan akses data: object ItemServis masuk, SQL keluar.
/** Seluruh SQL tabel item_servis. Kolom jenis menentukan subclass (Jasa atau Sparepart) saat membaca. */
public class ItemServisDao implements Dao<ItemServis> {

    // [OOP: CRUD - Create | JDBC] PreparedStatement dengan parameter mencegah SQL injection.
    // try-with-resources menutup koneksi otomatis. Kunci baru dikembalikan ke object.
    @Override
    public void simpan(ItemServis item) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            pastikanKodeUnik(c, item);
            String sql = "INSERT INTO item_servis (kode, nama, harga, stok, jenis) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                isi(ps, item);
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k.next()) {
                        item.setIdItem(k.getInt(1));
                    }
                }
            }
        }
    }

    // [OOP: CRUD - Update] 0 baris terpengaruh berarti data tidak ditemukan.
    @Override
    public void ubah(ItemServis item) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            pastikanKodeUnik(c, item);
            String sql = "UPDATE item_servis SET kode = ?, nama = ?, harga = ?, stok = ?, jenis = ? WHERE id_item = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                isi(ps, item);
                ps.setInt(6, item.getIdItem());
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Item tidak ditemukan.");
                }
            }
        }
    }

    // [OOP: CRUD - Delete] Foreign key menolak penghapusan data yang sudah dipakai transaksi.
    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement("DELETE FROM item_servis WHERE id_item = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // [OOP: CRUD - Read] Return value berupa List object, bukan ResultSet mentah.
    @Override
    public List<ItemServis> cariSemua() throws SQLException {
        return cari("");
    }

    // [OOP: Overloading | Pencarian] Cukup kata kunci.
    // F1: overloading pencarian
    public List<ItemServis> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    // [OOP: Pencarian & Filter] LIKE untuk kata kunci, ditambah filter jenis bila diisi.
    /** jenis null berarti semua jenis. */
    public List<ItemServis> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT id_item, kode, nama, harga, stok, jenis FROM item_servis WHERE (kode LIKE ? OR nama LIKE ?)"
                + (jenis == null ? "" : " AND jenis = ?") + " ORDER BY kode";
        List<ItemServis> hasil = new ArrayList<>();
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

    // [OOP: Pemetaan Class-Tabel] Atribut object menjadi parameter kolom. Dipakai simpan dan ubah.
    private static void isi(PreparedStatement ps, ItemServis item) throws SQLException {
        ps.setString(1, item.getKode());
        ps.setString(2, item.getNama());
        ps.setBigDecimal(3, item.getHarga());
        // pemetaan ke kolom, bukan perhitungan bisnis: jasa selalu menyimpan stok 0
        ps.setInt(4, item instanceof Sparepart s ? s.getStok() : 0);
        ps.setString(5, item.getJenis());
    }

    // [OOP: Upcasting | Pemetaan Tabel-Class] Kolom jenis menentukan subclass, dikembalikan sebagai ItemServis.
    private static ItemServis dari(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_item");
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        java.math.BigDecimal harga = rs.getBigDecimal("harga");
        return "SPAREPART".equals(rs.getString("jenis"))
                ? new Sparepart(id, kode, nama, harga, rs.getInt("stok"))
                : new Jasa(id, kode, nama, harga);
    }

    // [OOP: Validasi Input] Kode item harus unik.
    // Tolak kode duplikat di kode, bukan hanya mengandalkan error database
    private static void pastikanKodeUnik(Connection c, ItemServis item) throws SQLException {
        String sql = "SELECT 1 FROM item_servis WHERE kode = ? AND id_item <> ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getKode());
            ps.setInt(2, item.getIdItem());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalArgumentException("Kode item " + item.getKode() + " sudah dipakai.");
                }
            }
        }
    }
}
