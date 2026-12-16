
package dao;

import model.JenisKendaraan;
import util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JenisKendaraanDaoImpl
        implements JenisKendaraanDao {

    // CREATE
    @Override
    public int insert(JenisKendaraan jenis)
            throws SQLException {

        String sql = """
                INSERT INTO jenis_kendaraan (nama_jenis)
                VALUES (?)
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis.getNamaJenis());

            return ps.executeUpdate();
        }
    }

    // READ
    @Override
    public List<JenisKendaraan> findAll()
            throws SQLException {

        List<JenisKendaraan> daftar = new ArrayList<>();

        String sql = """
                SELECT * FROM jenis_kendaraan
                ORDER BY id_jenis
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                JenisKendaraan jenis = new JenisKendaraan(
                        rs.getInt("id_jenis"),
                        rs.getString("nama_jenis")
                );

                daftar.add(jenis);
            }
        }

        return daftar;
    }

    // UPDATE
    @Override
    public int update(JenisKendaraan jenis)
            throws SQLException {

        String sql = """
                UPDATE jenis_kendaraan
                SET nama_jenis = ?
                WHERE id_jenis = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, jenis.getNamaJenis());
            ps.setInt(2, jenis.getIdJenis());

            return ps.executeUpdate();
        }
    }

    // DELETE
    @Override
    public int delete(int idJenis)
            throws SQLException {

        String sql = """
                DELETE FROM jenis_kendaraan
                WHERE id_jenis = ?
                """;

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJenis);

            return ps.executeUpdate();
        }
    }
}
