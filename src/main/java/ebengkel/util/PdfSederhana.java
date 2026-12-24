package ebengkel.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// [OOP: Encapsulation] Detail format PDF disembunyikan; pemakai cukup teks(), tabel(), dan simpan().
/**
 * Penulis PDF minimal tanpa library: teks (Helvetica bawaan PDF), tabel, dan nomor halaman, ukuran A4.
 * shortcut: hanya karakter ASCII (lainnya jadi '?') dan teks panjang dipotong, bukan dibungkus;
 * ganti ke OpenPDF/JasperReports bila butuh font bebas, gambar, atau pembungkus teks.
 */
public final class PdfSederhana {
    private static final float LEBAR = 595f;
    private static final float TINGGI = 842f;
    private static final float MARGIN = 50f;
    private static final float TINGGI_BARIS = 18f;

    // Lebar huruf Helvetica per 1000 satuan untuk karakter ASCII 32..126
    private static final int[] LEBAR_HURUF = {
        278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278,
        556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556,
        1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778,
        667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278, 278, 278, 469, 556,
        333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556,
        556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584};

    private final List<StringBuilder> halaman = new ArrayList<>();
    private StringBuilder isi;
    private float y;

    /**
     * [OOP: Constructor] Menyiapkan halaman pertama agar object langsung siap pakai.
     */
    public PdfSederhana() {
        halamanBaru();
    }

    private void halamanBaru() {
        isi = new StringBuilder();
        halaman.add(isi);
        y = TINGGI - MARGIN;
    }

    public void spasi(float poin) {
        y -= poin;
    }

    /** Satu baris teks rata kiri. */
    public void teks(String t, float ukuran, boolean tebal) {
        y -= ukuran + 4;
        tulis(t, MARGIN, y, ukuran, tebal);
    }

    /** Satu baris teks rata kanan pada margin kanan. */
    public void teksKanan(String t, float ukuran, boolean tebal) {
        y -= ukuran + 4;
        tulis(t, LEBAR - MARGIN - lebar(t, ukuran), y, ukuran, tebal);
    }

    /** Tabel dengan kepala yang diulang di tiap halaman; lebarKolom dalam poin, kanan = rata kanan per kolom. */
    public void tabel(String[] kepala, List<String[]> baris, float[] lebarKolom, boolean[] kanan) {
        baris(kepala, lebarKolom, kanan, true);
        for (String[] b : baris) {
            if (y - TINGGI_BARIS < MARGIN + 20) {
                halamanBaru();
                baris(kepala, lebarKolom, kanan, true);
            }
            baris(b, lebarKolom, kanan, false);
        }
    }

    private void baris(String[] sel, float[] lebarKolom, boolean[] kanan, boolean kepala) {
        float bawah = y - TINGGI_BARIS;
        float total = 0;
        for (float w : lebarKolom) {
            total += w;
        }
        if (kepala) {
            isi.append("0.89 0.93 0.98 rg ").append(MARGIN).append(' ').append(bawah).append(' ').append(total)
                    .append(' ').append(TINGGI_BARIS).append(" re f 0 g\n");
        }
        float x = MARGIN;
        for (int i = 0; i < sel.length; i++) {
            String t = potong(sel[i], lebarKolom[i] - 8, 10);
            float tx = kanan[i] ? x + lebarKolom[i] - 4 - lebar(t, 10) : x + 4;
            tulis(t, tx, bawah + 5, 10, kepala);
            x += lebarKolom[i];
        }
        isi.append("0.8 G 0.5 w ").append(MARGIN).append(' ').append(bawah).append(" m ")
                .append(MARGIN + total).append(' ').append(bawah).append(" l S\n");
        y = bawah;
    }

    private static String potong(String t, float maks, float ukuran) {
        String s = t == null ? "" : t;
        while (s.length() > 1 && lebar(s, ukuran) > maks) {
            s = s.substring(0, s.length() - 1);
            if (lebar(s + "...", ukuran) <= maks) {
                return s + "...";
            }
        }
        return s;
    }

    private static float lebar(String t, float ukuran) {
        float w = 0;
        for (char c : t.toCharArray()) {
            w += (c >= 32 && c <= 126 ? LEBAR_HURUF[c - 32] : 556) * ukuran / 1000f;
        }
        return w; // teks tebal dihitung dengan lebar biasa; selisihnya kecil
    }

    private void tulis(String t, float x, float yy, float ukuran, boolean tebal) {
        StringBuilder aman = new StringBuilder();
        for (char c : (t == null ? "" : t).toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                aman.append('\\').append(c);
            } else {
                aman.append(c >= 32 && c <= 126 ? c : '?');
            }
        }
        isi.append("BT /").append(tebal ? "F2 " : "F1 ").append(ukuran).append(" Tf ").append(x).append(' ')
                .append(yy).append(" Td (").append(aman).append(") Tj ET\n");
    }

    // [OOP: Exception Handling] IOException diteruskan ke pemanggil untuk ditampilkan pada dialog.
    public void simpan(Path berkas) throws IOException {
        int n = halaman.size();
        for (int i = 0; i < n; i++) { // nomor halaman ditulis di akhir, setelah jumlah halaman diketahui
            StringBuilder h = halaman.get(i);
            StringBuilder lama = isi;
            isi = h;
            tulis("Halaman " + (i + 1) + " dari " + n, LEBAR / 2 - 40, 30, 8, false);
            isi = lama;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offset = new ArrayList<>();
        cetak(out, "%PDF-1.4\n");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) {
            kids.append(5 + 2 * i).append(" 0 R ");
        }
        objek(out, offset, "<< /Type /Catalog /Pages 2 0 R >>");
        objek(out, offset, "<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>");
        objek(out, offset, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        objek(out, offset, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
        for (int i = 0; i < n; i++) {
            objek(out, offset, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + LEBAR + " " + TINGGI
                    + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + (6 + 2 * i) + " 0 R >>");
            byte[] isiBytes = halaman.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
            objek(out, offset, "<< /Length " + isiBytes.length + " >>\nstream\n"
                    + new String(isiBytes, StandardCharsets.ISO_8859_1) + "\nendstream");
        }
        int mulaiXref = out.size();
        cetak(out, "xref\n0 " + (offset.size() + 1) + "\n0000000000 65535 f \n");
        for (int o : offset) {
            cetak(out, String.format("%010d 00000 n \n", o));
        }
        cetak(out, "trailer\n<< /Size " + (offset.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + mulaiXref + "\n%%EOF\n");
        Files.write(berkas, out.toByteArray());
    }

    private static void objek(ByteArrayOutputStream out, List<Integer> offset, String isi) {
        offset.add(out.size());
        cetak(out, offset.size() + " 0 obj\n" + isi + "\nendobj\n");
    }

    private static void cetak(ByteArrayOutputStream out, String s) {
        out.writeBytes(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}
