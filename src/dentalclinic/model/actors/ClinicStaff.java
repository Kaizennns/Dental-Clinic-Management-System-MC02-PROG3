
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

    // Updates this staff member's information using another ClinicStaff object.
    // The existing person ID is preserved.
    public void updateFrom(ClinicStaff updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Updated staff member cannot be null.");
        }

        setFirstName(updated.getFirstName());
        setMiddleName(updated.getMiddleName());
        setLastName(updated.getLastName());
        setContactNumber(updated.getContactNumber());
        setEmail(updated.getEmail());
        setDateOfBirth(updated.getDateOfBirth());
        setSex(updated.getSex());
        setHiredate(updated.getHiredate());
        setRole(updated.getRole());
    }

    // --- GETTERS ---

    public LocalDate getHiredate() {
        return hiredate;
    }

    @Override
    public String getRole() {
        return role;
    }

    // Returns the person's summary along with their hire date, if available.
    @Override
    public String getSummary() {
        return super.getSummary() + (hiredate == null ? "" : " | Hired: " + hiredate);
    }

    // --- SETTERS ---

    // The hireDate column in the database is nullable, so null is accepted.
    // However, a recorded hire date cannot be in the future.
    public void setHiredate(LocalDate hiredate) {
        if (hiredate != null && hiredate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Hire date cannot be in the future.");
        }
        this.hiredate = hiredate;
    }

    // Updates the staff member's role.
    // A valid role is required.
    public void setRole(String role) {
        this.role = cleanRequiredText(role, "Role");
    }
}
