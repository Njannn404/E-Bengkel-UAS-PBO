package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import ebengkel.dao.ItemServisDao;
import ebengkel.model.ItemServis;
import ebengkel.model.Jasa;
import ebengkel.model.Sparepart;

/** CRUD master Item Servis (sketsa 4). Tidak ada SQL di sini: semuanya lewat ItemServisDao. */
public class FormItem extends JFrame {
    private static final int MAKS_KODE = 10; // sesuai item_servis.kode VARCHAR(10)

    private final ItemServisDao dao = new ItemServisDao();
    private final JTextField txtKode = Tema.kolomHint(24, "AAA-999");
    private final JTextField txtNama = new JTextField(24);
    private final JTextField txtHarga = new JTextField(24);
    private final JTextField txtStok = new JTextField(24);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"JASA", "SPAREPART"});
    private final JTextField txtCari = Tema.kolomHint(24, "ketik kode / nama");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Kode", "Nama", "Harga", "Stok", "Jenis"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tblItem = new JTable(model);
    private final List<ItemServis> tampil = new ArrayList<>(); // baris tabel ke-i = tampil.get(i)
    private final NumberFormat rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
    private int idTerpilih = 0;

    private interface Aksi {
        void jalankan() throws SQLException;
    }

    public FormItem() {
        super("Data Item Servis");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        rupiah.setMaximumFractionDigits(2);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 20, 4, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        Tema.baris(form, g, 0, "Kode", txtKode);
        Tema.baris(form, g, 1, "Nama", txtNama);
        Tema.baris(form, g, 2, "Harga", txtHarga);
        Tema.baris(form, g, 3, "Stok", txtStok);
        Tema.baris(form, g, 4, "Jenis", cmbJenis);

        JButton btnSimpan = Tema.utama("Simpan");
        JButton btnUbah = Tema.biasa("Ubah");
        JButton btnHapus = Tema.bahaya("Hapus");
        JButton btnBersih = Tema.biasa("Bersihkan");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);
        g.gridx = 0;
        g.gridy = 5;
        g.gridwidth = 2;
        g.insets = new Insets(10, 0, 10, 0);
        form.add(tombol, g);
        g.gridwidth = 1;
        g.insets = new Insets(5, 4, 5, 4);
        Tema.baris(form, g, 6, "Cari", txtCari);

        Tema.tabel(tblItem);
        tblItem.setFillsViewportHeight(true);
        tblItem.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblItem.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblItem.getColumnModel().getColumn(1).setPreferredWidth(200);
        tblItem.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblItem.getColumnModel().getColumn(3).setPreferredWidth(50);
        tblItem.getColumnModel().getColumn(4).setPreferredWidth(100);
        tblItem.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });

        cmbJenis.addActionListener(e -> aturStok());
        btnSimpan.addActionListener(e -> aksi(this::simpan));
        btnUbah.addActionListener(e -> aksi(this::ubah));
        btnHapus.addActionListener(e -> aksi(this::hapus));
        btnBersih.addActionListener(e -> bersihkan());

        // Cari otomatis saat mengetik, ditunda 300 ms agar tidak query tiap huruf
        Timer tunda = new Timer(300, e -> aksi(this::muatTabel));
        tunda.setRepeats(false);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                tunda.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                tunda.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                tunda.restart();
            }
        });

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBackground(Color.WHITE);
        tengah.setBorder(new EmptyBorder(8, 20, 20, 20));
        tengah.add(new JScrollPane(tblItem), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        aturStok();
        setSize(640, 620);
        setLocationRelativeTo(null);
        aksi(this::muatTabel);
    }

    private void simpan() throws SQLException {
        dao.simpan(dariForm(0));
        info("Item berhasil disimpan.");
        bersihkan();
        muatTabel();
    }

    private void ubah() throws SQLException {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih item di tabel terlebih dahulu.");
        }
        dao.ubah(dariForm(idTerpilih));
        info("Item berhasil diubah.");
        bersihkan();
        muatTabel();
    }

    private void hapus() throws SQLException {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih item di tabel terlebih dahulu.");
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus item terpilih?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        dao.hapus(idTerpilih);
        bersihkan();
        muatTabel();
    }

    private void muatTabel() throws SQLException {
        List<ItemServis> data = dao.cari(txtCari.getText().trim());
        tampil.clear();
        tampil.addAll(data);
        model.setRowCount(0);
        for (ItemServis i : data) {
            model.addRow(new Object[] {i.getKode(), i.getNama(), rupiah.format(i.getHarga()),
                i instanceof Sparepart s ? String.valueOf(s.getStok()) : "-", i.getJenis()});
        }
    }

    // Setter model melempar IllegalArgumentException bila input tidak sah (kode/nama kosong, harga <= 0, stok < 0)
    private ItemServis dariForm(int id) {
        String kode = txtKode.getText().trim();
        if (kode.length() > MAKS_KODE) {
            throw new IllegalArgumentException("Kode maksimal " + MAKS_KODE + " karakter.");
        }
        String nama = txtNama.getText();
        BigDecimal harga = parseHarga(txtHarga.getText());
        if ("SPAREPART".equals(cmbJenis.getSelectedItem())) {
            return new Sparepart(id, kode, nama, harga, parseStok(txtStok.getText()));
        }
        return new Jasa(id, kode, nama, harga);
    }

    private static BigDecimal parseHarga(String teks) {
        try {
            return new BigDecimal(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka.");
        }
    }

    private static int parseStok(String teks) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat.");
        }
    }

    // Jasa tidak memakai stok: kolom dimatikan
    private void aturStok() {
        boolean sparepart = "SPAREPART".equals(cmbJenis.getSelectedItem());
        txtStok.setEnabled(sparepart);
        if (!sparepart) {
            txtStok.setText("");
        }
    }

    private void isiFormDariBaris() {
        int r = tblItem.getSelectedRow();
        if (r < 0 || r >= tampil.size()) {
            return;
        }
        ItemServis i = tampil.get(r);
        idTerpilih = i.getIdItem();
        txtKode.setText(i.getKode());
        txtNama.setText(i.getNama());
        txtHarga.setText(i.getHarga().stripTrailingZeros().toPlainString());
        cmbJenis.setSelectedItem(i.getJenis()); // memicu aturStok(), jadi stok diisi sesudahnya
        txtStok.setText(i instanceof Sparepart s ? String.valueOf(s.getStok()) : "");
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        cmbJenis.setSelectedIndex(0);
        tblItem.clearSelection();
    }

    private void aksi(Aksi a) {
        try {
            a.jalankan();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Item masih dipakai transaksi servis atau melanggar aturan database.",
                    "Tidak dapat diproses", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}
