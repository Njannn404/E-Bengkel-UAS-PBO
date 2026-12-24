package ebengkel.model;

import java.math.BigDecimal;

// [OOP: Composition & Association] Bagian dari Servis (composition), sekaligus merujuk satu ItemServis
// (association). Dipetakan ke tabel detail_servis.
/**
 * Satu baris item dalam sebuah Servis.
 * Composition: constructor package-private, jadi hanya Servis yang dapat membuatnya.
 */
public class DetailServis {
    // [OOP: Encapsulation] private final: baris nota tidak dapat diubah setelah dibuat.
    private final ItemServis item;
    private final int jumlah;
    private final BigDecimal hargaSatuan;

    // [OOP: Access Modifier - package-private] Tanpa kata public, form dan DAO tidak bisa membuat detail sendiri.
    // this. membedakan atribut object dari parameter. Harga disalin ke hargaSatuan saat transaksi.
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
