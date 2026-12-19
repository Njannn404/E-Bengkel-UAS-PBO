# Pemetaan Class dan Tabel (D1)

| Class | Atribut Java | Tabel | Kolom |
|---|---|---|---|
| Pelanggan (abstract), Reguler, Member | idPelanggan | pelanggan | id_pelanggan |
| | nama | | nama |
| | noHp | | no_hp |
| | getJenis() | | jenis (REGULER / MEMBER) |
| ItemServis (abstract), Jasa, Sparepart | idItem | item_servis | id_item |
| | kode | | kode |
| | nama | | nama |
| | harga | | harga |
| | stok (Sparepart saja) | | stok (Jasa = 0) |
| | getJenis() | | jenis (JASA / SPAREPART) |
| Petugas | idPetugas | petugas | id_petugas |
| | username | | username |
| | password | | password |
| | nama | | nama |
| Servis | noServis | servis | no_servis |
| | tanggal | | tanggal |
| | noPolisi | | no_polisi |
| | keluhan | | keluhan |
| | status | | status |
| | pelanggan | | id_pelanggan (FK) |
| | petugas | | id_petugas (FK) |
| DetailServis | item | detail_servis | id_item (FK) |
| | jumlah | | jumlah |
| | hargaSatuan | | harga_satuan |
| | getSubtotal() | | subtotal |
| | (Servis.daftarDetail) | | id_servis (FK) |

Satu hierarki class dipetakan ke satu tabel dengan kolom `jenis` sebagai pembeda.
Saat membaca dari database, DAO membuat `new Member(...)` atau `new Reguler(...)` sesuai nilai `jenis`.
