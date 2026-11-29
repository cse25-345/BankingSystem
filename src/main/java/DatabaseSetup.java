import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseSetup {

    public static void initializeDatabase() throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id TEXT PRIMARY KEY,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    address TEXT,
                    phone TEXT,
                    email TEXT
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number TEXT PRIMARY KEY,
                    customer_id TEXT NOT NULL,
                    account_type TEXT NOT NULL,
                    balance REAL NOT NULL DEFAULT 0,
                    branch TEXT,
                    company_name TEXT,
                    company_address TEXT,
                    FOREIGN KEY (customer_id)
                        REFERENCES customers(customer_id)
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id TEXT PRIMARY KEY,
                    account_number TEXT NOT NULL,
                    transaction_type TEXT NOT NULL,
                    amount REAL NOT NULL,
                    transaction_date TEXT,
                    status TEXT,
                    description TEXT,
                    FOREIGN KEY (account_number)
                        REFERENCES accounts(account_number)
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    customer_id TEXT,
                    FOREIGN KEY (customer_id)
                        REFERENCES customers(customer_id)
                )
            """);

            boolean hasCustomerID = false;

            try (ResultSet rs = statement.executeQuery(
                    "PRAGMA table_info(users)")) {

                while (rs.next()) {
                    if ("customer_id".equals(rs.getString("name"))) {
                        hasCustomerID = true;
                    }
                }
            }

            if (!hasCustomerID) {
                statement.execute("""
                    ALTER TABLE users
                    ADD COLUMN customer_id TEXT
                    REFERENCES customers(customer_id)
                """);
            }
        }

        System.out.println("Database tables created successfully.");
    }
}
