package dao;

import koneksi.Koneksi;
import model.TransaksiLayanan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransaksiLayananDAO {

    public boolean tambahTransaksiLayanan(TransaksiLayanan tl) {
        String sql = "INSERT INTO transaksi_layanan (id_tlayanan, id_transaksi, id_layanan, id_hewan, tanggal_masuk, tanggal_keluar, subtotal) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tl.getIdTLayanan());
            pstmt.setString(2, tl.getIdTransaksi());
            pstmt.setString(3, tl.getIdLayanan());
            pstmt.setString(4, tl.getIdHewan());
            pstmt.setTimestamp(5, tl.getTanggalMasuk());
            pstmt.setTimestamp(6, tl.getTanggalKeluar());
            pstmt.setBigDecimal(7, tl.getSubtotal());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error tambah transaksi layanan: " + e.getMessage());
            return false;
        }
    }

    public List<TransaksiLayanan> getByIdTransaksi(String idTransaksi) {
        List<TransaksiLayanan> daftar = new ArrayList<>();
        String sql = "SELECT * FROM transaksi_layanan WHERE id_transaksi = ?";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idTransaksi);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    TransaksiLayanan tl = new TransaksiLayanan(
                            rs.getString("id_tlayanan"),
                            rs.getString("id_transaksi"),
                            rs.getString("id_layanan"),
                            rs.getString("id_hewan"),
                            rs.getTimestamp("tanggal_masuk"),
                            rs.getTimestamp("tanggal_keluar"),
                            rs.getBigDecimal("subtotal")
                    );
                    daftar.add(tl);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil transaksi layanan: " + e.getMessage());
        }
        return daftar;
    }

    public boolean updateTanggalKeluar(String idTLayanan, Timestamp tanggalKeluar) {
        String sql = "UPDATE transaksi_layanan SET tanggal_keluar = ? WHERE id_tlayanan = ?";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setTimestamp(1, tanggalKeluar);
            pstmt.setString(2, idTLayanan);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error update tanggal keluar: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteByIdTransaksi(String idTransaksi) {
        String sql = "DELETE FROM transaksi_layanan WHERE id_transaksi = ?";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idTransaksi);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus transaksi layanan: " + e.getMessage());
            return false;
        }
    }
    // Hapus satu item layanan

    public boolean deleteTransaksiLayanan(String idTLayanan) {
        String sql = "DELETE FROM transaksi_layanan WHERE id_tlayanan = ?";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idTLayanan);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus transaksi layanan: " + e.getMessage());
            return false;
        }
    }

// Update item layanan
    public boolean updateTransaksiLayanan(TransaksiLayanan tl) {
        String sql = "UPDATE transaksi_layanan SET id_layanan = ?, id_hewan = ?, tanggal_masuk = ?, tanggal_keluar = ?, subtotal = ? WHERE id_tlayanan = ?";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tl.getIdLayanan());
            pstmt.setString(2, tl.getIdHewan());
            pstmt.setTimestamp(3, tl.getTanggalMasuk());
            pstmt.setTimestamp(4, tl.getTanggalKeluar());
            pstmt.setBigDecimal(5, tl.getSubtotal());
            pstmt.setString(6, tl.getIdTLayanan());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error update transaksi layanan: " + e.getMessage());
            return false;
        }
    }
}
