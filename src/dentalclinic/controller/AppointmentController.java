package dentalclinic.controller;

// Database
import dentalclinic.database.AppointmentDAO;
import dentalclinic.database.ClinicStaffDAO;
import dentalclinic.database.DentistDAO;
import dentalclinic.database.PatientDAO;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppointmentController {

    private final AppointmentsView view;

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DentistDAO dentistDAO = new DentistDAO();
    private final ClinicStaffDAO staffDAO = new ClinicStaffDAO();

    private final List<Patient> patients = new ArrayList<>();
    private final List<Dentist> dentists = new ArrayList<>();
    private final List<ClinicStaff> staffs = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();

    private final List<String> appointmentRows = new ArrayList<>();

    private final Map<String, Patient> patientMap = new HashMap<>();
    private final Map<String, Dentist> dentistMap = new HashMap<>();
    private final Map<String, ClinicStaff> staffMap = new HashMap<>();

    public AppointmentController(AppointmentsView view) {
        this.view = view;
        
        view.getNewApptBtn().setOnAction(e -> handleNewAppointment());

        view.getSearchField().textProperty().addListener(
            (observable, oldValue, newValue) -> handleSearch(newValue)
        );

        view.getStatusFilter().setOnAction(e ->
        handleSearch(view.getSearchField().getText())
);

        view.setOnDeleteAction(this::handleDeleteAppointment);
        view.setOnRescheduleAction(this::handleRescheduleAppointment);
        loadAppointmentData();
    }

   

private void loadAppointmentData() {
    try {
        patients.clear();
        dentists.clear();
        staffs.clear();
        appointments.clear();

        patients.addAll(patientDAO.getAllPatients());
        dentists.addAll(dentistDAO.getAllDentists());
        staffs.addAll(staffDAO.getAllStaff());

        appointments.addAll(
            appointmentDAO.getAllAppointments(
                new ArrayList<>(patients),
                new ArrayList<>(dentists),
                new ArrayList<>(staffs)
            )
        );

        appointmentRows.clear();

        for (Appointment appointment : appointments) {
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

    } catch (SQLException e) {
        e.printStackTrace();

        new Alert(
            Alert.AlertType.ERROR,
            "Unable to load appointments from the database."
        ).showAndWait();
    }
}

private Appointment findAppointmentByRow(String appointmentInfo) {
    String[] parts = appointmentInfo.split(" \\| ");
    int appointmentID = Integer.parseInt(parts[0]);

    for (Appointment appointment : appointments) {
        if (appointment.getAppointmentID() == appointmentID) {
            return appointment;
        }
    }

    return null;
}

private void handleNewAppointment() {
    AppointmentDialog dialog = new AppointmentDialog();

    patientMap.clear();
    dentistMap.clear();
    staffMap.clear();

    dialog.getPatientBox().getItems().clear();
    dialog.getDentistBox().getItems().clear();
    dialog.getStaffBox().getItems().clear();

    // Populate patient dropdown
    for (Patient patient : patients) {
        String label = patient.getPersonID() + " - "
                + patient.getFirstName() + " "
                + patient.getLastName();

        patientMap.put(label, patient);
        dialog.getPatientBox().getItems().add(label);
    }

    // Populate dentist dropdown
    for (Dentist dentist : dentists) {
        String label = dentist.getPersonID() + " - "
                + dentist.getFirstName() + " "
                + dentist.getLastName();

        dentistMap.put(label, dentist);
        dialog.getDentistBox().getItems().add(label);
    }

    // Populate staff dropdown
    for (ClinicStaff staff : staffs) {
        String label = staff.getPersonID() + " - "
                + staff.getFirstName() + " "
                + staff.getLastName();

        staffMap.put(label, staff);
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
            Patient selectedPatient = patientMap.get(patientLabel);
            Dentist selectedDentist = dentistMap.get(dentistLabel);
            ClinicStaff selectedStaff = staffLabel == null
                    ? null : staffMap.get(staffLabel);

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

            Appointment appointment = new Appointment(
                    1,
                    selectedPatient,
                    selectedDentist,
                    selectedStaff,
                    date,
                    startTime,
                    endTime,
                    AppointmentStatus.valueOf(status),
                    reason,
                    notes
            );

            int generatedID = appointmentDAO.insert(appointment);

            if (generatedID > 0) {
                loadAppointmentData();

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

    List<String> results = new ArrayList<>();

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
        int appointmentID = Integer.parseInt(parts[0]);

        // Delete from database
        appointmentDAO.delete(appointmentID);

        // Reload the appointment table
        loadAppointmentData();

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
    patientMap.clear();
    dentistMap.clear();
    staffMap.clear();

    for (Patient patient : patients) {
        String label = patient.getPersonID() + " - "
                + patient.getFirstName() + " "
                + patient.getLastName();

        patientMap.put(label, patient);
        dialog.getPatientBox().getItems().add(label);
    }

    for (Dentist dentist : dentists) {
        String label = dentist.getPersonID() + " - "
                + dentist.getFirstName() + " "
                + dentist.getLastName();

        dentistMap.put(label, dentist);
        dialog.getDentistBox().getItems().add(label);
    }

    for (ClinicStaff staff : staffs) {
        String label = staff.getPersonID() + " - "
                + staff.getFirstName() + " "
                + staff.getLastName();

        staffMap.put(label, staff);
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

            Patient selectedPatient = patientMap.get(patientLabel);
            Dentist selectedDentist = dentistMap.get(dentistLabel);
            ClinicStaff selectedStaff = staffLabel == null
                    ? null : staffMap.get(staffLabel);

            LocalTime startTime = LocalTime.parse(
                dialog.getStartTimeBox().getValue(), timeFormatter
            );

            LocalTime endTime = LocalTime.parse(
                dialog.getEndTimeBox().getValue(), timeFormatter
            );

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

            loadAppointmentData();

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
