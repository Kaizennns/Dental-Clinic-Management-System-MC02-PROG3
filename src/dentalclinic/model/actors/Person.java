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
        validatePerson(personID, firstName, lastName,
                contactNumber, email, dateOfBirth, sex);

        this.personID = personID;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.contactNumber = contactNumber;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.sex = sex;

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
        return firstName + " "
                + (middleName == null || middleName.isBlank() ? "" : middleName + " ")
                + lastName;
    }

    // SETTERS
    public void setFirstName(String firstName) {
        validatePerson(personID, firstName, lastName,
                contactNumber, email, dateOfBirth, sex);
        this.firstName = firstName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = (middleName == null || middleName.isBlank())
                ? null
                : middleName;
    }

    public void setLastName(String lastName) {
        validatePerson(personID, firstName, lastName,
                contactNumber, email, dateOfBirth, sex);
        this.lastName = lastName;
    }

    public void setContactNumber(String contactNumber) {
        validatePerson(personID, firstName, lastName,
                contactNumber, email, dateOfBirth, sex);
        this.contactNumber = contactNumber;
    }

    public void setEmail(String email) {
        validatePerson(personID, firstName, lastName,
                contactNumber, email, dateOfBirth, sex);
        this.email = email;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        validatePerson(personID, firstName, lastName,
                contactNumber, email, dateOfBirth, sex);
        this.dateOfBirth = dateOfBirth;
    }

    public void setSex(String sex) {
        validatePerson(personID, firstName, lastName,
                contactNumber, email, dateOfBirth, sex);
        this.sex = sex;
    }

    // Period - built-in class in Java
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    private void validatePerson(
            int personID,
            String firstName,
            String lastName,
            String contactNumber,
            String email,
            LocalDate dateOfBirth,
            String sex) {

        if (personID < 0) {
            throw new IllegalArgumentException("Person ID cannot be negative.");
        }

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required.");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required.");
        }

        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required.");
        }

        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }

        if (contactNumber != null && contactNumber.isBlank()) {
            throw new IllegalArgumentException("Contact number cannot be blank.");
        }

        if (email != null && email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank.");
        }

        if (sex != null && sex.isBlank()) {
            throw new IllegalArgumentException("Sex cannot be blank.");
        }
    }

}
