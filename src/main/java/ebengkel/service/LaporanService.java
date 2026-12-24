package ebengkel.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ebengkel.dao.LaporanDao;
import ebengkel.dao.ServisDao;
import ebengkel.model.DetailServis;
import ebengkel.model.Servis;

// [OOP: Modularitas] Penyusunan laporan terpisah dari tampilan.
/** Menyusun laporan L1 (bukti servis) dan L2 (rekap per periode). Form hanya menampilkan hasilnya. */
public class LaporanService {
    private final ServisDao servisDao = new ServisDao();
    private final LaporanDao laporanDao = new LaporanDao();

    // [OOP: Laporan L1 & Validasi] Filter berdasarkan nomor servis.
    /** L1: bukti servis per nomor transaksi (header + detail). */
    public Laporan buktiServis(String noServis) throws SQLException {
        if (noServis == null || noServis.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor servis wajib diisi.");
        }
        Servis s = servisDao.cari(noServis.trim());
        if (s == null) {
            throw new IllegalArgumentException("Servis " + noServis.trim() + " tidak ditemukan.");
        }
        return bukti(s);
    }

    // [OOP: Pengujian] package-private agar LaporanCheck dapat mengujinya tanpa MySQL.
    /** Dipisah dari akses database agar bisa diuji tanpa MySQL. */
    Laporan bukti(Servis s) {
        List<String[]> baris = new ArrayList<>();
        for (DetailServis d : s.getDaftarDetail()) {
            baris.add(new String[] {d.getItem().getKode(), d.getItem().getNama(), String.valueOf(d.getJumlah()),
                rp(d.getHargaSatuan()), rp(d.getSubtotal())});
        }
        BigDecimal persen = s.getPelanggan().getDiskon().multiply(BigDecimal.valueOf(100)).stripTrailingZeros();
        List<String> info = List.of(
                "No. Servis: " + s.getNoServis(),
                "Tanggal: " + s.getTanggal(),
                "Pelanggan: " + s.getPelanggan().getNama() + " (" + s.getPelanggan().getJenis() + ")",
                "No. Polisi: " + s.getNoPolisi(),
                "Keluhan: " + (s.getKeluhan() == null ? "-" : s.getKeluhan()));
        List<String> ringkasan = List.of(
                "Total: " + rp(s.getTotal()),
                "Diskon " + persen.toPlainString() + "%: " + rp(s.getDiskon()),
                "Total Bayar: " + rp(s.getTotalBayar()));
        return new Laporan("Bukti Servis", "Bukti-" + s.getNoServis() + ".pdf", info,
                new String[] {"Kode", "Item", "Jml", "Harga", "Subtotal"},
                new float[] {60, 215, 40, 90, 90}, new boolean[] {false, false, true, true, true}, baris, ringkasan);
    }

    // [OOP: Laporan L2 & Validasi] Filter rentang tanggal.
    /** L2: jumlah servis dan total biaya per pelanggan pada rentang tanggal (JOIN 3 tabel + GROUP BY). */
    public Laporan rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi.");
        }
        if (awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        return rekap(awal, akhir, laporanDao.rekapPeriode(awal, akhir));
    }

    // [OOP: Agregasi] Menjumlahkan lagi baris per pelanggan menjadi total periode.
    Laporan rekap(LocalDate awal, LocalDate akhir, List<Object[]> data) {
        List<String[]> baris = new ArrayList<>();
        int jumlahServis = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] r : data) {
            baris.add(new String[] {(String) r[0], (String) r[1], String.valueOf(r[2]), rp((BigDecimal) r[3])});
            jumlahServis += (Integer) r[2];
            total = total.add((BigDecimal) r[3]);
        }
        List<String> info = List.of("Periode: " + awal + " s.d. " + akhir);
        List<String> ringkasan = List.of("Jumlah servis: " + jumlahServis, "Total biaya: " + rp(total));
        return new Laporan("Rekap Servis per Periode", "Rekap-" + awal + "_" + akhir + ".pdf", info,
                new String[] {"Pelanggan", "Jenis", "Jml Servis", "Total Biaya"},
                new float[] {190, 90, 90, 125}, new boolean[] {false, false, true, true}, baris, ringkasan);
    }

    /**
     * [OOP: Reusability] Format rupiah untuk semua angka laporan.
     */
    private static String rp(BigDecimal n) {
        NumberFormat f = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        f.setMaximumFractionDigits(2);
        return "Rp " + f.format(n);
    }
}
