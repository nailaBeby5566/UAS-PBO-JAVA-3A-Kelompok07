# Kelompok 7-3A
* **Azkiya Aulia Hidayah** (2510631250055)
* **Beby Naila Putri** (2510631250028)
* **Marsya Bella Puspita R.** (2510631250019)
  
## Kafe Dikejar Deadline - Sistem Kasir & Gudang

Membutuhkan Java Development Kit 17 atau lebih baru dan MySQL 8.0+ atau MariaDB 10.5+ (XAMPP / Laragon / MySQL Workbench).

---

## 1. Siapkan database
Impor file `database/kafe_db.sql` melalui phpMyAdmin, MySQL Workbench, terminal:
```
    mysql -u root -p < database/kafe_db.sql
```

## 2. Atur koneksi
Buka `src/main/java/util/Koneksi.java`, sesuaikan USER dan PASS (bawaan: root, tanpa password).
Alternatif: set environment variable KAFE_DB_URL, KAFE_DB_USER, KAFE_DB_PASS.

## 3. Cara Menjalankan Aplikasi
**Dengan JAR:**
- Pastikan service MySQL sudah aktif.
- Ambil file `KafeDikejarDeadline.jar` dari folder `release/` (atau unduh melalui menu Releases di sisi kanan halaman repositori ini).
- Buka terminal/CMD pada direktori lokasi file .jar tersebut, lalu jalankan perintah:
```bash
    java -jar KafeDikejarDeadline.jar
```
**Dengan Maven:**
```bash
     mvn compile exec:java
```
**Atau tanpa Maven (taruh mysql-connector-j-8.x.jar di folder lib/):**
```bash
    javac -d out $(find src/main/java -name "*.java")
    java -cp "out:lib/*" app.Main  (Windows: java -cp "out;lib/*" app.Main)
```
**Di NetBeans / IntelliJ:** buka folder ini sebagai project, tambahkan mysql-connector-j sebagai library,
lalu jalankan kelas `app.Main`.

## Struktur
* model/      `MenuItem (abstract)`, `Makanan`, `Minuman`, `Saus`, `Sambal`, `KategoriMinuman`, `KategoriMakanan`, `BahanBaku`, `Transaksi`, `Struk`, `ItemKeranjang`, `MetodeBayar`, `TipePesanan`, `Printable (interface)`, `RekapTransaksi`.
* dao/        `MenuDAO`, `TransaksiDAO`, `BahanDAO`.     (semua SQL ada di sini)
* resources/  Berisi images aset untuk menu.
* util/       `Koneksi`, `Format`.
* view/       `FormUtama`, `Komponen`, `LoginAdmin`, `PanelKasir`, `PanelMenu`, `PanelGudang`, `PanelRekap`.     (GUI)
* app/        `Main`.
