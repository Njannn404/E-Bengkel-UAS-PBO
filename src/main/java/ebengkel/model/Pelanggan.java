package ebengkel.model;

import java.math.BigDecimal;

// [OOP: Inheritance - Superclass | Abstraction] Induk Reguler dan Member: identitas sama, diskon berbeda.
// [OOP: Pemetaan Class-Tabel] Dipetakan ke tabel pelanggan dengan kolom jenis sebagai pembeda.
/**
 * Superclass abstract untuk aktor pelanggan (F3).
 * Subclass menentukan diskon lewat overriding (F4).
 */
public abstract class Pelanggan {
    // [OOP: Encapsulation - private] Identitas pelanggan terlindung dari perubahan sembarangan.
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

    /**
     * [OOP: Getter/Setter] id diisi DAO setelah INSERT menghasilkan AUTO_INCREMENT.
     */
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

    // [OOP: Validasi Input] Nomor HP opsional; bila diisi wajib 8 sampai 15 digit (tanda + diperbolehkan).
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

    /**
     * [OOP: Overriding] Teks yang tampil pada pilihan pelanggan di form transaksi.
     */
    @Override
    public String toString() {
        return getJenis() + " - " + nama;
    }
}
