package ebengkel.model;

import java.math.BigDecimal;

// [OOP: Inheritance - Superclass | Abstraction] Induk Jasa dan Sparepart. abstract: "item" umum tidak dapat
// dibuat langsung karena di bengkel selalu berupa jasa atau barang.
// [OOP: Pemetaan Class-Tabel] Seluruh hierarki disimpan di tabel item_servis, dibedakan kolom jenis.
/**
 * Superclass abstract untuk objek yang dijual di bengkel: jasa atau sparepart (F3).
 * Biaya dan pengurangan stok diatur subclass lewat overriding (F4), sehingga
 * pemanggil tidak perlu instanceof atau if jenis.
 */
public abstract class ItemServis {
    // [OOP: Encapsulation - private] Data item hanya berubah lewat method, sehingga harga atau kode kosong tidak masuk.
    private int idItem;
    private String kode;
    private String nama;
    private BigDecimal harga;

    /**
     * [OOP: Constructor - protected] Hanya subclass (dan satu package) yang memakainya.
     */
    protected ItemServis() {
    }

    /**
     * [OOP: Constructor & Parameter] Mengisi data dari database. Setter dipanggil agar validasi tetap berlaku.
     */
    protected ItemServis(int idItem, String kode, String nama, BigDecimal harga) {
        this.idItem = idItem;
        setKode(kode);
        setNama(nama);
        setHarga(harga);
    }

    /**
     * [OOP: Overloading Constructor] Item baru belum memiliki id. this(...) memakai ulang constructor lengkap.
     */
    protected ItemServis(String kode, String nama, BigDecimal harga) {
        this(0, kode, nama, harga);
    }

    // [OOP: Polymorphism] Kontrak yang wajib di-override. DetailServis memanggilnya tanpa tahu jenis item.
    /** Biaya untuk sejumlah unit item ini. */
    public abstract BigDecimal hitungBiaya(int jumlah);

    /** True bila item memakai stok (sparepart). */
    public abstract boolean perluStok();

    /** Mengurangi stok; jasa tidak melakukan apa pun. */
    public abstract void kurangiStok(int jumlah);

    /** Nilai kolom item_servis.jenis di database. */
    public abstract String getJenis();

    /**
     * [OOP: Reusability & Validasi Input] Aturan jumlah ditulis sekali, dipakai kedua subclass.
     */
    protected static void pastikanJumlahValid(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
    }

    /**
     * [OOP: Getter/Setter] Akses terkendali ke atribut private. Setter teks dan harga sekaligus memvalidasi.
     */
    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public String getKode() {
        return kode;
    }

    /**
     * [OOP: Encapsulation & Validasi] final: subclass tidak bisa melemahkan aturan yang dipanggil constructor.
     */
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

    /**
     * [OOP: Overriding] Mengganti toString() bawaan Object agar JComboBox menampilkan kode dan nama item.
     */
    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
