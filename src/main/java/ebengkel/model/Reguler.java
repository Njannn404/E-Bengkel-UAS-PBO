package ebengkel.model;

import java.math.BigDecimal;

/** Pelanggan biasa: tanpa diskon. */
public class Reguler extends Pelanggan {

    public Reguler() {
        super();
    }

    public Reguler(int idPelanggan, String nama, String noHp) {
        super(idPelanggan, nama, noHp);
    }

    public Reguler(String nama, String noHp) {
        super(nama, noHp);
    }

    @Override
    public BigDecimal getDiskon() {
        return BigDecimal.ZERO;
    }

    @Override
    public String getJenis() {
        return "REGULER";
    }
}
