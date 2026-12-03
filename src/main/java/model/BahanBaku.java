package model;

//ENKAPSULASI: stok tidak bisa diubah langsung, hanya lewat tambahStok() / kurangiStok().
public class BahanBaku {
    private int id;
    private String nama;
    private double stok;
    private String satuan;

    public BahanBaku(String nama, double stok, String satuan) {
        this(0, nama, stok, satuan);
    }

    public BahanBaku(int id, String nama, double stok, String satuan) {
        this.id = id;
        setNama(nama);
        setSatuan(satuan);
        if (stok < 0) {
            throw new IllegalArgumentException("Stok awal tidak boleh negatif");
        }
        this.stok = stok;
    }

    public void tambahStok(double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tambah stok harus lebih dari 0");
        }
        stok += jumlah;
    }

    public void kurangiStok(double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan harus lebih dari 0");
        }
        if (jumlah > stok) {
            throw new IllegalStateException("Stok " + nama + " tidak cukup (sisa " + stok + " " + satuan + ")");
        }
        stok -= jumlah;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama bahan tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public double getStok() {
        return stok;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        if (satuan == null || satuan.isBlank()) {
            throw new IllegalArgumentException("Satuan tidak boleh kosong");
        }
        this.satuan = satuan.trim();
    }
}
