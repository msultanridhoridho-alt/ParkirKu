
package service;

import dao.*;
import model.*;

import java.util.*;
import java.sql.SQLException;

public class SimulasiService {

    private final ParkirService parkirService =
            new ParkirService();

    private final KendaraanDao kendaraanDao =
            new KendaraanDaoImpl();

    private final TransaksiParkirDao transaksiDao =
            new TransaksiParkirDaoImpl();

    private final SlotParkirDao slotDao =
            new SlotParkirDaoImpl();

    private final JenisKendaraanDao jenisDao =
            new JenisKendaraanDaoImpl();

    private final Random random = new Random();

    public String jalankanSimulasi() throws SQLException {

        List<TransaksiParkir> transaksiAktif =
                transaksiDao.findActive();

        Set<Integer> idAktif = new HashSet<>();

        for (TransaksiParkir t : transaksiAktif) {
            idAktif.add(t.getIdKendaraan());
        }

        List<Kendaraan> kendaraanSimulasi =
                new ArrayList<>();

        for (Kendaraan k : kendaraanDao.findAll()) {

            if (idAktif.contains(k.getIdKendaraan())
                    && k.getNomorPlat().matches(
                    "SIM[0-9A-F]{10}")) {

                kendaraanSimulasi.add(k);
            }
        }

        List<String> jenisTersedia = new ArrayList<>();

        for (JenisKendaraan jenis : jenisDao.findAll()) {

            String nama = jenis.getNamaJenis();

            if (("Motor".equals(nama) ||
                    "Mobil".equals(nama))
                    && !slotDao.findAvailable(
                    jenis.getIdJenis()).isEmpty()) {

                jenisTersedia.add(nama);
            }
        }

        // Peluang keluar 40%, masuk 60%.
        boolean keluar = !kendaraanSimulasi.isEmpty()
                && (jenisTersedia.isEmpty()
                || random.nextInt(100) < 40);

        if (keluar) {

            Kendaraan k = kendaraanSimulasi.get(
                    random.nextInt(
                            kendaraanSimulasi.size()));

            ParkirService.HasilKeluar hasil =
                    parkirService.kendaraanKeluar(
                            k.getNomorPlat());

            return "KELUAR | " + k.getNamaJenis()
                    + " | " + hasil.nomorPlat()
                    + " | Rp" + hasil.totalBiaya();
        }

        if (jenisTersedia.isEmpty()) {
            return "Parkiran penuh. Menunggu slot kosong.";
        }

        String jenis = jenisTersedia.get(
                random.nextInt(jenisTersedia.size()));

        String plat = "SIM" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10)
                .toUpperCase(Locale.ROOT);

        ParkirService.HasilMasuk hasil =
                parkirService.kendaraanMasuk(
                        plat, jenis);

        return "MASUK | " + jenis
                + " | " + hasil.nomorPlat()
                + " | Slot " + hasil.nomorSlot();
    }
}
