package ebengkel.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi servis.
 * - Composition dengan DetailServis (dibuat dan dikelola di sini).
 * - Aggregation dengan Pelanggan (pelanggan tetap ada walau servis dihapus).
 * - Association dengan Petugas.
 */
public class Servis {
    private String noServis;
    private LocalDate tanggal;
    private String noPolisi;
    private String keluhan;
    private String status = "SELESAI";
    private Pelanggan pelanggan;
    private Petugas petugas;
    private final List<DetailServis> daftarDetail = new ArrayList<>();

    public Servis() {
        this.tanggal = LocalDate.now();
    }

    public Servis(String noServis, LocalDate tanggal, String noPolisi, String keluhan,
                  Pelanggan pelanggan, Petugas petugas) {
        setNoServis(noServis);
        setTanggal(tanggal);
        setNoPolisi(noPolisi);
        this.keluhan = keluhan;
        setPelanggan(pelanggan);
        setPetugas(petugas);
    }

    // F1: overloading method, dipakai di Main dan test
    public void tambahItem(ItemServis item, int jumlah) {
        DetailServis detail = new DetailServis(item, jumlah);
        for (DetailServis d : daftarDetail) {
            if (d.getItem().getKode().equals(item.getKode())) {
                throw new IllegalArgumentException("Item " + item.getKode() + " sudah ada di servis ini.");
            }
        }
        daftarDetail.add(detail);
    }

    public void tambahItem(ItemServis item) {
        tambahItem(item, 1);
    }

    /** F4: loop atas ItemServis (upcasting), tanpa instanceof atau if jenis. */
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailServis d : daftarDetail) {
            total = total.add(d.getSubtotal());
        }
        return total;
    }

    public BigDecimal getDiskon() {
        if (pelanggan == null) {
            throw new IllegalStateException("Pelanggan belum dipilih.");
        }
        return getTotal().multiply(pelanggan.getDiskon()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalBayar() {
        return getTotal().subtract(getDiskon());
    }

    public List<DetailServis> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public String getNoServis() {
        return noServis;
    }

    public void setNoServis(String noServis) {
        if (noServis == null || noServis.isBlank()) {
            throw new IllegalArgumentException("No. servis wajib diisi.");
        }
        this.noServis = noServis.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        if (noPolisi == null || noPolisi.isBlank()) {
            throw new IllegalArgumentException("No. polisi wajib diisi.");
        }
        this.noPolisi = noPolisi.trim().toUpperCase();
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status wajib diisi.");
        }
        this.status = status.trim().toUpperCase();
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas wajib ada.");
        }
        this.petugas = petugas;
    }
}
