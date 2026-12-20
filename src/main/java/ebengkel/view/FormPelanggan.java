package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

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

import ebengkel.dao.PelangganDao;
import ebengkel.model.Member;
import ebengkel.model.Pelanggan;
import ebengkel.model.Reguler;

/** CRUD master Pelanggan (sketsa 3). Tidak ada SQL di sini: semuanya lewat PelangganDao. */
public class FormPelanggan extends JFrame {
    private final PelangganDao dao = new PelangganDao();
    private final JTextField txtNama = new JTextField(24);
    private final JTextField txtNoHp = new JTextField(24);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"REGULER", "MEMBER"});
    private final JTextField txtCari = Tema.kolomHint(24, "ketik nama / no. HP");
    private final DefaultTableModel model = new DefaultTableModel(new String[] {"ID", "Nama", "No. HP", "Jenis"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tblPelanggan = new JTable(model);
    private int idTerpilih = 0;

    private interface Aksi {
        void jalankan() throws SQLException;
    }

    public FormPelanggan() {
        super("Data Pelanggan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 20, 4, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        baris(form, g, 0, "Nama", txtNama);
        baris(form, g, 1, "No. HP", txtNoHp);
        baris(form, g, 2, "Jenis", cmbJenis);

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
        g.gridy = 3;
        g.gridwidth = 2;
        g.insets = new Insets(10, 0, 10, 0);
        form.add(tombol, g);
        g.gridwidth = 1;
        g.insets = new Insets(5, 4, 5, 4);
        baris(form, g, 4, "Cari", txtCari);

        Tema.tabel(tblPelanggan);
        tblPelanggan.setFillsViewportHeight(true); // area kosong di bawah baris ikut putih
        tblPelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPelanggan.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblPelanggan.getColumnModel().getColumn(1).setPreferredWidth(200);
        tblPelanggan.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblPelanggan.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblPelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });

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
        tengah.add(new JScrollPane(tblPelanggan), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        setSize(560, 540);
        setLocationRelativeTo(null);
        aksi(this::muatTabel);
    }

    private static void baris(JPanel form, GridBagConstraints g, int y, String label, java.awt.Component isi) {
        g.gridx = 0;
        g.gridy = y;
        g.weightx = 0;
        form.add(Tema.label(label), g);
        g.gridx = 1;
        g.weightx = 1;
        form.add(isi, g);
    }

    private void simpan() throws SQLException {
        dao.simpan(dariForm(0));
        info("Pelanggan berhasil disimpan.");
        bersihkan();
        muatTabel();
    }

    private void ubah() throws SQLException {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih pelanggan di tabel terlebih dahulu.");
        }
        dao.ubah(dariForm(idTerpilih));
        info("Pelanggan berhasil diubah.");
        bersihkan();
        muatTabel();
    }

    private void hapus() throws SQLException {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih pelanggan di tabel terlebih dahulu.");
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus pelanggan terpilih?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        dao.hapus(idTerpilih);
        bersihkan();
        muatTabel();
    }

    private void muatTabel() throws SQLException {
        List<Pelanggan> data = dao.cari(txtCari.getText().trim());
        model.setRowCount(0);
        for (Pelanggan p : data) {
            model.addRow(new Object[] {p.getIdPelanggan(), p.getNama(), p.getNoHp() == null ? "" : p.getNoHp(),
                p.getJenis()});
        }
    }

    // Setter model melempar IllegalArgumentException bila input tidak sah (nama kosong, no. HP salah)
    private Pelanggan dariForm(int id) {
        String nama = txtNama.getText();
        String hp = txtNoHp.getText();
        return "MEMBER".equals(cmbJenis.getSelectedItem()) ? new Member(id, nama, hp) : new Reguler(id, nama, hp);
    }

    private void isiFormDariBaris() {
        int r = tblPelanggan.getSelectedRow();
        if (r < 0) {
            return;
        }
        idTerpilih = (Integer) model.getValueAt(r, 0);
        txtNama.setText((String) model.getValueAt(r, 1));
        txtNoHp.setText((String) model.getValueAt(r, 2));
        cmbJenis.setSelectedItem(model.getValueAt(r, 3));
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtNama.setText("");
        txtNoHp.setText("");
        cmbJenis.setSelectedIndex(0);
        tblPelanggan.clearSelection();
    }

    private void aksi(Aksi a) {
        try {
            a.jalankan();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Data masih dipakai transaksi servis atau melanggar aturan database.",
                    "Tidak dapat diproses", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}
