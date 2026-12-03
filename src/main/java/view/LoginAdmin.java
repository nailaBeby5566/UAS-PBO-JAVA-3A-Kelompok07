package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

public class LoginAdmin extends JFrame {
    private static final Color BG = new Color(248, 244, 239);
    private static final Color DARK = new Color(61, 42, 34);
    private static final Color BURGUNDY = new Color(128, 48, 61);
    private static final Color BORDER = new Color(224, 214, 204);

    private final JTextField tfUsername = new JTextField(15);
    private final JPasswordField pfPassword = new JPasswordField(15);

    public LoginAdmin() {
        setTitle("Log In - Kafe Dikejar Deadline");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 560);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BG);
        add(buatHalaman());
    }

    private JPanel buatHalaman() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG);

        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setPreferredSize(new Dimension(430, 460));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));

        // BRAND
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);

        JLabel logo = new JLabel("☕", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(DARK);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.PLAIN, 28));
        logo.setPreferredSize(new Dimension(58, 58));
        brand.add(logo, BorderLayout.WEST);

        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);

        JLabel nama = new JLabel("KAFE DIKEJAR DEADLINE");
        nama.setFont(new Font("SansSerif", Font.BOLD, 17));
        nama.setForeground(DARK);

        JLabel alamat = new JLabel("Sistem Kasir Java Swing + MySQL");
        alamat.setFont(new Font("SansSerif", Font.PLAIN, 11));
        alamat.setForeground(new Color(130, 117, 108));

        brandText.add(nama);
        brandText.add(alamat);
        brand.add(brandText, BorderLayout.CENTER);

        // FORM
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);

        JLabel judul = new JLabel("Masuk ke akun");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        judul.setForeground(new Color(30, 30, 30));
        g.gridy = 0;
        form.add(judul, g);

        JLabel sub = new JLabel("Masukkan nama kasir dan password untuk melanjutkan.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(100, 90, 84));
        g.gridy = 1;
        g.insets = new Insets(0, 0, 20, 0);
        form.add(sub, g);

        g.insets = new Insets(4, 0, 4, 0);

        JLabel userLabel = new JLabel("Nama Kasir");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.gridy = 2;
        form.add(userLabel, g);

        styleField(tfUsername);
        tfUsername.setToolTipText("Contoh: Marsya");
        g.gridy = 3;
        form.add(tfUsername, g);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.gridy = 4;
        form.add(passLabel, g);

        styleField(pfPassword);
        g.gridy = 5;
        form.add(pfPassword, g);

        JButton btnLogin = new JButton("Log in ke Kasir");
        btnLogin.setBackground(BURGUNDY);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setPreferredSize(new Dimension(0, 42));

        btnLogin.addActionListener(e -> prosesLogin());
        pfPassword.addActionListener(e -> prosesLogin());

        g.gridy = 6;
        g.insets = new Insets(18, 0, 0, 0);
        form.add(btnLogin, g);

        JLabel info = new JLabel("Password demo: 1234", SwingConstants.CENTER);
        info.setFont(new Font("SansSerif", Font.PLAIN, 10));
        info.setForeground(new Color(150, 140, 133));

        card.add(brand, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(info, BorderLayout.SOUTH);

        root.add(card);
        return root;
    }

    private void styleField(JTextField field) {
        field.setPreferredSize(new Dimension(0, 40));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
    }

    private void prosesLogin() {
        String user = tfUsername.getText().trim();
        String pass = new String(pfPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            Komponen.error(this, "Nama kasir dan password wajib diisi!");
            return;
        }

        if (pass.equals("1234")) {
            FormUtama formUtama = new FormUtama(user);
            formUtama.setVisible(true);
            dispose();
        } else {
            Komponen.error(this, "Password salah!");
            pfPassword.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginAdmin().setVisible(true));
    }
}