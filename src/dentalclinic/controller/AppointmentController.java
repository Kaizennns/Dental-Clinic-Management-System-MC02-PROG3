package dentalclinic.controller;

// Database
import dentalclinic.database.AppointmentDAO;
import dentalclinic.repository.ClinicRepository;

// Models
import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;

// Views
import dentalclinic.view.AppointmentsView;
import dentalclinic.view.dialog.AppointmentDialog;

// JavaFX
import javafx.scene.control.Alert;

// Java utilities
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class AppointmentController {

    private final AppointmentsView view;

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    // Patients, dentists, staff and appointments all come from the shared repository
    private final ClinicRepository repository;

    private final ArrayList<String> appointmentRows = new ArrayList<>();

    public AppointmentController(AppointmentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getNewApptBtn().setOnAction(e -> handleNewAppointment());

        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> handleSearch(newValue)
        );

        view.getStatusFilter().setOnAction(e ->
                handleSearch(view.getSearchField().getText())
        );

        view.setOnDeleteAction(this::handleDeleteAppointment);
        view.setOnRescheduleAction(this::handleRescheduleAppointment);
        showAppointments();
    }



    // Builds the table rows from the appointments in the repository
    private void showAppointments() {
        appointmentRows.clear();

        for (Appointment appointment : repository.getAppointments()) {
            String patientName =
                    appointment.getPatient().getFirstName() + " "
                            + appointment.getPatient().getLastName();

            String dentistName =
                    appointment.getDentist().getFirstName() + " "
                            + appointment.getDentist().getLastName();

            String staffName = appointment.getStaff() == null
                    ? "Unassigned"
                    : appointment.getStaff().getFirstName() + " "
                    + appointment.getStaff().getLastName();

            String row =
                    appointment.getAppointmentID() + " | "
                            + patientName + " | "
                            + dentistName + " | "
                            + staffName + " | "
                            + appointment.getAppointmentDate() + " "
                            + appointment.getStartTime() + " - "
                            + appointment.getEndTime() + " | "
                            + appointment.getReasonForVisit() + " | "
                            + appointment.getNotes() + " | "
                            + appointment.getAppointmentStatus();

            appointmentRows.add(row);
        }

        handleSearch(view.getSearchField().getText());
    }

    // Reads the appointments from MySQL again and puts them in the repository
    // Used after a reschedule because the database decides what was actually saved
    private void reloadAppointments() throws SQLException {
        repository.loadAppointments(
                appointmentDAO.getAllAppointments(
                        repository.getPatients(),
                        repository.getDentists(),
                        repository.getStaff()
                )
        );
    }

    // The dropdown items look like "3 - Juan Dela Cruz", so the ID is the part before the dash
    private Patient findPatientByLabel(String label) {
        int id = Integer.parseInt(label.split(" - ")[0]);
        return repository.findPatientById(id);
    }

    private Dentist findDentistByLabel(String label) {
        int id = Integer.parseInt(label.split(" - ")[0]);
        return repository.findDentistById(id);
    }

    private ClinicStaff findStaffByLabel(String label) {
        int id = Integer.parseInt(label.split(" - ")[0]);
        return repository.findStaffById(id);
    }

    private Appointment findAppointmentByRow(String appointmentInfo) {
        String[] parts = appointmentInfo.split(" \\| ");
        int appointmentID = Integer.parseInt(parts[0]);

        return repository.findAppointmentById(appointmentID);
    }

    private void handleNewAppointment() {
        AppointmentDialog dialog = new AppointmentDialog();


        dialog.getPatientBox().getItems().clear();
        dialog.getDentistBox().getItems().clear();
        dialog.getStaffBox().getItems().clear();

        // Populate patient dropdown
        for (Patient patient : repository.getPatients()) {
            String label = patient.getPersonID() + " - "
                    + patient.getFirstName() + " "
                    + patient.getLastName();

            dialog.getPatientBox().getItems().add(label);
        }

        // Populate dentist dropdown
        for (Dentist dentist : repository.getDentists()) {
            String label = dentist.getPersonID() + " - "
                    + dentist.getFirstName() + " "
                    + dentist.getLastName();

            dialog.getDentistBox().getItems().add(label);
        }

        // Populate staff dropdown
        for (ClinicStaff staff : repository.getStaff()) {
            String label = staff.getPersonID() + " - "
                    + staff.getFirstName() + " "
                    + staff.getLastName();

            dialog.getStaffBox().getItems().add(label);
        }

        dialog.showAndWait().ifPresent(response -> {

            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String patientLabel = dialog.getPatientBox().getValue();
            String dentistLabel = dialog.getDentistBox().getValue();
            String staffLabel = dialog.getStaffBox().getValue();

            LocalDate date = dialog.getAppointmentDatePicker().getValue();

            String start = dialog.getStartTimeBox().getValue();
            String end = dialog.getEndTimeBox().getValue();

            String reason = dialog.getReasonForVisitField().getText();
            String status = dialog.getAppointmentStatusBox().getValue();
            String notes = dialog.getNotesArea().getText();

            if (patientLabel == null || dentistLabel == null
                    || date == null || start == null || end == null
                    || reason == null || reason.isBlank() || status == null) {

                new Alert(
                        Alert.AlertType.WARNING,
                        "Please complete all required fields."
                ).showAndWait();

                return;
            }

            try {
                Patient selectedPatient = findPatientByLabel(patientLabel);
                Dentist selectedDentist = findDentistByLabel(dentistLabel);

                // The staff member is optional
                ClinicStaff selectedStaff = null;
                if (staffLabel != null) {
                    selectedStaff = findStaffByLabel(staffLabel);
                }

                DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern("h:mm a");

                LocalTime startTime = LocalTime.parse(start, formatter);
                LocalTime endTime = LocalTime.parse(end, formatter);

                if (!endTime.isAfter(startTime)) {
                    new Alert(
                            Alert.AlertType.WARNING,
                            "End time must be later than start time."
                    ).showAndWait();

                    return;
                }

                AppointmentStatus newStatus = AppointmentStatus.valueOf(status);

                // Business rule: a dentist cannot have two active appointments at the same time
                if (newStatus != AppointmentStatus.CANCELLED
                        && !repository.isDentistAvailable(
                        selectedDentist, date, startTime, endTime, null)) {

                    new Alert(
                            Alert.AlertType.WARNING,
                            "Dr. " + selectedDentist.getLastName()
                                    + " already has an appointment that overlaps this time."
                    ).showAndWait();

                    return;
                }

                Appointment appointment = new Appointment(
                        1,
                        selectedPatient,
                        selectedDentist,
                        selectedStaff,
                        date,
                        startTime,
                        endTime,
                        newStatus,
                        reason,
                        notes
                );

                int generatedID = appointmentDAO.insert(appointment);

                if (generatedID > 0) {
                    // Same appointment again, now with the ID that MySQL gave it
                    repository.addAppointment(new Appointment(
                            generatedID,
                            selectedPatient,
                            selectedDentist,
                            selectedStaff,
                            date,
                            startTime,
                            endTime,
                            newStatus,
                            reason,
                            notes
                    ));

                    showAppointments();

                    new Alert(
                            Alert.AlertType.INFORMATION,
                            "Appointment saved successfully!"
                    ).showAndWait();
                } else {
                    new Alert(
                            Alert.AlertType.ERROR,
                            "Unable to save the appointment."
                    ).showAndWait();
                }

            } catch (SQLException e) {
                e.printStackTrace();

                new Alert(
                        Alert.AlertType.ERROR,
                        "Database error while saving the appointment."
                ).showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Invalid appointment information: " + e.getMessage()
                ).showAndWait();
            }
        });
    }




    private void handleSearch(String keyword) {
        String search = keyword.toLowerCase().trim();
        String selectedStatus = view.getStatusFilter().getValue();

        ArrayList<String> results = new ArrayList<>();

        for (String row : appointmentRows) {
            boolean matchesSearch = row.toLowerCase().contains(search);

            boolean matchesStatus =
                    selectedStatus == null
                            || selectedStatus.equalsIgnoreCase("All statuses")
                            || row.toLowerCase().contains(selectedStatus.toLowerCase());

            if (matchesSearch && matchesStatus) {
                results.add(row);
            }
        }

        view.getAppointmentsTable().getItems().setAll(results);
    }




    private void handleDeleteAppointment(String appointmentInfo) {
        try {
            // Get the appointment ID from the table row
            String[] parts = appointmentInfo.split(" \\| ");
            int appointmentID = Integer.parseInt(parts[0]); // Retrieves the appointmentID in the first column

            // Finds the Appointment object using the appointmentID
            Appointment appointment = repository.findAppointmentById(appointmentID);

            if (appointment == null) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Appointment not found."
                ).showAndWait();
                return;
            }

            // Delete from database, then from the repository
            appointmentDAO.delete(appointmentID);
            repository.removeAppointment(appointment);

            // Redraw the appointment table
            showAppointments();

            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Appointment deleted successfully!"
            ).showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();

            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to delete appointment from the database."
            ).showAndWait();

        } catch (Exception e) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to identify the selected appointment."
            ).showAndWait();
        }
    }



    private void handleRescheduleAppointment(String appointmentInfo) {

        Appointment existing = findAppointmentByRow(appointmentInfo);

        if (existing == null) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Appointment not found."
            ).showAndWait();
            return;
        }

        AppointmentDialog dialog = new AppointmentDialog();

        // Populate dropdowns

        for (Patient patient : repository.getPatients()) {
            String label = patient.getPersonID() + " - "
                    + patient.getFirstName() + " "
                    + patient.getLastName();

            dialog.getPatientBox().getItems().add(label);
        }

        for (Dentist dentist : repository.getDentists()) {
            String label = dentist.getPersonID() + " - "
                    + dentist.getFirstName() + " "
                    + dentist.getLastName();

            dialog.getDentistBox().getItems().add(label);
        }

        for (ClinicStaff staff : repository.getStaff()) {
            String label = staff.getPersonID() + " - "
                    + staff.getFirstName() + " "
                    + staff.getLastName();

            dialog.getStaffBox().getItems().add(label);
        }

        // Display existing appointment information
        Patient patient = existing.getPatient();
        Dentist dentist = existing.getDentist();
        ClinicStaff staff = existing.getStaff();

        dialog.getPatientBox().setValue(
                patient.getPersonID() + " - "
                        + patient.getFirstName() + " "
                        + patient.getLastName()
        );

        dialog.getDentistBox().setValue(
                dentist.getPersonID() + " - "
                        + dentist.getFirstName() + " "
                        + dentist.getLastName()
        );

        if (staff != null) {
            dialog.getStaffBox().setValue(
                    staff.getPersonID() + " - "
                            + staff.getFirstName() + " "
                            + staff.getLastName()
            );
        }

        DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern("hh:mm a");

        dialog.getAppointmentDatePicker().setValue(
                existing.getAppointmentDate()
        );

        dialog.getStartTimeBox().setValue(
                existing.getStartTime().format(timeFormatter)
        );

        dialog.getEndTimeBox().setValue(
                existing.getEndTime().format(timeFormatter)
        );

        dialog.getReasonForVisitField().setText(
                existing.getReasonForVisit()
        );

        dialog.getAppointmentStatusBox().setValue(
                existing.getAppointmentStatus().name()
        );

        dialog.getNotesArea().setText(existing.getNotes());

        dialog.setTitle("Reschedule Appointment");
        dialog.setHeaderText("Update appointment details");

        dialog.showAndWait().ifPresent(response -> {

            if (response != dialog.getSaveBtnType()) {
                return;
            }

            try {
                String patientLabel = dialog.getPatientBox().getValue();
                String dentistLabel = dialog.getDentistBox().getValue();
                String staffLabel = dialog.getStaffBox().getValue();

                if (patientLabel == null || dentistLabel == null
                        || dialog.getAppointmentDatePicker().getValue() == null
                        || !dialog.hasValidTimeRange()) {

                    new Alert(
                            Alert.AlertType.WARNING,
                            "Please complete the required fields and check the time range."
                    ).showAndWait();

                    return;
                }

                Patient selectedPatient = findPatientByLabel(patientLabel);
                Dentist selectedDentist = findDentistByLabel(dentistLabel);

                // The staff member is optional
                ClinicStaff selectedStaff = null;
                if (staffLabel != null) {
                    selectedStaff = findStaffByLabel(staffLabel);
                }

                LocalTime startTime = LocalTime.parse(
                        dialog.getStartTimeBox().getValue(), timeFormatter
                );

                LocalTime endTime = LocalTime.parse(
                        dialog.getEndTimeBox().getValue(), timeFormatter
                );

                AppointmentStatus updatedStatus = AppointmentStatus.valueOf(
                        dialog.getAppointmentStatusBox().getValue()
                );

                // The appointment being edited is ignored, so it does not clash with itself
                if (updatedStatus != AppointmentStatus.CANCELLED
                        && !repository.isDentistAvailable(
                        selectedDentist,
                        dialog.getAppointmentDatePicker().getValue(),
                        startTime, endTime, existing)) {

                    new Alert(
                            Alert.AlertType.WARNING,
                            "Dr. " + selectedDentist.getLastName()
                                    + " already has an appointment that overlaps this time."
                    ).showAndWait();

                    return;
                }

                Appointment updatedAppointment = new Appointment(
                        existing.getAppointmentID(),
                        selectedPatient,
                        selectedDentist,
                        selectedStaff,
                        dialog.getAppointmentDatePicker().getValue(),
                        startTime,
                        endTime,
                        AppointmentStatus.valueOf(
                                dialog.getAppointmentStatusBox().getValue()
                        ),
                        dialog.getReasonForVisitField().getText(),
                        dialog.getNotesArea().getText()
                );

                appointmentDAO.reschedule(updatedAppointment);

                // Take the saved version from MySQL, then redraw the table
                reloadAppointments();
                showAppointments();

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Appointment rescheduled successfully!"
                ).showAndWait();

            } catch (SQLException e) {
                e.printStackTrace();

                new Alert(
                        Alert.AlertType.ERROR,
                        "Unable to reschedule appointment."
                ).showAndWait();

            } catch (IllegalArgumentException e) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Invalid appointment information: " + e.getMessage()
                ).showAndWait();
            }
        });
    }

}