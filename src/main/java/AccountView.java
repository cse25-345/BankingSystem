
import java.sql.SQLException;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AccountView {

    private BankingController controller = new BankingController();

    private Account account;
    private Label balanceLabel;
    private TextField amountField;
    private ListView<String> transactionList;
    private ComboBox<String> accountSelector;
    private String username;
    private Label accountLabel;
    private Button interestButton;

    public void display(Stage stage, Account account, String username) {

        this.account = account;
        this.username = username;

        Label title = new Label("BANKING DASHBOARD");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Customer customer = account.getCustomer();

        Label customerLabel = new Label(
            "Customer: " + customer.getFirstname() + " "
            + customer.getSurname()
        );

        accountLabel = new Label(
            "Account Number: " + account.getAccountNumber()
        );

        accountSelector = new ComboBox<>();

        try {
            accountSelector.getItems().setAll(
                controller.getAccountsForUser(username)
            );
        } catch (SQLException e) {
            showMessage("Could not load accounts.");
            e.printStackTrace();
        }

        accountSelector.setValue(
            account.getAccountNumber() + " - " +
            (account instanceof SavingsAccount ? "Savings" :
             account instanceof InvestmentAccount ? "Investment" :
             "Cheque") + " - BWP" + account.getBalance()
        );

        accountSelector.setOnAction(e -> switchAccount());

        balanceLabel = new Label();
        updateBalance();

        amountField = new TextField();
        amountField.setPromptText("Enter amount (BWP)");

        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");

        interestButton = new Button("Pay Interest");
        interestButton.setDisable(!(account instanceof InterestBearing));

        depositButton.setOnAction(e -> performTransaction(true));
        withdrawButton.setOnAction(e -> performTransaction(false));
        interestButton.setOnAction(e -> performInterestPayment());

        Label historyTitle = new Label("Transaction History");

        transactionList = new ListView<>();
        refreshTransactions();

        VBox layout = new VBox(
            12,
            title,
            customerLabel,
            accountLabel,
            accountSelector,
            balanceLabel,
            amountField,
            depositButton,
            withdrawButton,
            interestButton,
            historyTitle,
            transactionList
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));

        stage.setTitle("Banking System - Dashboard");
        stage.setScene(new Scene(layout, 500, 600));
        stage.show();
    }

    private void performTransaction(boolean isDeposit) {

        try {
            double amount = Double.parseDouble(amountField.getText());

            if (amount <= 0) {
                showMessage("Enter an amount greater than zero.");
                return;
            }

            if (isDeposit) {
                controller.deposit(account, amount);
            } else {
                controller.withdraw(account, amount);
            }

            updateBalance();
            refreshTransactions();
            amountField.clear();

        } catch (NumberFormatException e) {
            showMessage("Please enter a valid amount.");

        } catch (SQLException e) {
            showMessage("Database error. Please try again.");
            e.printStackTrace();
        }
    }

    private void performInterestPayment() {

        try {
            controller.payInterest(account);
            updateBalance();
            refreshTransactions();

        } catch (SQLException e) {
            showMessage("Interest payment failed.");
            e.printStackTrace();
        }
    }

    private void switchAccount() {

        if (accountSelector.getValue() == null) {
            return;
        }

        try {
            String accountNumber =
                accountSelector.getValue().split(" - ")[0];

            Account selectedAccount =
                controller.loadAccountForUser(username, accountNumber);

            if (selectedAccount == null) {
                showMessage("Account could not be loaded.");
                return;
            }

            account = selectedAccount;

            accountLabel.setText(
                "Account Number: " + account.getAccountNumber()
            );

            interestButton.setDisable(
                !(account instanceof InterestBearing)
            );

            updateBalance();
            refreshTransactions();

        } catch (SQLException e) {
            showMessage("Could not switch accounts.");
            e.printStackTrace();
        }
    }

    private void updateBalance() {
        balanceLabel.setText(
            String.format("Balance: BWP %.2f", account.getBalance())
        );
    }

    private void refreshTransactions() {

        try {
            transactionList.getItems().setAll(
                new TransactionDAO().getTransactions(
                    account.getAccountNumber()
                )
            );

        } catch (SQLException e) {
            showMessage("Could not load transaction history.");
            e.printStackTrace();
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
