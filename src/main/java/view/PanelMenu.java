package view;

import dao.MenuDAO;
import model.KategoriMakanan;
import model.KategoriMinuman;
import model.Makanan;
import model.MenuItem;
import model.Minuman;
import model.Sambal;
import model.Saus;
import util.Format;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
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

// CRUD data menu (Create, Read, Update, Delete)
public class PanelMenu extends JPanel {

    private static final Color BG = new Color(248, 244, 239);
    private static final Color CARD = Color.WHITE;
    private static final Color DARK = new Color(61, 42, 34);
    private static final Color BROWN = new Color(91, 62, 49);
    private static final Color BURGUNDY = new Color(128, 48, 61);
    private static final Color TEXT = new Color(55, 45, 40);
    private static final Color MUTED = new Color(130, 117, 108);
    private static final Color BORDER = new Color(224, 214, 204);

    private final MenuDAO menuDAO = new MenuDAO();
    private List<MenuItem> katalog = new ArrayList<>();

    private final DefaultTableModel model = Komponen.modelTabel(
            "ID", "Nama", "Jenis", "Kategori", "Saus", "Sambal", "Dipanaskan", "Harga dasar"
    );
    private final JTable tabel = new JTable(model);

    private final JTextField tfCari = new JTextField();
    private final JTextField tfId = new JTextField("(otomatis)");
    private final JTextField tfNama = new JTextField();
    private final JTextField tfHarga = new JTextField();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Makanan", "Minuman"});
    private final JComboBox<KategoriMinuman> cbKatMinuman = new JComboBox<>(KategoriMinuman.values());
    private final JComboBox<KategoriMakanan> cbKatMakanan = new JComboBox<>(KategoriMakanan.values());
    private final JComboBox<Saus> cbSaus = Komponen.comboSaus();
    private final JComboBox<Sambal> cbSambal = Komponen.comboSambal();
    private final JCheckBox chkPanas = new JCheckBox("Dipanaskan");

