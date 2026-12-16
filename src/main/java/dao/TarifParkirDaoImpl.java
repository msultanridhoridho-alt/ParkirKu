
package dao;

import model.TarifParkir;
import util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class TarifParkirDaoImpl implements TarifParkirDao {

    // CREATE
    @Override
    public int insert(TarifParkir tarif)
            throws SQLException {

        validasiTarif(tarif.getTarifPerJam());

        String sql = """
                INSERT INTO tarif_parkir
                (id_jenis, tarif_per_jam)
                VALUES (?, ?)
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tarif.getIdJenis());
            ps.setBigDecimal(2, tarif.getTarifPerJam());

            return ps.executeUpdate();
        }
    }

    // READ
    @Override
    public List<TarifParkir> findAll()
            throws SQLException {

        List<TarifParkir> daftar = new ArrayList<>();

        String sql = """
                SELECT * FROM tarif_parkir
                ORDER BY id_tarif DESC
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(petakan(rs));
            }
        }

        return daftar;
    }

    // UPDATE
    @Override
    public int update(TarifParkir tarif)
            throws SQLException {

        validasiTarif(tarif.getTarifPerJam());

        String sql = """
                UPDATE tarif_parkir
                SET tarif_per_jam = ?
                WHERE id_tarif = ?
                AND NOT EXISTS (
                    SELECT 1 FROM transaksi_parkir
                    WHERE id_tarif = tarif_parkir.id_tarif
                )
                """;

        try (Connection con = KoneksiDB.getConnection()) {

            con.setAutoCommit(false);

            try {

                kunciJenis(con, tarif.getIdTarif());

                try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                    ps.setBigDecimal(1, tarif.getTarifPerJam());
                    ps.setInt(2, tarif.getIdTarif());

                    int hasil = ps.executeUpdate();

                    if (hasil == 0) {
                        throw new IllegalStateException(
                                "Tarif sudah digunakan dalam transaksi. "
                                        + "Silakan tambahkan tarif baru.");
                    }

                    con.commit();
                    return hasil;
                }

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // DELETE
    @Override
    public int delete(int idTarif)
            throws SQLException {

        String sql = """
                DELETE FROM tarif_parkir t
                WHERE t.id_tarif = ?
                AND NOT EXISTS (
                    SELECT 1 FROM transaksi_parkir tr
                    WHERE tr.id_tarif = t.id_tarif
                )
                AND EXISTS (
                    SELECT 1 FROM tarif_parkir lainnya
                    WHERE lainnya.id_jenis = t.id_jenis
                    AND lainnya.id_tarif <> t.id_tarif
                )
                """;

        try (Connection con = KoneksiDB.getConnection()) {

            con.setAutoCommit(false);

            try {

                kunciJenis(con, idTarif);

                try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                    ps.setInt(1, idTarif);

                    int hasil = ps.executeUpdate();

                    if (hasil == 0) {
                        throw new IllegalStateException(
                                "Tarif tidak dapat dihapus karena "
                                        + "sudah digunakan atau merupakan "
                                        + "tarif terakhir jenis kendaraan.");
                    }

                    con.commit();
                    return hasil;
                }

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // MENGUNCI JENIS SAAT PERUBAHAN TARIF
    private void kunciJenis(Connection con, int idTarif)
            throws SQLException {

        String sql = """
                SELECT j.id_jenis
                FROM jenis_kendaraan j
                JOIN tarif_parkir t
                ON j.id_jenis = t.id_jenis
                WHERE t.id_tarif = ?
                FOR UPDATE OF j
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, idTarif);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalStateException(
                            "Data tarif tidak ditemukan!");
                }
            }
        }
    }

    // MENCARI TARIF TERBARU
    @Override
    public TarifParkir findByJenis(int idJenis)
            throws SQLException {

        String sql = """
                SELECT * FROM tarif_parkir
                WHERE id_jenis = ?
                ORDER BY id_tarif DESC
                LIMIT 1
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJenis);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    @Override
    public TarifParkir findById(int idTarif)
            throws SQLException {

        String sql = """
                SELECT * FROM tarif_parkir
                WHERE id_tarif = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTarif);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    private void validasiTarif(BigDecimal tarif) {

        if (tarif == null
                || tarif.signum() <= 0
                || tarif.stripTrailingZeros().scale() > 0
                || tarif.compareTo(
                new BigDecimal("999999999999")) > 0) {

            throw new IllegalArgumentException(
                    "Tarif harus berupa bilangan bulat positif!");
        }
    }

    private TarifParkir petakan(ResultSet rs)
            throws SQLException {

        return new TarifParkir(
                rs.getInt("id_tarif"),
                rs.getInt("id_jenis"),
                rs.getBigDecimal("tarif_per_jam")
        );
    }
}
