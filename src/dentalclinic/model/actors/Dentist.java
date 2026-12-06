package dentalclinic.model.actors;

import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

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

    // GETTERS

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    // SETTERS

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = cleanRequiredText(licenseNumber, "License number");
    }

    public void setSpecialization(String specialization) {
        this.specialization = cleanOptionalText(specialization);
    }

    @Override
    public String getRole() {
        return "Dentist";
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " | License: " + licenseNumber
                + (specialization.isEmpty() ? "" : " | " + specialization);
    }

    // Checks whether this dentist is available on the given date and time slot
    // 'appointmentToIgnore' excludes the appointment currently being edited (null when creating a new one)
    public boolean isAvailable(LocalDate targetDate, LocalTime proposedStartTime, LocalTime proposedEndTime,
                               ArrayList<Appointment> allAppointments, Appointment appointmentToIgnore) {

        if (allAppointments == null) {
            return true;
        }

        for (Appointment appointment : allAppointments) {
            // Skip if its cancelled or if it is appointmentToIgnore
            if (appointment == appointmentToIgnore) {
                continue;
            }
            if (appointment.getDentist().getPersonID() != this.getPersonID()){
                continue; // skip if its not the same dentist
            }
            // The appointment itself decides if the time ranges overlap
            if (appointment.overlapsWith(targetDate, proposedStartTime, proposedEndTime)){
                return false;
            }
        }
        return true; // No conflicts found, the dentist is available
    }
}