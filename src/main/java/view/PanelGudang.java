package view;

import dao.BahanDAO;
import model.BahanBaku;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Pencatatan stok bahan baku. Perubahan stok divalidasi oleh kelas BahanBaku.
public class PanelGudang extends JPanel {

    private static final Color BG = new Color(248, 244, 239);
    private static final Color CARD = Color.WHITE;
    private static final Color DARK = new Color(61, 42, 34);
    private static final Color BROWN = new Color(91, 62, 49);
    private static final Color BURGUNDY = new Color(128, 48, 61);
    private static final Color TEXT = new Color(55, 45, 40);
    private static final Color MUTED = new Color(130, 117, 108);
    private static final Color BORDER = new Color(224, 214, 204);
    
    private final BahanDAO bahanDAO = new BahanDAO();
    private List<BahanBaku> daftar = new ArrayList<>();

    private final DefaultTableModel model =
            Komponen.modelTabel("ID", "Bahan baku", "Stok", "Satuan", "Status");
    private final JTable tabel = new JTable(model);

    private final JTextField tfCari = new JTextField();
    private final JTextField tfNama = new JTextField();
    private final JTextField tfStok = new JTextField();
    private final JTextField tfSatuan = new JTextField();
    private final JTextField tfJumlah = new JTextField();
    private final JLabel lblJenisStok = new JLabel("Pilih bahan untuk melihat status");

