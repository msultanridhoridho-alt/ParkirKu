
package model;

public class Motor extends Kendaraan {

    public Motor(String nomorPlat, int idJenis) {
        super(nomorPlat, idJenis);
    }

    @Override
    public String getNamaJenis() {
        return "Motor";
    }
}
