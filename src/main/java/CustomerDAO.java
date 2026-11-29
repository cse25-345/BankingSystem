import java.sql.*;
import java.util.ArrayList;

public class CustomerDAO {

    public void addCustomer(String id, String firstName, String lastName,
                            String address, String phone, String email)
            throws SQLException {

        String sql = """
            INSERT INTO customers
            (customer_id, first_name, last_name, address, phone, email)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            ps.setString(4, address);
            ps.setString(5, phone);
            ps.setString(6, email);

            ps.executeUpdate();
        }
    }

    public ArrayList<String> getCustomers() throws SQLException {

        ArrayList<String> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers";

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(
                    rs.getString("customer_id") + " - " +
                    rs.getString("first_name") + " " +
                    rs.getString("last_name")
                );
            }
        }

        return customers;
    }

    public void updateCustomer(String id, String email, String phone)
            throws SQLException {

        String sql = """
            UPDATE customers
            SET email = ?, phone = ?
            WHERE customer_id = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, phone);
            ps.setString(3, id);

            ps.executeUpdate();
        }
    }

    public void deleteCustomer(String id) throws SQLException {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}