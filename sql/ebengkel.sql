-- E-Bengkel (SIBengkel) | UAS PBO varian 8: bengkel servis motor
-- Import lewat phpMyAdmin (XAMPP): tab Import, pilih file ini. Semua tabel InnoDB.

CREATE DATABASE IF NOT EXISTS db_ebengkel
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_ebengkel;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS detail_servis;
DROP TABLE IF EXISTS servis;
DROP TABLE IF EXISTS item_servis;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS petugas;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE petugas (
  id_petugas INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(30)  NOT NULL UNIQUE,
  password   VARCHAR(100) NOT NULL,
  nama       VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
  id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
  nama  VARCHAR(100) NOT NULL,
  no_hp VARCHAR(20),
  jenis ENUM('REGULER','MEMBER') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE item_servis (
  id_item INT AUTO_INCREMENT PRIMARY KEY,
  kode    VARCHAR(10)   NOT NULL UNIQUE,
  nama    VARCHAR(100)  NOT NULL,
  harga   DECIMAL(12,2) NOT NULL,
  stok    INT NOT NULL DEFAULT 0,
  jenis   ENUM('JASA','SPAREPART') NOT NULL,
  CONSTRAINT chk_harga CHECK (harga > 0),
  CONSTRAINT chk_stok  CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE servis (
  id_servis    INT AUTO_INCREMENT PRIMARY KEY,
  no_servis    VARCHAR(20) NOT NULL UNIQUE,
  tanggal      DATE NOT NULL,
  no_polisi    VARCHAR(15) NOT NULL,
  keluhan      VARCHAR(200),
  status       VARCHAR(15) NOT NULL DEFAULT 'SELESAI',
  id_pelanggan INT NOT NULL,
  id_petugas   INT NOT NULL,
  FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
  FOREIGN KEY (id_petugas)   REFERENCES petugas(id_petugas)
) ENGINE=InnoDB;

CREATE TABLE detail_servis (
  id_detail    INT AUTO_INCREMENT PRIMARY KEY,
  id_servis    INT NOT NULL,
  id_item      INT NOT NULL,
  jumlah       INT NOT NULL,
  harga_satuan DECIMAL(12,2) NOT NULL,
  subtotal     DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (id_servis) REFERENCES servis(id_servis),
  FOREIGN KEY (id_item)   REFERENCES item_servis(id_item),
  UNIQUE (id_servis, id_item)
) ENGINE=InnoDB;

-- Data contoh. Password disimpan SHA-256 (login Hari 2 membandingkan hash); isinya: admin123
INSERT INTO petugas (username, password, nama) VALUES
  ('admin', SHA2('admin123', 256), 'Admin Bengkel'),
  ('kasir', SHA2('admin123', 256), 'Kasir Bengkel');

INSERT INTO pelanggan (nama, no_hp, jenis) VALUES
  ('Budi Santoso',   '081234567890', 'REGULER'),
  ('Sari Wulandari', '081298765432', 'MEMBER'),
  ('Andi Saputra',   '082111222333', 'REGULER'),
  ('Rina Permata',   '085677788899', 'MEMBER'),
  ('Dedi Kurniawan', '087855566677', 'REGULER');

INSERT INTO item_servis (kode, nama, harga, stok, jenis) VALUES
  ('JSA-001', 'Ganti Oli',         25000.00,  0, 'JASA'),
  ('JSA-002', 'Tune Up',           75000.00,  0, 'JASA'),
  ('JSA-003', 'Servis CVT',        90000.00,  0, 'JASA'),
  ('SPR-001', 'Oli Mesin 1L',      55000.00, 39, 'SPAREPART'),
  ('SPR-002', 'Kampas Rem Depan',  45000.00, 18, 'SPAREPART'),
  ('SPR-003', 'Busi',              30000.00, 26, 'SPAREPART'),
  ('SPR-004', 'Rantai Motor',     120000.00, 10, 'SPAREPART'),
  ('JSA-004', 'Ganti Kampas Rem',  30000.00,  0, 'JASA');

-- 3 transaksi contoh; stok sparepart sudah mencerminkan pemakaian di bawah.
INSERT INTO servis (no_servis, tanggal, no_polisi, keluhan, status, id_pelanggan, id_petugas) VALUES
  ('SRV-20261215-001', '2026-12-15', 'K 1234 AB', 'Ganti oli rutin',      'SELESAI', 1, 1),
  ('SRV-20261216-002', '2026-12-16', 'H 5678 CD', 'Tarikan berat',        'SELESAI', 2, 1),
  ('SRV-20261217-003', '2026-12-17', 'K 9012 EF', 'Rem berbunyi',         'SELESAI', 3, 2);

INSERT INTO detail_servis (id_servis, id_item, jumlah, harga_satuan, subtotal) VALUES
  (1, 1, 1, 25000.00,  25000.00),
  (1, 4, 1, 55000.00,  55000.00),
  (2, 2, 1, 75000.00,  75000.00),
  (2, 6, 4, 30000.00, 120000.00),
  (3, 3, 1, 90000.00,  90000.00),
  (3, 5, 2, 45000.00,  90000.00);
