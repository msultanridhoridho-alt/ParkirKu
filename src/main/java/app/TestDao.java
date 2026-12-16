
package app;

import dao.JenisKendaraanDao;
import dao.JenisKendaraanDaoImpl;
import model.JenisKendaraan;

public class TestDao {

    public static void main(String[] args) {

        JenisKendaraanDao dao =
                new JenisKendaraanDaoImpl();

        try {

            System.out.println("========================");
            System.out.println("   DATA JENIS KENDARAAN");
            System.out.println("========================");

            for (JenisKendaraan jenis : dao.findAll()) {

                System.out.println(
                        jenis.getIdJenis() + " | " +
                                jenis.getNamaJenis()
                );
            }

            System.out.println("========================");
            System.out.println("Pengujian DAO berhasil!");

        } catch (Exception e) {

            System.out.println("Terjadi kesalahan:");
            System.out.println(e.getMessage());
        }
    }
}
