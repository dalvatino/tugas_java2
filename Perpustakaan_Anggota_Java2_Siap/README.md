# Aplikasi Data Anggota Perpustakaan - Java II

**Mahasiswa:** Daniel Valentino Sihombing  
**NIM:** 241011750282  
**Program Studi:** Sistem Informasi - Universitas Pamulang

## Teknologi
- Java 17, Swing (GUI)
- MySQL
- JDBC (MySQL Connector/J)
- JasperReports 6.21.3

## Cara menjalankan
1. Install JDK 17, Apache NetBeans, Maven, dan MySQL.
2. Jalankan `database.sql` melalui phpMyAdmin / MySQL Workbench.
3. Buka project `Perpustakaan_Anggota_Java2` di NetBeans sebagai Maven Project.
4. Sesuaikan `DB_USER` dan `DB_PASS` pada `App.java`.
5. Build project, lalu jalankan class `id.ac.unpam.perpustakaan.App`.
6. Login dengan username `admin` dan password `admin123`.
7. Untuk laporan, pastikan file `src/main/resources/reports/anggota.jrxml` tersedia saat aplikasi dijalankan dari direktori project.

## Fitur
- Login dengan validasi database dan session username.
- Logout dengan konfirmasi.
- Tambah, tampil, ubah, dan hapus anggota.
- Pencarian berdasarkan ID, nama, atau nomor HP.
- Validasi field wajib dan format tanggal `YYYY-MM-DD`.
- Laporan JasperReports; preview ditutup tanpa menutup aplikasi utama.

## Catatan penting
Project ini merupakan starter project yang perlu diuji di komputer pengguna. Tambahkan library Maven melalui mekanisme Maven/NetBeans. Password contoh masih plaintext untuk kebutuhan demonstrasi tugas; untuk aplikasi nyata gunakan hashing password. Screenshot dan video demo harus diambil setelah aplikasi berhasil dijalankan. Link GitHub/Drive belum dibuat.
