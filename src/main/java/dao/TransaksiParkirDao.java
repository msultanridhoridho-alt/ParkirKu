
package dao;

import model.TransaksiParkir;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.util.List;

public interface TransaksiParkirDao {

    int insert(Connection con, TransaksiParkir transaksi)
            throws SQLException;

    List<TransaksiParkir> findAll()
            throws SQLException;

    List<TransaksiParkir> findActive()
            throws SQLException;

    TransaksiParkir findActiveByPlat(
            Connection con, String nomorPlat)
            throws SQLException;

    int checkout(
            Connection con,
            int idTransaksi,
            OffsetDateTime waktuKeluar,
            BigDecimal totalBiaya
    ) throws SQLException;
}
