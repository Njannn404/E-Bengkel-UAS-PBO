package ebengkel.model;

import java.math.BigDecimal;

/** Pelanggan member: diskon 10% dari total servis. */
public class Member extends Pelanggan {
    private static final BigDecimal DISKON_MEMBER = new BigDecimal("0.10");

    public Member() {
        super();
    }

    public Member(int idPelanggan, String nama, String noHp) {
        super(idPelanggan, nama, noHp);
    }

    public Member(String nama, String noHp) {
        super(nama, noHp);
    }

    @Override
    public BigDecimal getDiskon() {
        return DISKON_MEMBER;
    }

    @Override
    public String getJenis() {
        return "MEMBER";
    }
}
