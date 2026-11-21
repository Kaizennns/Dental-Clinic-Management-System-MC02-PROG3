package dentalclinic.util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PersonValidator {

    // Prevents creating PersonValidator objects
    private PersonValidator() {
    }

    // First name validation
    public static boolean isValidFirstName(String firstName) {
        return firstName != null && !firstName.isBlank();
    }

    // Last name validation
    public static boolean isValidLastName(String lastName) {
        return lastName != null && !lastName.isBlank();
    }

    // Contact number validation
    public static boolean isValidContactNumber(String contactNumber) {
        return contactNumber != null && !contactNumber.isBlank();
    }

    // Email validation
    public static boolean isValidEmail(String email) {
        return email != null
                && email.contains("@")
                && email.contains(".");
    }

    // Date of birth validation
    public static boolean isValidDateOfBirth(LocalDate dateOfBirth) {
        return dateOfBirth != null
                && !dateOfBirth.isAfter(LocalDate.now());
    }

    // Sex validation
    public static boolean isValidSex(String sex) {
        return sex != null
                && (sex.equalsIgnoreCase("Male")
                || sex.equalsIgnoreCase("Female"));
    }

    // Validate all common Person attributes
    public static List<String> validatePerson(
            String firstName,
            String lastName,
            String contactNumber,
            String email,
            LocalDate dateOfBirth,
            String sex) {

        List<String> errors = new ArrayList<>();

        if (!isValidFirstName(firstName)) {
            errors.add("First name is required.");
        }

        if (!isValidLastName(lastName)) {
            errors.add("Last name is required.");
        }

        if (!isValidContactNumber(contactNumber)) {
            errors.add("Contact number is required.");
        }

        if (!isValidEmail(email)) {
            errors.add("Please enter a valid email address.");
        }

        if (!isValidDateOfBirth(dateOfBirth)) {
            errors.add("Please enter a valid date of birth.");
        }

        if (!isValidSex(sex)) {
            errors.add("Please select a valid sex.");
        }

        return errors;
    }
}
