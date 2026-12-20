# E-Bengkel (SIBengkel)

UAS Praktek PBO (SOB213), varian NIM berakhiran 8: bengkel servis motor.
Java 17, MySQL/MariaDB (XAMPP) lewat JDBC, GUI Swing (mulai Hari 2).

## Cara menjalankan

1. Buka XAMPP Control Panel, start **MySQL**.
2. Buka phpMyAdmin (http://localhost/phpmyadmin), tab **Import**, pilih `sql/ebengkel.sql`.
   Hasilnya: database `db_ebengkel` berisi 5 tabel InnoDB beserta data contoh.
3. Sesuaikan user/password MySQL di `db.properties` bila root Anda memakai password.
4. Buka folder `EBengkel` di VS Code (butuh *Extension Pack for Java*), tunggu "Java: Ready".
5. Run `src/main/java/ebengkel/App.java` untuk aplikasi (login: `admin` / `admin123`).
   Run `src/main/java/ebengkel/Main.java` untuk demo model di konsol.
   Self-check model: run `src/test/java/ebengkel/ModelCheck.java`.
   Build Maven: `mvn compile`.
## Struktur

```
src/main/java/ebengkel
  Main.java
  model     Pelanggan, Reguler, Member, ItemServis, Jasa, Sparepart, Petugas, Servis, DetailServis
  App.java  titik masuk GUI (login -> menu -> data pelanggan)
  dao       Dao<T>, PelangganDao, ItemServisDao, PetugasDao (ServisDao Hari 4)
  service   (Hari 4)
  view      FormLogin, FormMenu, FormPelanggan, FormItem, Tema
  util      Koneksi (membaca db.properties)
sql/ebengkel.sql
docs/class-diagram.drawio, docs/erd.drawio, docs/pemetaan-class-tabel.md
```


## Hubungan antar-class

| Hubungan | Jenis |
|---|---|
| Servis - DetailServis | Composition (constructor DetailServis package-private) |
| Servis - Pelanggan | Aggregation |
| Servis - Petugas | Association |
| Reguler/Member extends Pelanggan; Jasa/Sparepart extends ItemServis | Inheritance |

## Riwayat

Commit harian: `hari-1` sampai `hari-5`, lalu `uas-live` di Hari 6.
