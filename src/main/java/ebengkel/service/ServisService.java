package ebengkel.service;

import java.sql.SQLException;

import ebengkel.dao.ItemServisDao;
import ebengkel.dao.ServisDao;
import ebengkel.model.DetailServis;
import ebengkel.model.ItemServis;
import ebengkel.model.Servis;

// [OOP: Perancangan Aplikasi Berlapis] Alur: view memanggil service, service memakai DAO, DAO ke database.
/** Aturan bisnis transaksi servis. Form hanya memanggil prosesServis(), tanpa SQL dan tanpa aturan stok. */
public class ServisService {
    // [OOP: Association] Service memiliki rujukan ke dua DAO untuk menjalankan tugasnya.
    private final ServisDao servisDao = new ServisDao();
    private final ItemServisDao itemDao = new ItemServisDao();

    // [OOP: Transaksi & Validasi] Menolak nota kosong dan stok kurang sebelum menyentuh penyimpanan.
    /** @return nomor servis yang dibuat. */
    public String prosesServis(Servis servis) throws SQLException {
        if (servis.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu item servis.");
        }
        pastikanStokCukup(servis);
        servisDao.simpan(servis);
        return servis.getNoServis();
    }

    // [OOP: Polymorphism] perluStok() dan kurangiStok() menentukan perlakuan jasa atau sparepart.
    /**
     * Periksa stok terkini di database untuk satu item; Jasa selalu lolos.
     * Dipanggil saat item ditambahkan (umpan balik cepat) dan lagi saat servis disimpan.
     * Aturannya ada di model: Sparepart.kurangiStok() menolak jumlah melebihi stok.
     * Pengaman terakhir tetap UPDATE ... stok >= ? di ServisDao untuk transaksi yang berjalan bersamaan.
     */
    public void periksaStok(ItemServis dipilih, int jumlah) throws SQLException {
        if (!dipilih.perluStok()) {
            return;
        }
        ItemServis terkini = itemDao.cari(dipilih.getKode()).stream()
                .filter(i -> i.getKode().equals(dipilih.getKode()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Item " + dipilih.getKode() + " sudah tidak ada di database."));
        terkini.kurangiStok(jumlah); // melempar IllegalArgumentException bila stok kurang
    }

    private void pastikanStokCukup(Servis servis) throws SQLException {
        for (DetailServis d : servis.getDaftarDetail()) {
            periksaStok(d.getItem(), d.getJumlah());
        }
    }
}
