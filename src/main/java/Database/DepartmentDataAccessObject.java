package Database;

import DataAccess.DepartmentDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDataAccessObject implements DepartmentDataAccessInterface {
    @Override
    public void create(Department department) throws SQLException {
        validateDepartment(department);
        String sql = "INSERT INTO public.departments (organization_name, name, members) "
                + "VALUES (?, ?, ARRAY[]::text[])";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, department.getOrganization().getName());
            statement.setString(2, department.getName());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Creating the department did not insert exactly one row.");
            }
        }
    }

    @Override
    public List<Department> findByOrganization(Organization organization) throws SQLException {
        validateOrganization(organization);
        String sql = "SELECT name FROM public.departments WHERE organization_name = ? ORDER BY name";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, organization.getName());
            try (ResultSet results = statement.executeQuery()) {
                List<Department> departments = new ArrayList<>();
                while (results.next()) {
                    departments.add(new Department(results.getString("name"), organization));
                }
                return departments;
            }
        }
    }

    @Override
    public List<Department> findByUser(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT o.organization_name, o.logo_url, d.name "
                + "FROM public.departments d "
                + "JOIN public.organization o ON o.organization_name = d.organization_name "
                + "WHERE CAST(? AS text) = ANY(COALESCE(d.members, ARRAY[]::text[])) "
                + "ORDER BY d.name";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                List<Department> departments = new ArrayList<>();
                Organization organization = null;
                while (results.next()) {
                    if (organization == null) {
                        organization = Organization.OrganizationFactory(
                                results.getString("organization_name"), results.getString("logo_url"));
                    }
                    departments.add(new Department(results.getString("name"), organization));
                }
                return departments;
            }
        }
    }

    @Override
    public boolean assignToUser(String username, Department department) throws SQLException {
        validateUsername(username);
        validateDepartment(department);
        String organizationName = department.getOrganization().getName();
        String sql = "UPDATE public.departments d "
                + "SET members = array_append(COALESCE(d.members, ARRAY[]::text[]), CAST(? AS text)) "
                + "FROM public.users u "
                + "WHERE u.username = ? AND u.organization_name = d.organization_name "
                + "AND d.organization_name = ? AND d.name = ? "
                + "AND array_position(COALESCE(d.members, ARRAY[]::text[]), CAST(? AS text)) IS NULL";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, username);
            statement.setString(3, organizationName);
            statement.setString(4, department.getName());
            statement.setString(5, username);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean unassignFromUser(String username, Department department) throws SQLException {
        validateUsername(username);
        validateDepartment(department);
        String sql = "UPDATE public.departments "
                + "SET members = array_remove(COALESCE(members, ARRAY[]::text[]), CAST(? AS text)) "
                + "WHERE organization_name = ? AND name = ? "
                + "AND CAST(? AS text) = ANY(COALESCE(members, ARRAY[]::text[]))";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, department.getOrganization().getName());
            statement.setString(3, department.getName());
            statement.setString(4, username);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean delete(Department department) throws SQLException {
        validateDepartment(department);
        String sql = "DELETE FROM public.departments WHERE organization_name = ? AND name = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, department.getOrganization().getName());
            statement.setString(2, department.getName());
            return statement.executeUpdate() == 1;
        }
    }

    private static void validateDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department is required.");
        }
        validateOrganization(department.getOrganization());
        if (department.getName() == null || department.getName().isEmpty()) {
            throw new IllegalArgumentException("Department name is required.");
        }
    }

    private static void validateOrganization(Organization organization) {
        if (organization == null || organization.getName() == null || organization.getName().isEmpty()) {
            throw new IllegalArgumentException("Organization is required.");
        }
    }

    private static void validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}
