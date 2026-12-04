package dentalclinic.model.actors;

import java.time.LocalDate;
import java.time.Period;

public abstract class Person {

    private final int personID;
    private String firstName;
    private String middleName;
    private String lastName;
    private String contactNumber;
    private String email;
    private LocalDate dateOfBirth;
    private String sex;

    public Person(int personID, String firstName, String middleName, String lastName, String contactNumber,
                  String email, LocalDate dateOfBirth, String sex) {

        this.personID = personID; // not validated: new objects use 0 until the database assigns an ID

        setFirstName(firstName);
        setMiddleName(middleName);
        setLastName(lastName);
        setContactNumber(contactNumber);
        setEmail(email);
        setDateOfBirth(dateOfBirth);
        setSex(sex);
    }

    // Shared validation helpers

    // Checks a required text field: throws an error if it is null or blank,
    // otherwise returns the value with extra spaces trimmed
    protected static String cleanRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    // Cleans up an optional text field: null becomes "" and extra spaces are trimmed,
    // so the result is never null and later code won't crash on it
    protected static String cleanOptionalText(String value) {
        if (value == null){
            return "";
        }
        return value.trim();
    }

    protected static String cleanPhoneNumber(String value, String fieldName) {
        String cleanedNumber = cleanOptionalText(value);
        if (!cleanedNumber.isEmpty() && !cleanedNumber.matches("^\\+?[0-9][0-9\\- ]{6,18}$")) {
            throw new IllegalArgumentException(fieldName + " is not a valid phone number.");
        }
        return cleanedNumber;
    }

    // GETTERS
    public int getPersonID() {
        return personID;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getSex() {
        return sex;
    }

    public String getFullName() {
        String middle = (middleName == null || middleName.isBlank()) ? "" : middleName + " ";

        return firstName + " " + middle + lastName;
    }

    // Concrete method that calls the abstract getRole().
    // Each subclass supplies its own role, so the text changes per type
    public String getSummary() {
        return getRole() + ": " + getFullName()
                + " (ID " + personID + ", age " + getAge() + ")";
    }

    // SETTERS (final so the constructor can call them safely)
    public final void setFirstName(String firstName) {
        this.firstName = cleanRequiredText(firstName, "First name");
    }

    public final void setMiddleName(String middleName) {
        this.middleName = cleanOptionalText(middleName);
    }

    public final void setLastName(String lastName) {
        this.lastName = cleanRequiredText(lastName, "Last name");
    }

    public final void setContactNumber(String contactNumber) {
        this.contactNumber = cleanPhoneNumber(contactNumber, "Contact number");
    }

    public final void setEmail(String email) {
        String cleanedEmail = cleanOptionalText(email);
        if (!cleanedEmail.isEmpty() && !cleanedEmail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.email = cleanedEmail;
    }

    public final void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth != null && dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
        this.dateOfBirth = dateOfBirth;
    }

    public final void setSex(String sex) {
        if (sex == null || sex.isBlank()) {
            this.sex = null;
        } else if (sex.trim().equalsIgnoreCase("Male")) {
            this.sex = "Male";
        } else if (sex.trim().equalsIgnoreCase("Female")) {
            this.sex = "Female";
        } else {
            throw new IllegalArgumentException("Sex must be Male or Female.");
        }
    }

    public int getAge() {
        if (dateOfBirth == null) {
            return 0;
        }

        // Calculates someone's current age in full years based on their date of birth and today's date
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public abstract String getRole();
}