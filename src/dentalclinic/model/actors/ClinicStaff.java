package dentalclinic.model.actors;

import java.time.LocalDate;

public class ClinicStaff extends Person {

    private LocalDate hiredate;
    private String role;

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

    public void setHiredate(LocalDate hiredate) {
        if (hiredate != null && hiredate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Hire date cannot be in the future.");
        }
        this.hiredate = hiredate;
    }

    public void setRole(String role) {
        this.role = cleanRequiredText(role, "Role");
    }
}