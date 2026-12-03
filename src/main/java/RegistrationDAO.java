import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

public class RegistrationDAO {

    public void registerCustomer(
            String firstName, String lastName,
            String address, String phone, String email,
            String username, String password,
            String accountType, double initialDeposit,
            String branch, String companyName,
            String companyAddress) throws SQLException {

        String customerID = "CUS-" + UUID.randomUUID();
        String accountNumber = "ACC-" + UUID.randomUUID();

        String customerSQL = """
            INSERT INTO customers
            (customer_id, first_name, last_name, address, phone, email)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        String userSQL = """
            INSERT INTO users (username, password, customer_id)
            VALUES (?, ?, ?)
        """;

        String accountSQL = """
            INSERT INTO accounts
            (account_number, customer_id, account_type, balance,
             branch, company_name, company_address)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                        con.prepareStatement(customerSQL)) {

                    ps.setString(1, customerID);
                    ps.setString(2, firstName);
                    ps.setString(3, lastName);
                    ps.setString(4, address);
                    ps.setString(5, phone);
                    ps.setString(6, email);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        con.prepareStatement(userSQL)) {

                    ps.setString(1, username);
                    ps.setString(2, password);
                    ps.setString(3, customerID);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        con.prepareStatement(accountSQL)) {

                    ps.setString(1, accountNumber);
                    ps.setString(2, customerID);
                    ps.setString(3, accountType);
                    ps.setDouble(4, initialDeposit);
                    ps.setString(5, branch);
                    ps.setString(6, companyName);
                    ps.setString(7, companyAddress);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}

