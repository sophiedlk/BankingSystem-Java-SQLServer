package util;

public class InputValidator {

    private InputValidator() {
    }

    public static boolean isValidFullName(String name) {

        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        return name.trim()
                .matches("[A-Za-z]+(\\s+[A-Za-z]+)+");
    }

    public static boolean isValidPassword(String password) {

        if (password == null || password.length() < 6) {
            return false;
        }

        boolean hasLetter =
                password.matches(".*[A-Za-z].*");

        boolean hasDigit =
                password.matches(".*[0-9].*");

        return hasLetter && hasDigit;
    }

    public static boolean isValidAmount(double amount) {
        return amount > 0;
    }
}