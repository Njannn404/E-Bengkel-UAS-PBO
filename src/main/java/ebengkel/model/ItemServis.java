package ebengkel.model;

import java.math.BigDecimal;

/**
 * Superclass abstract untuk objek yang dijual di bengkel: jasa atau sparepart (F3).
 * Biaya dan pengurangan stok diatur subclass lewat overriding (F4), sehingga
 * pemanggil tidak perlu instanceof atau if jenis.
 */
public abstract class ItemServis {
    private int idItem;
    private String kode;
    private String nama;
    private BigDecimal harga;

    protected ItemServis() {
    }

    protected ItemServis(int idItem, String kode, String nama, BigDecimal harga) {
        this.idItem = idItem;
        setKode(kode);
        setNama(nama);
        setHarga(harga);
    }

    protected ItemServis(String kode, String nama, BigDecimal harga) {
        this(0, kode, nama, harga);
    }

    /** Biaya untuk sejumlah unit item ini. */
    public abstract BigDecimal hitungBiaya(int jumlah);

    /** True bila item memakai stok (sparepart). */
    public abstract boolean perluStok();

    /** Mengurangi stok; jasa tidak melakukan apa pun. */
    public abstract void kurangiStok(int jumlah);

    /** Nilai kolom item_servis.jenis di database. */
    public abstract String getJenis();

    protected static void pastikanJumlahValid(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public String getKode() {
        return kode;
    }

    public final void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode item wajib diisi.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama item wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public final void setHarga(BigDecimal harga) {
        if (harga == null || harga.signum() <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        this.harga = harga;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
