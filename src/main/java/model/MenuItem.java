package model;

//Kelas induk semua menu.
//ABSTRAKSI  : method abstract hitungHarga() dan detailPesanan().
//ENKAPSULASI: private, diakses lewat getter/setter.

public abstract class MenuItem {
    private String id;
    private String nama;
    private double hargaDasar;

    protected MenuItem(String id, String nama, double hargaDasar) {
        setId(id);
        setNama(nama);
        setHargaDasar(hargaDasar);
    }

    public abstract double hitungHarga();

    public abstract String detailPesanan();

    //Kolom "tipe" di database: MAKANAN atau MINUMAN.
    public abstract String getTipe();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID menu tidak boleh kosong");
        }
        this.id = id.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(double hargaDasar) {
        if (hargaDasar <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        this.hargaDasar = hargaDasar;
    }
}
