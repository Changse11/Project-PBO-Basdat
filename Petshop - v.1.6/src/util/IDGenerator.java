package util;

import koneksi.Koneksi;
import java.sql.*;

/**
 * Utility class untuk generate ID otomatis dengan format sesuai database
 * Contoh: P001, P002, PROD001, T001, TP001, TL001, dll
 */
public class IDGenerator {
    
    // Generate ID Pelanggan (P001, P002, dst)
    public static String generateIdPelanggan() {
        return generateID("pelanggan", "id_pelanggan", "P");
    }
    
    // Generate ID Hewan (H001, H002, dst)
    public static String generateIdHewan() {
        return generateID("hewan", "id_hewan", "H");
    }
    
    // Generate ID Produk (PROD001, PROD002, dst)
    public static String generateIdProduk() {
        return generateID("produk", "id_produk", "PROD");
    }
    
    // Generate ID Layanan (LAY001, LAY002, dst)
    public static String generateIdLayanan() {
        return generateID("layanan", "id_layanan", "LAY");
    }
    
    // Generate ID Transaksi (T001, T002, dst)
    public static String generateIdTransaksi() {
        return generateID("transaksi", "id_transaksi", "T");
    }
    
    // Generate ID Transaksi Produk (TP001, TP002, dst)
    public static String generateIdTransaksiProduk() {
        return generateID("transaksi_produk", "id_transaksi_produk", "TP");
    }
    
    // Generate ID Transaksi Layanan (TL001, TL002, dst)
    public static String generateIdTransaksiLayanan() {
        return generateID("transaksi_layanan", "id_tlayanan", "TL");
    }
    
    /**
     * Method umum untuk generate ID
     * @param tableName nama tabel
     * @param columnName nama kolom ID
     * @param prefix prefix ID (contoh: P, PROD, T, dll)
     * @return ID yang sudah di-generate
     */
    private static String generateID(String tableName, String columnName, String prefix) {
        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn == null) {
                System.out.println("Koneksi database gagal!");
                return null;
            }
            
            // Query untuk mengambil ID terakhir
            String sql = "SELECT MAX(" + columnName + ") as max_id FROM " + tableName;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                int nextNumber = 1;
                if (rs.next()) {
                    String maxID = rs.getString("max_id");
                    System.out.println("Max ID dari " + tableName + ": " + maxID); // Debug
                    
                    if (maxID != null && !maxID.isEmpty()) {
                        // Ambil nomor dari ID terakhir
                        // Contoh: dari "T005" ambil 005 → convert ke 5 → tambah 1 → 6
                        String numberPart = maxID.replaceAll("[^0-9]", "");
                        if (!numberPart.isEmpty()) {
                            nextNumber = Integer.parseInt(numberPart) + 1;
                        }
                    }
                }
                
                // Format ID dengan leading zeros
                String generatedID = String.format("%s%03d", prefix, nextNumber);
                System.out.println("Generated ID: " + generatedID); // Debug
                return generatedID;
                
            }
            
        } catch (SQLException e) {
            System.out.println("Error generate ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}