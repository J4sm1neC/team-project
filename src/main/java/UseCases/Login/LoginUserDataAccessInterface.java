package UseCases.Login;

import DataAccess.UserDataAccessInterface;
import Entities.User;
import java.sql.SQLException;
import java.util.List;

public interface LoginUserDataAccessInterface extends UserDataAccessInterface{
    void setCurrentUsername(String name);

    List<User> findByOrganization(String organizationName) throws SQLException;
}
