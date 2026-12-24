package ebengkel.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import ebengkel.model.DetailServis;
import ebengkel.model.ItemServis;
import ebengkel.model.Jasa;
import ebengkel.model.Member;
import ebengkel.model.Pelanggan;
import ebengkel.model.Reguler;
import ebengkel.model.Servis;
import ebengkel.model.Sparepart;
import ebengkel.util.Koneksi;

// [OOP: Pemetaan Class-Tabel] Satu object Servis menjadi satu baris servis dan banyak baris detail_servis.
/**
 * Penyimpanan transaksi servis (master-detail) dalam satu transaksi database:
 * header, semua detail, dan pengurangan stok berhasil bersama, atau gagal bersama (rollback).
 */
public class ServisDao {

    /**
     * [OOP: CRUD - Create] Menyimpan transaksi master-detail.
     */
    public void simpan(Servis s) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            // [OOP: JDBC Transaction] Autocommit dimatikan: nota dan stok harus berhasil atau batal bersama.
            c.setAutoCommit(false);
            try {
                s.setNoServis(nomorBerikut(c, s.getTanggal()));
                int idServis = simpanHeader(c, s);
                for (DetailServis d : s.getDaftarDetail()) {
                    simpanDetail(c, idServis, d);
                    if (d.getItem().perluStok()) { // polymorphism: Jasa false, Sparepart true, tanpa instanceof
                        kurangiStok(c, d);
                    }
                }
                // [OOP: JDBC Transaction] commit mengesahkan seluruh perubahan.
                c.commit();
            // [OOP: Exception Handling] rollback membatalkan semuanya, lalu galat diteruskan ke form.
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // shortcut: nomor dihitung dari MAX hari itu, dua petugas yang menyimpan bersamaan bisa bentrok
    // (ditolak UNIQUE lalu rollback); upgrade ke tabel urutan bila dipakai banyak kasir.
    private static String nomorBerikut(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "SRV-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        try (PreparedStatement ps = c.prepareStatement("SELECT MAX(no_servis) FROM servis WHERE no_servis LIKE ?")) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int terakhir = 0;
                if (rs.next() && rs.getString(1) != null) {
                    terakhir = Integer.parseInt(rs.getString(1).substring(awalan.length()));
                }
                return awalan + String.format("%03d", terakhir + 1);
            }
        }
    }

    // [OOP: Interaksi antar-Object] id Pelanggan dan Petugas diambil dari object, disimpan sebagai foreign key.
    private static int simpanHeader(Connection c, Servis s) throws SQLException {
        String sql = "INSERT INTO servis (no_servis, tanggal, no_polisi, keluhan, status, id_pelanggan, id_petugas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNoServis());
            ps.setDate(2, Date.valueOf(s.getTanggal()));
            ps.setString(3, s.getNoPolisi());
            ps.setString(4, s.getKeluhan());
            ps.setString(5, s.getStatus());
            ps.setInt(6, s.getPelanggan().getIdPelanggan());
            ps.setInt(7, s.getPetugas().getIdPetugas());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (!k.next()) {
                    throw new SQLException("Gagal mengambil id servis yang baru dibuat.");
                }
                return k.getInt(1);
            }
        }
    }

    // [OOP: Composition di Database] Setiap DetailServis menunjuk id_servis induknya.
    private static void simpanDetail(Connection c, int idServis, DetailServis d) throws SQLException {
        String sql = "INSERT INTO detail_servis (id_servis, id_item, jumlah, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idServis);
            ps.setInt(2, d.getItem().getIdItem());
            ps.setInt(3, d.getJumlah());
            ps.setBigDecimal(4, d.getHargaSatuan());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    // "stok >= ?" membuat pengurangan atomik: dua transaksi bersamaan tidak bisa membuat stok negatif
    private static void kurangiStok(Connection c, DetailServis d) throws SQLException {
        String sql = "UPDATE item_servis SET stok = stok - ? WHERE id_item = ? AND stok >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getJumlah());
            ps.setInt(2, d.getItem().getIdItem());
            ps.setInt(3, d.getJumlah());
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Stok " + d.getItem().getNama() + " tidak cukup.");
            }
        }
    }

    // [OOP: Join | Upcasting] Hasil JOIN empat tabel dirakit ulang menjadi object Servis lengkap.
    /**
     * Memuat satu servis lengkap (header, pelanggan, detail) untuk bukti servis; null bila tidak ada.
     * Harga item diisi dari harga_satuan saat transaksi, bukan harga item sekarang.
     */
    public Servis cari(String noServis) throws SQLException {
        String sql = "SELECT s.no_servis, s.tanggal, s.no_polisi, s.keluhan, s.status, "
                + "p.id_pelanggan, p.nama, p.jenis, i.id_item, i.kode, i.nama AS nama_item, i.jenis AS jenis_item, "
                + "d.jumlah, d.harga_satuan "
                + "FROM servis s "
                + "JOIN pelanggan p ON s.id_pelanggan = p.id_pelanggan "
                + "JOIN detail_servis d ON d.id_servis = s.id_servis "
                + "JOIN item_servis i ON d.id_item = i.id_item "
                + "WHERE s.no_servis = ? ORDER BY d.id_detail";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noServis);
            try (ResultSet rs = ps.executeQuery()) {
                Servis s = null;
                while (rs.next()) {
                    if (s == null) {
                        s = new Servis();
                        s.setNoServis(rs.getString("no_servis"));
                        s.setTanggal(rs.getDate("tanggal").toLocalDate());
                        s.setNoPolisi(rs.getString("no_polisi"));
                        s.setKeluhan(rs.getString("keluhan"));
                        s.setStatus(rs.getString("status"));
                        int id = rs.getInt("id_pelanggan");
                        Pelanggan pel = "MEMBER".equals(rs.getString("jenis"))
                                ? new Member(id, rs.getString("nama"), null) : new Reguler(id, rs.getString("nama"), null);
                        s.setPelanggan(pel);
                    }
                    ItemServis item = "SPAREPART".equals(rs.getString("jenis_item"))
                            ? new Sparepart(rs.getInt("id_item"), rs.getString("kode"), rs.getString("nama_item"),
                                    rs.getBigDecimal("harga_satuan"), 0)
                            : new Jasa(rs.getInt("id_item"), rs.getString("kode"), rs.getString("nama_item"),
                                    rs.getBigDecimal("harga_satuan"));
                    s.tambahItem(item, rs.getInt("jumlah"));
                }
                return s;
            }
        }
    }

    // [OOP: Agregasi] COUNT(*) untuk kartu dashboard.
    /** Jumlah transaksi servis, untuk kartu dashboard. */
    public int jumlah() throws SQLException {
        try (Connection c = Koneksi.getKoneksi();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM servis")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
