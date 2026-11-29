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
        this.licenseNumber = requireText(licenseNumber, "License number");
    }

    public void setSpecialization(String specialization) {
        this.specialization = optionalText(specialization);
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

    // Checks whether this dentist is available on the given date and time slot.
    // 'appointmentToIgnore' excludes the appointment currently being edited (null when creating a new one).
    public boolean isAvailable(LocalDate targetDate, LocalTime proposedStartTime, LocalTime proposedEndTime,
                               ArrayList<Appointment> allAppointments, Appointment appointmentToIgnore) {

        if (allAppointments == null) {
            return true;
        }

        for (Appointment existingAppointment : allAppointments) {
            // Skip if its cancelled or if it is appointmentToIgnore
            if (existingAppointment == appointmentToIgnore
                    || existingAppointment.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }
            // If it belongs to this dentist and is on targetDate, check if the time ranges overlap.
            if (existingAppointment.getDentist().getPersonID() == this.getPersonID()
                    && existingAppointment.getAppointmentDate().equals(targetDate)
                    && proposedStartTime.isBefore(existingAppointment.getEndTime())
                    && existingAppointment.getStartTime().isBefore(proposedEndTime)) {
                return false; // Overlaps with an active appointment
            }
        }
        return true; // No conflicts found; the dentist is available
    }
}