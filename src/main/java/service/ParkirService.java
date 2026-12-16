
package service;

import dao.*;
import model.*;
import util.KoneksiDB;

import java.sql.Connection;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Locale;

public class ParkirService {

    private final ParkirGateDao gateDao =
            new ParkirGateDao();

    private final TransaksiParkirDao transaksiDao =
            new TransaksiParkirDaoImpl();

    public record HasilMasuk(
            String nomorPlat,
            String nomorSlot,
            OffsetDateTime waktuMasuk
    ) {}

    public record HasilKeluar(
            String nomorPlat,
            long durasiMenit,
            long jamTagihan,
            BigDecimal totalBiaya
    ) {}

    // KENDARAAN MASUK
    public HasilMasuk kendaraanMasuk(
            String nomorPlat, String jenis)
            throws SQLException {

        nomorPlat = normalisasiPlat(nomorPlat);

        if ("Motor".equalsIgnoreCase(jenis)) {
            jenis = "Motor";
        } else if ("Mobil".equalsIgnoreCase(jenis)) {
            jenis = "Mobil";
        } else {
            throw new IllegalArgumentException(
                    "Jenis kendaraan tidak valid!"
            );
        }

        try (Connection con = KoneksiDB.getConnection()) {

            con.setAutoCommit(false);

            try {

                int idJenis = gateDao.cariJenis(con, jenis);

                int idKendaraan = gateDao.siapkanKendaraan(
                        con, nomorPlat, idJenis
                );

                TransaksiParkir aktif =
                        transaksiDao.findActiveByPlat(
                                con, nomorPlat
                        );

                if (aktif != null) {

                    throw new IllegalStateException(
                            "Kendaraan sudah terparkir!"
                    );
                }

                SlotParkir slot = gateDao.cariSlotKosong(
                        con, idJenis
                );

                if (slot == null) {

                    throw new IllegalStateException(
                            "Parkiran " + jenis + " penuh!"
                    );
                }

                TarifParkir tarif = gateDao.cariTarifAktif(
                        con, idJenis
                );

                if (tarif == null) {

                    throw new IllegalStateException(
                            "Tarif parkir belum tersedia!"
                    );
                }

                OffsetDateTime waktuMasuk =
                        OffsetDateTime.now();

                TransaksiParkir transaksi =
                        new TransaksiParkir(
                                idKendaraan,
                                slot.getIdSlot(),
                                tarif.getIdTarif(),
                                waktuMasuk
                        );

                if (transaksiDao.insert(con, transaksi) != 1) {
                    throw new SQLException(
                            "Gagal menyimpan transaksi!"
                    );
                }

                con.commit();

                return new HasilMasuk(
                        nomorPlat,
                        slot.getNomorSlot(),
                        waktuMasuk
                );

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);
                throw e;
            }
        }
    }

    // KENDARAAN KELUAR
    public HasilKeluar kendaraanKeluar(String nomorPlat)
            throws SQLException {

        nomorPlat = normalisasiPlat(nomorPlat);

        try (Connection con = KoneksiDB.getConnection()) {

            con.setAutoCommit(false);

            try {

                TransaksiParkir transaksi =
                        transaksiDao.findActiveByPlat(
                                con, nomorPlat
                        );

                if (transaksi == null) {

                    throw new IllegalStateException(
                            "Kendaraan tidak ditemukan!"
                    );
                }

                TarifParkir tarif = gateDao.cariTarifById(
                        con, transaksi.getIdTarif()
                );

                if (tarif == null) {

                    throw new IllegalStateException(
                            "Tarif parkir tidak ditemukan!"
                    );
                }

                OffsetDateTime waktuKeluar =
                        OffsetDateTime.now();

                Duration durasi = Duration.between(
                        transaksi.getWaktuMasuk(),
                        waktuKeluar
                );

                if (durasi.isNegative()) {

                    throw new IllegalStateException(
                            "Waktu keluar tidak valid!"
                    );
                }

                long jam = durasi.toHours();

                if (!durasi.minusHours(jam).isZero()) {
                    jam++;
                }

                jam = Math.max(1, jam);

                BigDecimal totalBiaya =
                        tarif.getTarifPerJam().multiply(
                                BigDecimal.valueOf(jam)
                        );

                int hasil = transaksiDao.checkout(
                        con,
                        transaksi.getIdTransaksi(),
                        waktuKeluar,
                        totalBiaya
                );

                if (hasil == 0) {

                    throw new SQLException(
                            "Gagal menyelesaikan transaksi!"
                    );
                }

                con.commit();

                return new HasilKeluar(
                        nomorPlat,
                        durasi.toMinutes(),
                        jam,
                        totalBiaya
                );

            } catch (SQLException | RuntimeException e) {

                rollback(con, e);
                throw e;
            }
        }
    }

    // VALIDASI NOMOR PLAT
    private String normalisasiPlat(String plat) {

        if (plat == null || plat.isBlank()) {

            throw new IllegalArgumentException(
                    "Nomor plat wajib diisi!"
            );
        }

        plat = plat.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("\\s+", "");

        if (plat.length() > 20 ||
                !plat.matches("[A-Z0-9]+")) {

            throw new IllegalArgumentException(
                    "Nomor plat tidak valid!"
            );
        }

        return plat;
    }

    // MEMBATALKAN TRANSAKSI JIKA GAGAL
    private void rollback(Connection con, Exception e) {

        try {
            con.rollback();
        } catch (SQLException ex) {
            e.addSuppressed(ex);
        }
    }
}
