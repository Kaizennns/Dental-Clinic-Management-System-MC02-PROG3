package dentalclinic.model.transactions;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {

    private final int appointmentID;
    private final Patient patient;
    private final Dentist dentist;
    private final ClinicStaff staff;

    private LocalDate appointmentDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private AppointmentStatus appointmentStatus;
    private String reasonForVisit;
    private String notes;

    public Appointment(
            int appointmentID,
            Patient patient,
            Dentist dentist,
            ClinicStaff staff,
            LocalDate appointmentDate,
            LocalTime startTime,
            LocalTime endTime,
            AppointmentStatus appointmentStatus,
            String reasonForVisit,
            String notes) {
        validateAppointment(
                appointmentID,
                patient,
                dentist,
                appointmentDate,
                appointmentStatus);
        validateAppointmentTime(startTime, endTime);

        this.appointmentID = appointmentID;
        this.patient = patient;
        this.dentist = dentist;
        this.staff = staff;

        this.appointmentDate = appointmentDate;
        this.startTime = startTime;
        this.endTime = endTime;

        this.appointmentStatus = appointmentStatus;
        this.reasonForVisit = reasonForVisit;
        this.notes = notes;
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

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public AppointmentStatus getAppointmentStatus() {
        return appointmentStatus;
    }

    public String getReasonForVisit() {
        return reasonForVisit;
    }

    public String getNotes() {
        return notes;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        validateAppointment(
                appointmentID,
                patient,
                dentist,
                appointmentDate,
                appointmentStatus);

        this.appointmentDate = appointmentDate;
    }

    public void setStartTime(LocalTime startTime) {
        validateAppointmentTime(startTime, this.endTime);
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        validateAppointmentTime(this.startTime, endTime);
        this.endTime = endTime;
    }

    public void setAppointmentStatus(AppointmentStatus appointmentStatus) {
        validateAppointment(
                appointmentID,
                patient,
                dentist,
                appointmentDate,
                appointmentStatus);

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
            LocalDate appointmentDate,
            AppointmentStatus appointmentStatus) {
        // 0 means "not saved yet": the database assigns the real ID on insert

        if (appointmentID < 0) {
            throw new IllegalArgumentException("Appointment ID must be positive.");
        }

        if (patient == null) {
            throw new IllegalArgumentException("Patient is required.");
        }

        if (dentist == null) {
            throw new IllegalArgumentException("Dentist is required.");
        }

        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment date is required.");
        }

        if (appointmentStatus == null) {
            throw new IllegalArgumentException("Appointment status is required.");
        }
    }

    private void validateAppointmentTime(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time are required.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be later than start time.");
        }
    }

    // To check if a proposed appointment time overlaps with this appointment
    public boolean overlapsWith(LocalDate targetDate, LocalTime proposedStart, LocalTime proposedEnd) {
        // Ignore cancelled bookings (they free up the slot) and guard against incomplete input arguments
        if (this.appointmentStatus == AppointmentStatus.CANCELLED || targetDate == null || proposedStart == null || proposedEnd == null) {
            return false;
        }

        // Bookings on different calendar dates cannot collide
        if (!this.appointmentDate.equals(targetDate)) {
            return false;
        }

        return proposedStart.isBefore(this.endTime) && proposedEnd.isAfter(this.startTime);
    }
}

