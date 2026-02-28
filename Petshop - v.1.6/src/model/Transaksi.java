// ========== Transaksi.java ==========
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaksi {
    private String idTransaksi;
    private String idPelanggan;
    private Timestamp tanggalTransaksi;
    private BigDecimal totalBiaya;

    // Constructor
    public Transaksi() {}

    public Transaksi(String idTransaksi, String idPelanggan, Timestamp tanggalTransaksi, BigDecimal totalBiaya) {
        this.idTransaksi = idTransaksi;
        this.idPelanggan = idPelanggan;
        this.tanggalTransaksi = tanggalTransaksi;
        this.totalBiaya = totalBiaya;
    }

    // Getter & Setter
    public String getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(String idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public Timestamp getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public void setTanggalTransaksi(Timestamp tanggalTransaksi) {
        this.tanggalTransaksi = tanggalTransaksi;
    }

    public BigDecimal getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(BigDecimal totalBiaya) {
        this.totalBiaya = totalBiaya;
    }
}
