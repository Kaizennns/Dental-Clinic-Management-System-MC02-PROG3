package dentalclinic.model.actors;

import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Dentist extends Person {

    private String licenseNumber;
    private String specialization;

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

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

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

    public boolean isAvailable(LocalDate targetDate, LocalTime proposedStartTime, LocalTime proposedEndTime,
                               List<Appointment> allAppointments, Appointment appointmentToIgnore) {

        if (targetDate == null || proposedStartTime == null || proposedEndTime == null
                || !proposedEndTime.isAfter(proposedStartTime)) {
            return false;
        }
        if (allAppointments == null) {
            return true;
        }

        for (Appointment appointment : allAppointments) {
            if (appointment == null || appointment == appointmentToIgnore
                    || appointment.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }
            if (appointment.getDentist().getPersonID() == this.getPersonID()
                    && appointment.getAppointmentDate().equals(targetDate)
                    && proposedStartTime.isBefore(appointment.getEndTime())
                    && appointment.getStartTime().isBefore(proposedEndTime)) {
                return false;
            }
        }
        return true;
    }
}