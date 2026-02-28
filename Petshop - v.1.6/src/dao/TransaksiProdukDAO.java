package dao;

import koneksi.Koneksi;
import model.TransaksiProduk;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransaksiProdukDAO {
    
    public boolean tambahTransaksiProduk(TransaksiProduk tp) {
        String sql = "INSERT INTO transaksi_produk (id_transaksi_produk, id_transaksi, id_produk, jumlah, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tp.getIdTransaksiProduk());
            pstmt.setString(2, tp.getIdTransaksi());
            pstmt.setString(3, tp.getIdProduk());
            pstmt.setInt(4, tp.getJumlah());
            pstmt.setBigDecimal(5, tp.getSubtotal());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error tambah transaksi produk: " + e.getMessage());
            return false;
        }
    }

    public List<TransaksiProduk> getByIdTransaksi(String idTransaksi) {
        List<TransaksiProduk> daftar = new ArrayList<>();
        String sql = "SELECT * FROM transaksi_produk WHERE id_transaksi = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idTransaksi);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    TransaksiProduk tp = new TransaksiProduk(
                        rs.getString("id_transaksi_produk"),
                        rs.getString("id_transaksi"),
                        rs.getString("id_produk"),
                        rs.getInt("jumlah"),
                        rs.getBigDecimal("subtotal")
                    );
                    daftar.add(tp);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil transaksi produk: " + e.getMessage());
        }
        return daftar;
    }

    public boolean deleteByIdTransaksi(String idTransaksi) {
        String sql = "DELETE FROM transaksi_produk WHERE id_transaksi = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idTransaksi);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus transaksi produk: " + e.getMessage());
            return false;
        }
    }
    
    // Hapus satu item produk
public boolean deleteTransaksiProduk(String idTransaksiProduk) {
    String sql = "DELETE FROM transaksi_produk WHERE id_transaksi_produk = ?";
    try (Connection conn = Koneksi.getKoneksi();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, idTransaksiProduk);
        return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
        System.out.println("Error hapus transaksi produk: " + e.getMessage());
        return false;
    }
}

// Update item produk
public boolean updateTransaksiProduk(TransaksiProduk tp) {
    String sql = "UPDATE transaksi_produk SET jumlah = ?, subtotal = ? WHERE id_transaksi_produk = ?";
    try (Connection conn = Koneksi.getKoneksi();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, tp.getJumlah());
        pstmt.setBigDecimal(2, tp.getSubtotal());
        pstmt.setString(3, tp.getIdTransaksiProduk());
        return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
        System.out.println("Error update transaksi produk: " + e.getMessage());
        return false;
    }
}
}