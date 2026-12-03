package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//Satu transaksi kasir berisi banyak MenuItem (Makanan/Minuman) sekaligus.
public class Transaksi {
    public static final double TARIF_PAJAK = 0.10; //PPN 10%
    public static final String[] DAFTAR_TIPE = {"Dine In", "Dine Out"};
    public static final String[] DAFTAR_METODE = {"Tunai", "QRIS"};
    private int id;
    private final LocalDateTime tanggal = LocalDateTime.now();
    private final List<ItemKeranjang> items = new ArrayList<>();
    private double total;

    public void tambahItem(MenuItem item, int qty) {
        if (item == null) return; 
        for(ItemKeranjang ik : items){
        if(ik.getItem().getId().equals(item.getId()) && ik.getItem().detailPesanan().equals(item.detailPesanan())){
            ik.tambahJumlah(qty);
            return;
        }
    }
    items.add(new ItemKeranjang(item, qty));
}

    public void hapusItem(int index) {
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("Item yang dipilih tidak ada");
        }
        items.remove(index);
    }

    //POLYMORPHISM: cukup memanggil hitungHarga(); Java memilih versi Makanan/Minuman saat runtime.
    public double hitungSubtotal() {
        double jumlah = 0;
        for (ItemKeranjang item : items) {
            jumlah += item.hitungSubtotal();
        }
        total = jumlah;
        return total;
    }

    public double hitungPajak(){
        return Math.round(hitungSubtotal()*TARIF_PAJAK);
    }

    public double hitungAfterPajak(){
        total = hitungSubtotal() + hitungPajak();
        return total;
    }

    public boolean isKosong() {
        return items.isEmpty();
    }

    public List<ItemKeranjang> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotal() {
        return total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    private TipePesanan tipePesanan = TipePesanan.DINE_IN;

    public TipePesanan getTipePesanan(){
        return tipePesanan;
    }

    public void setTipePesanan(TipePesanan tipePesanan){
        if(tipePesanan == null){
            throw new IllegalArgumentException("Tipe pesanan harus dipilih");
        }
        this.tipePesanan = tipePesanan;
    }

    private MetodeBayar metodeBayar = MetodeBayar.TUNAI;

    public MetodeBayar getMetodeBayar(){
        return metodeBayar;
    }
    public void setMetodeBayar(MetodeBayar metodeBayar){
        if(metodeBayar == null){
            throw new IllegalArgumentException("Metode pembayaran harus dipilih");
        }
        this.metodeBayar=metodeBayar;
    }
}