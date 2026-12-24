package ebengkel.model;

import java.math.BigDecimal;

// [OOP: Inheritance - Subclass, extends] Jasa mewarisi kode, nama, dan harga dari ItemServis.
/** Jasa servis: tidak memakai stok. */
public class Jasa extends ItemServis {

    /**
     * [OOP: super] super() meneruskan pembentukan object ke constructor superclass.
     */
    public Jasa() {
        super();
    }

    /**
     * [OOP: super & Overloading] Versi lengkap (dari database) dan versi tanpa id (data baru).
     */
    public Jasa(int idItem, String kode, String nama, BigDecimal harga) {
        super(idItem, kode, nama, harga);
    }

    public Jasa(String kode, String nama, BigDecimal harga) {
        super(kode, nama, harga);
    }

    // [OOP: Polymorphism - Overriding] Biaya jasa: harga dikali jumlah (parameter masuk, BigDecimal keluar).
    @Override
    public BigDecimal hitungBiaya(int jumlah) {
        pastikanJumlahValid(jumlah);
        return getHarga().multiply(BigDecimal.valueOf(jumlah));
    }

    @Override
    public boolean perluStok() {
        return false;
    }

    // [OOP: Dynamic Binding] Sengaja kosong. Pemanggil tidak perlu memeriksa apakah item punya stok.
    @Override
    public void kurangiStok(int jumlah) {
        // jasa tidak punya stok
    }

    // [OOP: Pemetaan Class-Tabel] Nilai ini disimpan ke kolom item_servis.jenis.
    @Override
    public String getJenis() {
        return "JASA";
    }
}
