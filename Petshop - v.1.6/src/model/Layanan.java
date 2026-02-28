// ========== Layanan.java ==========
package model;

import java.math.BigDecimal;

public class Layanan {
    private String idLayanan;
    private String jenisLayanan;
    private String keterangan;
    private BigDecimal biaya;

    // Constructor
    public Layanan() {}

    public Layanan(String idLayanan, String jenisLayanan, String keterangan, BigDecimal biaya) {
        this.idLayanan = idLayanan;
        this.jenisLayanan = jenisLayanan;
        this.keterangan = keterangan;
        this.biaya = biaya;
    }

    // Getter & Setter
    public String getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(String idLayanan) {
        this.idLayanan = idLayanan;
    }

    public String getJenisLayanan() {
        return jenisLayanan;
    }

    public void setJenisLayanan(String jenisLayanan) {
        this.jenisLayanan = jenisLayanan;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public BigDecimal getBiaya() {
        return biaya;
    }

    public void setBiaya(BigDecimal biaya) {
        this.biaya = biaya;
    }
}