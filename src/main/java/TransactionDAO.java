import java.sql.*;
import java.util.ArrayList;

public class TransactionDAO {

    public void addTransaction(String transactionID, String accountNumber,
                               String type, double amount, String date,
                               String status, String description)
            throws SQLException {

        String sql = """
            INSERT INTO transactions
            (transaction_id, account_number, transaction_type,
             amount, transaction_date, status, description)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, transactionID);
            ps.setString(2, accountNumber);
            ps.setString(3, type);
            ps.setDouble(4, amount);
            ps.setString(5, date);
            ps.setString(6, status);
            ps.setString(7, description);

            ps.executeUpdate();
        }
    }

    public ArrayList<String> getTransactions(String accountNumber)
            throws SQLException {

        ArrayList<String> transactions = new ArrayList<>();

        String sql = """
            SELECT * FROM transactions
            WHERE account_number = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(
                        rs.getString("transaction_id") + " - " +
                        rs.getString("transaction_type") + " - BWP" +
                        rs.getDouble("amount") + " - " +
                        rs.getString("transaction_date")
                    );
                }
            }
        }

        return transactions;
    }

    public void updateTransactionStatus(String transactionID, String status)
            throws SQLException {

        String sql = """
            UPDATE transactions SET status = ?
            WHERE transaction_id = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, transactionID);

            ps.executeUpdate();
        }
    }

    public void deleteTransaction(String transactionID)
            throws SQLException {

        String sql = """
            DELETE FROM transactions WHERE transaction_id = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, transactionID);
            ps.executeUpdate();
        }
    }
}