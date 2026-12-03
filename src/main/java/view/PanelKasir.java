package view;

import dao.MenuDAO;
import dao.TransaksiDAO;
import model.ItemKeranjang;
import model.KategoriMakanan;
import model.KategoriMinuman;
import model.Makanan;
import model.MenuItem;
import model.MetodeBayar;
import model.Minuman;
import model.Sambal;
import model.Saus;
import model.Struk;
import model.TipePesanan;
import model.Transaksi;
import util.Format;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Layar kasir (POS). GUI memanggil model dan DAO, tanpa logika harga atau SQL.
public class PanelKasir extends JPanel {

    private static final Color BG = new Color(248, 244, 239);
    private static final Color CARD = Color.WHITE;
    private static final Color DARK_BROWN = new Color(61, 42, 34);
    private static final Color BROWN = new Color(91, 62, 49);
    private static final Color BURGUNDY = new Color(128, 48, 61);
    private static final Color LIGHT_BROWN = new Color(239, 229, 219);
    private static final Color TEXT = new Color(55, 45, 40);
    private static final Color MUTED = new Color(130, 117, 108);
    private static final Color BORDER = new Color(224, 214, 204);

    private final MenuDAO menuDAO = new MenuDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private List<MenuItem> katalog = new ArrayList<>();
    private Transaksi transaksi = new Transaksi();
    private MenuItem menuTerpilih;

    private final JPanel panelKartuMenu = new JPanel(new GridLayout(0, 3, 12, 12));
    private final JComboBox<String> cbKategori = new JComboBox<>(
            new String[]{"SEMUA", "COFFEE", "NON COFFEE", "NASI", "SNACK", "PASTRY", "DESSERT"}
    );
    private final JTextField tfCari = new JTextField();

    private final DefaultTableModel modelKeranjang =
            Komponen.modelTabel("No", "Pesanan", "Qty", "Harga");
    private final JTable tblKeranjang = new JTable(modelKeranjang);

    private final JLabel lblMenuTerpilih = new JLabel("Belum ada menu dipilih");
    private final JComboBox<String> cbUkuran =
            new JComboBox<>(Minuman.DAFTAR_UKURAN.toArray(new String[0]));
    private final JComboBox<Integer> cbGula =
            new JComboBox<>(new Integer[]{0, 25, 50, 75, 100});
    private final JComboBox<String> cbVarian =
            new JComboBox<>(Minuman.DAFTAR_VARIAN.toArray(new String[0]));
    private final List<JCheckBox> chkTopping = new ArrayList<>();
    private final JComboBox<Saus> cbSaus = Komponen.comboSaus();
    private final JComboBox<Sambal> cbSambal = Komponen.comboSambal();
    private boolean sedangUpdateOpsi = false;
    private final JCheckBox chkPanas = new JCheckBox("Dipanaskan");
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

    private final JLabel lblTotal = new JLabel("Rp 0");
    private final JTextField tfKasir = new JTextField("Kasir");
    private final JComboBox<TipePesanan> cbTipePesanan = new JComboBox<>(TipePesanan.values());
    private final JComboBox<MetodeBayar> cbMetodeBayar = new JComboBox<>(MetodeBayar.values());
    private final JTextField tfBayar = new JTextField();

    public void setNamaKasir(String nama) {
        if (nama != null && !nama.isBlank()) {
            tfKasir.setText(nama.trim());
            tfKasir.setEditable(false);
        }
    }

    public PanelKasir() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        tblKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cbGula.setSelectedItem(100);

        if(cbSaus.getItemCount() > 0 && cbSaus.getItemAt(0) != null){
            cbSaus.insertItemAt(null, 0);
        }
        if(cbSambal.getItemCount() > 0 && cbSambal.getItemAt(0) != null){
            cbSambal.insertItemAt(null, 0);
        }

        cbSaus.addActionListener(e -> {
            if (sedangUpdateOpsi || !cbSaus.isEnabled()) return;
            Object terpilih = cbSaus.getSelectedItem();
            boolean adaPilihan = terpilih != null
                    && !terpilih.toString().toLowerCase().contains("tanpa");
            if (adaPilihan) {
                sedangUpdateOpsi = true;
                cbSambal.setSelectedIndex(0);
                sedangUpdateOpsi = false;
            }
        });

