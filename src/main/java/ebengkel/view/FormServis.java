package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import ebengkel.dao.ItemServisDao;
import ebengkel.dao.PelangganDao;
import ebengkel.model.DetailServis;
import ebengkel.model.ItemServis;
import ebengkel.model.Pelanggan;
import ebengkel.model.Petugas;
import ebengkel.model.Servis;
import ebengkel.service.ServisService;

// [OOP: Java GUI | Transaksi] Antarmuka master-detail; aturan bisnis ada di model dan service.
/** Transaksi servis master-detail (sketsa 5). Tidak ada SQL dan tidak ada aturan stok di sini. */
public class FormServis extends JPanel {
    private final Petugas petugas;
    private final PelangganDao pelangganDao = new PelangganDao();
    private final ItemServisDao itemDao = new ItemServisDao();
    private final ServisService service = new ServisService();
    private final NumberFormat rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));

    private final JTextField txtNoServis = new JTextField("otomatis", 12);
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 12);
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JTextField txtNoPolisi = new JTextField(12);
    private final JTextField txtKeluhan = new JTextField(40);
    private final JComboBox<ItemServis> cmbItem = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Kode", "Item", "Jml", "Harga", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tblDetail = new JTable(model);
    private final JLabel lblDiskon = Tema.label("Diskon");
    private final JTextField txtTotal = kolomAngka(false);
    private final JTextField txtDiskon = kolomAngka(false);
    private final JTextField txtBayar = kolomAngka(true);
    // [OOP: Interaksi antar-Object] Object nota yang sedang disusun di layar.
    private Servis servis;

    public FormServis(Petugas petugas) {
        this.petugas = petugas;
        rupiah.setMaximumFractionDigits(2);
        servis = servisBaru();

        txtNoServis.setEnabled(false);
        JPanel atas = new JPanel(new GridBagLayout());
        Tema.kartu(atas, 14, 20, 12, 20);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        sel(atas, g, 0, 0, Tema.label("No. Servis"), 0);
        sel(atas, g, 1, 0, txtNoServis, 1);
        sel(atas, g, 2, 0, Tema.label("Tanggal"), 0);
        sel(atas, g, 3, 0, txtTanggal, 1);
        sel(atas, g, 0, 1, Tema.label("Pelanggan"), 0);
        sel(atas, g, 1, 1, cmbPelanggan, 1);
        sel(atas, g, 2, 1, Tema.label("No. Polisi"), 0);
        sel(atas, g, 3, 1, txtNoPolisi, 1);
        sel(atas, g, 0, 2, Tema.label("Keluhan"), 0);
        g.gridwidth = 3;
        sel(atas, g, 1, 2, txtKeluhan, 1);
        g.gridwidth = 1;

        JPanel barisItem = new JPanel(new GridBagLayout());
        barisItem.setOpaque(false);
        GridBagConstraints h = new GridBagConstraints();
        h.insets = new Insets(0, 0, 0, 8);
        h.fill = GridBagConstraints.HORIZONTAL;
        h.gridx = 0;
        barisItem.add(Tema.label("Item"), h);
        h.gridx = 1;
        h.weightx = 1;
        barisItem.add(cmbItem, h);
        h.gridx = 2;
        h.weightx = 0;
        barisItem.add(Tema.label("Jml"), h);
        h.gridx = 3;
        barisItem.add(spnJumlah, h);
        JButton btnTambah = Tema.utama("Tambah Item");
        h.gridx = 4;
        barisItem.add(btnTambah, h);
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 4;
        g.insets = new Insets(12, 4, 4, 4);
        atas.add(barisItem, g);

        Tema.tabel(tblDetail);
        tblDetail.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblDetail.getColumnModel().getColumn(1).setPreferredWidth(220);
        tblDetail.getColumnModel().getColumn(2).setPreferredWidth(40);
        JPanel tengah = new JPanel(new BorderLayout());
        Tema.kartu(tengah, 12, 12, 12, 12);
        tengah.add(Tema.gulir(tblDetail), BorderLayout.CENTER);

        JButton btnSimpan = Tema.utama("Simpan Servis");
        JButton btnCetak = Tema.biasa("Cetak Bukti");
        JButton btnBersih = Tema.biasa("Bersihkan");
        JPanel tombol = new JPanel(new GridBagLayout());
        tombol.setOpaque(false);
        GridBagConstraints t = new GridBagConstraints();
        t.fill = GridBagConstraints.HORIZONTAL;
        t.insets = new Insets(4, 0, 4, 0);
        t.gridx = 0;
        tombol.add(btnSimpan, t);
        tombol.add(btnCetak, t);
        tombol.add(btnBersih, t);

        JPanel jumlah = new JPanel(new GridBagLayout());
        jumlah.setOpaque(false);
        GridBagConstraints j = new GridBagConstraints();
        j.insets = new Insets(4, 6, 4, 0);
        j.anchor = GridBagConstraints.EAST;
        sel(jumlah, j, 0, 0, Tema.label("Total"), 0);
        sel(jumlah, j, 1, 0, txtTotal, 0);
        sel(jumlah, j, 0, 1, lblDiskon, 0);
        sel(jumlah, j, 1, 1, txtDiskon, 0);
        JLabel lblBayar = Tema.label("Total Bayar");
        sel(jumlah, j, 0, 2, lblBayar, 0);
        sel(jumlah, j, 1, 2, txtBayar, 0);

        JPanel bawah = new JPanel(new BorderLayout());
        Tema.kartu(bawah, 14, 20, 14, 20);
        bawah.add(tombol, BorderLayout.WEST);
        bawah.add(jumlah, BorderLayout.EAST);

        btnTambah.addActionListener(e -> aksi(this::tambahItem));
        btnSimpan.addActionListener(e -> aksi(this::simpan));
        btnBersih.addActionListener(e -> reset());
        btnCetak.addActionListener(e -> JOptionPane.showMessageDialog(this, "Cetak bukti dikerjakan di Hari 5.",
                "Cetak Bukti", JOptionPane.INFORMATION_MESSAGE));
        cmbPelanggan.addActionListener(e -> hitungUlang());

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        aksi(this::muatData);
    }

    private Servis servisBaru() {
        Servis s = new Servis();
        s.setPetugas(petugas);
        return s;
    }

    private void muatData() throws SQLException {
        cmbPelanggan.removeAllItems();
        for (Pelanggan p : pelangganDao.cariSemua()) {
            cmbPelanggan.addItem(p);
        }
        cmbItem.removeAllItems();
        for (ItemServis i : itemDao.cariSemua()) {
            cmbItem.addItem(i);
        }
        hitungUlang();
    }

    // [OOP: Transaksi] Periksa stok, tambah ke object Servis, gambar ulang tabel detail.
    private void tambahItem() throws SQLException {
        ItemServis item = (ItemServis) cmbItem.getSelectedItem();
        if (item == null) {
            throw new IllegalArgumentException("Pilih item terlebih dahulu.");
        }
        service.periksaStok(item, (Integer) spnJumlah.getValue()); // tolak sekarang, bukan baru saat simpan
        servis.tambahItem(item, (Integer) spnJumlah.getValue()); // menolak item ganda dan jumlah <= 0
        model.setRowCount(0);
        for (DetailServis d : servis.getDaftarDetail()) {
            model.addRow(new Object[] {d.getItem().getKode(), d.getItem().getNama(), d.getJumlah(),
                rupiah.format(d.getHargaSatuan()), rupiah.format(d.getSubtotal())});
        }
        hitungUlang();
    }

    // [OOP: Transaksi] Melengkapi header dari isian lalu memanggil prosesServis().
    private void simpan() throws SQLException {
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        servis.setPelanggan(p); // melempar IllegalArgumentException bila belum dipilih
        servis.setTanggal(parseTanggal());
        servis.setNoPolisi(txtNoPolisi.getText());
        servis.setKeluhan(txtKeluhan.getText().trim());
        String nomor = service.prosesServis(servis);
        JOptionPane.showMessageDialog(this, "Servis " + nomor + " tersimpan.\nTotal bayar: Rp"
                + rupiah.format(servis.getTotalBayar()), "Informasi", JOptionPane.INFORMATION_MESSAGE);
        reset();
        muatData(); // muat ulang agar stok yang tampil terbaru
    }

    // [OOP: Validasi Input & Exception] Galat format diubah menjadi pesan yang dipahami kasir.
    private LocalDate parseTanggal() {
        try {
            return LocalDate.parse(txtTanggal.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh 2026-12-22.");
        }
    }

    private void reset() {
        servis = servisBaru();
        model.setRowCount(0);
        txtNoPolisi.setText("");
        txtKeluhan.setText("");
        txtTanggal.setText(LocalDate.now().toString());
        spnJumlah.setValue(1);
        hitungUlang();
    }

    // [OOP: Polymorphism] Diskon berubah otomatis mengikuti jenis pelanggan terpilih.
    private void hitungUlang() {
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        BigDecimal total = servis.getTotal();
        BigDecimal diskon = BigDecimal.ZERO;
        String persen = "0";
        if (p != null) {
            servis.setPelanggan(p);
            diskon = servis.getDiskon();
            persen = p.getDiskon().movePointRight(2).stripTrailingZeros().toPlainString();
        }
        lblDiskon.setText("Diskon " + persen + "%");
        txtTotal.setText(rupiah.format(total));
        txtDiskon.setText(rupiah.format(diskon));
        txtBayar.setText(rupiah.format(total.subtract(diskon)));
    }

    private static JTextField kolomAngka(boolean tebal) {
        JTextField f = new JTextField(10);
        f.setEditable(false);
        f.setHorizontalAlignment(JTextField.RIGHT);
        if (tebal) {
            f.setFont(f.getFont().deriveFont(Font.BOLD));
        }
        return f;
    }

    private static void sel(JPanel p, GridBagConstraints g, int x, int y, java.awt.Component c, double bobotX) {
        g.gridx = x;
        g.gridy = y;
        g.weightx = bobotX;
        p.add(c, g);
    }

    private void aksi(Aksi a) {
        Tema.jalankan(this, a);
    }
}
