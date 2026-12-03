package model;

import util.Format;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

//Struk digital: menyusun teks struk dari sebuah Transaksi. Mengimplementasikan interface Printable.
public class Struk implements Printable {
    public static final String LOGO_KAFE = "☕";
    public static final String NAMA_KAFE = "KAFE DIKEJAR DEADLINE";
    public static final String ALAMAT_KAFE = "JL. HS Ronggo Waluyo";
    public static final String ALAMAT_KAFE1 = "Lab Dasar 1";
    public static final String ALAMAT_KAFE2 = "Fakultas Ilmu Komputer";
    

    private static final int LEBAR = 42;
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final String nomor;
    private final Transaksi transaksi;
    private final String kasir;
    private final double uangBayar;

    public Struk(String nomor, Transaksi transaksi, String kasir, double uangBayar) {
        if (transaksi == null || transaksi.isKosong()) {
            throw new IllegalArgumentException("Transaksi kosong, tidak ada yang dicetak");
        }
        if (uangBayar < transaksi.hitungAfterPajak()) {
            throw new IllegalArgumentException("Uang bayar kurang dari total belanja");
        }
        this.nomor = nomor;
        this.transaksi = transaksi;
        this.kasir = (kasir == null || kasir.isBlank()) ? "Kasir" : kasir.trim();
        this.uangBayar = uangBayar;
    }

    public static String buatNomor(int idTransaksi) {
        return String.format("TRX-%05d", idTransaksi);
    }

    public String generate() {
        String garisGanda = "=".repeat(LEBAR);
        String garis = "-".repeat(LEBAR);
        double subtotal = transaksi.hitungSubtotal();
        double pajak = transaksi.hitungPajak();
        double total = transaksi.hitungAfterPajak();

        StringBuilder sb = new StringBuilder();
        sb.append(tengah(NAMA_KAFE)).append('\n');
        sb.append(tengah(ALAMAT_KAFE)).append('\n');
        sb.append(tengah(ALAMAT_KAFE1)).append('\n');
        sb.append(tengah(ALAMAT_KAFE2)).append('\n');
        sb.append(tengah("Struk Digital")).append('\n');
        sb.append(garisGanda).append('\n');
        sb.append(String.format("%-10s : %s\n", "No", nomor));
        sb.append(String.format("%-10s : %s\n", "Tanggal", transaksi.getTanggal().format(FORMAT_TANGGAL)));
        sb.append(String.format("%-10s : %s\n", "Kasir", kasir));
        sb.append(String.format("%-10s : %s\n", "Pesanan", transaksi.getTipePesanan().getLabel()));
        sb.append(String.format("%-10s : %s\n", "Metode", transaksi.getMetodeBayar().getLabel()));
        sb.append(garis).append('\n');

        List<ItemKeranjang> daftarItem=transaksi.getItems();
        for (int i = 0; i < daftarItem.size(); i++){
            ItemKeranjang ik = daftarItem.get(i);
            MenuItem item = ik.getItem();
            for (String potongan : bungkus(item.detailPesanan(), LEBAR)) {
                sb.append(potongan).append('\n');
            }
            String infoHarga = ik.getJumlah() + "x @ " + Format.rupiah(item.hitungHarga());
            sb.append(baris(infoHarga, Format.rupiah(ik.hitungSubtotal()))).append('\n');

            if(i<daftarItem.size() - 1){
                sb.append('\n');
            }
        }

        sb.append(garis).append('\n');
        sb.append(baris("SUBTOTAL", Format.rupiah(subtotal))).append('\n');
        sb.append(baris("PPN (10%)", Format.rupiah(pajak))).append('\n');
        sb.append(baris("TOTAL", Format.rupiah(total))).append('\n');
        sb.append(baris("BAYAR (" + transaksi.getMetodeBayar().getLabel() + ")", Format.rupiah(uangBayar))).append('\n');
        sb.append(baris("KEMBALI", Format.rupiah(uangBayar - total))).append('\n');
        sb.append(garisGanda).append('\n');
        sb.append(tengah("Terima kasih, selamat menikmati!")).append('\n');
        return sb.toString();
    }

    @Override
    public void cetak() {
        System.out.println(generate());
    }

    public void simpanFile(String lokasi) throws IOException {
        Files.writeString(Path.of(lokasi), generate());
    }

    public void simpanPdf(String lokasi) throws IOException{
        String[] barisStruk = generate().split("\n");
        int tinggiHalaman = Math.max(300, (barisStruk.length * 13) + 50);
        int lebarHalaman = 250;

        StringBuilder konten = new StringBuilder();
        konten.append("BT\n");
        konten.append("/F1 9 Tf\n");
        konten.append("13 TL\n");
        konten.append("15 ").append(tinggiHalaman - 25).append(" Td\n");

        for(String b : barisStruk){
            String aman = b.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
            konten.append("(").append(aman).append(") '\n");
        }
        konten.append("ET\n");

        byte[] streamBytes = konten.toString().getBytes(StandardCharsets.ISO_8859_1);

        List<Integer> offsets = new ArrayList<>();
        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");

        offsets.add(pdf.length());
        pdf.append("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ").append(lebarHalaman).append(" ").append(tinggiHalaman).append("] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("4 0 obj\n<< /Length ").append(streamBytes.length).append(" >>\nstream\n").append(konten).append("endstream\nendobj\n");

        offsets.add(pdf.length());
        pdf.append("5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        int xrefPos = pdf.length();
        pdf.append("xref\n0 ").append(offsets.size() + 1).append("\n");
        pdf.append("0000000000 65535 f \n");
        for (int off : offsets) {
            pdf.append(String.format("%010d 00000 n \n", off));
        }

        pdf.append("trailer\n<< /Size ").append(offsets.size() + 1).append(" /Root 1 0 R >>\n");
        pdf.append("startxref\n").append(xrefPos).append("\n%%EOF");

        Files.write(Path.of(lokasi), pdf.toString().getBytes(StandardCharsets.ISO_8859_1));
    }

    public String getNomor() {
        return nomor;
    }

    private static String baris(String kiri, String kanan) {
        int spasi = Math.max(1, LEBAR - kiri.length() - kanan.length());
        return kiri + " ".repeat(spasi) + kanan;
    }

    private static String tengah(String teks) {
        int spasi = Math.max(0, (LEBAR - teks.length()) / 2);
        return " ".repeat(spasi) + teks;
    }

    private static List<String> bungkus(String teks, int lebar) {
        List<String> hasil = new ArrayList<>();
        StringBuilder baris = new StringBuilder();
        for (String kata : teks.split(" ")) {
            if (baris.length() > 0 && baris.length() + 1 + kata.length() > lebar) {
                hasil.add(baris.toString());
                baris.setLength(0);
            }
            if (baris.length() > 0) {
                baris.append(' ');
            }
            baris.append(kata);
        }
        if (baris.length() > 0) {
            hasil.add(baris.toString());
        }
        return hasil;
    }
}
