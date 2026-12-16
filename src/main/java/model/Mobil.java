
package model;

public class Mobil extends Kendaraan {

    public Mobil(String nomorPlat, int idJenis) {
        super(nomorPlat, idJenis);
    }

    @Override
    public String getNamaJenis() {
        return "Mobil";
    }
}
