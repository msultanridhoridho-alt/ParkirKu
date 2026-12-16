
package model;

public abstract class Kendaraan {

    private int idKendaraan;
    private String nomorPlat;
    private int idJenis;

    public Kendaraan(String nomorPlat, int idJenis) {
        this.nomorPlat = nomorPlat;
        this.idJenis = idJenis;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public String getNomorPlat() {
        return nomorPlat;
    }

    public void setNomorPlat(String nomorPlat) {
        this.nomorPlat = nomorPlat;
    }

    public int getIdJenis() {
        return idJenis;
    }

    public abstract String getNamaJenis();
}
