package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//Koneksi JDBC ke MySQL. Ubah nilai bawaan di bawah, atau set environment variable
//KAFE_DB_URL, KAFE_DB_USER, dan KAFE_DB_PASS.

public final class Koneksi {
    private static final String URL = env("KAFE_DB_URL",
            "jdbc:mysql://localhost:3306/kafe_db?serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&useSSL=false");
    private static final String USER = env("KAFE_DB_USER", "root");
    private static final String PASS = env("KAFE_DB_PASS", "");

    private Koneksi() {
    }

    private static String env(String kunci, String bawaan) {
        String nilai = System.getenv(kunci);
        return (nilai == null || nilai.isEmpty()) ? bawaan : nilai;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
