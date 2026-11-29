package dentalclinic.model.actors;

import java.time.LocalDate;

public class ClinicStaff extends Person {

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

        setHiredate(hiredate);
        setRole(role);
    }

    // --- GETTERS ---
    public LocalDate getHiredate() {
        return hiredate;
    }

    @Override
    public String getRole() {
        return role;
    }

    @Override
    public String getSummary() {
        return super.getSummary() + (hiredate == null ? "" : " | Hired: " + hiredate);
    }

    // --- SETTERS ---
    // The hireDate column in the database is nullable, so null is accepted
    // (otherwise loading an existing row without a hire date would crash).
    public void setHiredate(LocalDate hiredate) {
        if (hiredate != null && hiredate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Hire date cannot be in the future.");
        }
        this.hiredate = hiredate;
    }

    public void setRole(String role) {
        this.role = requireText(role, "Role");
    }
}