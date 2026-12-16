
package dao;

import model.Kendaraan;
import java.sql.SQLException;
import java.util.List;

public interface KendaraanDao {

    int insert(Kendaraan kendaraan) throws SQLException;

    List<Kendaraan> findAll() throws SQLException;

    Kendaraan findByPlat(String nomorPlat) throws SQLException;

    int update(Kendaraan kendaraan) throws SQLException;

    int delete(int idKendaraan) throws SQLException;
}
