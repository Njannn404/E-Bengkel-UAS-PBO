package ebengkel.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ebengkel.util.Koneksi;

// [OOP: Pengolahan Data] Query rekap dipisahkan dari DAO master.
/** Query laporan berbentuk agregasi (hasilnya bukan satu object model). */
public class LaporanDao {

    /**
     * Rekap per pelanggan pada rentang tanggal.
     * @return baris {nama, jenis, jumlah servis (Integer), total biaya (BigDecimal)}, terbesar dulu.
     */
    public List<Object[]> rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        // [OOP: Join, Agregasi, Filter] JOIN tiga tabel, COUNT dan SUM per pelanggan, dibatasi BETWEEN tanggal.
        String sql = "SELECT p.nama, p.jenis, COUNT(DISTINCT s.id_servis) AS jumlah_servis, SUM(d.subtotal) AS total_biaya "
                + "FROM servis s "
                + "JOIN pelanggan p ON s.id_pelanggan = p.id_pelanggan "
                + "JOIN detail_servis d ON s.id_servis = d.id_servis "
                + "WHERE s.tanggal BETWEEN ? AND ? "
                + "GROUP BY p.id_pelanggan, p.nama, p.jenis "
                + "ORDER BY total_biaya DESC";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                List<Object[]> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(new Object[] {rs.getString("nama"), rs.getString("jenis"),
                        rs.getInt("jumlah_servis"), rs.getBigDecimal("total_biaya")});
                }
                return hasil;
            }
        }
    }
}