    public PanelMenu() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);

        add(buatHeader(), BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatForm(), BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(30);
        tabel.setShowGrid(false);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabel.getTableHeader().setBackground(new Color(239, 229, 219));
        tabel.getTableHeader().setForeground(TEXT);

        tfId.setEditable(false);
        cbJenis.addActionListener(e -> aturForm());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        tfCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterTabel(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterTabel(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterTabel(); }
        });

        aturForm();
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(DARK);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);

        JLabel a = new JLabel("Kelola Menu");
        a.setFont(new Font("SansSerif", Font.BOLD, 18));
        a.setForeground(Color.WHITE);

        JLabel b = new JLabel("Kelola data makanan dan minuman kafe");
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setForeground(new Color(220, 207, 198));

        text.add(a);
        text.add(b);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        right.setOpaque(false);

        JLabel lblCari = new JLabel("Cari:");
        lblCari.setForeground(Color.WHITE);
        tfCari.setPreferredSize(new Dimension(190, 30));
        tfCari.setToolTipText("Cari nama menu...");

        right.add(lblCari);
        right.add(tfCari);

        p.add(text, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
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
        JPanel wrap = new JPanel(new BorderLayout(0, 7));
        wrap.setBackground(CARD);
        wrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
        wrap.setPreferredSize(new Dimension(0, 175));

        JLabel title = new JLabel("Form Menu");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(TEXT);

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 5));
        form.setOpaque(false);

        field(form, "ID", tfId);
        field(form, "Nama menu", tfNama);
        field(form, "Harga dasar (Rp)", tfHarga);
        field(form, "Jenis", cbJenis);
        field(form, "Kategori minuman", cbKatMinuman);
        field(form, "Kategori makanan", cbKatMakanan);
        field(form, "Saus", cbSaus);
        field(form, "Sambal", cbSambal);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        kiri.setOpaque(false);
        chkPanas.setOpaque(false);
        kiri.add(chkPanas);
        bawah.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        kanan.setOpaque(false);

        JButton tambah = tombol("Tambah", BURGUNDY);
        JButton ubah = tombol("Ubah", BROWN);
        JButton hapus = tombol("Hapus", new Color(125, 73, 68));
        JButton bersih = tombol("Bersihkan", new Color(125, 100, 88));

        tambah.addActionListener(e -> tambah());
        ubah.addActionListener(e -> ubah());
        hapus.addActionListener(e -> hapus());
        bersih.addActionListener(e -> bersihkan());

        kanan.add(tambah);
        kanan.add(ubah);
        kanan.add(hapus);
        kanan.add(bersih);

        bawah.add(kanan, BorderLayout.EAST);

        wrap.add(title, BorderLayout.NORTH);
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(bawah, BorderLayout.SOUTH);
        return wrap;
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

    private JButton tombol(String s, Color c) {
        JButton b = new JButton(s);
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 10));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(88, 29));
        return b;
    }

    public void muat() {
        try {
            katalog = menuDAO.getAll();
            filterTabel();
        } catch (SQLException ex) {
            Komponen.error(this, "Gagal memuat menu.\n" + Komponen.pesanDb(ex));
        }
    }

    private void filterTabel() {
        String cari = tfCari.getText().trim().toLowerCase();
        model.setRowCount(0);

        for (MenuItem m : katalog) {
            if (!cari.isEmpty() && !m.getNama().toLowerCase().contains(cari)) {
                continue;
            }
            String kategori = "-";
            String saus = "-";
            String sambal = "-";
            String panas = "-";

            if (m instanceof Minuman min) {
                kategori = min.getKategori() != null ? min.getKategori().getLabel() : "-";
            } else if (m instanceof Makanan mk) {
                kategori = mk.getKategori() != null ? mk.getKategori().getLabel() : "-";
                saus = mk.getSaus() == null ? "-" : mk.getSaus().getLabel();
                sambal = mk.getSambal() == null ? "-" : mk.getSambal().getLabel();
                panas = mk.isDipanaskan() ? "Ya" : "Tidak";
            }

            model.addRow(new Object[]{
                    m.getId(),
                    m.getNama(),
                    Format.judul(m.getTipe()),
                    kategori,
                    saus,
                    sambal,
                    panas,
                    Format.rupiah(m.getHargaDasar())
            });
        }
    }

    private void aturForm() {
        boolean minuman = "Minuman".equals(cbJenis.getSelectedItem());
        KategoriMakanan katMak = (KategoriMakanan) cbKatMakanan.getSelectedItem();
        boolean bolehSausSambal = !minuman && katMak == KategoriMakanan.NASI;
        boolean bolehDipanaskan = !minuman && katMak == KategoriMakanan.PASTRY;

        cbKatMinuman.setEnabled(minuman);
        cbKatMakanan.setEnabled(!minuman);

        cbSaus.setEnabled(bolehSausSambal);
        cbSambal.setEnabled(bolehSausSambal);

        if(!bolehSausSambal){
            cbSaus.setSelectedItem(null);
            cbSambal.setSelectedItem(null);
        }

        chkPanas.setEnabled(bolehDipanaskan);
        if(!bolehDipanaskan){
            chkPanas.setEnabled(false);
        }
    }

    private void isiFormDariTabel() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        MenuItem m = null;
        for (MenuItem x : katalog) {
            if (x.getId().equals(id)) {
                m = x;
                break;
            }
        }
        if (m == null) {
            return;
        }

        tfId.setText(m.getId());
        tfNama.setText(m.getNama());
        tfHarga.setText(String.valueOf((long) m.getHargaDasar()));
        cbJenis.setSelectedItem(Format.judul(m.getTipe()));
        cbJenis.setEnabled(false);

        if (m instanceof Minuman min) {
            cbKatMinuman.setSelectedItem(min.getKategori());
        } else if (m instanceof Makanan mk) {
            cbKatMakanan.setSelectedItem(mk.getKategori());
            cbSaus.setSelectedItem(mk.getSaus());
            cbSambal.setSelectedItem(mk.getSambal());
            chkPanas.setSelected(mk.isDipanaskan());
        }
        aturForm();
    }

    private void bersihkan() {
        tabel.clearSelection();
        tfId.setText("(otomatis)");
        tfNama.setText("");
        tfHarga.setText("");
        cbJenis.setEnabled(true);
        cbJenis.setSelectedIndex(0);
        cbKatMinuman.setSelectedIndex(0);
        cbKatMakanan.setSelectedIndex(0);
        cbSaus.setSelectedItem(null);
        cbSambal.setSelectedItem(null);
        chkPanas.setSelected(false);
        aturForm();
    }

    /** Membuat objek Makanan/Minuman sesuai isi form. */
    private MenuItem bangun(String id) {
        String nama = tfNama.getText();
        double harga = Komponen.bulat(tfHarga.getText(), "Harga");
        if ("Minuman".equals(cbJenis.getSelectedItem())) {
            return new Minuman(id, nama, harga, (KategoriMinuman) cbKatMinuman.getSelectedItem());
        }
        return new Makanan(
                id,
                nama,
                harga,
                (KategoriMakanan) cbKatMakanan.getSelectedItem(),
                chkPanas.isSelected(),
                (Saus) cbSaus.getSelectedItem(),
                (Sambal) cbSambal.getSelectedItem()
        );
    }

    private void tambah() {
        try {
            String awalan = "Minuman".equals(cbJenis.getSelectedItem()) ? "M" : "F";
            MenuItem baru = bangun(menuDAO.idBaru(awalan));
            menuDAO.tambah(baru);
            muat();
            bersihkan();
            Komponen.info(this, "Menu " + baru.getNama() + " ditambahkan dengan ID " + baru.getId() + ".");
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        } catch (IllegalArgumentException ex) {
            Komponen.error(this, ex.getMessage());
        }
    }

    private void ubah() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            Komponen.info(this, "Pilih menu di tabel yang akan diubah.");
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        try {
            MenuItem baru = bangun(id);
            if (menuDAO.update(baru)) {
                muat();
                bersihkan();
                Komponen.info(this, "Menu berhasil diubah.");
            } else {
                Komponen.error(this, "Menu tidak ditemukan di database.");
            }
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        } catch (IllegalArgumentException ex) {
            Komponen.error(this, ex.getMessage());
        }
    }

    private void hapus() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            Komponen.info(this, "Pilih menu di tabel yang akan dihapus.");
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        String nama = String.valueOf(model.getValueAt(row, 1));
        int yakin = JOptionPane.showConfirmDialog(
                this,
                "Hapus menu \"" + nama + "\"?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );
        if (yakin != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            menuDAO.hapus(id);
            muat();
            bersihkan();
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        }
    }
}