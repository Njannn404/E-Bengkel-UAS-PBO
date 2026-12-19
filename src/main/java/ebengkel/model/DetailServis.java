package ebengkel.model;

import java.math.BigDecimal;

/**
 * Satu baris item dalam sebuah Servis.
 * Composition: constructor package-private, jadi hanya Servis yang dapat membuatnya.
 */
public class DetailServis {
    private final ItemServis item;
    private final int jumlah;
    private final BigDecimal hargaSatuan;

    DetailServis(ItemServis item, int jumlah) {
        if (item == null) {
            throw new IllegalArgumentException("Item wajib dipilih.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        this.item = item;
        this.jumlah = jumlah;
        this.hargaSatuan = item.getHarga();
    }

    public ItemServis getItem() {
        return item;
    }

    public int getJumlah() {
        return jumlah;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    /** Dinamis: biaya dihitung oleh subclass ItemServis (polymorphism). */
    public BigDecimal getSubtotal() {
        return item.hitungBiaya(jumlah);
    }
}
