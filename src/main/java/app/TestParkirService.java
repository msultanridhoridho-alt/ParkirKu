
package app;

import service.ParkirService;
import java.util.UUID;

public class TestParkirService {

    public static void main(String[] args) {

        ParkirService service = new ParkirService();

        String plat = "TEST" +
                UUID.randomUUID().toString().substring(0, 8);

        try {

            System.out.println("=== KENDARAAN MASUK ===");

            ParkirService.HasilMasuk masuk =
                    service.kendaraanMasuk(plat, "Motor");

            System.out.println("Plat  : " + masuk.nomorPlat());
            System.out.println("Jenis : Motor");
            System.out.println("Slot  : " + masuk.nomorSlot());
            System.out.println("Berhasil masuk!");

            System.out.println("\n=== KENDARAAN KELUAR ===");

            ParkirService.HasilKeluar keluar =
                    service.kendaraanKeluar(plat);

            System.out.println("Plat   : " + keluar.nomorPlat());

            System.out.println(
                    "Durasi : " + keluar.durasiMenit() + " menit"
            );

            System.out.println(
                    "Tagihan: " + keluar.jamTagihan() + " jam"
            );

            System.out.println(
                    "Biaya  : Rp" + keluar.totalBiaya()
            );

            System.out.println("Berhasil keluar!");

            System.out.println(
                    "\nPengujian sistem parkir berhasil!"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
