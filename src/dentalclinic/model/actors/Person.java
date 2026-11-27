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
                  String email, LocalDate dateOfBirth, String sex){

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

    public String getFullName(){
        String middle = (middleName == null || middleName.isBlank()) ? "" : middleName + " ";

        return firstName + " " + middle + lastName;
    }

    // SETTERS
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    // Period - built-in class in Java
    public int getAge(){
        if (dateOfBirth == null){
            return 0;
        }

        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    // No body implementation since its abstract
    public abstract String getRole();




}



