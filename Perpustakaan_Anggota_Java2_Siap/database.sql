DROP DATABASE IF EXISTS db_perpustakaan_baru;
CREATE DATABASE db_perpustakaan_baru;
USE db_perpustakaan_baru;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nama_lengkap VARCHAR(100) NOT NULL
);

INSERT INTO users(username, password, nama_lengkap)
VALUES ('admin', 'admin123', 'Administrator')
ON DUPLICATE KEY UPDATE username=username;

CREATE TABLE IF NOT EXISTS anggota (
  id_anggota VARCHAR(15) PRIMARY KEY,
  nama_lengkap VARCHAR(100) NOT NULL,
  jenis_kelamin ENUM('Laki-laki','Perempuan') NOT NULL,
  tempat_lahir VARCHAR(60) NOT NULL,
  tanggal_lahir DATE NOT NULL,
  alamat TEXT NOT NULL,
  no_hp VARCHAR(20) NOT NULL,
  email VARCHAR(100),
  tanggal_daftar DATE NOT NULL,
  status ENUM('Aktif','Tidak Aktif') NOT NULL DEFAULT 'Aktif'
);

INSERT INTO anggota VALUES
('AGT001','Andi Saputra','Laki-laki','Tangerang','2004-05-12','Pamulang, Tangerang Selatan','081234567890','andi@email.com','2026-01-10','Aktif'),
('AGT002','Siti Rahmawati','Perempuan','Jakarta','2003-09-21','Ciputat, Tangerang Selatan','081298765432','siti@email.com','2026-02-05','Aktif')
ON DUPLICATE KEY UPDATE id_anggota=id_anggota;
