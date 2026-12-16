
package app;

import dao.*;
import model.TarifParkir;
import model.JenisKendaraan;

public class TestDaoTransaksi {

    public static void main(String[] args) {

        TarifParkirDao tarifDao =
                new TarifParkirDaoImpl();

        TransaksiParkirDao transaksiDao =
                new TransaksiParkirDaoImpl();

        JenisKendaraanDao jenisDao =
                new JenisKendaraanDaoImpl();

        try {

            System.out.println("=== TARIF PARKIR ===");

            for (JenisKendaraan jenis : jenisDao.findAll()) {

                TarifParkir tarif = tarifDao.findByJenis(
                        jenis.getIdJenis()
                );

                if (tarif != null) {

                    System.out.println(
                            jenis.getNamaJenis() +
                                    " : Rp" +
                                    tarif.getTarifPerJam() +
                                    "/jam"
                    );
                }
            }

            System.out.println("\n=== TRANSAKSI PARKIR ===");

            System.out.println(
                    "Total transaksi: " +
                            transaksiDao.findAll().size()
            );

            System.out.println(
                    "Kendaraan terparkir: " +
                            transaksiDao.findActive().size()
            );

            System.out.println("\nPengujian DAO berhasil!");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
