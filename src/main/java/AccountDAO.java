import java.sql.*;
import java.util.ArrayList;

public class AccountDAO {

    public void addAccount(String accountNumber, String customerID,
                           String accountType, double balance,
                           String branch, String companyName,
                           String companyAddress) throws SQLException {

        String sql = """
            INSERT INTO accounts
            (account_number, customer_id, account_type, balance,
             branch, company_name, company_address)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setString(2, customerID);
            ps.setString(3, accountType);
            ps.setDouble(4, balance);
            ps.setString(5, branch);
            ps.setString(6, companyName);
            ps.setString(7, companyAddress);

            ps.executeUpdate();
        }
    }

    public ArrayList<String> getAccounts() throws SQLException {

        ArrayList<String> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts";

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                accounts.add(
                    rs.getString("account_number") + " - " +
                    rs.getString("account_type") + " - BWP" +
                    rs.getDouble("balance")
                );
            }
        }

        return accounts;
    }

    public void updateBalance(String accountNumber, double balance)
            throws SQLException {

        String sql = """
            UPDATE accounts SET balance = ?
            WHERE account_number = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, balance);
            ps.setString(2, accountNumber);

            ps.executeUpdate();
        }
    }

    public void deleteAccount(String accountNumber) throws SQLException {

        String sql = "DELETE FROM accounts WHERE account_number = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.executeUpdate();
        }
    }

    public Account getAccountForCustomer(
            String customerID, String username,
            String accountNumber) throws SQLException {

        String sql = """
            SELECT c.*, a.*
            FROM customers c
            JOIN accounts a ON c.customer_id = a.customer_id
            WHERE c.customer_id = ?
            AND a.account_number = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customerID);
            ps.setString(2, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
    
                if (!rs.next()) {
                    return null;
                }

                Customer customer = new Customer(
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("customer_id"),
                    username,
                    ""
                );

                String number = rs.getString("account_number");
                double balance = rs.getDouble("balance");
                String branch = rs.getString("branch");
                String type = rs.getString("account_type");

                switch (type) {
                    case "Savings":
                        return new SavingsAccount(
                            number, balance, branch, customer
                        );

                    case "Investment":
                        return new InvestmentAccount(
                            number, balance, branch, customer
                        );

                    case "Cheque":
                        return new ChequeAccount(
                            number, balance, branch, customer,
                            rs.getString("company_name"),
                            rs.getString("company_address")
                        );

                    default:
                        throw new SQLException(
                            "Unknown account type: " + type
                        );
                }
            }
        }
    }

    public ArrayList<String> getAccountsForCustomer(
            String customerID) throws SQLException {

        ArrayList<String> accounts = new ArrayList<>();

        String sql = """
            SELECT account_number, account_type, balance
            FROM accounts
            WHERE customer_id = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customerID);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(
                        rs.getString("account_number") + " - " +
                        rs.getString("account_type") + " - BWP" +
                        rs.getDouble("balance")
                    );
                }
            }
        }

        return accounts;
    }
}
