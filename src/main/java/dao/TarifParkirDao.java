
package dao;

import model.TarifParkir;
import java.sql.SQLException;
import java.util.List;

public interface TarifParkirDao {

    int insert(TarifParkir tarif)
            throws SQLException;

    List<TarifParkir> findAll()
            throws SQLException;

    int update(TarifParkir tarif)
            throws SQLException;

    int delete(int idTarif)
            throws SQLException;

    TarifParkir findByJenis(int idJenis)
            throws SQLException;

    TarifParkir findById(int idTarif)
            throws SQLException;
}
