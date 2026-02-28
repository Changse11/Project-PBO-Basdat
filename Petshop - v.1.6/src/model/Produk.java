// ========== Produk.java ==========
package model;

import java.math.BigDecimal;

public class Produk {
    private String idProduk;
    private String namaProduk;
    private String jenisProduk;
    private BigDecimal harga;
    private int stok;

    // Constructor
    public Produk() {}

    public Produk(String idProduk, String namaProduk, String jenisProduk, BigDecimal harga, int stok) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.jenisProduk = jenisProduk;
        this.harga = harga;
        this.stok = stok;
    }

    // Getter & Setter
    public String getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(String idProduk) {
        this.idProduk = idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getJenisProduk() {
        return jenisProduk;
    }

    public void setJenisProduk(String jenisProduk) {
        this.jenisProduk = jenisProduk;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }
}