package koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    //Bagi pembaca, gunakan ini untuk menyambungkan database
    private static final String URL = "jdbc:mysql://localhost:3306/petshop_db"; //default mysql port 3306
    private static final String USER = "root"; //user yang mempunyai akses ke databse
    private static final String PASSWORD = ""; //password user yang mempunyai akses ke database

    public static Connection getKoneksi() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Koneksi database berhasil!");
            return conn;
        } catch (ClassNotFoundException e) {
            System.out.println("Driver tidak ditemukan: " + e.getMessage());
            return null;
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
            return null;
        }
    }
}
