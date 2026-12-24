package ebengkel.model;

import java.math.BigDecimal;

// [OOP: Inheritance - Subclass, extends] Jenis pelanggan Reguler (tanpa diskon).
/** Pelanggan biasa: tanpa diskon. */
public class Reguler extends Pelanggan {

    /**
     * [OOP: Constructor & super] Ketiga constructor meneruskan data ke Pelanggan lewat super(...).
     */
    public Reguler() {
        super();
    }

    public Reguler(int idPelanggan, String nama, String noHp) {
        super(idPelanggan, nama, noHp);
    }

    public Reguler(String nama, String noHp) {
        super(nama, noHp);
    }

    // [OOP: Polymorphism - Overriding] Aturan tanpa diskon. Servis cukup memanggil pelanggan.getDiskon().
    @Override
    public BigDecimal getDiskon() {
        return BigDecimal.ZERO;
    }

    @Override
    public String getJenis() {
        return "REGULER";
    }
}
