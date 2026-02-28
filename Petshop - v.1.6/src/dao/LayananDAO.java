package dao;

import koneksi.Koneksi;
import model.Layanan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LayananDAO {
    
    public boolean tambahLayanan(Layanan layanan) {
        String sql = "INSERT INTO layanan (id_layanan, jenis_layanan, keterangan, biaya) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, layanan.getIdLayanan());
            pstmt.setString(2, layanan.getJenisLayanan());
            pstmt.setString(3, layanan.getKeterangan());
            pstmt.setBigDecimal(4, layanan.getBiaya());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error tambah layanan: " + e.getMessage());
            return false;
        }
    }

    public List<Layanan> getAllLayanan() {
        List<Layanan> daftarLayanan = new ArrayList<>();
        String sql = "SELECT * FROM layanan";
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Layanan layanan = new Layanan(
                    rs.getString("id_layanan"),
                    rs.getString("jenis_layanan"),
                    rs.getString("keterangan"),
                    rs.getBigDecimal("biaya")
                );
                daftarLayanan.add(layanan);
            }
        } catch (SQLException e) {
            System.out.println("Error ambil semua layanan: " + e.getMessage());
        }
        return daftarLayanan;
    }

    public Layanan getLayananById(String idLayanan) {
        String sql = "SELECT * FROM layanan WHERE id_layanan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idLayanan);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Layanan(
                        rs.getString("id_layanan"),
                        rs.getString("jenis_layanan"),
                        rs.getString("keterangan"),
                        rs.getBigDecimal("biaya")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil layanan by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean updateLayanan(Layanan layanan) {
        String sql = "UPDATE layanan SET jenis_layanan = ?, keterangan = ?, biaya = ? WHERE id_layanan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, layanan.getJenisLayanan());
            pstmt.setString(2, layanan.getKeterangan());
            pstmt.setBigDecimal(3, layanan.getBiaya());
            pstmt.setString(4, layanan.getIdLayanan());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error update layanan: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteLayanan(String idLayanan) {
        String sql = "DELETE FROM layanan WHERE id_layanan = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idLayanan);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus layanan: " + e.getMessage());
            return false;
        }
    }
}