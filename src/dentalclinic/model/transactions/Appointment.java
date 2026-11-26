package dentalclinic.model.transactions;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.ClinicStaff;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class Appointment {

    private final int appointmentID;
    private final Patient patient;
    private final Dentist dentist;
    private final ClinicStaff staff;

    private LocalDateTime appointmentTime;
    private LocalTime startTime;
    private LocalTime endTime;

    private String appointmentStatus;
    private String reasonForVisit;
    private String notes;

    private final LocalDateTime createdAt;

    public Appointment(
            int appointmentID,
            Patient patient,
            Dentist dentist,
            ClinicStaff staff,
            LocalDateTime appointmentTime,
            LocalTime startTime,
            LocalTime endTime,
            String appointmentStatus,
            String reasonForVisit,
            String notes,
            LocalDateTime createdAt) {
        validateAppointment(
                appointmentID,
                patient,
                dentist,
                appointmentTime,
                appointmentStatus,
                createdAt);
        validateAppointmentTime(startTime, endTime);

        this.appointmentID = appointmentID;
        this.patient = patient;
        this.dentist = dentist;
        this.staff = staff;

        this.appointmentTime = appointmentTime;
        this.startTime = startTime;
        this.endTime = endTime;

        this.appointmentStatus = appointmentStatus;
        this.reasonForVisit = reasonForVisit;
        this.notes = notes;

        this.createdAt = createdAt;

    }

    public int getAppointmentID() {
        return appointmentID;
    }

    public Patient getPatient() {
        return patient;
    }

    public Dentist getDentist() {
        return dentist;
    }

    public ClinicStaff getStaff() {
        return staff;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getAppointmentStatus() {
        return appointmentStatus;
    }

    public String getReasonForVisit() {
        return reasonForVisit;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        validateAppointment(
                appointmentID,
                patient,
                dentist,
                appointmentTime,
                appointmentStatus,
                createdAt);

        this.appointmentTime = appointmentTime;
    }

    public void setStartTime(LocalTime startTime) {
        validateAppointmentTime(startTime, this.endTime);
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        validateAppointmentTime(this.startTime, endTime);
        this.endTime = endTime;
    }

    public void setAppointmentStatus(String appointmentStatus) {
        validateAppointment(
                appointmentID,
                patient,
                dentist,
                appointmentTime,
                appointmentStatus,
                createdAt);

        this.appointmentStatus = appointmentStatus;
    }

    public void setReasonForVisit(String reasonForVisit) {
        this.reasonForVisit = reasonForVisit;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    private void validateAppointment(
            int appointmentID,
            Patient patient,
            Dentist dentist,
            LocalDateTime appointmentTime,
            String appointmentStatus,
            LocalDateTime createdAt) {

        if (appointmentID <= 0) {
            throw new IllegalArgumentException("Appointment ID must be positive.");
        }

        if (patient == null) {
            throw new IllegalArgumentException("Patient is required.");
        }

        if (dentist == null) {
            throw new IllegalArgumentException("Dentist is required.");
        }

        if (appointmentTime == null) {
            throw new IllegalArgumentException("Appointment time is required.");
        }

        if (appointmentStatus == null || appointmentStatus.isBlank()) {
            throw new IllegalArgumentException("Appointment status is required.");
        }

        if (createdAt == null) {
            throw new IllegalArgumentException("Creation date is required.");
        }

    }

    private void validateAppointmentTime(LocalTime startTime, LocalTime endTime) {

        if (startTime != null && endTime != null && !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be later than start time.");
        }
    }

}
