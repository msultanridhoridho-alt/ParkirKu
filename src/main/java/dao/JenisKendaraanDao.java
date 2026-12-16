
package dao;

import model.JenisKendaraan;
import java.sql.SQLException;
import java.util.List;

public interface JenisKendaraanDao {

    int insert(JenisKendaraan jenis) throws SQLException;

    List<JenisKendaraan> findAll() throws SQLException;

    int update(JenisKendaraan jenis) throws SQLException;

    int delete(int idJenis) throws SQLException;
}
