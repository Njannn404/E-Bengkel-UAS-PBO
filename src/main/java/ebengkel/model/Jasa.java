package ebengkel.model;

import java.math.BigDecimal;

/** Jasa servis: tidak memakai stok. */
public class Jasa extends ItemServis {

    public Jasa() {
        super();
    }

    public Jasa(int idItem, String kode, String nama, BigDecimal harga) {
        super(idItem, kode, nama, harga);
    }

    public Jasa(String kode, String nama, BigDecimal harga) {
        super(kode, nama, harga);
    }

    @Override
    public BigDecimal hitungBiaya(int jumlah) {
        pastikanJumlahValid(jumlah);
        return getHarga().multiply(BigDecimal.valueOf(jumlah));
    }

    @Override
    public boolean perluStok() {
        return false;
    }

    @Override
    public void kurangiStok(int jumlah) {
        // jasa tidak punya stok
    }

    @Override
    public String getJenis() {
        return "JASA";
    }
}
