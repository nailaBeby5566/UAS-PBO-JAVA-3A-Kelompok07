package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

// Jendela utama: satu aplikasi dengan empat halaman (kasir, menu, gudang, rekap).
public class FormUtama extends JFrame {
    private static final Color BG = new Color(248, 244, 239);
    private static final Color DARK = new Color(61, 42, 34);
    private static final Color BURGUNDY = new Color(128, 48, 61);
    private static final Color TEXT = new Color(55, 45, 40);

    private final PanelKasir panelKasir = new PanelKasir();
    private final PanelMenu panelMenu = new PanelMenu();
    private final PanelGudang panelGudang = new PanelGudang();
    private final PanelRekap panelRekap = new PanelRekap();

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel lblHalaman = new JLabel("Kasir");
    private final JLabel lblKasir = new JLabel("Kasir");

    public FormUtama() {
        this("Kasir");
    }

    public FormUtama(String namaKasir) {
        super("Kafe Dikejar Deadline - Kasir & Gudang (" + namaKasir + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);

        panelKasir.setNamaKasir(namaKasir);
        lblKasir.setText("Kasir: " + namaKasir);

        content.setBackground(BG);
        content.add(panelKasir, "KASIR");
        content.add(panelMenu, "MENU");
        content.add(panelGudang, "GUDANG");
        content.add(panelRekap, "REKAP");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(buatContent(), BorderLayout.CENTER);
        setContentPane(root);

        // Data dimuat ulang setiap halaman dibuka, jadi perubahan di halaman lain selalu terlihat.
        tampilkan("KASIR");
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(DARK);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 18, 18));

        JPanel atas = new JPanel(new GridLayout(0, 1, 0, 6));
        atas.setOpaque(false);

        JLabel logo = new JLabel("☕", SwingConstants.CENTER);
        logo.setFont(new Font("SansSerif", Font.PLAIN, 38));
        logo.setForeground(Color.WHITE);

        JLabel nama = new JLabel(
                "<html><div style='text-align:center'>KAFE<br>DIKEJAR<br>DEADLINE</div></html>",
                SwingConstants.CENTER
        );
        nama.setFont(new Font("SansSerif", Font.BOLD, 20));
        nama.setForeground(Color.WHITE);

        JLabel slogan = new JLabel(
                "<html><div style='text-align:center'>Ngopi dulu, deadline kemudian.</div></html>",
                SwingConstants.CENTER
        );
        slogan.setFont(new Font("SansSerif", Font.ITALIC, 10));
        slogan.setForeground(new Color(220, 207, 198));

        atas.add(logo);
        atas.add(nama);
        atas.add(slogan);

        JPanel menu = new JPanel(new GridLayout(4, 1, 0, 10));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(55, 0, 0, 0));

        JButton kasir = tombolSidebar("Kasir");
        JButton kelola = tombolSidebar("Kelola Menu");
        JButton gudang = tombolSidebar("Gudang");
        JButton rekap = tombolSidebar("Rekap Harian");

        kasir.addActionListener(e -> tampilkan("KASIR"));
        kelola.addActionListener(e -> tampilkan("MENU"));
        gudang.addActionListener(e -> tampilkan("GUDANG"));
        rekap.addActionListener(e -> tampilkan("REKAP"));

        menu.add(kasir);
        menu.add(kelola);
        menu.add(gudang);
        menu.add(rekap);

        JLabel footer = new JLabel(
                "<html><div style='text-align:center'>Sistem Kasir<br>Java Swing + MySQL</div></html>",
                SwingConstants.CENTER
        );
        footer.setFont(new Font("SansSerif", Font.PLAIN, 10));
        footer.setForeground(new Color(190, 174, 164));

        sidebar.add(atas, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton tombolSidebar(String text) {
        JButton b = new JButton(text);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(BURGUNDY);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 10));
        return b;
    }

    private JPanel buatContent() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        lblHalaman.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblHalaman.setForeground(TEXT);

        lblKasir.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblKasir.setForeground(BURGUNDY);

        top.add(lblHalaman, BorderLayout.WEST);
        top.add(lblKasir, BorderLayout.EAST);

        wrapper.add(top, BorderLayout.NORTH);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private void tampilkan(String halaman) {
        cards.show(content, halaman);
        switch (halaman) {
            case "KASIR" -> {
                lblHalaman.setText("Kasir");
                panelKasir.muat();
            }
            case "MENU" -> {
                lblHalaman.setText("Kelola Menu");
                panelMenu.muat();
            }
            case "GUDANG" -> {
                lblHalaman.setText("Gudang");
                panelGudang.muat();
            }
            case "REKAP" -> {
                lblHalaman.setText("Rekap Harian");
                panelRekap.muat();
            }
            default -> { }
        }
    }
}