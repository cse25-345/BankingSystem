import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegistrationView {

    public void display(Stage stage, LoginView loginView) {

        TextField firstName = new TextField();
        firstName.setPromptText("First name");

        TextField lastName = new TextField();
        lastName.setPromptText("Last name");

        TextField address = new TextField();
        address.setPromptText("Residential address");

        TextField phone = new TextField();
        phone.setPromptText("Phone number");

        TextField email = new TextField();
        email.setPromptText("Email address");

        TextField username = new TextField();
        username.setPromptText("Choose a username");

        PasswordField password = new PasswordField();
        password.setPromptText("Choose a password");

        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm password");

        ComboBox<String> accountType = new ComboBox<>();
        accountType.getItems().addAll(
            "Savings", "Investment", "Cheque"
        );
        accountType.setPromptText("Choose account type");

        TextField deposit = new TextField();
        deposit.setPromptText("Opening deposit (BWP)");

        TextField branch = new TextField("Gaborone Branch");

        TextField companyName = new TextField();
        companyName.setPromptText("Company name (Cheque accounts)");

        TextField companyAddress = new TextField();
        companyAddress.setPromptText("Company address (Cheque accounts)");

        Label message = new Label();

        Button registerButton = new Button("Create Account");
        Button backButton = new Button("Back to Login");

        registerButton.setOnAction(e -> {

            if (accountType.getValue() == null) {
                message.setText("Please choose an account type.");
                return;
            }

            try {
                new RegistrationController().register(
                    firstName.getText(),
                    lastName.getText(),
                    address.getText(),
                    phone.getText(),
                    email.getText(),
                    username.getText(),
                    password.getText(),
                    confirmPassword.getText(),
                    accountType.getValue(),
                    deposit.getText(),
                    branch.getText(),
                    companyName.getText(),
                    companyAddress.getText()
                );

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Registration successful");
                success.setHeaderText("Your account has been created.");
                success.setContentText(
                    "You can now log in using your new username and password."
                );
                success.showAndWait();

                loginView.showLogin();

            } catch (IllegalArgumentException ex) {
                message.setText(ex.getMessage());

            } catch (Exception ex) {
                message.setText(
                    "Registration failed. The username may already exist."
                );
                ex.printStackTrace();
            }
        });

        backButton.setOnAction(e -> loginView.showLogin());

        VBox layout = new VBox(
            8,
            new Label("CUSTOMER REGISTRATION"),
            firstName, lastName, address, phone, email,
            username, password, confirmPassword,
            accountType, deposit, branch,
            companyName, companyAddress,
            registerButton, backButton, message
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);

        stage.setTitle("Banking System - Registration");
        stage.setScene(new Scene(scrollPane, 450, 650));
        stage.show();
    }
}
