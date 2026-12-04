package Database;

import DataAccess.UserMatchingDataAccessInterface;
import UseCases.Core.UserMatchingData;
import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Optional;

public class UserMatchingDataAccessObject implements UserMatchingDataAccessInterface {
    @Override
    public void create(UserMatchingData matchingData) throws SQLException {
        validateMatchingData(matchingData);
        String sql = "INSERT INTO public.user_matching_data "
                + "(username, seen, collisions, outgoing, incoming) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = UserDataAccessObject.openConnection()) {
            Array[] arrays = createArrays(connection, matchingData);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, matchingData.getUsername());
                bindArrays(statement, arrays, 2);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Creating user matching data did not insert exactly one row.");
                }
            }
        }
    }

    @Override
    public void update(UserMatchingData matchingData) throws SQLException {
        validateMatchingData(matchingData);
        String sql = "UPDATE public.user_matching_data "
                + "SET seen = ?, collisions = ?, outgoing = ?, incoming = ? WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection()) {
            Array[] arrays = createArrays(connection, matchingData);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bindArrays(statement, arrays, 1);
                statement.setString(5, matchingData.getUsername());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Updating user matching data did not update exactly one row.");
                }
            }
        }
    }

    @Override
    public Optional<UserMatchingData> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, seen, collisions, outgoing, incoming "
                + "FROM public.user_matching_data WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }

                UserMatchingData matchingData = new UserMatchingData(results.getString("username"));
                matchingData.setSeenOthers(readValues(results, "seen"));
                matchingData.setCollisions(readValues(results, "collisions"));
                matchingData.setOutgoing(readValues(results, "outgoing"));
                matchingData.setIncoming(readValues(results, "incoming"));
                return Optional.of(matchingData);
            }
        }
    }

    private static Array[] createArrays(Connection connection, UserMatchingData matchingData)
            throws SQLException {
        return new Array[] {
            connection.createArrayOf("text", matchingData.getSeenOthers().toArray(new String[0])),
            connection.createArrayOf("text", matchingData.getCollisions().toArray(new String[0])),
            connection.createArrayOf("text", matchingData.getOutgoing().toArray(new String[0])),
            connection.createArrayOf("text", matchingData.getIncoming().toArray(new String[0]))
        };
    }

    private static void bindArrays(PreparedStatement statement, Array[] arrays, int firstIndex)
            throws SQLException {
        for (int i = 0; i < arrays.length; i++) {
            statement.setArray(firstIndex + i, arrays[i]);
        }
    }

    private static HashSet<String> readValues(ResultSet results, String column) throws SQLException {
        Array sqlArray = results.getArray(column);
        if (sqlArray == null) {
            return new HashSet<>();
        }
        Object rawValues = sqlArray.getArray();
        if (!(rawValues instanceof Object[])) {
            throw new SQLException("Matching data column is not an array: " + column);
        }

        HashSet<String> values = new HashSet<>();
        for (Object value : (Object[]) rawValues) {
            if (!(value instanceof String)) {
                throw new SQLException("Matching data array contains a non-text value: " + column);
            }
            values.add((String) value);
        }
        return values;
    }

    private static void validateMatchingData(UserMatchingData matchingData) {
        if (matchingData == null) {
            throw new IllegalArgumentException("User matching data is required.");
        }
        validateUsername(matchingData.getUsername());
        if (matchingData.getSeenOthers() == null
                || matchingData.getCollisions() == null
                || matchingData.getOutgoing() == null
                || matchingData.getIncoming() == null) {
            throw new IllegalArgumentException("Matching data sets are required.");
        }
    }

    private static void validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}
