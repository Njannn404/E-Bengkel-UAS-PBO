package ebengkel.service;

import java.sql.SQLException;

import ebengkel.dao.ItemServisDao;
import ebengkel.dao.ServisDao;
import ebengkel.model.DetailServis;
import ebengkel.model.ItemServis;
import ebengkel.model.Servis;

/** Aturan bisnis transaksi servis. Form hanya memanggil prosesServis(), tanpa SQL dan tanpa aturan stok. */
public class ServisService {
    private final ServisDao servisDao = new ServisDao();
    private final ItemServisDao itemDao = new ItemServisDao();

    /** @return nomor servis yang dibuat. */
    public String prosesServis(Servis servis) throws SQLException {
        if (servis.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu item servis.");
        }
        pastikanStokCukup(servis);
        servisDao.simpan(servis);
        return servis.getNoServis();
    }

    // Stok diperiksa terhadap data terkini di database, bukan stok lama yang tertinggal di combo box.
    // Aturannya ada di model: Sparepart.kurangiStok() menolak jumlah melebihi stok, Jasa tidak melakukan apa pun.
    // Pengaman terakhir tetap UPDATE ... stok >= ? di ServisDao untuk transaksi yang berjalan bersamaan.
    private void pastikanStokCukup(Servis servis) throws SQLException {
        for (DetailServis d : servis.getDaftarDetail()) {
            ItemServis dipilih = d.getItem();
            if (!dipilih.perluStok()) {
                continue;
            }
            ItemServis terkini = itemDao.cari(dipilih.getKode()).stream()
                    .filter(i -> i.getKode().equals(dipilih.getKode()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Item " + dipilih.getKode() + " sudah tidak ada di database."));
            terkini.kurangiStok(d.getJumlah()); // melempar IllegalArgumentException bila stok kurang
        }
    }
}
