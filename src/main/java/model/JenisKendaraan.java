
package model;

public class JenisKendaraan {

    private int idJenis;
    private String namaJenis;

    public JenisKendaraan() {
    }

    public JenisKendaraan(int idJenis, String namaJenis) {
        this.idJenis = idJenis;
        this.namaJenis = namaJenis;
    }

    public int getIdJenis() {
        return idJenis;
    }

    public void setIdJenis(int idJenis) {
        this.idJenis = idJenis;
    }

    public String getNamaJenis() {
        return namaJenis;
    }

    public void setNamaJenis(String namaJenis) {
        this.namaJenis = namaJenis;
    }
}
