package model;

public class ItemKeranjang {
    private final MenuItem item;
    private int jumlah;

    public ItemKeranjang(MenuItem item, int jumlah){
        this.item = item;
        this.jumlah = jumlah;
    }

    public void tambahJumlah(int qty){
        this.jumlah += qty;
    }

    public double hitungSubtotal(){
        return item.hitungHarga() * jumlah;
    }

    public MenuItem getItem(){return  item;}
    public int getJumlah(){return  jumlah;}
}
