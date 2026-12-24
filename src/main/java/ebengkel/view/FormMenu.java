package ebengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import ebengkel.dao.ItemServisDao;
import ebengkel.dao.PelangganDao;
import ebengkel.dao.ServisDao;
import ebengkel.model.Petugas;

// [OOP: Java GUI] Jendela utama; menyimpan object Petugas yang sedang login (association).
/**
 * Jendela utama (sketsa 2): menu samping + area isi. Form master dan transaksi ditanam di area isi
 * dan dibuat ulang tiap dibuka, sehingga datanya selalu segar.
 */
public class FormMenu extends JFrame {
    private final Petugas petugas;
    private final JPanel isi = new JPanel(new BorderLayout());
    private final Tema.Nav navDashboard = new Tema.Nav("Dashboard");
    private final Tema.Nav navPelanggan = new Tema.Nav("Data Pelanggan");
    private final Tema.Nav navItem = new Tema.Nav("Data Item Servis");
    private final Tema.Nav navServis = new Tema.Nav("Transaksi Servis");
    private final Tema.Nav navLaporan = new Tema.Nav("Laporan");
    private final Tema.Nav navLogout = new Tema.Nav("Logout");
    private final Tema.Nav[] semuaNav = {navDashboard, navPelanggan, navItem, navServis, navLaporan};

    // [OOP: Interface] Kontrak kecil untuk kartu statistik.
    private interface Hitung {
        int ambil() throws SQLException;
    }

