package ebengkel.model;

import java.math.BigDecimal;

// [OOP: Inheritance - Subclass, extends] Sparepart mewarisi kode, nama, dan harga dari ItemServis.
/** Sparepart: memakai stok yang berkurang saat dipakai servis. */
public class Sparepart extends ItemServis {
    // [OOP: Encapsulation] Atribut tambahan khusus subclass; jasa tidak memilikinya.
    private int stok;

    /**
     * [OOP: super] super() meneruskan pembentukan object ke constructor superclass.
     */
    public Sparepart() {
        super();
    }

    /**
     * [OOP: super & Overloading] super(...) mengisi bagian induk, lalu stok diisi lewat setter tervalidasi.
     */
    public Sparepart(int idItem, String kode, String nama, BigDecimal harga, int stok) {
        super(idItem, kode, nama, harga);
        setStok(stok);
    }

    public Sparepart(String kode, String nama, BigDecimal harga, int stok) {
        this(0, kode, nama, harga, stok);
    }

    /**
     * [OOP: Getter/Setter] Stok dibaca bebas, tetapi nilai negatif ditolak saat ditulis.
     */
    public int getStok() {
        return stok;
    }

    // F2: stok negatif ditolak
    public final void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    // [OOP: Polymorphism - Overriding] Biaya sparepart: harga dikali jumlah (parameter masuk, BigDecimal keluar).
    @Override
    public BigDecimal hitungBiaya(int jumlah) {
        pastikanJumlahValid(jumlah);
        return getHarga().multiply(BigDecimal.valueOf(jumlah));
    }

    @Override
    public boolean perluStok() {
        return true;
    }

    // [OOP: Overriding & Validasi] Hanya sparepart yang benar-benar berkurang, dan tidak boleh melebihi persediaan.
    @Override
    public void kurangiStok(int jumlah) {
        pastikanJumlahValid(jumlah);
        if (jumlah > stok) {
            throw new IllegalArgumentException(
                    "Stok " + getNama() + " tidak cukup (tersedia " + stok + ").");
        }
        stok -= jumlah;
    }

    // [OOP: Pemetaan Class-Tabel] Nilai ini disimpan ke kolom item_servis.jenis.
    @Override
    public String getJenis() {
        return "SPAREPART";
    }
}
