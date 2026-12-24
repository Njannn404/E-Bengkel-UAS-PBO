package ebengkel.model;

import java.math.BigDecimal;

// [OOP: Inheritance - Subclass, extends] Jenis pelanggan Member (diskon 10%).
/** Pelanggan member: diskon 10% dari total servis. */
public class Member extends Pelanggan {
    // [OOP: Maintainability] Konstanta: tarif diskon diubah di satu tempat.
    private static final BigDecimal DISKON_MEMBER = new BigDecimal("0.10");

    /**
     * [OOP: Constructor & super] Ketiga constructor meneruskan data ke Pelanggan lewat super(...).
     */
    public Member() {
        super();
    }

    public Member(int idPelanggan, String nama, String noHp) {
        super(idPelanggan, nama, noHp);
    }

    public Member(String nama, String noHp) {
        super(nama, noHp);
    }

    // [OOP: Polymorphism - Overriding] Aturan diskon 10%. Servis cukup memanggil pelanggan.getDiskon().
    @Override
    public BigDecimal getDiskon() {
        return DISKON_MEMBER;
    }

    @Override
    public String getJenis() {
        return "MEMBER";
    }
}
