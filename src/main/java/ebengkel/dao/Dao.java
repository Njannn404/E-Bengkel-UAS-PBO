package ebengkel.dao;

import java.sql.SQLException;
import java.util.List;

// [OOP: Interface (antarmuka) & Generics | CRUD] simpan, ubah, hapus, cariSemua untuk data master.
// PelangganDao dan ItemServisDao memakai pola yang sama sehingga mudah ditambah dan dirawat.
/** Kontrak CRUD umum untuk semua DAO master (F5). */
public interface Dao<T> {
    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(int id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
