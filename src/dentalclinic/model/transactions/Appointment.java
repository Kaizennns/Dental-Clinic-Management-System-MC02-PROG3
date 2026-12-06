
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
    private Dentist dentist;
    private ClinicStaff staff;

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

    // --- GETTERS ---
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


    // --- SETTERS ---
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

    // Changes the appointment details of an appointment
    // Patient cannot be changed in here
    public void reschedule(Dentist newDentist, ClinicStaff newStaff, LocalDate newDate, LocalTime newStart, LocalTime newEnd, AppointmentStatus newStatus,
                           String newReason, String newNotes) {

        // An appointment that is already done or cancelled cannot be rescheduled
        if (this.appointmentStatus == AppointmentStatus.CANCELLED
                || this.appointmentStatus == AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException("A cancelled or completed appointment cannot be rescheduled.");
        }

        // Validation
        validateAppointment(appointmentID, patient, newDentist, newDate, newStatus);
        validateAppointmentTime(newStart, newEnd);

        this.dentist = newDentist;
        this.staff = newStaff;
        this.appointmentDate = newDate;
        this.startTime = newStart;
        this.endTime = newEnd;
        this.appointmentStatus = newStatus;
        this.reasonForVisit = newReason;
        this.notes = newNotes;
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

        // 0 means the appointment has not been saved yet
        if (appointmentID < 0) {
            throw new IllegalArgumentException("Appointment ID cannot be negative.");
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


    // Checks whether a proposed appointment overlaps with this appointment
    // Cancelled appointments are ignored because they no longer occupy a time slot
    public boolean overlapsWith(LocalDate targetDate, LocalTime proposedStart, LocalTime proposedEnd) {
        // Ignore cancelled appointments and incomplete input arguments.
        if (this.appointmentStatus == AppointmentStatus.CANCELLED
                || targetDate == null
                || proposedStart == null
                || proposedEnd == null) {
            return false;
        }

        if (!proposedEnd.isAfter(proposedStart)) {
            throw new IllegalArgumentException("End time must be later than start time.");
        }

        // Appointments on different dates cannot overlap
        if (!this.appointmentDate.equals(targetDate)) {
            return false;
        }

        return proposedStart.isBefore(this.endTime)
                && proposedEnd.isAfter(this.startTime);
    }
}
