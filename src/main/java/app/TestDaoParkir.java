
package app;

import dao.*;
import model.JenisKendaraan;
import model.SlotParkir;

public class TestDaoParkir {

    public static void main(String[] args) {

        KendaraanDao kendaraanDao =
                new KendaraanDaoImpl();

        SlotParkirDao slotDao =
                new SlotParkirDaoImpl();

        JenisKendaraanDao jenisDao =
                new JenisKendaraanDaoImpl();

        try {

            System.out.println("=== DATA KENDARAAN ===");

            System.out.println(
                    "Total kendaraan terdaftar: "
                            + kendaraanDao.findAll().size()
            );

            System.out.println("\n=== SLOT PARKIR ===");

            for (SlotParkir slot : slotDao.findAll()) {

                System.out.println(
                        slot.getIdSlot() + " | " +
                                slot.getNomorSlot()
                );
            }

            System.out.println("\n=== KAPASITAS PARKIR ===");

            System.out.println(
                    "Total slot: " + slotDao.findAll().size()
            );

            for (JenisKendaraan jenis : jenisDao.findAll()) {

                System.out.println(
                        "Slot " + jenis.getNamaJenis() +
                                " kosong: " +
                                slotDao.findAvailable(
                                        jenis.getIdJenis()
                                ).size()
                );
            }

            System.out.println("\nPengujian DAO berhasil!");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
