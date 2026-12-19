package ebengkel.model;

import java.math.BigDecimal;

/** Sparepart: memakai stok yang berkurang saat dipakai servis. */
public class Sparepart extends ItemServis {
    private int stok;

    public Sparepart() {
        super();
    }

    public Sparepart(int idItem, String kode, String nama, BigDecimal harga, int stok) {
        super(idItem, kode, nama, harga);
        setStok(stok);
    }

    public Sparepart(String kode, String nama, BigDecimal harga, int stok) {
        this(0, kode, nama, harga, stok);
    }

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

    @Override
    public BigDecimal hitungBiaya(int jumlah) {
        pastikanJumlahValid(jumlah);
        return getHarga().multiply(BigDecimal.valueOf(jumlah));
    }

    @Override
    public boolean perluStok() {
        return true;
    }

    @Override
    public void kurangiStok(int jumlah) {
        pastikanJumlahValid(jumlah);
        if (jumlah > stok) {
            throw new IllegalArgumentException(
                    "Stok " + getNama() + " tidak cukup (tersedia " + stok + ").");
        }
        stok -= jumlah;
    }

    @Override
    public String getJenis() {
        return "SPAREPART";
    }
}
