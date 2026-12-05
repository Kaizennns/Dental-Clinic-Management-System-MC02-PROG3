
package dentalclinic.model.actors;

import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Dentist extends Person {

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
                   String specialization) {

        super(personID, firstName, middleName, lastName, contactNumber, email,
                dateOfBirth, sex);

        setLicenseNumber(licenseNumber);
        setSpecialization(specialization);
    }

    // Updates this dentist's information using another Dentist object.
    // The existing person ID is preserved.
    public void updateFrom(Dentist updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Updated dentist cannot be null.");
        }

        setFirstName(updated.getFirstName());
        setMiddleName(updated.getMiddleName());
        setLastName(updated.getLastName());
        setContactNumber(updated.getContactNumber());
        setEmail(updated.getEmail());
        setDateOfBirth(updated.getDateOfBirth());
        setSex(updated.getSex());
        setLicenseNumber(updated.getLicenseNumber());
        setSpecialization(updated.getSpecialization());
    }

    // --- GETTERS ---

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    // --- SETTERS ---

    // Updates the dentist's license number.
    // A valid license number is required.
    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = cleanRequiredText(licenseNumber, "License number");
    }

    // Updates the dentist's specialization.
    // An empty specialization is allowed.
    public void setSpecialization(String specialization) {
        this.specialization = cleanOptionalText(specialization);
    }

    // Returns the role of this person.
    @Override
    public String getRole() {
        return "Dentist";
    }

    // Returns the person's summary along with their license number and specialization.
    @Override
    public String getSummary() {
        return super.getSummary() + " | License: " + licenseNumber
                + (specialization.isEmpty() ? "" : " | " + specialization);
    }

    // Checks whether this dentist is available on the given date and time slot.
    // 'appointmentToIgnore' excludes the appointment currently being edited
    // (null when creating a new appointment).
    public boolean isAvailable(LocalDate targetDate, LocalTime proposedStartTime, LocalTime proposedEndTime,
                               List<Appointment> allAppointments, Appointment appointmentToIgnore) {

        // Rejects invalid dates or time ranges.
        if (targetDate == null || proposedStartTime == null || proposedEndTime == null
                || !proposedEndTime.isAfter(proposedStartTime)) {
            return false;
        }

        if (allAppointments == null) {
            return true;
        }

        for (Appointment appointment : allAppointments) {

            // Skip null appointments, the appointment being edited, and cancelled appointments.
            if (appointment == null || appointment == appointmentToIgnore
                    || appointment.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }

            // If the appointment belongs to this dentist and is on the target date,
            // check whether the proposed time range overlaps with it.
            if (appointment.getDentist().getPersonID() == this.getPersonID()
                    && appointment.getAppointmentDate().equals(targetDate)
                    && proposedStartTime.isBefore(appointment.getEndTime())
                    && appointment.getStartTime().isBefore(proposedEndTime)) {
                return false; // Overlaps with an active appointment.
            }
        }

        return true; // No scheduling conflicts found; the dentist is available.
    }
}
