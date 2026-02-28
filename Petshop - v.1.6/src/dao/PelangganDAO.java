package dao;

import koneksi.Koneksi;
import model.Pelanggan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAO {
    
    // CREATE - Tambah pelanggan baru
    public boolean tambahPelanggan(Pelanggan pelanggan) {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, alamat, no_telepon) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pelanggan.getIdPelanggan());
            pstmt.setString(2, pelanggan.getNamaPelanggan());
            pstmt.setString(3, pelanggan.getAlamat());
            pstmt.setString(4, pelanggan.getNoTelepon());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error tambah pelanggan: " + e.getMessage());
            return false;
        }
    }

    // READ - Ambil semua pelanggan
    public List<Pelanggan> getAllPelanggan() {
        List<Pelanggan> daftarPelanggan = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan";
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Pelanggan pelanggan = new Pelanggan(
                    rs.getString("id_pelanggan"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("alamat"),
                    rs.getString("no_telepon")
                );
                daftarPelanggan.add(pelanggan);
            }
        } catch (SQLException e) {
            System.out.println("Error ambil semua pelanggan: " + e.getMessage());
        }
        return daftarPelanggan;
    }

    // READ - Ambil pelanggan by ID
    public Pelanggan getPelangganById(String idPelanggan) {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idPelanggan);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Pelanggan(
                        rs.getString("id_pelanggan"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("alamat"),
                        rs.getString("no_telepon")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil pelanggan by ID: " + e.getMessage());
        }
        return null;
    }

    // UPDATE - Update pelanggan
    public boolean updatePelanggan(Pelanggan pelanggan) {
        String sql = "UPDATE pelanggan SET nama_pelanggan = ?, alamat = ?, no_telepon = ? WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pelanggan.getNamaPelanggan());
            pstmt.setString(2, pelanggan.getAlamat());
            pstmt.setString(3, pelanggan.getNoTelepon());
            pstmt.setString(4, pelanggan.getIdPelanggan());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error update pelanggan: " + e.getMessage());
            return false;
        }
    }

    // DELETE - Hapus pelanggan
    public boolean deletePelanggan(String idPelanggan) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idPelanggan);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus pelanggan: " + e.getMessage());
            return false;
        }
    }
}