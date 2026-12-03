package dao;

import model.BahanBaku;
import util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BahanDAO {

    public List<BahanBaku> getAll() throws SQLException {
        List<BahanBaku> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id, nama, stok, satuan FROM bahan_baku ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new BahanBaku(rs.getInt("id"), rs.getString("nama"),
                        rs.getDouble("stok"), rs.getString("satuan")));
            }
        }
        return hasil;
    }

    public void tambah(BahanBaku b) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO bahan_baku (nama, stok, satuan) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getNama());
            ps.setDouble(2, b.getStok());
            ps.setString(3, b.getSatuan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    b.setId(keys.getInt(1));
                }
            }
        }
    }

    public boolean update(BahanBaku b) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE bahan_baku SET nama = ?, stok = ?, satuan = ? WHERE id = ?")) {
            ps.setString(1, b.getNama());
            ps.setDouble(2, b.getStok());
            ps.setString(3, b.getSatuan());
            ps.setInt(4, b.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM bahan_baku WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
