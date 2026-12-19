package ebengkel.model;

import java.math.BigDecimal;

/**
 * Superclass abstract untuk aktor pelanggan (F3).
 * Subclass menentukan diskon lewat overriding (F4).
 */
public abstract class Pelanggan {
    private int idPelanggan;
    private String nama;
    private String noHp;

    // F1: constructor kosong
    protected Pelanggan() {
    }

    // F1: constructor berparameter
    protected Pelanggan(int idPelanggan, String nama, String noHp) {
        this.idPelanggan = idPelanggan;
        setNama(nama);
        setNoHp(noHp);
    }

    // F1: overloading constructor (pelanggan baru belum punya id)
    protected Pelanggan(String nama, String noHp) {
        this(0, nama, noHp);
    }

    /** Persentase diskon sebagai pecahan, mis. 0.10 = 10%. */
    public abstract BigDecimal getDiskon();

    /** Nilai kolom pelanggan.jenis di database. */
    public abstract String getJenis();

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    // F2: setter menolak nilai tidak sah
    public final void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public final void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            this.noHp = null;
            return;
        }
        String bersih = noHp.trim();
        if (!bersih.matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException("No. HP harus 8-15 digit angka.");
        }
        this.noHp = bersih;
    }

    @Override
    public String toString() {
        return getJenis() + " - " + nama;
    }
}
