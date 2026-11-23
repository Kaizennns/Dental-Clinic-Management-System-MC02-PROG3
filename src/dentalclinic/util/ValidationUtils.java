package dentalclinic.validation;

import java.time.LocalDate;

public class ValidationUtils {

    // VALIDATE REQUIRED TEXT
    public static boolean isValidText(String value) {
        return value != null && !value.isBlank();
    }

    // VALIDATE EMAIL
    public static boolean isValidEmail(String email) {
        return email != null &&
                email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    // VALIDATE PHONE NUMBER (Philippine mobile format)
    public static boolean isValidPhoneNumber(String phone) {
        return phone != null &&
                phone.matches("^(09\\d{9}|\\+639\\d{9})$");
    }

    // VALIDATE DATE NOT IN THE FUTURE
    public static boolean isValidPastOrPresentDate(LocalDate date) {
        return date != null &&
                !date.isAfter(LocalDate.now());
    }

    // VALIDATE MAXIMUM TEXT LENGTH
    public static boolean isWithinMaxLength(String value, int maxLength) {
        return value != null &&
                value.length() <= maxLength;
    }

    // VALIDATE POSITIVE NUMBER
    public static boolean isPositiveNumber(double number) {
        return number > 0;
    }
}