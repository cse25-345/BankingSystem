public class RegistrationController {

    private RegistrationDAO registrationDAO =
            new RegistrationDAO();

    public void register(
            String firstName, String lastName,
            String address, String phone, String email,
            String username, String password, String confirmPassword,
            String accountType, String depositText,
            String branch, String companyName,
            String companyAddress) throws Exception {

        if (firstName.isBlank() || lastName.isBlank()
                || address.isBlank() || phone.isBlank()
                || email.isBlank() || username.isBlank()
                || password.isBlank()) {
            throw new IllegalArgumentException(
                "Please complete all required fields."
            );
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                "Passwords do not match."
            );
        }

        double deposit;

        try {
            deposit = Double.parseDouble(depositText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Enter a valid opening deposit."
            );
        }

        if (deposit <= 0) {
            throw new IllegalArgumentException(
                "Opening deposit must be greater than zero."
            );
        }

        if (accountType.equals("Investment") && deposit < 500) {
            throw new IllegalArgumentException(
                "Investment accounts require at least BWP500."
            );
        }

        if (accountType.equals("Cheque")
                && (companyName.isBlank()
                || companyAddress.isBlank())) {
            throw new IllegalArgumentException(
                "Company name and address are required for Cheque accounts."
            );
        }

        registrationDAO.registerCustomer(
            firstName, lastName, address, phone, email,
            username, password, accountType, deposit,
            branch, companyName, companyAddress
        );
    }
}

