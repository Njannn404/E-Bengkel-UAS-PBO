package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import ebengkel.dao.PelangganDao;
import ebengkel.model.Member;
import ebengkel.model.Pelanggan;
import ebengkel.model.Reguler;

/** CRUD master Pelanggan. Tidak ada SQL di sini: semuanya lewat PelangganDao. */
public class FormPelanggan extends JFrame {
    private final PelangganDao dao = new PelangganDao();
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNoHp = new JTextField(20);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"REGULER", "MEMBER"});
    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {"SEMUA", "REGULER", "MEMBER"});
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
        form.setBorder(new EmptyBorder(10, 10, 0, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = 0;
        form.add(new JLabel("Nama"), g);
        g.gridx = 1;
        form.add(txtNama, g);
        g.gridx = 0;
        g.gridy = 1;
        form.add(new JLabel("No. HP"), g);
        g.gridx = 1;
        form.add(txtNoHp, g);
        g.gridx = 0;
        g.gridy = 2;
        form.add(new JLabel("Jenis"), g);
        g.gridx = 1;
        form.add(cmbJenis, g);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        form.add(tombol, g);

        JButton btnCari = new JButton("Cari");
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari"));
        cari.add(txtCari);
        cari.add(cmbFilter);
        cari.add(btnCari);
        g.gridy = 4;
        form.add(cari, g);

        tblPelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });

        btnSimpan.addActionListener(e -> aksi(this::simpan));
        btnUbah.addActionListener(e -> aksi(this::ubah));
        btnHapus.addActionListener(e -> aksi(this::hapus));
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> aksi(this::muatTabel));
        txtCari.addActionListener(e -> aksi(this::muatTabel));
        cmbFilter.addActionListener(e -> aksi(this::muatTabel));

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tblPelanggan), BorderLayout.CENTER);
        setSize(560, 520);
        setLocationRelativeTo(null);
        aksi(this::muatTabel);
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
        String kata = txtCari.getText().trim();
        String filter = (String) cmbFilter.getSelectedItem();
        List<Pelanggan> data = "SEMUA".equals(filter) ? dao.cari(kata) : dao.cari(kata, filter);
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
