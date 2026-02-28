package dao;

import koneksi.Koneksi;
import model.Transaksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {
    
    public boolean tambahTransaksi(Transaksi transaksi) {
        String sql = "INSERT INTO transaksi (id_transaksi, id_pelanggan, tanggal_transaksi, total_biaya) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, transaksi.getIdTransaksi());
            pstmt.setString(2, transaksi.getIdPelanggan());
            pstmt.setTimestamp(3, transaksi.getTanggalTransaksi());
            pstmt.setBigDecimal(4, transaksi.getTotalBiaya());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error tambah transaksi: " + e.getMessage());
            return false;
        }
    }

    public List<Transaksi> getAllTransaksi() {
        List<Transaksi> daftarTransaksi = new ArrayList<>();
        String sql = "SELECT * FROM transaksi";
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Transaksi transaksi = new Transaksi(
                    rs.getString("id_transaksi"),
                    rs.getString("id_pelanggan"),
                    rs.getTimestamp("tanggal_transaksi"),
                    rs.getBigDecimal("total_biaya")
                );
                daftarTransaksi.add(transaksi);
            }
        } catch (SQLException e) {
            System.out.println("Error ambil semua transaksi: " + e.getMessage());
        }
        return daftarTransaksi;
    }

    public Transaksi getTransaksiById(String idTransaksi) {
        String sql = "SELECT * FROM transaksi WHERE id_transaksi = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idTransaksi);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Transaksi(
                        rs.getString("id_transaksi"),
                        rs.getString("id_pelanggan"),
                        rs.getTimestamp("tanggal_transaksi"),
                        rs.getBigDecimal("total_biaya")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil transaksi by ID: " + e.getMessage());
        }
        return null;
    }

public boolean updateTransaksi(Transaksi transaksi) {
    String sql = "UPDATE transaksi SET id_pelanggan = ?, tanggal_transaksi = ?, total_biaya = ? WHERE id_transaksi = ?";
    try (Connection conn = Koneksi.getKoneksi();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, transaksi.getIdPelanggan());
        pstmt.setTimestamp(2, transaksi.getTanggalTransaksi());
        pstmt.setBigDecimal(3, transaksi.getTotalBiaya());
        pstmt.setString(4, transaksi.getIdTransaksi());
        return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
        System.out.println("Error update transaksi: " + e.getMessage());
        return false;
    }
}

    public boolean deleteTransaksi(String idTransaksi) {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idTransaksi);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus transaksi: " + e.getMessage());
            return false;
        }
    }
}