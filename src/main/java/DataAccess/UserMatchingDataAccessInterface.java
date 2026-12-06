package DataAccess;

import UseCases.Core.UserMatchingData;
import java.sql.SQLException;
import java.util.Optional;

public interface UserMatchingDataAccessInterface {
    void create(UserMatchingData matchingData) throws SQLException;

    void update(UserMatchingData matchingData) throws SQLException;

    void updatePreferences(UserMatchingData matchingData) throws SQLException;

    Optional<UserMatchingData> findByUsername(String username) throws SQLException;
}
