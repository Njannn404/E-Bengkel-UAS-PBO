package ebengkel;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import ebengkel.model.ItemServis;
import ebengkel.model.Jasa;
import ebengkel.model.Member;
import ebengkel.model.Pelanggan;
import ebengkel.model.Petugas;
import ebengkel.model.Reguler;
import ebengkel.model.Servis;
import ebengkel.model.Sparepart;
import ebengkel.model.DetailServis;

/** Demo Hari 1: inheritance, polymorphism, overloading, dan validasi di konsol. */
public class Main {
    private static final NumberFormat RUPIAH =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    public static void main(String[] args) {
        Petugas petugas = new Petugas(1, "admin", "admin123", "Admin Bengkel");

        // Upcasting: variabel bertipe superclass
        Pelanggan budi = new Reguler(1, "Budi Santoso", "081234567890");
        Pelanggan sari = new Member(2, "Sari Wulandari", "081298765432");
        for (Pelanggan p : List.of(budi, sari)) {
            System.out.println(p + " -> diskon " + p.getDiskon().movePointRight(2) + "%");
        }

        ItemServis gantiOli = new Jasa("JSA-001", "Ganti Oli", new BigDecimal("25000"));
        Sparepart oli = new Sparepart("SPR-001", "Oli Mesin 1L", new BigDecimal("55000"), 40);
        ItemServis busi = new Sparepart("SPR-003", "Busi", new BigDecimal("30000"), 30);

        for (Pelanggan pemilik : List.of(budi, sari)) {
            Servis servis = new Servis("SRV-DEMO-" + pemilik.getJenis(), LocalDate.now(),
                    "k 1234 ab", "Mesin kasar", pemilik, petugas);
            servis.tambahItem(gantiOli);      // overload 1: jumlah default 1
            servis.tambahItem(oli, 2);        // overload 2: jumlah eksplisit
            servis.tambahItem(busi, 1);
            cetak(servis);
        }

        // Dynamic binding untuk stok: tanpa instanceof
        for (ItemServis item : List.of(gantiOli, oli, busi)) {
            item.kurangiStok(1);
            System.out.println(item + " perluStok=" + item.perluStok());
        }

        // F2: validasi setter
        try {
            new Sparepart("SPR-009", "Rantai", new BigDecimal("120000"), -1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }

    private static void cetak(Servis servis) {
        System.out.println("\n== " + servis.getNoServis() + " | " + servis.getNoPolisi()
                + " | " + servis.getPelanggan() + " ==");
        for (DetailServis d : servis.getDaftarDetail()) {
            System.out.printf("  %-14s x%d  %s%n", d.getItem().getNama(), d.getJumlah(),
                    RUPIAH.format(d.getSubtotal()));
        }
        System.out.println("  Total      : " + RUPIAH.format(servis.getTotal()));
        System.out.println("  Diskon     : " + RUPIAH.format(servis.getDiskon()));
        System.out.println("  Total bayar: " + RUPIAH.format(servis.getTotalBayar()));
    }
}
