
package dentalclinic.controller;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.AppointmentsView;
import dentalclinic.view.dialog.AppointmentDialog;
import dentalclinic.view.dialog.RescheduleDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// Connects the appointments screen to the repository and handles appointment operations
public class AppointmentController {

    private final AppointmentsView view;
    private final ClinicRepository repository;
    private final ArrayList<String> appointmentRows = new ArrayList<>();

    public AppointmentController(AppointmentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Refreshes the appointment table whenever the repository data changes
        this.repository.addChangeListener(this::showAppointments);

        // Connects the buttons and filters to their corresponding actions
        view.getNewApptBtn().setOnAction(e -> handleNewAppointment());
        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleSearch(newVal));
        view.getStatusFilter().setOnAction(e -> handleSearch(view.getSearchField().getText()));
        view.setOnDeleteAction(this::handleDeleteAppointment);
        view.setOnRescheduleAction(this::handleRescheduleAppointment);

        // Displays the appointments when the screen is first opened
        showAppointments();
    }

    // Builds the table rows using the appointments stored in the repository
    private void showAppointments() {
        appointmentRows.clear();

        for (Appointment appointment : repository.getAppointments()) {
            String patientName = appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName();
            String dentistName = appointment.getDentist().getFirstName() + " " + appointment.getDentist().getLastName();

            // Displays "Unassigned" when no staff member is assigned
            String staffName = appointment.getStaff() == null
                    ? "Unassigned"
                    : appointment.getStaff().getFirstName() + " " + appointment.getStaff().getLastName();

            appointmentRows.add(appointment.getAppointmentID() + " | "
                    + patientName + " | "
                    + dentistName + " | "
                    + staffName + " | "
                    + appointment.getAppointmentDate() + " "
                    + appointment.getStartTime() + " - "
                    + appointment.getEndTime() + " | "
                    + appointment.getReasonForVisit() + " | "
                    + appointment.getNotes() + " | "
                    + appointment.getAppointmentStatus());
        }

        // Applies the current search keyword and status filter
        handleSearch(view.getSearchField().getText());
    }

    // Finds a patient using the ID at the beginning of the dropdown label
    // Example: "3 - Juan Dela Cruz"
    private Patient findPatientByLabel(String label) {
        return repository.findPatient(Integer.parseInt(label.split(" - ")[0]));
    }

    // Finds a dentist using the ID at the beginning of the dropdown label
    private Dentist findDentistByLabel(String label) {
        return repository.findDentistById(Integer.parseInt(label.split(" - ")[0]));
    }

    // Finds a staff member using the ID at the beginning of the dropdown label
    private ClinicStaff findStaffByLabel(String label) {
        return repository.findStaffById(Integer.parseInt(label.split(" - ")[0]));
    }

    // Finds an appointment using its ID from the selected table row
    private Appointment findAppointmentByRow(String appointmentInfo) {
        int appointmentID = Integer.parseInt(appointmentInfo.split(" \\| ")[0]);
        return repository.findAppointmentById(appointmentID);
    }

    // Opens the AppointmentDialog and handles the creation of a new appointment
    private void handleNewAppointment() {
        AppointmentDialog dialog = new AppointmentDialog();

        // Fills the patient dropdown with the available patients
        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getPersonID() + " - " + patient.getFirstName() + " " + patient.getLastName());
        }

        // Fills the dentist dropdown with the available dentists
        for (Dentist dentist : repository.getDentists()) {
            dialog.getDentistBox().getItems().add(dentist.getPersonID() + " - " + dentist.getFirstName() + " " + dentist.getLastName());
        }

        // Fills the staff dropdown with the available staff members
        for (ClinicStaff staff : repository.getStaff()) {
            dialog.getStaffBox().getItems().add(staff.getPersonID() + " - " + staff.getFirstName() + " " + staff.getLastName());
        }

        dialog.showAndWait().ifPresent(response -> {

            // Stops if the user did not click Save
            if (response != dialog.getSaveBtnType()) return;

            // Gets the information entered or selected in the dialog
            String patientLabel = dialog.getPatientBox().getValue();
            String dentistLabel = dialog.getDentistBox().getValue();
            String staffLabel = dialog.getStaffBox().getValue();
            LocalDate date = dialog.getAppointmentDatePicker().getValue();
            String start = dialog.getStartTimeBox().getValue();
            String end = dialog.getEndTimeBox().getValue();
            String reason = dialog.getReasonForVisitField().getText();
            String status = dialog.getAppointmentStatusBox().getValue();
            String notes = dialog.getNotesArea().getText();

            // Checks whether all required fields have been completed
            // The staff member is optional
            if (patientLabel == null || dentistLabel == null || date == null
                    || start == null || end == null || reason == null || reason.isBlank() || status == null) {
                new Alert(Alert.AlertType.WARNING, "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                // Converts the selected time strings into LocalTime values
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");

                // Sends the appointment information to the repository
                // The repository handles appointment validation and database operations
                repository.scheduleAppointment(
                        findPatientByLabel(patientLabel),
                        findDentistByLabel(dentistLabel),
                        staffLabel != null ? findStaffByLabel(staffLabel) : null,
                        date,
                        LocalTime.parse(start, formatter),
                        LocalTime.parse(end, formatter),
                        AppointmentStatus.valueOf(status),
                        reason,
                        notes
                );

                new Alert(Alert.AlertType.INFORMATION, "Appointment saved successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                // Displays validation errors returned by the repository
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Database error while saving the appointment.").showAndWait();
            }
        });
    }

    // Searches and filters appointments using the entered keyword and selected status
    private void handleSearch(String keyword) {
        String search = keyword == null ? "" : keyword.toLowerCase().trim();
        String selectedStatus = view.getStatusFilter().getValue();

        ArrayList<String> results = new ArrayList<>();

        for (String row : appointmentRows) {
            // Checks whether the row contains the search keyword
            boolean matchesSearch = row.toLowerCase().contains(search);

            // Checks whether the row matches the selected status
            boolean matchesStatus = selectedStatus == null
                    || selectedStatus.equalsIgnoreCase("All statuses")
                    || row.toLowerCase().contains(selectedStatus.toLowerCase());

            if (matchesSearch && matchesStatus) {
                results.add(row);
            }
        }

        // Displays only the appointments that match both conditions
        view.getAppointmentsTable().getItems().setAll(results);
    }

    // Deletes the selected appointment using its ID from the table row
    private void handleDeleteAppointment(String appointmentInfo) {
        try {
            int appointmentID = Integer.parseInt(appointmentInfo.split(" \\| ")[0]);

            // The repository handles the deletion from the database and updates its data
            repository.deleteAppointment(appointmentID);

            new Alert(Alert.AlertType.INFORMATION, "Appointment deleted successfully!").showAndWait();

        } catch (IllegalArgumentException e) {
            // Displays an error if the appointment ID is invalid or the deletion is not allowed
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Unable to delete appointment from the database.").showAndWait();
        }
    }

    // Opens the RescheduleDialog so the user can change the dentist, staff, date, time, and notes
    private void handleRescheduleAppointment(String appointmentInfo) {

        // Finds the appointment belonging to the selected table row
        Appointment existing = findAppointmentByRow(appointmentInfo);

        if (existing == null) {
            new Alert(Alert.AlertType.ERROR, "Appointment not found.").showAndWait();
            return;
        }

        RescheduleDialog dialog = new RescheduleDialog();

        // Fills the dentist dropdown with every available dentist
        for (Dentist dentist : repository.getDentists()) {
            dialog.getDentistBox().getItems().add(dentist.getPersonID() + " - " + dentist.getFirstName() + " " + dentist.getLastName());
        }

        // Fills the staff dropdown with every available staff member
        for (ClinicStaff staff : repository.getStaff()) {
            dialog.getStaffBox().getItems().add(staff.getPersonID() + " - " + staff.getFirstName() + " " + staff.getLastName());
        }

        // The patient and reason are displayed but cannot be changed when rescheduling
        Patient patient = existing.getPatient();
        dialog.getPatientField().setText(patient.getPersonID() + " - " + patient.getFirstName() + " " + patient.getLastName());
        dialog.getReasonField().setText(existing.getReasonForVisit());

        // Shows the dentist currently assigned to the appointment
        Dentist dentist = existing.getDentist();
        dialog.getDentistBox().setValue(dentist.getPersonID() + " - " + dentist.getFirstName() + " " + dentist.getLastName());

        // Shows the current staff member if one is assigned
        if (existing.getStaff() != null) {
            ClinicStaff staff = existing.getStaff();
            dialog.getStaffBox().setValue(staff.getPersonID() + " - " + staff.getFirstName() + " " + staff.getLastName());
        }

        // Fills the dialog with the appointment's current date, times, and notes
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        dialog.getAppointmentDatePicker().setValue(existing.getAppointmentDate());
        dialog.getStartTimeBox().setValue(existing.getStartTime().format(timeFormatter));
        dialog.getEndTimeBox().setValue(existing.getEndTime().format(timeFormatter));
        dialog.getNotesArea().setText(existing.getNotes());

        dialog.showAndWait().ifPresent(response -> {

            // Stops if the user did not click Save
            if (response != dialog.getSaveBtnType()) return;

            try {
                String dentistLabel = dialog.getDentistBox().getValue();
                String staffLabel = dialog.getStaffBox().getValue();

                // Checks whether the required fields and time range are valid
                // The staff member is optional
                if (dentistLabel == null || dialog.getAppointmentDatePicker().getValue() == null || !dialog.hasValidTimeRange()) {
                    new Alert(Alert.AlertType.WARNING, "Please complete the required fields and check the time range.").showAndWait();
                    return;
                }

                // Sends the updated appointment information to the repository
                // The repository handles validation, availability checks, and database operations
                repository.rescheduleAppointment(
                        existing,
                        findDentistByLabel(dentistLabel),
                        staffLabel != null ? findStaffByLabel(staffLabel) : null,
                        dialog.getAppointmentDatePicker().getValue(),
                        LocalTime.parse(dialog.getStartTimeBox().getValue(), timeFormatter),
                        LocalTime.parse(dialog.getEndTimeBox().getValue(), timeFormatter),
                        dialog.getNotesArea().getText()
                );

                new Alert(Alert.AlertType.INFORMATION, "Appointment rescheduled successfully!").showAndWait();

            } catch (IllegalArgumentException e) {
                // Displays validation errors returned by the repository
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();

            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to reschedule appointment.").showAndWait();
            }
        });
    }
}
