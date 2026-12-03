import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView extends Application {

    private Stage stage;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label messageLabel;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        showLogin();
    }

    public void showLogin() {

        Label title = new Label("BANKING SYSTEM");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        usernameField = new TextField();
        usernameField.setPromptText("Username");

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");
        Button registerButton = new Button("Register");

        messageLabel = new Label();

        loginButton.setOnAction(e -> {
            new LoginController(this).login(
                usernameField.getText(),
                passwordField.getText()
            );
        });

        registerButton.setOnAction(e -> {
            new RegistrationView().display(stage, this);
        });

        VBox layout = new VBox(
            15, title, usernameField, passwordField,
            loginButton, registerButton, messageLabel
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));

        stage.setTitle("Banking System");
        stage.setScene(new Scene(layout, 400, 350));
        stage.show();
    }

    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    public void showDashboard(Account account, String username) {
        new AccountView().display(stage, account, username);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
