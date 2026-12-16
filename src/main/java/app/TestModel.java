
package app;

import model.Kendaraan;
import model.Motor;
import model.Mobil;
import java.util.ArrayList;

public class TestModel {

    public static void main(String[] args) {

        ArrayList<Kendaraan> daftar = new ArrayList<>();

        daftar.add(new Motor("B 1234 ABC", 1));
        daftar.add(new Mobil("F 5678 XYZ", 2));

        for (Kendaraan k : daftar) {
            System.out.println(
                    k.getNomorPlat() + " | " +
                            k.getNamaJenis()
            );
        }
    }
}
