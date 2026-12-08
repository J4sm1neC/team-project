package Database;

import Entities.Organization;
import Entities.User;
import UseCases.Login.LoginUserDataAccessInterface;
import UseCases.JoinOrganization.JoinOrganizationUserDataAccessInterface;
import UseCases.Logout.LogoutUserDataAccessInterface;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;


public class UserDataAccessObject implements
        JoinOrganizationUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface {
    private String currentUsername;

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public void setCurrentUsername(String username) {
        currentUsername = username;
    }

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
    public List<User> findByOrganization(String organizationName) throws SQLException {
        validateOrganizationName(organizationName);
        String sql = "SELECT username, password FROM public.users "
                + "WHERE organization_name = ? ORDER BY username";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, organizationName);
            try (ResultSet results = statement.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (results.next()) {
                    User user = User.UserFactory(
                            results.getString("username"), results.getString("password"), null);
                    user.setOrganization(Organization.OrganizationFactory(organizationName, null));
                    users.add(user);
                }
                return users;
            }
        }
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
        Properties localConfig = loadLocalDatabaseConfig();
        String url = configuredValue("DATABASE_URL", localConfig);
        String username = configuredValue("DATABASE_USER", localConfig);
        String password = configuredValue("DATABASE_PASSWORD", localConfig);
        return DriverManager.getConnection(url, username, password);
    }

    private static Properties loadLocalDatabaseConfig() throws SQLException {
        Path configPath = Paths.get("database.properties");
        Properties config = new Properties();
        if (!Files.exists(configPath)) {
            return config;
        }

        try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
            config.load(reader);
            return config;
        } catch (IOException e) {
            throw new SQLException("Could not read database.properties.", e);
        }
    }

    private static String configuredValue(String name, Properties localConfig) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            value = localConfig.getProperty(name);
        }
        if (value == null || value.trim().isEmpty()) {
            throw new SQLException(name + " must be set in the environment or database.properties.");
        }
        return value;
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

