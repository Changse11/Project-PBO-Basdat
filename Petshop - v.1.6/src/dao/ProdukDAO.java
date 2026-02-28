package dao;

import koneksi.Koneksi;
import model.Produk;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {
    
    public boolean tambahProduk(Produk produk) {
        String sql = "INSERT INTO produk (id_produk, nama_produk, jenis_produk, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, produk.getIdProduk());
            pstmt.setString(2, produk.getNamaProduk());
            pstmt.setString(3, produk.getJenisProduk());
            pstmt.setBigDecimal(4, produk.getHarga());
            pstmt.setInt(5, produk.getStok());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error tambah produk: " + e.getMessage());
            return false;
        }
    }

    public List<Produk> getAllProduk() {
        List<Produk> daftarProduk = new ArrayList<>();
        String sql = "SELECT * FROM produk";
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Produk produk = new Produk(
                    rs.getString("id_produk"),
                    rs.getString("nama_produk"),
                    rs.getString("jenis_produk"),
                    rs.getBigDecimal("harga"),
                    rs.getInt("stok")
                );
                daftarProduk.add(produk);
            }
        } catch (SQLException e) {
            System.out.println("Error ambil semua produk: " + e.getMessage());
        }
        return daftarProduk;
    }

    public Produk getProdukById(String idProduk) {
        String sql = "SELECT * FROM produk WHERE id_produk = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idProduk);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Produk(
                        rs.getString("id_produk"),
                        rs.getString("nama_produk"),
                        rs.getString("jenis_produk"),
                        rs.getBigDecimal("harga"),
                        rs.getInt("stok")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ambil produk by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean updateProduk(Produk produk) {
        String sql = "UPDATE produk SET nama_produk = ?, jenis_produk = ?, harga = ?, stok = ? WHERE id_produk = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, produk.getNamaProduk());
            pstmt.setString(2, produk.getJenisProduk());
            pstmt.setBigDecimal(3, produk.getHarga());
            pstmt.setInt(4, produk.getStok());
            pstmt.setString(5, produk.getIdProduk());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error update produk: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteProduk(String idProduk) {
        String sql = "DELETE FROM produk WHERE id_produk = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idProduk);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error hapus produk: " + e.getMessage());
            return false;
        }
    }
}