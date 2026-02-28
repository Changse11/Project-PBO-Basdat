// ========== TransaksiLayanan.java ==========
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class TransaksiLayanan {
    private String idTLayanan;
    private String idTransaksi;
    private String idLayanan;
    private String idHewan;
    private Timestamp tanggalMasuk;
    private Timestamp tanggalKeluar;
    private BigDecimal subtotal;

    // Constructor
    public TransaksiLayanan() {}

    public TransaksiLayanan(String idTLayanan, String idTransaksi, String idLayanan, String idHewan, 
                            Timestamp tanggalMasuk, Timestamp tanggalKeluar, BigDecimal subtotal) {
        this.idTLayanan = idTLayanan;
        this.idTransaksi = idTransaksi;
        this.idLayanan = idLayanan;
        this.idHewan = idHewan;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalKeluar = tanggalKeluar;
        this.subtotal = subtotal;
    }

    // Getter & Setter
    public String getIdTLayanan() {
        return idTLayanan;
    }

    public void setIdTLayanan(String idTLayanan) {
        this.idTLayanan = idTLayanan;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(String idLayanan) {
        this.idLayanan = idLayanan;
    }

    public String getIdHewan() {
        return idHewan;
    }

    public void setIdHewan(String idHewan) {
        this.idHewan = idHewan;
    }

    public Timestamp getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(Timestamp tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public Timestamp getTanggalKeluar() {
        return tanggalKeluar;
    }

    public void setTanggalKeluar(Timestamp tanggalKeluar) {
        this.tanggalKeluar = tanggalKeluar;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
