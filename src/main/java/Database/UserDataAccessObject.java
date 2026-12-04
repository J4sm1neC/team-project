package Database;

import Entities.Organization;
import Entities.User;
import UseCases.JoinOrganization.JoinOrganizationUserDataAccessInterface;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;


public class UserDataAccessObject implements JoinOrganizationUserDataAccessInterface {
    @Override
    public void create(User user) throws SQLException {
        validateUser(user);
        String organizationName = getOptionalOrganizationName(user);
        String sql = "INSERT INTO public.users (username, password, organization_name) VALUES (?, ?, ?)";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setString(3, organizationName);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Creating the user did not insert exactly one row.");
            }
        }
    }

    @Override
    public void update(String username, User user) throws SQLException {
        validateUser(user);
        validateUsername(username);
        String organizationName = getOrganizationName(user);
        if (!username.equals(user.getUsername())) {
            throw new IllegalArgumentException("Username cannot be changed.");
        }

        String sql = "UPDATE public.users SET password = ?, organization_name = ? WHERE username = ?";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getPassword());
            statement.setString(2, organizationName);
            statement.setString(3, username);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Updating the user did not update exactly one row.");
            }
        }
    }

    @Override
    public Optional<User> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, password, organization_name FROM public.users WHERE username = ?";
        String foundUsername;
        String password;
        String organizationName;
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                foundUsername = results.getString("username");
                password = results.getString("password");
                organizationName = results.getString("organization_name");
            }
        }
        Organization organization = organizationName == null
                ? null
                : Organization.OrganizationFactory(organizationName, null);
        User user = User.UserFactory(foundUsername, password, null);
        user.setOrganization(organization);
        return Optional.of(user);
    }

    @Override
    public boolean doesUserExist(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username "
                + "FROM public.users WHERE username = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    static Connection openConnection() throws SQLException {
    return DriverManager.getConnection(
            "jdbc:postgresql://ep-lingering-voice-be3x9s30-pooler.c-9.us-east-2.aws.neon.tech/neondb?sslmode=require",
            "neondb_owner",
            "npg_lQMNDIZV2w5T");
}
    private static String getOrganizationName(User user) {
        Organization organization = user.getOrganization();
        if (organization == null) {
            throw new IllegalArgumentException("One organization is required.");
        }
        return validateOrganizationName(organization.getName());
    }

    private static String getOptionalOrganizationName(User user) {
        Organization organization = user.getOrganization();
        return organization == null ? null : validateOrganizationName(organization.getName());
    }

    private static String validateOrganizationName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Organization name is required.");
        }
        return name;
    }

    private static void validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }
        validateUsername(user.getUsername());
        if (user.getPassword() == null) {
            throw new IllegalArgumentException("Password is required.");
        }
    }

    private static void validateUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}

