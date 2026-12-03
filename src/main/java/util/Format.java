package util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Format {
    private static final NumberFormat ANGKA = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));

    private Format() {
    }

    public static String rupiah(double nilai) {
        return "Rp " + ANGKA.format(Math.round(nilai)); //Ex: 18000 > "Rp 18.000"
    }

    public static String judul(String teks) {
        if (teks == null || teks.isEmpty()) {
            return "";
        }
        return teks.substring(0, 1).toUpperCase() + teks.substring(1).toLowerCase(); //Ex: MINUMAN > Minuman
    }
}
