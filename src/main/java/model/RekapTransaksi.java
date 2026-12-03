package model;

import java.time.LocalDateTime;

//Baris ringkasan transaksi untuk rekap harian (data hasil baca database)
public record RekapTransaksi(int id, LocalDateTime tanggal, String kasir, String tipe_pesanan, String metode_bayar, double total, double bayar) {
}
