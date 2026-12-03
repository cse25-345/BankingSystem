import javafx.scene.control.Alert;

public class NotificationService {

    public void sendNotification(Customer customer, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Banking System Notification");
        alert.setHeaderText(
            "Notification for " + customer.getFirstname()
            + " " + customer.getSurname()
        );
        alert.setContentText(message);

        alert.showAndWait();
    }

    public void sendDepositNotification(Customer customer, double amount) {

        sendNotification(
            customer,
            "Your deposit of BWP" + String.format("%.2f", amount)
            + " was successful."
        );
    }

    public void sendInterestNotification(Customer customer, double amount) {

        sendNotification(
            customer,
            "Interest of BWP" + String.format("%.2f", amount)
            + " has been added to your account."
        );
    }

    public void sendStatementNotification(Customer customer) {

        sendNotification(
            customer,
            "Your monthly bank statement is ready to view."
        );
    }
}
