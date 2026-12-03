package view;

import dao.TransaksiDAO;
import model.RekapTransaksi;
import model.Struk;
import util.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Rekap transaksi harian beserta rincian item tiap transaksi.
public class PanelRekap extends JPanel {

    private static final Color BG = new Color(248, 244, 239);
    private static final Color CARD = Color.WHITE;
    private static final Color DARK = new Color(61, 42, 34);
    private static final Color BROWN = new Color(91, 62, 49);
    private static final Color BURGUNDY = new Color(128, 48, 61);
    private static final Color TEXT = new Color(55, 45, 40);
    private static final Color MUTED = new Color(130, 117, 108);
    private static final Color BORDER = new Color(224, 214, 204);

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private List<RekapTransaksi> daftar = new ArrayList<>();

    private final DefaultTableModel modelTransaksi = Komponen.modelTabel(
            "No. struk", "Jam", "Kasir", "Tipe Pesanan", "Metode Pembayaran", "Total", "Bayar"
    );
    private final JTable tblTransaksi = new JTable(modelTransaksi);

    private final DefaultTableModel modelDetail = Komponen.modelTabel("Pesanan", "Subtotal");
    private final JTable tblDetail = new JTable(modelDetail);

    private final JTextField tfTanggal = new JTextField(LocalDate.now().toString());
    private final JLabel lblJumlah = new JLabel("0");
    private final JLabel lblTotal = new JLabel("Rp 0");

    public PanelRekap() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTengah(), BorderLayout.CENTER);
        add(buatRingkasan(), BorderLayout.SOUTH);

        tblTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(tblTransaksi);
        styleTable(tblDetail);

        tblTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                muatDetail();
            }
        });
    }

    private void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setFont(new Font("SansSerif", Font.PLAIN, 11));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        t.getTableHeader().setBackground(new Color(239, 229, 219));
        t.getTableHeader().setForeground(TEXT);
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(DARK);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel t = new JPanel(new GridLayout(2, 1));
        t.setOpaque(false);

        JLabel a = new JLabel("Rekap Harian");
        a.setFont(new Font("SansSerif", Font.BOLD, 18));
        a.setForeground(Color.WHITE);

        JLabel b = new JLabel("Lihat transaksi dan pendapatan berdasarkan tanggal");
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setForeground(new Color(220, 207, 198));

        t.add(a);
        t.add(b);

        JPanel f = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        f.setOpaque(false);

        JLabel lab = new JLabel("Tanggal (yyyy-MM-dd):");
        lab.setForeground(Color.WHITE);

        tfTanggal.setPreferredSize(new Dimension(115, 30));

        JButton tampil = btn("Tampilkan", BURGUNDY);
        JButton hari = btn("Hari ini", BROWN);

        tampil.addActionListener(e -> muat());
        hari.addActionListener(e -> {
            tfTanggal.setText(LocalDate.now().toString());
            muat();
        });

        f.add(lab);
        f.add(tfTanggal);
        f.add(tampil);
        f.add(hari);

        p.add(t, BorderLayout.WEST);
        p.add(f, BorderLayout.EAST);
        return p;
    }

    private JPanel buatTengah() {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));
        p.setOpaque(false);

        JPanel kiri = card("Transaksi", new JScrollPane(tblTransaksi));
        JPanel kanan = card("Rincian transaksi terpilih", new JScrollPane(tblDetail));

        p.add(kiri);
        p.add(kanan);
        return p;
    }

    private JPanel card(String title, Component c) {
        JPanel p = new JPanel(new BorderLayout(0, 7));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel l = new JLabel(title);
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        l.setForeground(TEXT);

        p.add(l, BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatRingkasan() {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));
        p.setOpaque(false);

        p.add(kartu("JUMLAH TRANSAKSI", lblJumlah));
        p.add(kartu("TOTAL PENDAPATAN", lblTotal));
        return p;
    }

    private JPanel kartu(String title, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));

        JLabel a = new JLabel(title);
        a.setFont(new Font("SansSerif", Font.BOLD, 10));
        a.setForeground(MUTED);

        value.setFont(new Font("SansSerif", Font.BOLD, 18));
        value.setForeground(BURGUNDY);

        p.add(a);
        p.add(value);
        return p;
    }

    private JButton btn(String s, Color c) {
        JButton b = new JButton(s);
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 10));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(90, 29));
        return b;
    }

    public void muat() {
        try {
            LocalDate tanggal = LocalDate.parse(tfTanggal.getText().trim());
            daftar = transaksiDAO.rekapHarian(tanggal);

            modelTransaksi.setRowCount(0);
            modelDetail.setRowCount(0);
            double total = 0;
            DateTimeFormatter jam = DateTimeFormatter.ofPattern("HH:mm");

            for (RekapTransaksi r : daftar) {
                total += r.total();
                modelTransaksi.addRow(new Object[]{
                        Struk.buatNomor(r.id()),
                        r.tanggal().format(jam),
                        r.kasir(),
                        r.tipe_pesanan(),
                        r.metode_bayar(),
                        Format.rupiah(r.total()),
                        Format.rupiah(r.bayar())
                });
            }

            lblJumlah.setText(String.valueOf(daftar.size()));
            lblTotal.setText(Format.rupiah(total));
        } catch (DateTimeParseException ex) {
            Komponen.error(this, "Format tanggal harus yyyy-MM-dd, contoh: 2026-11-10");
        } catch (SQLException ex) {
            Komponen.error(this, "Gagal memuat rekap.\n" + Komponen.pesanDb(ex));
        }
    }

    private void muatDetail() {
        int row = tblTransaksi.getSelectedRow();
        modelDetail.setRowCount(0);
        if (row < 0 || row >= daftar.size()) {
            return;
        }
        try {
            for (Object[] baris : transaksiDAO.detailItem(daftar.get(row).id())) {
                modelDetail.addRow(new Object[]{
                        baris[0],
                        Format.rupiah(((Number) baris[1]).doubleValue())
                });
            }
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        }
    }
}