
package dao;

import model.SlotParkir;
import model.TarifParkir;
import java.sql.*;

public class ParkirGateDao {

    public int cariJenis(Connection con, String jenis)
            throws SQLException {

        String sql = """
                SELECT id_jenis FROM jenis_kendaraan
                WHERE nama_jenis = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_jenis");
                }

                throw new SQLException(
                        "Jenis kendaraan tidak ditemukan!"
                );
            }
        }
    }

    public int siapkanKendaraan(Connection con,
                                String plat, int idJenis)
            throws SQLException {

        String insert = """
                INSERT INTO kendaraan (nomor_plat, id_jenis)
                VALUES (?, ?)
                ON CONFLICT (nomor_plat) DO NOTHING
                """;

        try (PreparedStatement ps = con.prepareStatement(insert)) {

            ps.setString(1, plat);
            ps.setInt(2, idJenis);
            ps.executeUpdate();
        }

        String select = """
                SELECT * FROM kendaraan
                WHERE nomor_plat = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps = con.prepareStatement(select)) {

            ps.setString(1, plat);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    if (rs.getInt("id_jenis") != idJenis) {

                        throw new IllegalStateException(
                                "Jenis kendaraan tidak sesuai!"
                        );
                    }

                    return rs.getInt("id_kendaraan");
                }

                throw new SQLException(
                        "Kendaraan tidak ditemukan!"
                );
            }
        }
    }

    public SlotParkir cariSlotKosong(
            Connection con, int idJenis)
            throws SQLException {

        String sql = """
                SELECT s.*
                FROM slot_parkir s
                WHERE s.id_jenis = ?
                AND NOT EXISTS (
                    SELECT 1 FROM transaksi_parkir t
                    WHERE t.id_slot = s.id_slot
                    AND t.waktu_keluar IS NULL
                )
                ORDER BY s.nomor_slot
                LIMIT 1
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJenis);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new SlotParkir(
                            rs.getInt("id_slot"),
                            rs.getString("nomor_slot"),
                            rs.getInt("id_jenis")
                    );
                }

                return null;
            }
        }
    }

    public TarifParkir cariTarifAktif(
            Connection con, int idJenis)
            throws SQLException {

        String sql = """
                SELECT * FROM tarif_parkir
                WHERE id_jenis = ?
                ORDER BY id_tarif DESC
                LIMIT 1
                """;

        return bacaTarif(con, sql, idJenis);
    }

    public TarifParkir cariTarifById(
            Connection con, int idTarif)
            throws SQLException {

        String sql = """
                SELECT * FROM tarif_parkir
                WHERE id_tarif = ?
                """;

        return bacaTarif(con, sql, idTarif);
    }

    private TarifParkir bacaTarif(
            Connection con, String sql, int id)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new TarifParkir(
                            rs.getInt("id_tarif"),
                            rs.getInt("id_jenis"),
                            rs.getBigDecimal("tarif_per_jam")
                    );
                }

                return null;
            }
        }
    }
}
