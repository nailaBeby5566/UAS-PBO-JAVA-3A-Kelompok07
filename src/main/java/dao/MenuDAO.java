package dao;

import model.Makanan;
import model.KategoriMinuman;
import model.KategoriMakanan;
import model.MenuItem;
import model.Minuman;
import model.Saus;
import model.Sambal;
import util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

//Akses tabel menu. ResultSet diubah menjadi objek Makanan/Minuman, dikembalikan sebagai MenuItem.
public class MenuDAO {
    private static final String SELECT =
            "SELECT id, nama, harga_dasar, tipe, kategori, saus, sambal, dipanaskan FROM menu";

    public List<MenuItem> getAll() throws SQLException {
        List<MenuItem> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY tipe DESC, id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    //Mengembalikan objek baru setiap dipanggil, jadi aman dikustomisasi per pesanan.
    public MenuItem getById(String id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public void tambah(MenuItem m) throws SQLException {
        String sql = "INSERT INTO menu (id, nama, harga_dasar, tipe, kategori, saus, sambal, dipanaskan) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getId());
            isiKolom(ps, m, 2);
            ps.executeUpdate();
        }
    }

    public boolean update(MenuItem m) throws SQLException {
        String sql = "UPDATE menu SET nama = ?, harga_dasar = ?, tipe = ?, kategori = ?, saus = ?, sambal = ?, dipanaskan = ? WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiKolom(ps, m, 1);
            ps.setString(8, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(String id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM menu WHERE id = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Membuat ID berikutnya
    public String idBaru(String awalan) throws SQLException {
        int terbesar = 0;
        for (MenuItem m : getAll()) {
            if (m.getId().startsWith(awalan)) {
                try {
                    terbesar = Math.max(terbesar, Integer.parseInt(m.getId().substring(awalan.length())));
                } catch (NumberFormatException ignored) {
                    // ID dengan format lain diabaikan
                }
            }
        }
        return String.format("%s%02d", awalan, terbesar + 1);
    }

    private void isiKolom(PreparedStatement ps, MenuItem m, int mulai) throws SQLException {
        String kategori = null;
        String saus = null;
        String sambal =  null;
        boolean dipanaskan = false;

        if (m instanceof Minuman min) {
            kategori = min.getKategori() != null ? min.getKategori().name() : null;
        } else if (m instanceof Makanan mk) {
            kategori = mk.getKategori() != null ? mk.getKategori().name() : null;
            saus = mk.getSaus() == null ? null : mk.getSaus().name();
            sambal = mk.getSambal() == null ? null : mk.getSambal().name();
            dipanaskan = mk.isDipanaskan();
        }
        ps.setString(mulai, m.getNama());
        ps.setDouble(mulai + 1, m.getHargaDasar());
        ps.setString(mulai + 2, m.getTipe());
        ps.setString(mulai + 3, kategori);
        ps.setString(mulai + 4, saus);
        ps.setString(mulai + 5, sambal);
        ps.setBoolean(mulai + 6, dipanaskan);
    }

    private MenuItem petakan(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String nama = rs.getString("nama");
        double harga = rs.getDouble("harga_dasar");
        String katStr = rs.getString("kategori");

        if ("MINUMAN".equals(rs.getString("tipe"))) {
            KategoriMinuman katMinuman = KategoriMinuman.NON_COFFEE;
            if(katStr != null){
                try{
                    katMinuman = KategoriMinuman.valueOf(katStr);
                } catch (IllegalArgumentException ignored) {}
            }
            return new Minuman(id, nama, harga, katMinuman);
        }

        KategoriMakanan katMakanan = null;
        if(katStr != null){
            try{
                katMakanan = KategoriMakanan.valueOf(katStr);
            } catch (IllegalArgumentException ignored){}
        }
        String saus = rs.getString("saus");
        String sambal = rs.getString("sambal");
        boolean dipanaskan = rs.getBoolean("dipanaskan");

        Saus sausEnum = null;
        if(saus != null){
            try{
                sausEnum = Saus.valueOf(saus);
            } catch (IllegalArgumentException ignored){}
        }

        Sambal sambalEnum = null;
        if(sambal != null){
            try{
                sambalEnum = Sambal.valueOf(sambal);
            } catch (IllegalArgumentException ignored){}
        }

        return new Makanan(id, nama, harga, katMakanan, dipanaskan, sausEnum, sambalEnum);
    }
}