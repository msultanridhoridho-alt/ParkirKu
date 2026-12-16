
package dao;

import util.KoneksiDB;

import java.sql.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class LaporanParkirDao {

    public record BarisLaporan(
            int idTransaksi,
            String nomorPlat,
            String jenis,
            String nomorSlot,
            OffsetDateTime waktuMasuk,
            OffsetDateTime waktuKeluar,
            BigDecimal tarifPerJam,
            BigDecimal totalBiaya,
            String status
    ) {}

    public List<BarisLaporan> findAll()
            throws SQLException {

        List<BarisLaporan> daftar =
                new ArrayList<>();

        String sql = """
                SELECT
                    t.id_transaksi,
                    k.nomor_plat,
                    j.nama_jenis,
                    s.nomor_slot,
                    t.waktu_masuk,
                    t.waktu_keluar,
                    p.tarif_per_jam,
                    t.total_biaya,
                    CASE
                        WHEN t.waktu_keluar IS NULL
                        THEN 'Terparkir'
                        ELSE 'Selesai'
                    END AS status
                FROM transaksi_parkir t

                JOIN kendaraan k
                ON t.id_kendaraan = k.id_kendaraan

                JOIN jenis_kendaraan j
                ON k.id_jenis = j.id_jenis

                JOIN slot_parkir s
                ON t.id_slot = s.id_slot

                JOIN tarif_parkir p
                ON t.id_tarif = p.id_tarif

                ORDER BY t.waktu_masuk DESC
                """;

        try (Connection con = KoneksiDB.getConnection();

             PreparedStatement ps =
                     con.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                daftar.add(new BarisLaporan(

                        rs.getInt("id_transaksi"),

                        rs.getString("nomor_plat"),

                        rs.getString("nama_jenis"),

                        rs.getString("nomor_slot"),

                        rs.getObject(
                                "waktu_masuk",
                                OffsetDateTime.class),

                        rs.getObject(
                                "waktu_keluar",
                                OffsetDateTime.class),

                        rs.getBigDecimal("tarif_per_jam"),

                        rs.getBigDecimal("total_biaya"),

                        rs.getString("status")
                ));
            }
        }

        return daftar;
    }
}
