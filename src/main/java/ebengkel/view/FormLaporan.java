package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import ebengkel.service.Laporan;
import ebengkel.service.LaporanService;

// [OOP: Laporan] Antarmuka filter, preview, cetak, dan ekspor PDF.
/** Laporan L1 (bukti servis) dan L2 (rekap periode): tampil di tabel (preview), bisa dicetak dan disimpan sebagai PDF. */
public class FormLaporan extends JPanel {
    private final LaporanService service = new LaporanService();
    private final JTextField txtNoServis = Tema.kolomHint(18, "SRV-20261215-001");
    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel lblJudul = Tema.label("Pilih laporan di atas, lalu klik Tampilkan.");
    private final JLabel lblRingkasan = Tema.teksAbu("", 13f);
    private final JButton btnCetak = Tema.biasa("Cetak");
    private final JButton btnPdf = Tema.utama("Simpan PDF");
    private Laporan aktif;

    public FormLaporan() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel l1 = new JPanel(new GridBagLayout());
        l1.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridwidth = 2;
        l1.add(Tema.label("L1 - Bukti servis"), g);
        g.gridwidth = 1;
        g.gridy = 1;
        l1.add(Tema.label("No. Servis"), g);
        l1.add(txtNoServis, g);
        JButton btnL1 = Tema.utama("Tampilkan");
        g.gridy = 2;
        g.gridx = 1;
        l1.add(btnL1, g);

        JPanel l2 = new JPanel(new GridBagLayout());
        l2.setOpaque(false);
        g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridwidth = 2;
        l2.add(Tema.label("L2 - Rekap per periode"), g);
        g.gridwidth = 1;
        g.gridy = 1;
        l2.add(Tema.label("Tanggal awal"), g);
        l2.add(txtAwal, g);
        g.gridy = 2;
        l2.add(Tema.label("Tanggal akhir"), g);
        l2.add(txtAkhir, g);
        JButton btnL2 = Tema.utama("Tampilkan");
        g.gridy = 3;
        g.gridx = 1;
        l2.add(btnL2, g);

        JPanel atas = new JPanel(new GridLayout(1, 2, 24, 0));
        Tema.kartu(atas, 14, 20, 14, 20);
        atas.add(ratakan(l1));
        atas.add(ratakan(l2));

        Tema.tabel(tabel);
        JPanel bawahTabel = new JPanel(new BorderLayout());
        bawahTabel.setOpaque(false);
        bawahTabel.setBorder(new EmptyBorder(8, 0, 0, 0));
        bawahTabel.add(lblRingkasan, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnCetak);
        tombol.add(btnPdf);
        bawahTabel.add(tombol, BorderLayout.EAST);
        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        Tema.kartu(tengah, 12, 12, 12, 12);
        tengah.add(lblJudul, BorderLayout.NORTH);
        tengah.add(Tema.gulir(tabel), BorderLayout.CENTER);
        tengah.add(bawahTabel, BorderLayout.SOUTH);
        btnCetak.setEnabled(false);
        btnPdf.setEnabled(false);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        btnL1.addActionListener(e -> Tema.jalankan(this, () -> tampil(service.buktiServis(txtNoServis.getText()))));
        btnL2.addActionListener(e -> Tema.jalankan(this, () -> tampil(service.rekapPeriode(
                tanggal(txtAwal.getText(), "awal"), tanggal(txtAkhir.getText(), "akhir")))));
        btnCetak.addActionListener(e -> cetak());
        btnPdf.addActionListener(e -> simpanPdf());
    }

    /** Menempelkan panel ke sisi atas agar L1 dan L2 sejajar. */
    private static JPanel ratakan(JPanel p) {
        JPanel w = new JPanel(new BorderLayout());
        w.setOpaque(false);
        w.add(p, BorderLayout.NORTH);
        return w;
    }

    private static LocalDate tanggal(String teks, String nama) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Tanggal " + nama + " harus berformat yyyy-MM-dd, misalnya 2026-12-15.");
        }
    }

    // [OOP: Preview Laporan] Object Laporan dituangkan ke JTable.
    private void tampil(Laporan l) {
        aktif = l;
        model.setDataVector(l.baris.toArray(new String[0][]), l.kolom);
        tabel.putClientProperty("rataKanan", l.rataKanan);
        lblJudul.setText(l.judul + "  |  " + String.join("  |  ", l.info.subList(0, Math.min(2, l.info.size()))));
        lblRingkasan.setText(String.join("     ", l.ringkasan));
        if (l.baris.isEmpty()) {
            lblRingkasan.setText("Tidak ada data pada periode ini.");
        }
        btnCetak.setEnabled(true);
        btnPdf.setEnabled(true);
    }

    // [OOP: Cetak Laporan] JTable.print membuka dialog printer.
    private void cetak() {
        try {
            tabel.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(aktif.judul), new MessageFormat("Halaman {0}"));
        } catch (java.awt.print.PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Pencetakan gagal: " + ex.getMessage(), "Cetak",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // [OOP: Exception Handling] Kegagalan tulis berkas ditampilkan sebagai dialog.
    private void simpanPdf() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(aktif.namaBerkas));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        try {
            aktif.simpanPdf(f.toPath());
            JOptionPane.showMessageDialog(this, "PDF tersimpan di:\n" + f.getAbsolutePath(), "Simpan PDF",
                    JOptionPane.INFORMATION_MESSAGE);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(f); // preview di aplikasi PDF bawaan komputer
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan PDF: " + ex.getMessage(), "Simpan PDF",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