    public FormMenu(Petugas petugas) {
        super("E-Bengkel");
        this.petugas = petugas;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.add(barisAtas(), BorderLayout.NORTH);
        isi.setBackground(Tema.LATAR);
        kanan.add(isi, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(sidebar(), BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);

        // [OOP: Modularitas] Tiap menu memuat panel form tersendiri.
        navDashboard.addActionListener(
                e -> buka(navDashboard, "Dashboard", "Ikhtisar data sistem", this::dashboard));
        navPelanggan.addActionListener(
                e -> buka(navPelanggan, "Data Pelanggan", "Kelola data pelanggan bengkel", FormPelanggan::new));
        navItem.addActionListener(
                e -> buka(navItem, "Data Item Servis", "Kelola daftar layanan dan sparepart", FormItem::new));
        navServis.addActionListener(
                e -> buka(navServis, "Transaksi Servis", "Catat servis motor, item, dan total biaya",
                        () -> new FormServis(petugas)));
        navLaporan.addActionListener(
                e -> buka(navLaporan, "Laporan", "Bukti servis dan rekap per periode", FormLaporan::new));
        navLogout.addActionListener(e -> {
            new FormLogin().setVisible(true);
            dispose();
        });

        setSize(1120, 700);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        navDashboard.doClick();
    }

    private JPanel sidebar() {
        JPanel s = new JPanel(new BorderLayout());
        s.setBackground(Tema.NAVY);
        s.setPreferredSize(new Dimension(230, 0));

        JPanel merek = new JPanel(new GridBagLayout());
        merek.setOpaque(false);
        merek.setBorder(new EmptyBorder(24, 0, 20, 0));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(2, 0, 2, 0);
        merek.add(Tema.logo(54, Color.WHITE), g);
        JLabel nama = new JLabel("E-BENGKEL");
        nama.setForeground(Color.WHITE);
        nama.setFont(nama.getFont().deriveFont(Font.BOLD, 19f));
        merek.add(nama, g);
        s.add(merek, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(0, 14, 0, 14));
        for (Tema.Nav n : new Tema.Nav[] {navDashboard, navPelanggan, navItem, navServis, navLaporan, navLogout}) {
            n.setAlignmentX(0f);
            n.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            menu.add(n);
            menu.add(Box.createVerticalStrut(6));
        }
        s.add(menu, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(10, 0));
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 40)),
                new EmptyBorder(16, 18, 16, 18)));
        bawah.add(Tema.avatar(petugas.getNama(), 38), BorderLayout.WEST);
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        JLabel selamat = new JLabel("Selamat datang,");
        selamat.setForeground(new Color(0xB9CDEE));
        selamat.setFont(selamat.getFont().deriveFont(11f));
        JLabel nm = new JLabel(petugas.getNama());
        nm.setForeground(Color.WHITE);
        nm.setFont(nm.getFont().deriveFont(Font.BOLD, 13f));
        teks.add(selamat);
        teks.add(nm);
        bawah.add(teks, BorderLayout.CENTER);
        s.add(bawah, BorderLayout.SOUTH);
        return s;
    }

    private JPanel barisAtas() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE3E9F2)), new EmptyBorder(10, 24, 10, 24)));
        JPanel pengguna = new JPanel(new BorderLayout(10, 0));
        pengguna.setOpaque(false);
        pengguna.add(Tema.avatar(petugas.getNama(), 30), BorderLayout.WEST);
        JLabel nm = Tema.label(petugas.getNama());
        pengguna.add(nm, BorderLayout.CENTER);
        p.add(pengguna, BorderLayout.EAST);
        return p;
    }

    // [OOP: Polymorphism & Reusability] Supplier menerima panel apa pun turunan JComponent.
    /** Ganti isi halaman: judul + subjudul di atas, konten di bawahnya. */
    private void buka(Tema.Nav aktif, String judul, String sub, Supplier<? extends JComponent> konten) {
        for (Tema.Nav n : semuaNav) {
            n.setAktif(n == aktif);
        }
        JPanel halaman = new JPanel(new BorderLayout(0, 16));
        halaman.setOpaque(false);
        halaman.setBorder(new EmptyBorder(22, 28, 24, 28));
        JPanel kepala = new JPanel(new GridLayout(2, 1, 0, 2));
        kepala.setOpaque(false);
        JLabel j = new JLabel(judul);
        j.setFont(j.getFont().deriveFont(Font.BOLD, 24f));
        j.setForeground(Tema.NAVY);
        kepala.add(j);
        kepala.add(Tema.teksAbu(sub, 13f));
        halaman.add(kepala, BorderLayout.NORTH);
        halaman.add(konten.get(), BorderLayout.CENTER);
        isi.removeAll();
        isi.add(halaman, BorderLayout.CENTER);
        isi.revalidate();
        isi.repaint();
    }

    private JComponent dashboard() {
        JPanel p = new JPanel(new BorderLayout(0, 22));
        p.setOpaque(false);

        JPanel kartu = new JPanel(new GridLayout(1, 4, 16, 0));
        kartu.setOpaque(false);
        kartu.setPreferredSize(new Dimension(0, 130));
        kartu.add(new Kartu("Pelanggan", angka(() -> new PelangganDao().cariSemua().size()), "Total Pelanggan",
                new Color(0x2F7BE8), new Color(0x1F5FBF)));
        kartu.add(new Kartu("Item Servis", angka(() -> new ItemServisDao().cariSemua().size()), "Jasa dan Sparepart",
                new Color(0x2DBE8D), new Color(0x1E9C72)));
        kartu.add(new Kartu("Servis", angka(() -> new ServisDao().jumlah()), "Total Transaksi",
                new Color(0xF5A623), new Color(0xE08A00)));
        kartu.add(new Kartu("Laporan", "2", "Bukti servis dan rekap", new Color(0x8E5BE8), new Color(0x7040C8)));
        p.add(kartu, BorderLayout.NORTH);

        JPanel banner = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0xDCE9FB), getWidth(), 0, new Color(0xF4F8FE)));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(26, 36, 26, 36));
        JPanel teks = new JPanel(new GridLayout(0, 1, 0, 6));
        teks.setOpaque(false);
        JLabel judul = new JLabel("E-BENGKEL");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 30f));
        judul.setForeground(Tema.NAVY);
        JLabel sub = new JLabel("Sistem Informasi Servis Motor");
        sub.setFont(sub.getFont().deriveFont(Font.BOLD, 16f));
        sub.setForeground(Tema.BIRU);
        teks.add(judul);
        teks.add(sub);
        teks.add(Tema.teksAbu("Kelola data pelanggan, servis, dan stok dengan lebih mudah dan cepat.", 13f));
        JButton mulai = Tema.utama("Mulai Mengelola  >");
        mulai.addActionListener(e -> navServis.doClick());
        JPanel tombol = new JPanel(new BorderLayout());
        tombol.setOpaque(false);
        tombol.setBorder(new EmptyBorder(10, 0, 0, 0));
        tombol.add(mulai, BorderLayout.WEST);
        teks.add(tombol);
        GridBagConstraints g = new GridBagConstraints();
        g.weightx = 1;
        g.anchor = GridBagConstraints.WEST;
        banner.add(teks, g);
        g.weightx = 0;
        g.anchor = GridBagConstraints.EAST;
        banner.add(Tema.logo(170, new Color(31, 95, 191, 40)), g);
        p.add(banner, BorderLayout.CENTER);
        return p;
    }

    /** Hasil hitung sebagai teks; "-" bila database tidak terjangkau (dashboard tetap tampil). */
    private static String angka(Hitung h) {
        try {
            return String.valueOf(h.ambil());
        } catch (SQLException e) {
            return "-";
        }
    }

    // [OOP: Inheritance] Komponen kartu buatan sendiri, dipakai berulang di dashboard.
    /** Kartu statistik berwarna dengan sudut membulat. */
    private static final class Kartu extends JPanel {
        private final Color atas;
        private final Color bawah;

        Kartu(String judul, String nilai, String keterangan, Color atas, Color bawah) {
            super(new GridLayout(0, 1, 0, 0));
            this.atas = atas;
            this.bawah = bawah;
            setOpaque(false);
            setBorder(new EmptyBorder(14, 18, 14, 18));
            add(putih(judul, Font.BOLD, 14f));
            add(putih(nilai, Font.BOLD, 34f));
            add(putih(keterangan, Font.PLAIN, 12f));
        }

        private static JLabel putih(String t, int gaya, float ukuran) {
            JLabel l = new JLabel(t);
            l.setForeground(Color.WHITE);
            l.setFont(l.getFont().deriveFont(gaya, ukuran));
            return l;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, atas, getWidth(), getHeight(), bawah));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
        }
    }
}
