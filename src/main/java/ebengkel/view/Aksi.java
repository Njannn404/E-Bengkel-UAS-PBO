package ebengkel.view;

import java.sql.SQLException;

/** Satu aksi form (simpan, ubah, hapus, muat) yang boleh melempar SQLException; dijalankan lewat Tema.jalankan. */
@FunctionalInterface
interface Aksi {
    void jalankan() throws SQLException;
}