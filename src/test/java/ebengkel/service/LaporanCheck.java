package ebengkel.service;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ebengkel.model.Jasa;
import ebengkel.model.Member;
import ebengkel.model.Servis;
import ebengkel.model.Sparepart;

// [OOP: Pengujian & Refactoring] Jaring pengaman: jalankan lagi setelah kode dirapikan.
/** Self-check laporan tanpa database: jalankan dengan java -ea. Argumen 1 (opsional): folder keluaran PDF. */
public class LaporanCheck {
    public static void main(String[] args) throws Exception {
        Path dir = args.length > 0 ? Path.of(args[0]) : Files.createTempDirectory("lap");
        LaporanService svc = new LaporanService();

        Servis s = new Servis();
        s.setNoServis("SRV-20261215-001");
        s.setTanggal(LocalDate.of(2026, 12, 15));
        s.setNoPolisi("K 1234 AB");
        s.setKeluhan("Ganti oli (rutin)");
        s.setPelanggan(new Member(2, "Sari Wulandari", null));
        s.tambahItem(new Jasa(1, "JSA-001", "Ganti Oli", new BigDecimal("25000")), 1);
        s.tambahItem(new Sparepart(4, "SPR-001", "Oli Mesin 1L", new BigDecimal("55000"), 0), 2);
        s.tambahItem(new Sparepart(6, "SPR-003", "Busi", new BigDecimal("30000"), 0), 1);
        Laporan l1 = svc.bukti(s);
        check(l1.baris.size() == 3, "L1: 3 baris detail");
        check(l1.ringkasan.get(0).equals("Total: Rp 165.000"), "L1 total: " + l1.ringkasan.get(0));
        check(l1.ringkasan.get(1).equals("Diskon 10%: Rp 16.500"), "L1 diskon: " + l1.ringkasan.get(1));
        check(l1.ringkasan.get(2).equals("Total Bayar: Rp 148.500"), "L1 bayar: " + l1.ringkasan.get(2));
        l1.simpanPdf(dir.resolve("L1.pdf"));

        List<Object[]> data = List.of(
                new Object[] {"Sari Wulandari", "MEMBER", 2, new BigDecimal("300000.00")},
                new Object[] {"Budi Santoso", "REGULER", 1, new BigDecimal("80000.00")});
        Laporan l2 = svc.rekap(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), data);
        check(l2.ringkasan.get(0).equals("Jumlah servis: 3"), "L2 jumlah: " + l2.ringkasan.get(0));
        check(l2.ringkasan.get(1).equals("Total biaya: Rp 380.000"), "L2 total: " + l2.ringkasan.get(1));
        l2.simpanPdf(dir.resolve("L2.pdf"));

        List<Object[]> banyak = new ArrayList<>();
        for (int i = 1; i <= 80; i++) {
            banyak.add(new Object[] {"Pelanggan nomor " + i + " (uji halaman)", "REGULER", 1, new BigDecimal(i * 1000)});
        }
        svc.rekap(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), banyak).simpanPdf(dir.resolve("L2-banyak.pdf"));

        for (String f : new String[] {"L1.pdf", "L2.pdf", "L2-banyak.pdf"}) {
            byte[] b = Files.readAllBytes(dir.resolve(f));
            String t = new String(b, java.nio.charset.StandardCharsets.ISO_8859_1);
            check(t.startsWith("%PDF-1.4") && t.trim().endsWith("%%EOF"), f + " berformat PDF");
        }
        try {
            svc.buktiServis("  ");
            check(false, "nomor kosong harus ditolak");
        } catch (IllegalArgumentException e) {
            check(e.getMessage().contains("wajib"), "nomor kosong ditolak");
        }
        try {
            svc.rekapPeriode(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1));
            check(false, "rentang terbalik harus ditolak");
        } catch (IllegalArgumentException e) {
            check(e.getMessage().contains("tidak boleh"), "rentang terbalik ditolak");
        }
        System.out.println("LaporanCheck OK -> " + dir);
    }

    private static void check(boolean ok, String pesan) {
        if (!ok) {
            throw new AssertionError(pesan);
        }
        System.out.println("  ok: " + pesan);
    }
}
