package model;

public class Hewan {
    private String idHewan;
    private String idPelanggan;
    private String namaHewan;
    private String jenisHewan;
    private int umur;

    // Constructor
    public Hewan() {}

    public Hewan(String idHewan, String idPelanggan, String namaHewan, String jenisHewan, int umur) {
        this.idHewan = idHewan;
        this.idPelanggan = idPelanggan;
        this.namaHewan = namaHewan;
        this.jenisHewan = jenisHewan;
        this.umur = umur;
    }

    // Getter & Setter
    public String getIdHewan() {
        return idHewan;
    }

    public void setIdHewan(String idHewan) {
        this.idHewan = idHewan;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(String idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaHewan() {
        return namaHewan;
    }

    public void setNamaHewan(String namaHewan) {
        this.namaHewan = namaHewan;
    }

    public String getJenisHewan() {
        return jenisHewan;
    }

    public void setJenisHewan(String jenisHewan) {
        this.jenisHewan = jenisHewan;
    }

    public int getUmur() {
        return umur;
    }

    public void setUmur(int umur) {
        this.umur = umur;
    }
}