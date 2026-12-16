
package dao;

import model.TransaksiParkir;
import util.KoneksiDB;

import java.sql.*;
import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransaksiParkirDaoImpl
        implements TransaksiParkirDao {

    // Kendaraan masuk
    @Override
    public int insert(Connection con,
                      TransaksiParkir transaksi)
            throws SQLException {

        String sql = """
                INSERT INTO transaksi_parkir
                (id_kendaraan, id_slot, id_tarif, waktu_masuk)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, transaksi.getIdKendaraan());
            ps.setInt(2, transaksi.getIdSlot());
            ps.setInt(3, transaksi.getIdTarif());
            ps.setObject(4, transaksi.getWaktuMasuk());

            return ps.executeUpdate();
        }
    }

    // Menampilkan semua riwayat transaksi
    @Override
    public List<TransaksiParkir> findAll()
            throws SQLException {

        String sql = """
                SELECT * FROM transaksi_parkir
                ORDER BY waktu_masuk DESC
                """;

        return ambilData(sql);
    }

    // Menampilkan kendaraan yang masih parkir
    @Override
    public List<TransaksiParkir> findActive()
            throws SQLException {

        String sql = """
                SELECT * FROM transaksi_parkir
                WHERE waktu_keluar IS NULL
                ORDER BY waktu_masuk
                """;

        return ambilData(sql);
    }

    // Mencari kendaraan yang masih parkir
    @Override
    public TransaksiParkir findActiveByPlat(
            Connection con, String nomorPlat)
            throws SQLException {

        String sql = """
                SELECT t.*
                FROM transaksi_parkir t
                JOIN kendaraan k
                ON t.id_kendaraan = k.id_kendaraan
                WHERE k.nomor_plat = ?
                AND t.waktu_keluar IS NULL
                FOR UPDATE OF t
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nomorPlat);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    // Kendaraan keluar
    @Override
    public int checkout(
            Connection con,
            int idTransaksi,
            OffsetDateTime waktuKeluar,
            BigDecimal totalBiaya)
            throws SQLException {

        String sql = """
                UPDATE transaksi_parkir
                SET waktu_keluar = ?,
                    total_biaya = ?
                WHERE id_transaksi = ?
                AND waktu_keluar IS NULL
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setObject(1, waktuKeluar);
            ps.setBigDecimal(2, totalBiaya);
            ps.setInt(3, idTransaksi);

            return ps.executeUpdate();
        }
    }

    // Mengambil kumpulan data transaksi
    private List<TransaksiParkir> ambilData(String sql)
            throws SQLException {

        List<TransaksiParkir> daftar = new ArrayList<>();

        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(petakan(rs));
            }
        }

        return daftar;
    }

    // Mengubah ResultSet menjadi objek
    private TransaksiParkir petakan(ResultSet rs)
            throws SQLException {

        TransaksiParkir transaksi = new TransaksiParkir();

        transaksi.setIdTransaksi(
                rs.getInt("id_transaksi"));

        transaksi.setIdKendaraan(
                rs.getInt("id_kendaraan"));

        transaksi.setIdSlot(
                rs.getInt("id_slot"));

        transaksi.setIdTarif(
                rs.getInt("id_tarif"));

        transaksi.setWaktuMasuk(
                rs.getObject("waktu_masuk",
                        OffsetDateTime.class));

        transaksi.setWaktuKeluar(
                rs.getObject("waktu_keluar",
                        OffsetDateTime.class));

        transaksi.setTotalBiaya(
                rs.getBigDecimal("total_biaya"));

        return transaksi;
    }
}
