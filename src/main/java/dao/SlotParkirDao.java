
package dao;

import model.SlotParkir;
import java.sql.SQLException;
import java.util.List;

public interface SlotParkirDao {

    int insert(SlotParkir slot)
            throws SQLException;

    List<SlotParkir> findAll()
            throws SQLException;

    int update(SlotParkir slot)
            throws SQLException;

    int delete(int idSlot)
            throws SQLException;

    List<SlotParkir> findAvailable(int idJenis)
            throws SQLException;

    SlotParkir findById(int idSlot)
            throws SQLException;
}
