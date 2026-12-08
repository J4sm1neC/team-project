package DataAccess;

import Entities.Organization;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface OrganizationDataAccessInterface {
    void create(Organization organization) throws SQLException;

    void update(String existingName, Organization organization) throws SQLException;

    Optional<Organization> findByName(String name) throws SQLException;

    List<Organization> findAll() throws SQLException;
}
