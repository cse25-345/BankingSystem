import java.sql.SQLException;
import java.util.List;

public class LoginController {

    private LoginView view;
    private UserDAO userDAO;
    private BankingController bankingController;

    public LoginController(LoginView view) {
        this.view = view;
        this.userDAO = new UserDAO();
        this.bankingController = new BankingController();

        try {
            DatabaseSetup.initializeDatabase();
        } catch (SQLException e) {
            view.showMessage("Database connection failed.");
            e.printStackTrace();
        }
    }

    public void login(String username, String password) {

        if (username.isEmpty() || password.isEmpty()) {
            view.showMessage("Enter username and password.");
            return;
        }

        try {
            boolean authenticated =
                userDAO.authenticate(username, password);

            if (!authenticated) {
                view.showMessage("Invalid username or password.");
                return;
            }

            List<String> interestMessages =
                bankingController.processMonthlyInterest(username);

            List<String> accounts =
                bankingController.getAccountsForUser(username);

            if (accounts.isEmpty()) {
                view.showMessage(
                    "No bank accounts linked to this login."
                );
                return;
            }

            String accountNumber =
                accounts.get(0).split(" - ")[0];

            Account account =
                bankingController.loadAccountForUser(
                    username, accountNumber
                );

            if (account == null) {
                view.showMessage(
                    "No bank account is linked to this login."
                );
                return;
            }

            view.showDashboard(account, username);

            view.showInterestNotifications(interestMessages);

        } catch (SQLException e) {
            view.showMessage("Login error. Please try again.");
            e.printStackTrace();
        }
    }
}
