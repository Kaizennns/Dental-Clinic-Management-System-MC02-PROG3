package dentalclinic.model.actors;

import java.time.LocalDate;

public class ClinicStaff extends Person{

    private LocalDate hiredate;

    // Constructor
    public ClinicStaff(
            int personID,
            String firstName,
            String middleName,
            String lastName,
            String contactNumber,
            String email,
            LocalDate dateOfBirth,
            String sex,
            LocalDate hiredate
    ) {

        super(personID, firstName, middleName, lastName, contactNumber, email, dateOfBirth, sex);
        this.hiredate = hiredate;
    }







}
