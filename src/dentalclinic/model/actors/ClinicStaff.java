package dentalclinic.model.actors;

import java.time.LocalDate;

public class ClinicStaff extends Person{

    private LocalDate hiredate;
    private String role;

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
            LocalDate hiredate,
            String role
    ) {

        super(personID, firstName, middleName, lastName, contactNumber, email, dateOfBirth, sex);
        this.hiredate = hiredate;
        this.role = role;
    }

    // --- GETTERS ---
    public LocalDate getHiredate(){
        return hiredate;
    }

    @Override
    public String getRole(){
        return role;
    }


    // --- SETTERS ---
    public void setHiredate(LocalDate hiredate){
        if (hiredate == null){
            throw new IllegalArgumentException("Hire date is required");
        }

        if (hiredate.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("Hire date cannot be in the future");
        }
        this.hiredate = hiredate;
    }

    public void setRole(String role){
        if (role == null || role.isBlank()){
            throw new IllegalArgumentException("Role is required");
        }
        this.role = role;
    }





}
