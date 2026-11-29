import java.sql.*;

public class UserDAO {

    public void addUser(String username, String password)
            throws SQLException {

        String sql = """
            INSERT INTO users (username, password)
            VALUES (?, ?)
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
        }
    }

    public void addUser(String username, String password,
                        String customerID) throws SQLException {

        String sql = """
            INSERT INTO users (username, password, customer_id)
            VALUES (?, ?, ?)
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, customerID);
            ps.executeUpdate();
        }
    }

    public boolean authenticate(String username, String password)
            throws SQLException {

        String sql = """
            SELECT * FROM users
            WHERE username = ? AND password = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String getCustomerID(String username) throws SQLException {

        String sql = """
            SELECT customer_id FROM users
            WHERE username = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("customer_id");
                }
            }
        }

        return null;
    }
}
