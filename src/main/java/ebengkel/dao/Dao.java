package ebengkel.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD umum untuk semua DAO master (F5). */
public interface Dao<T> {
    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(int id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
