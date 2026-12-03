package dao;

import model.ItemKeranjang;
import model.Makanan;
import model.MenuItem;
import model.Minuman;
import model.RekapTransaksi;
import model.Transaksi;
import util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    // Menyimpan header + detail dalam satu transaksi database. Jika salah satu gagal, semuanya di-rollback. Mengembalikan ID transaksi baru.

    public int simpan(Transaksi t, String kasir, double bayar) throws SQLException {
        double total = t.hitungAfterPajak();
        try (Connection c = Koneksi.getConnection()) {
            try {
                c.setAutoCommit(false);

                int idBaru;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO transaksi (tanggal, kasir, tipe_pesanan, metode_bayar, total, bayar) VALUES (?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setTimestamp(1, Timestamp.valueOf(t.getTanggal()));
                    ps.setString(2, kasir);
                    ps.setString(3, t.getTipePesanan().getLabel());
                    ps.setString(4, t.getMetodeBayar().getLabel());
                    ps.setDouble(5, total);
                    ps.setDouble(6, bayar);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idBaru = keys.getInt(1);
                    }
                }

                String sqlDetail = "INSERT INTO detail_transaksi "
                        + "(transaksi_id, menu_id, detail, ukuran, topping, level_gula, saus, subtotal) "
                        + "VALUES (?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
                    for (ItemKeranjang ik : t.getItems()) {
                        MenuItem item = ik.getItem();
                        ps.setInt(1, idBaru);
                        ps.setString(2, item.getId());
                        ps.setString(3, ik.getJumlah() + "x " + item.detailPesanan());
                        ps.setNull(4, Types.VARCHAR);
                        ps.setNull(5, Types.VARCHAR);
                        ps.setNull(6, Types.INTEGER);
                        ps.setNull(7, Types.VARCHAR);
                        if (item instanceof Minuman m) {
                            ps.setString(4, m.getUkuran());
                            ps.setString(5, String.join(", ", m.getTopping()));
                            ps.setInt(6, m.getLevelGula());
                        } else if (item instanceof Makanan mk && mk.getSaus() != null) {
                            ps.setString(7, mk.getSaus().name());
                        }
                        ps.setDouble(8, ik.hitungSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                c.commit();
                t.setId(idBaru);
                return idBaru;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<RekapTransaksi> rekapHarian(LocalDate tanggal) throws SQLException {
        List<RekapTransaksi> hasil = new ArrayList<>();
        String sql = "SELECT id, tanggal, kasir, tipe_pesanan, metode_bayar, total, bayar FROM transaksi "
                + "WHERE tanggal >= ? AND tanggal < ? ORDER BY tanggal";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(tanggal.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(tanggal.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapTransaksi(rs.getInt("id"),
                            rs.getTimestamp("tanggal").toLocalDateTime(),
                            rs.getString("kasir"), rs.getString("tipe_pesanan"), rs.getString("metode_bayar"), rs.getDouble("total"), rs.getDouble("bayar")));
                }
            }
        }
        return hasil;
    }

    //Rincian item suatu transaksi: tiap elemen berisi {deskripsi, subtotal}. */
    public List<Object[]> detailItem(int idTransaksi) throws SQLException {
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT detail, subtotal FROM detail_transaksi WHERE transaksi_id = ? ORDER BY id")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[]{rs.getString("detail"), rs.getDouble("subtotal")});
                }
            }
        }
        return hasil;
    }
}
