CREATE DATABASE IF NOT EXISTS javaangler_db CHARACTER SET utf8mb4;
USE javaangler_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS akuarium, sesi_mancing, pemain_joran, pemain_umpan, pemain, jenis_ikan, lokasi, umpan, joran;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE joran (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(30) NOT NULL,
  level INT NOT NULL,
  kekuatan INT NOT NULL,
  ketahanan INT NOT NULL,
  hoki INT NOT NULL,
  harga INT NOT NULL DEFAULT 0
);

CREATE TABLE umpan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(30) NOT NULL,
  kecepatan_gigit DOUBLE NOT NULL,
  bonus_bintang INT NOT NULL,
  harga INT NOT NULL DEFAULT 0
);

CREATE TABLE lokasi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(30) NOT NULL
);

CREATE TABLE jenis_ikan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_lokasi INT NOT NULL,
  nama_ikan VARCHAR(40) NOT NULL,
  bintang INT NOT NULL,
  berat_min DOUBLE NOT NULL,
  berat_max DOUBLE NOT NULL,
  panjang_min DOUBLE NOT NULL,
  panjang_max DOUBLE NOT NULL,
  harga_dasar INT NOT NULL,
  FOREIGN KEY (id_lokasi) REFERENCES lokasi(id)
);

CREATE TABLE pemain (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(20) NOT NULL,
  uang INT NOT NULL DEFAULT 0,
  id_joran INT NOT NULL,
  id_umpan INT NOT NULL,
  FOREIGN KEY (id_joran) REFERENCES joran(id),
  FOREIGN KEY (id_umpan) REFERENCES umpan(id)
);

CREATE TABLE pemain_joran (
  id_pemain INT NOT NULL,
  id_joran INT NOT NULL,
  PRIMARY KEY (id_pemain, id_joran),
  FOREIGN KEY (id_pemain) REFERENCES pemain(id) ON DELETE CASCADE,
  FOREIGN KEY (id_joran) REFERENCES joran(id)
);

CREATE TABLE pemain_umpan (
  id_pemain INT NOT NULL,
  id_umpan INT NOT NULL,
  PRIMARY KEY (id_pemain, id_umpan),
  FOREIGN KEY (id_pemain) REFERENCES pemain(id) ON DELETE CASCADE,
  FOREIGN KEY (id_umpan) REFERENCES umpan(id)
);

CREATE TABLE sesi_mancing (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_pemain INT NOT NULL,
  id_lokasi INT NOT NULL,
  waktu_mulai DATETIME DEFAULT CURRENT_TIMESTAMP,
  waktu_selesai DATETIME NULL,
  FOREIGN KEY (id_pemain) REFERENCES pemain(id) ON DELETE CASCADE,
  FOREIGN KEY (id_lokasi) REFERENCES lokasi(id)
);

CREATE TABLE akuarium (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_pemain INT NOT NULL,
  id_jenis_ikan INT NOT NULL,
  berat DOUBLE NOT NULL,
  panjang DOUBLE NOT NULL,
  status ENUM('KERANJANG','KOLEKSI','TERJUAL') NOT NULL DEFAULT 'KERANJANG',
  waktu DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_pemain) REFERENCES pemain(id) ON DELETE CASCADE,
  FOREIGN KEY (id_jenis_ikan) REFERENCES jenis_ikan(id)
);

-- Data awal
INSERT INTO joran (nama, level, kekuatan, ketahanan, hoki, harga) VALUES
  ('Bambu', 1, 1, 10, 1, 0),
  ('Carbon', 3, 3, 20, 3, 60000),
  ('Poseidon', 5, 5, 30, 5, 120000);

INSERT INTO umpan (nama, kecepatan_gigit, bonus_bintang, harga) VALUES
  ('Cacing', 1.0, 0, 0),
  ('Lumut', 1.2, 0, 30000),
  ('Udang', 1.5, 1, 60000);

INSERT INTO lokasi (nama) VALUES ('Sungai'), ('Danau'), ('Laut');

INSERT INTO jenis_ikan (id_lokasi, nama_ikan, bintang, berat_min, berat_max, panjang_min, panjang_max, harga_dasar) VALUES
  (1, 'Wader', 1, 0.01, 0.05, 5, 12, 67000),
  (1, 'Sepat Siam', 1, 0.05, 0.25, 8, 25, 13000),
  (1, 'Lele', 2, 0.2, 1.5, 20, 50, 24000),
  (1, 'Nila', 2, 0.3, 2, 20, 40, 17000),
  (1, 'Gabus', 3, 0.5, 3, 30, 70, 57000),
  (1, 'Baung', 3, 0.5, 4, 30, 70, 44000),
  (1, 'Arwana Super Red', 4, 1, 6, 50, 90, 143000),
  (1, 'Pari Sungai Raksasa', 5, 20, 200, 100, 250, 18000),
  (2, 'Bilih', 1, 0.01, 0.03, 6, 12, 100000),
  (2, 'Mujair', 1, 0.2, 1, 15, 35, 3000),
  (2, 'Ikan Mas', 2, 0.5, 4, 25, 60, 9000),
  (2, 'Gurame', 2, 0.5, 5, 25, 60, 7000),
  (2, 'Patin', 3, 1, 8, 40, 90, 22000),
  (2, 'Sidat', 3, 0.5, 4, 50, 120, 44000),
  (2, 'Ikan Batak', 4, 2, 12, 40, 90, 71000),
  (2, 'Arapaima', 5, 10, 60, 120, 250, 57000),
  (3, 'Kembung', 1, 0.1, 0.4, 15, 25, 8000),
  (3, 'Ikan Terbang', 1, 0.15, 0.5, 20, 35, 6000),
  (3, 'Tongkol', 2, 0.5, 3, 30, 60, 11000),
  (3, 'Kakap Merah', 2, 1, 8, 35, 80, 4000),
  (3, 'Tuna Sirip Kuning', 3, 5, 40, 70, 150, 4000),
  (3, 'Barakuda', 3, 2, 12, 60, 150, 14000),
  (3, 'Mola-mola (Ikan Bulan)', 4, 30, 200, 100, 250, 4000),
  (3, 'Coelacanth (Raja Laut)', 5, 15, 80, 90, 150, 42000);
