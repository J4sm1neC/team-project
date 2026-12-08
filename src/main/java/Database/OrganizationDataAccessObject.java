package Database;

import DataAccess.OrganizationDataAccessInterface;
import Entities.Organization;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrganizationDataAccessObject implements OrganizationDataAccessInterface {
    @Override
    public void create(Organization organization) throws SQLException {
        validateOrganization(organization);
        String sql = "INSERT INTO public.organization (organization_name, logo_url) VALUES (?, ?)";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, organization.getName());
            statement.setString(2, organization.getLogoURL());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Creating the organization did not insert exactly one row.");
            }
        }
    }

    @Override
    public void update(String existingName, Organization organization) throws SQLException {
        validateOrganization(organization);
        validateName(existingName);
        String sql = "UPDATE public.organization SET organization_name = ?, logo_url = ? "
                + "WHERE organization_name = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, organization.getName());
            statement.setString(2, organization.getLogoURL());
            statement.setString(3, existingName);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Updating the organization did not update exactly one row.");
            }
        }
    }

    @Override
    public Optional<Organization> findByName(String name) throws SQLException {
        validateName(name);
        String sql = "SELECT organization_name, logo_url FROM public.organization WHERE organization_name = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                return Optional.of(Organization.OrganizationFactory(
                        results.getString("organization_name"),
                        results.getString("logo_url")));
            }
        }
    }

    @Override
    public List<Organization> findAll() throws SQLException {
        String sql = "SELECT organization_name, logo_url FROM public.organization ORDER BY organization_name";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet results = statement.executeQuery()) {
            List<Organization> organizations = new ArrayList<>();
            while (results.next()) {
                organizations.add(Organization.OrganizationFactory(
                        results.getString("organization_name"),
                        results.getString("logo_url")));
            }
            return organizations;
        }
    }

    private static void validateOrganization(Organization organization) {
        if (organization == null) {
            throw new IllegalArgumentException("Organization is required.");
        }
        validateName(organization.getName());
    }

    private static void validateName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Organization name is required.");
        }
    }
}
