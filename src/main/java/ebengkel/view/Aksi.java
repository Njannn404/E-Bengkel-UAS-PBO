package ebengkel.view;

import java.sql.SQLException;

// [OOP: Polymorphism lewat Interface] this::simpan atau this::hapus diperlakukan sebagai satu tipe Aksi.
/** Satu aksi form (simpan, ubah, hapus, muat) yang boleh melempar SQLException; dijalankan lewat Tema.jalankan. */
@FunctionalInterface
interface Aksi {
    void jalankan() throws SQLException;
}