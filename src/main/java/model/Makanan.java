package model;

//INHERITANCE: Makanan mewarisi MenuItem dan menambah atribut khasnya
public class Makanan extends MenuItem {
    private KategoriMakanan kategori;
    private Saus saus;
    private Sambal sambal;
    private boolean dipanaskan;

    public Makanan(String id, String nama, double hargaDasar) {
        this(id, nama, hargaDasar, null, false, null, null);
    }

    public Makanan(String id, String nama, double hargaDasar, KategoriMakanan kategori, boolean dipanaskan, Saus saus, Sambal sambal) {
        super(id, nama, hargaDasar);
        setKategori(kategori);
        setDipanaskan(dipanaskan);
        setSaus(saus);
        if(saus == null){
            setSambal(sambal);
        }
    }

    //POLYMORPHISM: aturan harga makanan = harga dasar.
    @Override
    public double hitungHarga() {
        return getHargaDasar();
    }

    @Override
    public String detailPesanan() {
        StringBuilder sb = new StringBuilder(getNama());
        if (saus != null) {
            sb.append(", Saus ").append(saus.getLabel());
        }
        if (sambal != null){
            sb.append(", Sambal ").append(sambal.getLabel());
        }
        if (dipanaskan) {
            sb.append(", dipanaskan");
        }
        return sb.toString();
    }

    @Override
    public String getTipe() {
        return "MAKANAN";
    }

    public KategoriMakanan getKategori(){
        return kategori;
    }

    public void setKategori(KategoriMakanan kategori){
        if(kategori == null){
            throw new IllegalArgumentException("Kategori makanan harus dipilih");
        }
        this.kategori = kategori;
        if(kategori != KategoriMakanan.NASI){
            this.sambal=null;
            this.saus=null;
        }
        if(kategori != KategoriMakanan.PASTRY){
            this.dipanaskan=false;
        }
    }

    public boolean isDipanaskan() {
        return dipanaskan;
    }

    public void setDipanaskan(boolean dipanaskan) {
        this.dipanaskan = (this.kategori == KategoriMakanan.PASTRY) && dipanaskan;
    }

    public Saus getSaus() {
        return saus;
    }

    public void setSaus(Saus saus) {
        if(this.kategori != KategoriMakanan.NASI){
            this.saus=null;
            return;
        }
        this.saus = saus;
        if(saus != null){
            this.sambal=null;
        }
    }

    public Sambal getSambal(){
        return sambal;
    }

    public void setSambal(Sambal sambal){
        if(this.kategori != KategoriMakanan.NASI){
            this.sambal=null;
            return;
        }
        this.sambal = sambal;
        if(sambal!=null){
            this.saus=null;
        }
    }
}
