
package dao;

import model.Kendaraan;
import model.Motor;
import model.Mobil;
import util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KendaraanDaoImpl implements KendaraanDao {

    // CREATE
    @Override
    public int insert(Kendaraan kendaraan)
            throws SQLException {

        String sql = """
                INSERT INTO kendaraan (nomor_plat, id_jenis)
                VALUES (?, ?)
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, kendaraan.getNomorPlat());
            ps.setInt(2, kendaraan.getIdJenis());

            return ps.executeUpdate();
        }
    }

    // READ
    @Override
    public List<Kendaraan> findAll() throws SQLException {

        List<Kendaraan> daftar = new ArrayList<>();

        String sql = """
                SELECT k.*, j.nama_jenis
                FROM kendaraan k
                JOIN jenis_kendaraan j
                ON k.id_jenis = j.id_jenis
                ORDER BY k.id_kendaraan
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

    // MENCARI NOMOR PLAT
    @Override
    public Kendaraan findByPlat(String nomorPlat)
            throws SQLException {

        String sql = """
                SELECT k.*, j.nama_jenis
                FROM kendaraan k
                JOIN jenis_kendaraan j
                ON k.id_jenis = j.id_jenis
                WHERE k.nomor_plat = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nomorPlat);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    // UPDATE NOMOR PLAT
    @Override
    public int update(Kendaraan kendaraan)
            throws SQLException {

        String sql = """
                UPDATE kendaraan
                SET nomor_plat = ?
                WHERE id_kendaraan = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, kendaraan.getNomorPlat());
            ps.setInt(2, kendaraan.getIdKendaraan());

            return ps.executeUpdate();
        }
    }

    // DELETE
    @Override
    public int delete(int idKendaraan)
            throws SQLException {

        String sql = """
                DELETE FROM kendaraan
                WHERE id_kendaraan = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idKendaraan);

            return ps.executeUpdate();
        }
    }

    // Mengubah ResultSet menjadi objek Kendaraan
    private Kendaraan petakan(ResultSet rs)
            throws SQLException {

        Kendaraan kendaraan;

        String plat = rs.getString("nomor_plat");
        int idJenis = rs.getInt("id_jenis");
        String jenis = rs.getString("nama_jenis");

        if ("Motor".equalsIgnoreCase(jenis)) {

            kendaraan = new Motor(plat, idJenis);

        } else if ("Mobil".equalsIgnoreCase(jenis)) {

            kendaraan = new Mobil(plat, idJenis);

        } else {

            throw new SQLException(
                    "Jenis kendaraan tidak dikenal: " + jenis
            );
        }

        kendaraan.setIdKendaraan(
                rs.getInt("id_kendaraan")
        );

        return kendaraan;
    }
}
