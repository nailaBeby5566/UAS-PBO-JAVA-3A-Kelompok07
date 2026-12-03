package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//INHERITANCE & POLYMORPHISM: harga minuman dipengaruhi ukuran dan topping.
public class Minuman extends MenuItem {
    public static final List<String> DAFTAR_UKURAN = List.of("S", "M", "L");
    public static final List<String> DAFTAR_TOPPING = List.of("Boba", "Jelly", "Cream", "Extra Shot");
    public static final List<String> DAFTAR_VARIAN = List.of("Hot", "Ice");

    private static final double TAMBAHAN_UKURAN_M = 3000;
    private static final double TAMBAHAN_UKURAN_L = 5000;
    private static final double HARGA_TOPPING = 3000;
    private static final double TAMBAHAN_VARIAN_ICE = 2000;


    private KategoriMinuman kategori;
    private String ukuran = "S";
    private String varian = "Ice";
    private final List<String> topping = new ArrayList<>();
    private int levelGula = 100; // persen, 0-100

    public Minuman(String id, String nama, double hargaDasar, KategoriMinuman kategori) {
        super(id, nama, hargaDasar);
        setKategori(kategori);
    }

    public Minuman(String id, String nama, double hargaDasar, KategoriMinuman kategori, String ukuran) {
        this(id, nama, hargaDasar, kategori);
        setUkuran(ukuran);
    }

    public Minuman(String id, String nama, double hargaDasar, KategoriMinuman kategori, String ukuran, String varian) {
        this(id, nama, hargaDasar, kategori, ukuran);
        setVarian(varian);
    }

    @Override
    public double hitungHarga() {
        double total = getHargaDasar();
        if (ukuran.equals("M")) {
            total += TAMBAHAN_UKURAN_M;
        } else if (ukuran.equals("L")) {
            total += TAMBAHAN_UKURAN_L;
        }
        if("Ice".equalsIgnoreCase(varian)){
            total += TAMBAHAN_VARIAN_ICE;
        }
        total += topping.size() * HARGA_TOPPING;
        return total;
    }

    @Override
    public String detailPesanan() {
        StringBuilder sb = new StringBuilder(getNama());
        sb.append(" [").append(varian).append("] ");
        sb.append(" (").append(ukuran).append("), gula ").append(levelGula).append("%");
        if (!topping.isEmpty()) {
            sb.append(", topping: ").append(String.join(", ", topping));
        }
        return sb.toString();
    }

    @Override
    public String getTipe() {
        return "MINUMAN";
    }

    public void tambahTopping(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama topping tidak boleh kosong");
        }
        topping.add(nama.trim());
    }

    // Overloading: tambah topping yang sama beberapa kali.
    public void tambahTopping(String nama, int jumlah) {
        if (jumlah < 1) {
            throw new IllegalArgumentException("Jumlah topping minimal 1");
        }
        for (int i = 0; i < jumlah; i++) {
            tambahTopping(nama);
        }
    }

    public List<String> getTopping() {
        return Collections.unmodifiableList(topping);
    }

    public KategoriMinuman getKategori() {
        return kategori;
    }

    public void setKategori(KategoriMinuman kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori minuman harus dipilih");
        }
        this.kategori = kategori;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        if (ukuran == null || !DAFTAR_UKURAN.contains(ukuran)) {
            throw new IllegalArgumentException("Ukuran harus S, M, atau L");
        }
        this.ukuran = ukuran;
    }

    public String getVarian(){
        return varian;
    }

    public void setVarian(String varian){
        if(varian == null || !DAFTAR_VARIAN.contains(varian)){
            throw new IllegalArgumentException("Varian harus Hot / Ice");
        }
        this.varian = varian;
    }

    public int getLevelGula() {
        return levelGula;
    }

    public void setLevelGula(int levelGula) {
        if (levelGula < 0 || levelGula > 100) {
            throw new IllegalArgumentException("Level gula harus 0-100%");
        }
        this.levelGula = levelGula;
    }
}
