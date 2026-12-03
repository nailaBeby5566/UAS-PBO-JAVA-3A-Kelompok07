package view;

import model.Saus;
import model.Sambal;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;

//GUI
final class Komponen {
    private Komponen() {
    }

    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    //Combo box saus dengan satu pilihan kosong ("Tanpa saus"). */
    static JComboBox<Saus> comboSaus() {
        DefaultComboBoxModel<Saus> model = new DefaultComboBoxModel<>();
        model.addElement(null);
        for (Saus s : Saus.values()) {
            model.addElement(s);
        }
        JComboBox<Saus> combo = new JComboBox<>(model);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean fokus) {
                return super.getListCellRendererComponent(list, value == null ? "Tanpa saus" : value,
                        index, selected, fokus);
            }
        });
        return combo;
    }

    static JComboBox<Sambal> comboSambal() {
        DefaultComboBoxModel<Sambal> model = new DefaultComboBoxModel<>();
        model.addElement(null);
        for (Sambal s : Sambal.values()) {
            model.addElement(s);
        }
        JComboBox<Sambal> combo = new JComboBox<>(model);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean fokus) {
                return super.getListCellRendererComponent(list, value == null ? "Tanpa sambal" : value,
                        index, selected, fokus);
            }
        });
        return combo;
    }

    /** Bilangan bulat dari teks. Titik/koma pemisah ribuan diabaikan: "18.000" menjadi 18000. */
    static double bulat(String teks, String namaField) {
        String digit = teks == null ? "" : teks.replaceAll("[^0-9]", "");
        if (digit.isEmpty() || digit.length() > 12) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
        return Double.parseDouble(digit);
    }

    /** Bilangan desimal dari teks, koma dianggap titik: "2,5" menjadi 2.5. */
    static double desimal(String teks, String namaField) {
        try {
            return Double.parseDouble(teks.trim().replace(",", "."));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
    }

    static void error(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static String pesanDb(java.sql.SQLException ex) {
        return "Kesalahan database: " + ex.getMessage()
                + "\n\nPastikan MySQL aktif, database kafe_db sudah dibuat (database/kafe_db.sql),"
                + "\ndan user/password di util/Koneksi.java sudah benar.";
    }
}