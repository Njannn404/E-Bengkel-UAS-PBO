package ebengkel;

import java.math.BigDecimal;
import java.time.LocalDate;

import ebengkel.model.Jasa;
import ebengkel.model.Member;
import ebengkel.model.Petugas;
import ebengkel.model.Reguler;
import ebengkel.model.Servis;
import ebengkel.model.Sparepart;

// [OOP: Pengujian] Menguji total, diskon, dan penolakan data tidak sah pada model.
/** Self-check model tanpa library tambahan. Jalankan main; gagal = exception. */
public class ModelCheck {
    public static void main(String[] args) {
        Petugas petugas = new Petugas(1, "admin", "x", "Admin");
        Jasa jasa = new Jasa("jsa-001", "Ganti Oli", new BigDecimal("25000"));
        Sparepart oli = new Sparepart("SPR-001", "Oli", new BigDecimal("55000"), 3);

        Servis member = new Servis("S1", LocalDate.now(), "k 1 a", null, new Member("Sari", null), petugas);
        member.tambahItem(jasa);
        member.tambahItem(oli, 2);
        cek(member.getTotal().compareTo(new BigDecimal("135000")) == 0, "total 135000");
        cek(member.getDiskon().compareTo(new BigDecimal("13500")) == 0, "diskon member 10%");
        cek(member.getTotalBayar().compareTo(new BigDecimal("121500")) == 0, "total bayar 121500");

        Servis reguler = new Servis("S2", LocalDate.now(), "k 2 a", null, new Reguler("Budi", null), petugas);
        reguler.tambahItem(oli, 1);
        cek(reguler.getDiskon().signum() == 0, "reguler tanpa diskon");

        cek(jasa.getKode().equals("JSA-001"), "kode dinormalisasi");
        harusGagal(() -> member.tambahItem(oli, 1), "item duplikat");
        harusGagal(() -> new Sparepart("A", "B", BigDecimal.ONE, -1), "stok negatif");
        harusGagal(() -> new Reguler("  ", null), "nama kosong");
        harusGagal(() -> oli.kurangiStok(99), "stok tidak cukup");
        harusGagal(() -> jasa.hitungBiaya(0), "jumlah nol");
        System.out.println("ModelCheck: semua lulus");
    }

    private static void cek(boolean kondisi, String nama) {
        if (!kondisi) {
            throw new AssertionError("GAGAL: " + nama);
        }
    }

    // [OOP: Debugging] Lolos hanya bila exception yang diharapkan muncul. Pesan gagal menunjuk kasusnya.
    private static void harusGagal(Runnable aksi, String nama) {
        try {
            aksi.run();
        } catch (IllegalArgumentException e) {
            return;
        }
        throw new AssertionError("GAGAL (seharusnya ditolak): " + nama);
    }
}
