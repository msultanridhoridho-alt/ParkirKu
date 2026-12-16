
package dao;

import util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ResetParkirDao {

    // Menghapus data simulasi saja
    public void resetSimulasi() throws SQLException {

        String hapusTransaksi = """
                DELETE FROM transaksi_parkir t
                USING kendaraan k
                WHERE t.id_kendaraan = k.id_kendaraan
                AND k.nomor_plat ~ 'SIM_PATTERN'
                """.replace("SIM_PATTERN", "^SIM[0-9A-F]{10}$");

        String hapusKendaraan = """
                DELETE FROM kendaraan
                WHERE nomor_plat ~ 'SIM_PATTERN'
                """.replace("SIM_PATTERN", "^SIM[0-9A-F]{10}$");

        try (Connection con = KoneksiDB.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps1 =
                         con.prepareStatement(hapusTransaksi);

                 PreparedStatement ps2 =
                         con.prepareStatement(hapusKendaraan)) {

                ps1.executeUpdate();
                ps2.executeUpdate();

                con.commit();

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }
        }
    }

    // Menghapus seluruh data parkir
    public void resetSemua() throws SQLException {

        String sql = """
                TRUNCATE TABLE transaksi_parkir, kendaraan
                RESTART IDENTITY
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.executeUpdate();
        }
    }
}
