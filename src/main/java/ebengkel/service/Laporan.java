package ebengkel.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import ebengkel.util.PdfSederhana;

// [OOP: Reusability] Satu bentuk data untuk L1 dan L2, sehingga preview dan PDF memakai kode yang sama.
// public final: referensi tidak bisa diganti setelah object dibuat.
/** Isi satu laporan yang siap ditampilkan di tabel dan ditulis ke PDF. */
public final class Laporan {
    public final String judul;
    public final String namaBerkas;
    public final List<String> info;
    public final String[] kolom;
    public final float[] lebarKolom;
    public final boolean[] rataKanan;
    public final List<String[]> baris;
    public final List<String> ringkasan;

    /**
     * [OOP: Constructor & Parameter - package-private] Hanya package service yang menyusun laporan.
     */
    Laporan(String judul, String namaBerkas, List<String> info, String[] kolom, float[] lebarKolom,
            boolean[] rataKanan, List<String[]> baris, List<String> ringkasan) {
        this.judul = judul;
        this.namaBerkas = namaBerkas;
        this.info = info;
        this.kolom = kolom;
        this.lebarKolom = lebarKolom;
        this.rataKanan = rataKanan;
        this.baris = baris;
        this.ringkasan = ringkasan;
    }

    /**
     * [OOP: Cetak Laporan | Composition sementara] Membuat PdfSederhana untuk menulis isi laporan.
     */
    public void simpanPdf(Path berkas) throws IOException {
        PdfSederhana pdf = new PdfSederhana();
        pdf.teks("E-BENGKEL - Sistem Informasi Servis Motor", 9, false);
        pdf.teks(judul, 16, true);
        pdf.spasi(6);
        for (String s : info) {
            pdf.teks(s, 10, false);
        }
        pdf.spasi(10);
        pdf.tabel(kolom, baris, lebarKolom, rataKanan);
        pdf.spasi(8);
        for (String s : ringkasan) {
            pdf.teksKanan(s, 10, true);
        }
        pdf.simpan(berkas);
    }
}
