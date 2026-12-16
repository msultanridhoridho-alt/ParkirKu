
package dao;

import model.SlotParkir;
import util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SlotParkirDaoImpl implements SlotParkirDao {

    // CREATE
    @Override
    public int insert(SlotParkir slot)
            throws SQLException {

        String nomor = slot.getNomorSlot();

        if (nomor == null ||
                !nomor.matches("[AB](0[1-9]|10)")) {

            throw new IllegalArgumentException(
                    "Nomor slot harus A01-A10 atau B01-B10!");
        }

        String jenis = nomor.startsWith("A")
                ? "Motor" : "Mobil";

        String sql = """
                INSERT INTO slot_parkir
                (nomor_slot, id_jenis, keterangan)
                SELECT ?, id_jenis, ?
                FROM jenis_kendaraan
                WHERE id_jenis = ?
                AND nama_jenis = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nomor);
            ps.setString(2, slot.getKeterangan());
            ps.setInt(3, slot.getIdJenis());
            ps.setString(4, jenis);

            return ps.executeUpdate();
        }
    }

    // READ
    @Override
    public List<SlotParkir> findAll()
            throws SQLException {

        List<SlotParkir> daftar = new ArrayList<>();

        String sql = """
                SELECT * FROM slot_parkir
                ORDER BY nomor_slot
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
    public int update(SlotParkir slot)
            throws SQLException {

        String sql = """
                UPDATE slot_parkir
                SET keterangan = ?
                WHERE id_slot = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, slot.getKeterangan());
            ps.setInt(2, slot.getIdSlot());

            return ps.executeUpdate();
        }
    }

    // DELETE
    @Override
    public int delete(int idSlot)
            throws SQLException {

        String sql = """
                DELETE FROM slot_parkir
                WHERE id_slot = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSlot);

            return ps.executeUpdate();
        }
    }

    // MENCARI SLOT KOSONG
    @Override
    public List<SlotParkir> findAvailable(int idJenis)
            throws SQLException {

        List<SlotParkir> daftar = new ArrayList<>();

        String sql = """
                SELECT s.*
                FROM slot_parkir s
                WHERE s.id_jenis = ?
                AND NOT EXISTS (
                    SELECT 1
                    FROM transaksi_parkir t
                    WHERE t.id_slot = s.id_slot
                    AND t.waktu_keluar IS NULL
                )
                ORDER BY s.nomor_slot
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJenis);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    daftar.add(petakan(rs));
                }
            }
        }

        return daftar;
    }

    // MENCARI SLOT BERDASARKAN ID
    @Override
    public SlotParkir findById(int idSlot)
            throws SQLException {

        String sql = """
                SELECT * FROM slot_parkir
                WHERE id_slot = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSlot);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    // RESULTSET MENJADI OBJECT
    private SlotParkir petakan(ResultSet rs)
            throws SQLException {

        return new SlotParkir(
                rs.getInt("id_slot"),
                rs.getString("nomor_slot"),
                rs.getInt("id_jenis"),
                rs.getString("keterangan")
        );
    }
}
