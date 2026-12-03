import java.sql.SQLException;
import java.util.List;

public class BankingController {

    private CustomerDAO customerDAO = new CustomerDAO();
    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private UserDAO userDAO = new UserDAO();

    public void registerAccount(Account account) throws SQLException {

        Customer customer = account.getCustomer();

        customerDAO.addCustomer(
            customer.getCustomerID(),
            customer.getFirstname(),
            customer.getSurname(),
            customer.getAddress(),
            customer.getPhone(),
            customer.getEmail()
        );

        String accountType;
        String companyName = null;
        String companyAddress = null;

        if (account instanceof SavingsAccount) {
            accountType = "Savings";
        } else if (account instanceof InvestmentAccount) {
            accountType = "Investment";
        } else if (account instanceof ChequeAccount) {
            accountType = "Cheque";

            ChequeAccount cheque = (ChequeAccount) account;
            companyName = cheque.getCompanyName();
            companyAddress = cheque.getCompanyAddress();
        } else {
            throw new IllegalArgumentException("Unknown account type.");
        }

        accountDAO.addAccount(
            account.getAccountNumber(),
            customer.getCustomerID(),
            accountType,
            account.getBalance(),
            account.getBranch(),
            companyName,
            companyAddress
        );
    }

    public void deposit(Account account, double amount)
            throws SQLException {

        int previousCount = account.getTransactions().size();

        account.deposit(amount);

        saveNewTransaction(account, previousCount);
    }

    public void withdraw(Account account, double amount)
            throws SQLException {

        int previousCount = account.getTransactions().size();

        account.withdraw(amount);

        saveNewTransaction(account, previousCount);
    }

    public void payInterest(Account account) throws SQLException {

        if (account instanceof InterestBearing) {

            int previousCount = account.getTransactions().size();

            ((InterestBearing) account).payInterest();

            saveNewTransaction(account, previousCount);
        } else {
            System.out.println("This account does not earn interest.");
        }
    }

    private void saveNewTransaction(Account account, int previousCount)
            throws SQLException {

        List<Transaction> transactions = account.getTransactions();

        if (transactions.size() > previousCount) {

            accountDAO.updateBalance(
                account.getAccountNumber(),
                account.getBalance()
            );

            Transaction transaction =
                transactions.get(transactions.size() - 1);

            transactionDAO.addTransaction(
                transaction.getTransactionID(),
                account.getAccountNumber(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getDate().toString(),
                transaction.getStatus(),
                transaction.getDescription()
            );

            System.out.println("Database updated successfully.");
        }
    }

    public Account loadAccountForUser(
            String username, String accountNumber)
            throws SQLException {

        String customerID = userDAO.getCustomerID(username);

        if (customerID == null) {
            return null;
        }

        return accountDAO.getAccountForCustomer(
            customerID, username, accountNumber
        );
    }

    public List<String> getAccountsForUser(String username)
            throws SQLException {

        String customerID = userDAO.getCustomerID(username);

        if (customerID == null) {
            return new java.util.ArrayList<>();
        }

        return accountDAO.getAccountsForCustomer(customerID);
    }

    public List<String> processMonthlyInterest(String username)
            throws SQLException {

        List<String> notifications = new java.util.ArrayList<>();

        List<String> accounts = getAccountsForUser(username);

        for (String accountDetails : accounts) {

            String accountNumber = accountDetails.split(" - ")[0];

            Account account =
                loadAccountForUser(username, accountNumber);

            if (account instanceof InterestBearing) {

                boolean alreadyPaid =
                    transactionDAO.hasInterestBeenPaidThisMonth(
                        accountNumber
                    );

                if (!alreadyPaid) {

                    double interest =
                        ((InterestBearing) account).calculateInterest();

                    payInterest(account);

                    notifications.add(
                        String.format(
                            "BWP %.2f interest has been credited to account %s.",
                            interest,
                            accountNumber
                        )
                    );
                }
            }
        }

        return notifications;
    }
}