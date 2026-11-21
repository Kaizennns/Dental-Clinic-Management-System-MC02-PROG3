package dentalclinic.model.actors;

import java.time.LocalDate;

public class Dentist extends Person{

    private String licenseNumber;
    private String specialization;

    // Constructor
    public Dentist(int personID,
                   String firstName,
                   String middleName,
                   String lastName,
                   String contactNumber,
                   String email,
                   LocalDate dateOfBirth,
                   String sex,
                   String licenseNumber,
                   String specialization){

        super(personID, firstName, middleName, lastName, contactNumber, email,
                dateOfBirth, sex);

        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
    }

    // GETTERS

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    // SETTERS

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}