        cbSambal.addActionListener(e -> {
            if (sedangUpdateOpsi || !cbSambal.isEnabled()) return;
            Object terpilih = cbSambal.getSelectedItem();
            boolean adaPilihan = terpilih != null
                    && !terpilih.toString().toLowerCase().contains("tanpa");
            if (adaPilihan) {
                sedangUpdateOpsi = true;
                cbSaus.setSelectedIndex(0);
                sedangUpdateOpsi = false;
            }
        });

        buatTampilan();
        tblKeranjang.setRowHeight(32);
        muat();
    }

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout(15, 15));
        utama.setOpaque(false);
        utama.add(buatHeader(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new GridLayout(1, 2, 15, 0));
        isi.setOpaque(false);
        isi.add(buatPanelMenuModern());
        isi.add(buatPanelPesanan());

        utama.add(isi, BorderLayout.CENTER);
        add(utama, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_BROWN);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel kiri = new JPanel(new GridLayout(2, 1));
        kiri.setOpaque(false);

        JLabel judul = new JLabel("Selamat datang, Kasir!");
        judul.setFont(new Font("SansSerif", Font.BOLD, 17));
        judul.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Siap melayani pesanan hari ini?");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(220, 207, 198));

        kiri.add(judul);
        kiri.add(sub);

        JPanel kanan = new JPanel(new GridLayout(2, 1));
        kanan.setOpaque(false);

        JLabel namaKafe = new JLabel("KAFE DIKEJAR DEADLINE", SwingConstants.RIGHT);
        namaKafe.setFont(new Font("SansSerif", Font.BOLD, 16));
        namaKafe.setForeground(Color.WHITE);

        JLabel slogan = new JLabel("Ngopi dulu, deadline kemudian.", SwingConstants.RIGHT);
        slogan.setFont(new Font("SansSerif", Font.ITALIC, 11));
        slogan.setForeground(new Color(220, 207, 198));

        kanan.add(namaKafe);
        kanan.add(slogan);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatPanelMenuModern() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel judul = new JPanel(new BorderLayout(0, 8));
        judul.setOpaque(false);

        JLabel title = new JLabel("Daftar Menu");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT);

        JLabel jumlah = new JLabel("Pilih menu untuk ditambahkan");
        jumlah.setFont(new Font("SansSerif", Font.PLAIN, 11));
        jumlah.setForeground(MUTED);

        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(title);
        teks.add(jumlah);
        judul.add(teks, BorderLayout.WEST);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        filter.setOpaque(false);

        JLabel lblCari = new JLabel("Cari:");
        lblCari.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblCari.setForeground(TEXT);
        
        tfCari.setPreferredSize(new Dimension(95, 28));
        tfCari.setToolTipText("Cari nama menu...");
        cbKategori.setPreferredSize(new Dimension(110, 28));

        filter.add(lblCari);
        filter.add(tfCari);
        filter.add(cbKategori);
        judul.add(filter, BorderLayout.EAST);
        panel.add(judul, BorderLayout.NORTH);

        panelKartuMenu.setOpaque(false);
        JScrollPane scroll = new JScrollPane(panelKartuMenu);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);

        cbKategori.addActionListener(e -> tampilkanKartuMenu());
        tfCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { tampilkanKartuMenu(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { tampilkanKartuMenu(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { tampilkanKartuMenu(); }
        });

        return panel;
    }

    private JPanel buatPanelPesanan() {
        JPanel kanan = new JPanel(new BorderLayout(0, 10));
        kanan.setOpaque(false);
        kanan.add(buatPanelOpsi(), BorderLayout.NORTH);
        kanan.add(buatPanelKeranjang(), BorderLayout.CENTER);
        kanan.add(buatPanelBayar(), BorderLayout.SOUTH);
        return kanan;
    }

    private JPanel buatKartuMenu(MenuItem menu) {
        boolean dipilih = menuTerpilih != null
                && menuTerpilih.getId().equals(menu.getId());

        JPanel card = new JPanel(new BorderLayout(0, 7));
        card.setPreferredSize(new Dimension(155, 230));
        card.setBackground(dipilih ? new Color(247, 234, 236) : new Color(252, 249, 246));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(dipilih ? BURGUNDY : BORDER, dipilih ? 2 : 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        card.add(buatGambarMenu(menu), BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
        info.setOpaque(false);

        JLabel kat = new JLabel(getKategoriMenu(menu).toUpperCase());
        kat.setFont(new Font("SansSerif", Font.BOLD, 9));
        kat.setForeground(BURGUNDY);

        JLabel nama = new JLabel("<html><b>" + menu.getNama() + "</b></html>");
        nama.setFont(new Font("SansSerif", Font.PLAIN, 12));
        nama.setForeground(TEXT);

        JLabel harga = new JLabel(Format.rupiah(menu.getHargaDasar()));
        harga.setFont(new Font("SansSerif", Font.BOLD, 12));
        harga.setForeground(BROWN);

        info.add(kat);
        info.add(nama);
        info.add(harga);
        card.add(info, BorderLayout.CENTER);

        JButton tambah = new JButton(dipilih ? "✓ Dipilih" : "+ Tambah");
        tambah.setBackground(dipilih ? BURGUNDY : BROWN);
        tambah.setForeground(Color.WHITE);
        tambah.setFont(new Font("SansSerif", Font.BOLD, 11));
        tambah.setFocusPainted(false);
        tambah.setBorderPainted(false);
        tambah.setPreferredSize(new Dimension(0, 30));
        tambah.addActionListener(e -> pilihMenu(menu));
        card.add(tambah, BorderLayout.SOUTH);

        return card;
    }

    private JLabel buatGambarMenu(MenuItem menu) {
        JLabel gambar = new JLabel(getKategoriMenu(menu), SwingConstants.CENTER);
        gambar.setPreferredSize(new Dimension(0, 88));
        gambar.setOpaque(true);
        gambar.setBackground(getWarnaKategori(menu));
        gambar.setForeground(Color.WHITE);
        gambar.setFont(new Font("SansSerif", Font.BOLD, 16));

        ImageIcon icon = cariGambarMenu(menu.getId());
        if(icon != null){
            Image image = icon.getImage().getScaledInstance(150,88, Image.SCALE_SMOOTH);
            gambar.setText("");
            gambar.setIcon(new ImageIcon(image));
        }
        return gambar;
    }
        private ImageIcon cariGambarMenu(String id){
            if(id == null || id.isBlank()){
                return null;
            }
            String prefix = id.toUpperCase() + "_";

            String[] folderKandidat = {
                "src/main/java/resources/images",
                "kafe-modernfix/src/main/java/resources/images",
                "src/main/resources/images",
                "kafe-modernfix/src/main/resources/images",
                "src/images",
                "resources/images",
                "images"
        };
        for (String pathFolder : folderKandidat){
            File dir = new File(pathFolder);
            if(dir.isDirectory()){
                File[] daftarFile = dir.listFiles((d, nama) -> {
                    String upper = nama.toUpperCase();
                    return (upper.equals(id.toUpperCase() + ".JPG")
                            || upper.equals(id.toUpperCase() + ".JPEG")
                            || upper.equals(id.toUpperCase() + ".PNG")
                            || upper.startsWith(prefix))
                            && (upper.endsWith(".JPG") || upper.endsWith(".JPEG") || upper.endsWith(".PNG"));
                });
                if (daftarFile != null && daftarFile.length > 0) {
                    return new ImageIcon(daftarFile[0].getAbsolutePath());
                }
            }
        }
        
        for (String ext : new String[]{".png"}) {
            java.net.URL lokasi = getClass().getResource("/images/" + id + ext);
            if (lokasi != null) {
                return new ImageIcon(lokasi);
            }
        }
        return null;
    }

    private void pilihMenu(MenuItem menu) {
        menuTerpilih = menu;
        aturOpsi();
        tampilkanKartuMenu();
    }

    private String getKategoriMenu(MenuItem menu) {
        if (menu instanceof Minuman min) {
            return min.getKategori() == KategoriMinuman.COFFEE ? "Coffee" : "Non Coffee";
        }
        if (menu instanceof Makanan makanan) {
            if (makanan.getKategori() == KategoriMakanan.NASI) return "Nasi";
            if (makanan.getKategori() == KategoriMakanan.SNACK) return "Snack";
            if (makanan.getKategori() == KategoriMakanan.PASTRY) return "Pastry";
            if (makanan.getKategori() == KategoriMakanan.DESSERT) return "Dessert";
            return "Nasi";
        }
        return "Menu";
    }

    private int urutanKategori(MenuItem menu) {
        return switch (getKategoriMenu(menu)) {
            case "Coffee" -> 1;
            case "Non Coffee" -> 2;
            case "Nasi" -> 3;
            case "Snack" -> 4;
            case "Pastry" -> 5;
            case "Dessert" -> 6;
            default -> 99;
        };
    }

    private Color getWarnaKategori(MenuItem menu) {
        return switch (getKategoriMenu(menu)) {
            case "Coffee" -> new Color(102, 70, 54);
            case "Non Coffee" -> new Color(132, 91, 107);
            case "Nasi" -> new Color(118, 82, 61);
            case "Snack" -> new Color(166, 112, 68);
            case "Pastry" -> new Color(153, 105, 75);
            case "Dessert" -> new Color(137, 82, 95);
            default -> BROWN;
        };
    }

    private void tampilkanKartuMenu() {
        panelKartuMenu.removeAll();
        String kategori = String.valueOf(cbKategori.getSelectedItem());
        String cari = tfCari.getText().trim().toLowerCase();

        List<MenuItem> menuTampil = new ArrayList<>();
        for (MenuItem menu : katalog) {
            boolean cocokNama = cari.isEmpty() || menu.getNama().toLowerCase().contains(cari);
            boolean cocokKategori = "SEMUA".equals(kategori) || getKategoriMenu(menu).equalsIgnoreCase(kategori);
            if (cocokNama && cocokKategori) {
                menuTampil.add(menu);
            }
        }
        menuTampil.sort((a, b) -> Integer.compare(urutanKategori(a), urutanKategori(b)));

        if (menuTampil.isEmpty()) {
            panelKartuMenu.setLayout(new BorderLayout());
            JLabel kosong = new JLabel("Menu tidak ditemukan.", SwingConstants.CENTER);
            kosong.setForeground(MUTED);
            panelKartuMenu.add(kosong, BorderLayout.CENTER);
        } else {
            final int kolom = 3;
            final int jarak = 10;
            final int lebarCard = 125;
            final int tinggiCard = 230;

            panelKartuMenu.setLayout(new GridLayout(0, kolom, jarak, jarak));
            for (MenuItem menu : menuTampil) {
                panelKartuMenu.add(buatKartuMenu(menu));
            }
            int baris = (int) Math.ceil(menuTampil.size() / (double) kolom);
            int tinggiPanel = baris * tinggiCard + Math.max(0, baris - 1) * jarak + 10;
            int lebarPanel = kolom * lebarCard + (kolom - 1) * jarak + 10;
            panelKartuMenu.setPreferredSize(new Dimension(lebarPanel, tinggiPanel));
        }
        panelKartuMenu.revalidate();
        panelKartuMenu.repaint();
    }

    private JPanel buatPanelOpsi() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JPanel headerOpsi = new JPanel(new GridLayout(2, 1, 0, 2));
        headerOpsi.setOpaque(false);

        JLabel judul = new JLabel("Kustomisasi Pesanan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 15));
        judul.setForeground(TEXT);

        lblMenuTerpilih.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblMenuTerpilih.setForeground(BURGUNDY);

        headerOpsi.add(judul);
        headerOpsi.add(lblMenuTerpilih);

        GridBagConstraints head = new GridBagConstraints();
        head.gridx = 0;
        head.gridy = 0;
        head.gridwidth = 2;
        head.fill = GridBagConstraints.HORIZONTAL;
        head.insets = new Insets(0, 0, 6, 0);
        p.add(headerOpsi, head);

        JPanel panelTopping = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        panelTopping.setOpaque(false);
        for (String nama : Minuman.DAFTAR_TOPPING) {
            JCheckBox chk = new JCheckBox(nama);
            chk.setOpaque(false);
            chkTopping.add(chk);
            panelTopping.add(chk);
        }

        JButton btnTambah = new JButton("Tambah ke Keranjang");
        btnTambah.setBackground(BURGUNDY);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnTambah.setFocusPainted(false);
        btnTambah.setBorderPainted(false);
        btnTambah.addActionListener(e -> tambahKeKeranjang());

        baris(p, 1, "Ukuran", cbUkuran);
        baris(p, 2, "Level gula (%)", cbGula);
        baris(p, 3, "Varian", cbVarian);
        baris(p, 4, "Topping", panelTopping);
        baris(p, 5, "Saus", cbSaus);
        baris(p, 6, "Sambal", cbSambal);
        baris(p, 7, "", chkPanas);
        baris(p, 8, "Jumlah", spJumlah);
        baris(p, 9, "", btnTambah);
        return p;
    }

    private void baris(JPanel p, int y, String label, java.awt.Component isi) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(2, 4, 2, 4);
        g.gridy = y;
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(MUTED);
        p.add(lbl, g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(isi, g);
    }

    private JPanel buatPanelKeranjang() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel judul = new JLabel("Pesanan Saat Ini");
        judul.setFont(new Font("SansSerif", Font.BOLD, 15));
        judul.setForeground(TEXT);
        p.add(judul, BorderLayout.NORTH);

        tblKeranjang.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tblKeranjang.setShowGrid(false);
        tblKeranjang.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tblKeranjang.getTableHeader().setBackground(LIGHT_BROWN);
        tblKeranjang.getTableHeader().setForeground(TEXT);
        tblKeranjang.setSelectionBackground(new Color(239, 224, 214));

        JScrollPane scroll = new JScrollPane(tblKeranjang);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        p.add(scroll, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        tombol.setOpaque(false);

        JButton btnHapus = new JButton("Hapus Item");
        JButton btnKosong = new JButton("Kosongkan");
        styleButton(btnHapus, BROWN);
        styleButton(btnKosong, new Color(125, 100, 88));

        btnHapus.addActionListener(e -> hapusItem());
        btnKosong.addActionListener(e -> {
            transaksi = new Transaksi();
            refreshKeranjang();
        });

        tombol.add(btnHapus);
        tombol.add(btnKosong);
        p.add(tombol, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatPanelBayar() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(DARK_BROWN);
        p.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel total = new JPanel(new GridLayout(2, 1));
        total.setOpaque(false);

        JLabel teks = new JLabel("TOTAL (+ PPN 10%)");
        teks.setFont(new Font("SansSerif", Font.BOLD, 10));
        teks.setForeground(new Color(210, 195, 185));

        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTotal.setForeground(Color.WHITE);

        total.add(teks);
        total.add(lblTotal);

        JPanel input = new JPanel(new GridLayout(4, 2, 6, 4));
        input.setOpaque(false);

        JLabel lblKasir = new JLabel("Kasir");
        JLabel lblTipe = new JLabel("Tipe Pesanan");
        JLabel lblMetode = new JLabel("Pembayaran");
        JLabel lblBayar = new JLabel("Uang Bayar (Rp)");

        lblKasir.setForeground(Color.WHITE);
        lblTipe.setForeground(Color.WHITE);
        lblMetode.setForeground(Color.WHITE);
        lblBayar.setForeground(Color.WHITE);

        cbMetodeBayar.addActionListener(e -> sesuaikanMetodeBayar());

        input.add(lblKasir);
        input.add(tfKasir);
        input.add(lblTipe);
        input.add(cbTipePesanan);
        input.add(lblMetode);
        input.add(cbMetodeBayar);
        input.add(lblBayar);
        input.add(tfBayar);

        JButton btnBayar = new JButton("<html><center>BAYAR &<br>CETAK STRUK</center></html>");
        btnBayar.setBackground(new Color(224, 190, 164));
        btnBayar.setForeground(DARK_BROWN);
        btnBayar.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnBayar.setFocusPainted(false);
        btnBayar.setBorderPainted(false);
        btnBayar.addActionListener(e -> bayar());

        p.add(total, BorderLayout.WEST);
        p.add(input, BorderLayout.CENTER);
        p.add(btnBayar, BorderLayout.EAST);
        return p;
    }

    private void sesuaikanMetodeBayar() {
        MetodeBayar metode = (MetodeBayar) cbMetodeBayar.getSelectedItem();
        if (metode != MetodeBayar.TUNAI && !transaksi.isKosong()) {
            tfBayar.setText(String.valueOf((long) transaksi.hitungAfterPajak()));
            tfBayar.setEditable(false);
        } else {
            tfBayar.setEditable(true);
            if (metode != MetodeBayar.TUNAI) {
                tfBayar.setText("");
            }
        }
    }

    private void styleButton(JButton button, Color warna) {
        button.setBackground(warna);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
    }

    public void muat() {
        try {
            katalog = menuDAO.getAll();
            if (menuTerpilih == null && !katalog.isEmpty()) {
                menuTerpilih = katalog.get(0);
            }
            aturOpsi();
            tampilkanKartuMenu();
        } catch (SQLException ex) {
            Komponen.error(this, "Gagal memuat menu.\n" + Komponen.pesanDb(ex));
        }
    }

    private void aturOpsi() {
        MenuItem dipilih = menuTerpilih;
        if (dipilih != null) {
            lblMenuTerpilih.setText("Dipilih: " + dipilih.getNama());
        } else {
            lblMenuTerpilih.setText("Belum ada menu dipilih");
        }

        boolean minuman = dipilih instanceof Minuman;
        boolean bolehSausSambal = (dipilih instanceof Makanan mk) && mk.getKategori() == KategoriMakanan.NASI;
        boolean bolehDipanaskan = (dipilih instanceof Makanan mk) && mk.getKategori() == KategoriMakanan.PASTRY;

        cbUkuran.setEnabled(minuman);
        cbGula.setEnabled(minuman);
        cbVarian.setEnabled(minuman);
        for (JCheckBox chk : chkTopping) {
            chk.setEnabled(minuman);
        }

        cbSaus.setEnabled(bolehSausSambal);
        cbSambal.setEnabled(bolehSausSambal);
        chkPanas.setEnabled(bolehDipanaskan);

        if (dipilih instanceof Minuman min) {
            cbUkuran.setSelectedItem(min.getUkuran());
            cbGula.setSelectedItem(min.getLevelGula());
            cbVarian.setSelectedItem(min.getVarian());
            for (JCheckBox chk : chkTopping) {
                chk.setSelected(min.getTopping().contains(chk.getText()));
            }
        } else if (dipilih instanceof Makanan mk) {
            sedangUpdateOpsi = true;
            cbSaus.setEnabled(bolehSausSambal);
            cbSambal.setEnabled(bolehSausSambal);

            if (bolehSausSambal) {
                if (mk.getSaus() != null) {
                    cbSaus.setSelectedItem(mk.getSaus());
                    cbSambal.setSelectedIndex(0);
                } else if (mk.getSambal() != null) {
                    cbSambal.setSelectedItem(mk.getSambal());
                    cbSaus.setSelectedIndex(0);
                } else {
                    cbSaus.setSelectedIndex(0);
                    cbSambal.setSelectedIndex(0);
                }
            } else {
                cbSaus.setSelectedIndex(0);
                cbSambal.setSelectedIndex(0);
            }
            chkPanas.setSelected(bolehDipanaskan && mk.isDipanaskan());
            sedangUpdateOpsi = false;
        }
}

    private void tambahKeKeranjang() {
        if (menuTerpilih == null) {
            Komponen.info(this, "Pilih menu terlebih dahulu.");
            return;
        }
        String id = menuTerpilih.getId();
        int jumlah = (Integer) spJumlah.getValue();

        try {
            MenuItem baru = menuDAO.getById(id);
            if (baru == null) {
                Komponen.error(this, "Menu sudah dihapus. Daftar menu akan dimuat ulang.");
                muat();
                return;
            }
            if (baru instanceof Minuman m) {
                m.setUkuran((String) cbUkuran.getSelectedItem());
                m.setLevelGula((Integer) cbGula.getSelectedItem());
                m.setVarian((String) cbVarian.getSelectedItem());
                for (JCheckBox chk : chkTopping) {
                    if (chk.isSelected()) {
                        m.tambahTopping(chk.getText());
                    }
                }
            } else if (baru instanceof Makanan mk) {
                if(mk.getKategori() == KategoriMakanan.NASI){
                    Saus sausDipilih = (Saus) cbSaus.getSelectedItem();
                    Sambal sambalDipilih = (Sambal) cbSambal.getSelectedItem();

                    if(sausDipilih != null && sambalDipilih != null){
                        Komponen.error(this, "Pilih salah satu saja: Saus atau Sambal.");
                        return;
                    }
                    mk.setSaus(sausDipilih);
                    mk.setSambal(sambalDipilih);
                } else{
                    mk.setSaus(null);
                    mk.setSambal(null);
                }
                mk.setDipanaskan(mk.getKategori() == KategoriMakanan.PASTRY && chkPanas.isSelected());
            }
            transaksi.tambahItem(baru, jumlah);
            spJumlah.setValue(1);
            refreshKeranjang();
        } catch (SQLException ex) {
            Komponen.error(this, Komponen.pesanDb(ex));
        } catch (IllegalArgumentException ex) {
            Komponen.error(this, ex.getMessage());
        }
    }

    private void hapusItem() {
        int row = tblKeranjang.getSelectedRow();
        if (row < 0) {
            Komponen.info(this, "Pilih item di keranjang yang akan dihapus.");
            return;
        }
        transaksi.hapusItem(row);
        refreshKeranjang();
    }

    private void refreshKeranjang() {
        modelKeranjang.setRowCount(0);
        int no = 1;
        for (ItemKeranjang item : transaksi.getItems()) {
            modelKeranjang.addRow(new Object[]{
                    no++,
                    item.getItem().detailPesanan(),
                    item.getJumlah() + "x",
                    Format.rupiah(item.hitungSubtotal())
            });
        }
        lblTotal.setText(Format.rupiah(transaksi.hitungAfterPajak()));
        sesuaikanMetodeBayar();
    }

    private void bayar() {
        if (transaksi.isKosong()) {
            Komponen.info(this, "Keranjang masih kosong.");
            return;
        }
        try {
            double bayar = Komponen.bulat(tfBayar.getText(), "Uang bayar");
            if (bayar < transaksi.hitungAfterPajak()) {
                Komponen.error(this, "Uang bayar kurang dari total belanja.");
                return;
            }
            String kasir = tfKasir.getText().trim();
            if (kasir.isEmpty()) {
                Komponen.error(this, "Nama kasir belum diisi.");
                return;
            }

            transaksi.setTipePesanan((TipePesanan) cbTipePesanan.getSelectedItem());
            transaksi.setMetodeBayar((MetodeBayar) cbMetodeBayar.getSelectedItem());

            int id = transaksiDAO.simpan(transaksi, kasir, bayar);
            Struk struk = new Struk(Struk.buatNomor(id), transaksi, kasir, bayar);
            struk.cetak();

            transaksi = new Transaksi();
            cbTipePesanan.setSelectedItem(TipePesanan.DINE_IN);
            cbMetodeBayar.setSelectedItem(MetodeBayar.TUNAI);
            refreshKeranjang();
            tfBayar.setText("");
            tfBayar.setEditable(true);
            tampilkanStruk(struk);
        } catch (SQLException ex) {
            Komponen.error(this, "Transaksi gagal disimpan.\n" + Komponen.pesanDb(ex));
        } catch (IllegalArgumentException ex) {
            Komponen.error(this, ex.getMessage());
        }
    }

    private void tampilkanStruk(Struk struk) {
        JLabel lblLogo = new JLabel(Struk.LOGO_KAFE, SwingConstants.CENTER);
        lblLogo.setFont(new Font("SanSerif", Font.PLAIN, 32));
        lblLogo.setForeground(DARK_BROWN);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(14,0,0,0));

        JTextArea area = new JTextArea(struk.generate());
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(6,20,16,20));

        JPanel kertasStruk = new JPanel(new BorderLayout());
        kertasStruk.setBackground(new Color(252, 252, 250));
        kertasStruk.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
        kertasStruk.add(lblLogo, BorderLayout.NORTH);
        kertasStruk.add(area, BorderLayout.CENTER);

        JPanel pembungkusTengah = new JPanel(new BorderLayout());
        pembungkusTengah.setBackground(new Color(235, 235, 235));
        pembungkusTengah.setBorder(BorderFactory.createEmptyBorder(15, 35, 15, 35));
        pembungkusTengah.add(area, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(pembungkusTengah);
        scroll.setPreferredSize(new Dimension(450, 500));
        scroll.setBorder(null);

        Object[] pilihan = {"Cetak (Print)", "Simpan ke file", "Tutup"};
        int hasil = JOptionPane.showOptionDialog(this, scroll, "Struk " + struk.getNomor(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, pilihan, pilihan[2]);

        if (hasil == 0) {
            try {
                if (area.print()) {
                    Komponen.info(this, "Struk berhasil dikirim ke printer.");
                }
            } catch (PrinterException ex) {
                Komponen.error(this, "Gagal mencetak struk: " + ex.getMessage());
            }
        } else if (hasil == 1) {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("struk-" + struk.getNomor() + ".pdf"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    String path = fc.getSelectedFile().getAbsolutePath();
                    if (!path.toLowerCase().endsWith(".pdf")) {
                        path += ".pdf";
                    }
                    struk.simpanPdf(path);
                    Komponen.info(this, "Struk PDF disimpan di:\n" + path);

                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(new File(path));
                    }
                } catch (IOException ex) {
                    Komponen.error(this, "Gagal menyimpan PDF: " + ex.getMessage());
                }
            }
        }
    }
}