    public PanelGudang() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatForm(), BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(30);
        tabel.setShowGrid(false);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabel.getTableHeader().setBackground(new Color(239, 229, 219));
        tabel.getTableHeader().setForeground(TEXT);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiForm();
            }
        });

        tfCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(DARK);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel t = new JPanel(new GridLayout(2, 1));
        t.setOpaque(false);

        JLabel a = new JLabel("Gudang & Stok");
        a.setFont(new Font("SansSerif", Font.BOLD, 18));
        a.setForeground(Color.WHITE);

        JLabel b = new JLabel("Kelola bahan baku dan pergerakan stok");
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setForeground(new Color(220, 207, 198));

        t.add(a);
        t.add(b);

        JPanel r = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        r.setOpaque(false);

        JLabel lblCari = new JLabel("Cari:");
        lblCari.setForeground(Color.WHITE);
        tfCari.setPreferredSize(new Dimension(190, 30));

        r.add(lblCari);
        r.add(tfCari);

        p.add(t, BorderLayout.WEST);
        p.add(r, BorderLayout.EAST);
        return p;
    }

    private JPanel buatTabel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatForm() {
        JPanel w = new JPanel(new BorderLayout(0, 7));
        w.setBackground(CARD);
        w.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
        w.setPreferredSize(new Dimension(0, 175));

        JLabel title = new JLabel("Kelola Bahan & Stok");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(TEXT);

        JPanel f = new JPanel(new GridLayout(1, 3, 8, 5));
        f.setOpaque(false);
        field(f, "Nama bahan", tfNama);
        field(f, "Stok", tfStok);
        field(f, "Satuan", tfSatuan);

        JPanel aksi = new JPanel(new BorderLayout());
        aksi.setOpaque(false);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        kiri.setOpaque(false);
        lblJenisStok.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblJenisStok.setForeground(MUTED);
        kiri.add(lblJenisStok);
        aksi.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        kanan.setOpaque(false);

        JButton tambah = btn("Tambah bahan", BURGUNDY);
        JButton ubah = btn("Ubah", BROWN);
        JButton hapus = btn("Hapus", new Color(125, 73, 68));
        JButton bersih = btn("Bersihkan", MUTED);
        JButton masuk = btn("+ Stok masuk", new Color(76, 111, 81));
        JButton keluar = btn("- Stok keluar", new Color(130, 76, 67));

        tfJumlah.setPreferredSize(new Dimension(75, 29));

        tambah.addActionListener(e -> tambah());
        ubah.addActionListener(e -> ubah());
        hapus.addActionListener(e -> hapus());
        bersih.addActionListener(e -> bersih());
        masuk.addActionListener(e -> ubahStok(true));
        keluar.addActionListener(e -> ubahStok(false));

        kanan.add(tambah);
        kanan.add(ubah);
        kanan.add(hapus);
        kanan.add(bersih);
        kanan.add(new JLabel("Jumlah:"));
        kanan.add(tfJumlah);
        kanan.add(masuk);
        kanan.add(keluar);

        aksi.add(kanan, BorderLayout.EAST);

        w.add(title, BorderLayout.NORTH);
        w.add(f, BorderLayout.CENTER);
        w.add(aksi, BorderLayout.SOUTH);
        return w;
    }

    private void field(JPanel p, String label, Component c) {
        JPanel w = new JPanel(new BorderLayout(0, 2));
        w.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 9));
        l.setForeground(MUTED);

        w.add(l, BorderLayout.NORTH);
        w.add(c, BorderLayout.CENTER);
        p.add(w);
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
        b.setPreferredSize(new Dimension(105, 29));
        return b;
    }

    public void muat() {
        try {
            daftar = bahanDAO.getAll();
            filter();
        } catch (SQLException ex) {
            Komponen.error(this, "Gagal memuat stok.\n" + Komponen.pesanDb(ex));
        }
    }

    private void filter() {
        String cari = tfCari.getText().trim().toLowerCase();
        model.setRowCount(0);

        for (BahanBaku b : daftar) {
            if (!cari.isEmpty() && !b.getNama().toLowerCase().contains(cari)) {
                continue;
            }
            String status;
            if(b.getStok() <= 0){
                status="HABIS";
            } else if(b.getStok() <= 5){
                status="MENIPIS";
            } else{
                status="AMAN";
            }

            model.addRow(new Object[]{
                    b.getId(),
                    b.getNama(),
                    b.getStok(),
                    b.getSatuan(),
                    status
            });
        }
    }

    private void isiForm() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        BahanBaku b = find(id);
        if (b == null) {
            return;
        }
        tfNama.setText(b.getNama());
        tfStok.setText(String.valueOf(b.getStok()));
        tfSatuan.setText(b.getSatuan());

        if (b.getStok() <= 0) {
            lblJenisStok.setText("Status: STOK HABIS");
        } else if (b.getStok() <= 5){
            lblJenisStok.setText("Status: STOK MENIPIS");
        }else{
            lblJenisStok.setText("Status: STOK AMAN");
        }
        lblJenisStok.setForeground(MUTED);
    }

    private BahanBaku find(String id) {
        for (BahanBaku b : daftar) {
            if (String.valueOf(b.getId()).equals(id)) {
                return b;
            }
        }
        return null;
    }

    private BahanBaku terpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            Komponen.info(this, "Pilih bahan di tabel terlebih dahulu.");
            return null;
        }
        return find(String.valueOf(model.getValueAt(row, 0)));
    }

    private void tambah() {
        try {
            BahanBaku b = new BahanBaku(
                    tfNama.getText(),
                    Komponen.desimal(tfStok.getText(), "Stok awal"),
                    tfSatuan.getText()
            );
            bahanDAO.tambah(b);
            bersih();
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        } catch (IllegalArgumentException ex) {
            Komponen.error(this, ex.getMessage());
        }
        muat();
    }

    private void ubah() {
        BahanBaku b = terpilih();
        if (b == null) {
            return;
        }
        try {
            b.setNama(tfNama.getText());
            b.setSatuan(tfSatuan.getText());
            bahanDAO.update(b);
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        } catch (IllegalArgumentException ex) {
            Komponen.error(this, ex.getMessage());
        }
        muat();
    }

    private void ubahStok(boolean masuk) {
        BahanBaku b = terpilih();
        if (b == null) {
            return;
        }
        try {
            double jumlah = Komponen.desimal(tfJumlah.getText(), "Jumlah");
            if (masuk) {
                b.tambahStok(jumlah);
            } else {
                b.kurangiStok(jumlah);
            }
            bahanDAO.update(b);
            tfJumlah.setText("");
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Komponen.error(this, ex.getMessage());
        }
        muat();
    }

    private void hapus() {
        BahanBaku b = terpilih();
        if (b == null) {
            return;
        }
        int yakin = JOptionPane.showConfirmDialog(
                this,
                "Hapus bahan \"" + b.getNama() + "\"?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );
        if (yakin == JOptionPane.YES_OPTION) {
            try {
                bahanDAO.hapus(b.getId());
                bersih();
            } catch (SQLException ex) {
                Komponen.error(this, Komponen.pesanDb(ex));
            }
            muat();
        }
    }

    private void bersih() {
        tfNama.setText("");
        tfStok.setText("");
        tfSatuan.setText("");
        tfJumlah.setText("");
        tabel.clearSelection();
        lblJenisStok.setText("Pilih bahan untuk melihat status");
        lblJenisStok.setForeground(MUTED);
    }
}