package dao;

import koneksi.Koneksi;
import model.Hewan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HewanDAO {
    
    public boolean tambahHewan(Hewan hewan) {
        String sql = "INSERT INTO hewan (id_hewan, id_pelanggan, nama_hewan, jenis_hewan, umur) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, hewan.getIdHewan());
            pstmt.setString(2, hewan.getIdPelanggan());
            pstmt.setString(3, hewan.getNamaHewan());
            pstmt.setString(4, hewan.getJenisHewan());
            pstmt.setInt(5, hewan.getUmur());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error tambah hewan: " + e.getMessage());
            return false;
        }
    }

    public List<Hewan> getAllHewan() {
        List<Hewan> daftarHewan = new ArrayList<>();
        String sql = "SELECT * FROM hewan";
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Hewan hewan = new Hewan(
                    rs.getString("id_hewan"),
                    rs.getString("id_pelanggan"),
                    rs.getString("nama_hewan"),
                    rs.getString("jenis_hewan"),
                    rs.getInt("umur")
                );
                daftarHewan.add(hewan);
            }
        } catch (SQLException e) {
            System.out.println("Error ambil semua hewan: " + e.getMessage());
        }
        return daftarHewan;
    }

    public List<Hewan> getHewanByIdPelanggan(String idPelanggan) {
        List<Hewan> daftarHewan = new ArrayList<>();
        String sql = "SELECT * FROM hewan WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idPelanggan);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Hewan hewan = new Hewan(
                        rs.getString("id_hewan"),
                        rs.getString("id_pelanggan"),
                        rs.getString("nama_hewan"),
                        rs.getString("jenis_hewan"),
                        rs.getInt("umur")
                    );
                    daftarHewan.add(hewan);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil hewan by ID pelanggan: " + e.getMessage());
        }
        return daftarHewan;
    }

    public Hewan getHewanById(String idHewan) {
        String sql = "SELECT * FROM hewan WHERE id_hewan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idHewan);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Hewan(
                        rs.getString("id_hewan"),
                        rs.getString("id_pelanggan"),
                        rs.getString("nama_hewan"),
                        rs.getString("jenis_hewan"),
                        rs.getInt("umur")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil hewan by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean updateHewan(Hewan hewan) {
        String sql = "UPDATE hewan SET nama_hewan = ?, jenis_hewan = ?, umur = ? WHERE id_hewan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, hewan.getNamaHewan());
            pstmt.setString(2, hewan.getJenisHewan());
            pstmt.setInt(3, hewan.getUmur());
            pstmt.setString(4, hewan.getIdHewan());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error update hewan: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteHewan(String idHewan) {
        String sql = "DELETE FROM hewan WHERE id_hewan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idHewan);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus hewan: " + e.getMessage());
            return false;
        }
    }
}