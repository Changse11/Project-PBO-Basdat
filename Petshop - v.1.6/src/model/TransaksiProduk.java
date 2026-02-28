// ========== TransaksiProduk.java ==========
package model;

import java.math.BigDecimal;

public class TransaksiProduk {
    private String idTransaksiProduk;
    private String idTransaksi;
    private String idProduk;
    private int jumlah;
    private BigDecimal subtotal;

    // Constructor
    public TransaksiProduk() {}

    public TransaksiProduk(String idTransaksiProduk, String idTransaksi, String idProduk, int jumlah, BigDecimal subtotal) {
        this.idTransaksiProduk = idTransaksiProduk;
        this.idTransaksi = idTransaksi;
        this.idProduk = idProduk;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    // Getter & Setter
    public String getIdTransaksiProduk() {
        return idTransaksiProduk;
    }

    public void setIdTransaksiProduk(String idTransaksiProduk) {
        this.idTransaksiProduk = idTransaksiProduk;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(String idProduk) {
        this.idProduk = idProduk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}