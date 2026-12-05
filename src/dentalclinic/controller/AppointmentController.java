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

public class AppointmentController {

    private final AppointmentsView view;
    private final ClinicRepository repository;
    private final ArrayList<String> appointmentRows = new ArrayList<>();

    public AppointmentController(AppointmentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        this.repository.addChangeListener(this::showAppointments);

        view.getNewApptBtn().setOnAction(e -> handleNewAppointment());
        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleSearch(newVal));
        view.getStatusFilter().setOnAction(e -> handleSearch(view.getSearchField().getText()));
        view.setOnDeleteAction(this::handleDeleteAppointment);
        view.setOnRescheduleAction(this::handleRescheduleAppointment);

        showAppointments();
    }

    private void showAppointments() {
        appointmentRows.clear();
        for (Appointment appointment : repository.getAppointments()) {
            String patientName = appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName();
            String dentistName = appointment.getDentist().getFirstName() + " " + appointment.getDentist().getLastName();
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
        handleSearch(view.getSearchField().getText());
    }

    private Patient findPatientByLabel(String label) {
        return repository.findPatient(Integer.parseInt(label.split(" - ")[0]));
    }

    private Dentist findDentistByLabel(String label) {
        return repository.findDentistById(Integer.parseInt(label.split(" - ")[0]));
    }

    private ClinicStaff findStaffByLabel(String label) {
        return repository.findStaffById(Integer.parseInt(label.split(" - ")[0]));
    }

    private Appointment findAppointmentByRow(String appointmentInfo) {
        int appointmentID = Integer.parseInt(appointmentInfo.split(" \\| ")[0]);
        return repository.findAppointmentById(appointmentID);
    }

    private void handleNewAppointment() {
        AppointmentDialog dialog = new AppointmentDialog();

        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getPersonID() + " - " + patient.getFirstName() + " " + patient.getLastName());
        }
        for (Dentist dentist : repository.getDentists()) {
            dialog.getDentistBox().getItems().add(dentist.getPersonID() + " - " + dentist.getFirstName() + " " + dentist.getLastName());
        }
        for (ClinicStaff staff : repository.getStaff()) {
            dialog.getStaffBox().getItems().add(staff.getPersonID() + " - " + staff.getFirstName() + " " + staff.getLastName());
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            String patientLabel = dialog.getPatientBox().getValue();
            String dentistLabel = dialog.getDentistBox().getValue();
            String staffLabel = dialog.getStaffBox().getValue();
            LocalDate date = dialog.getAppointmentDatePicker().getValue();
            String start = dialog.getStartTimeBox().getValue();
            String end = dialog.getEndTimeBox().getValue();
            String reason = dialog.getReasonForVisitField().getText();
            String status = dialog.getAppointmentStatusBox().getValue();
            String notes = dialog.getNotesArea().getText();

            if (patientLabel == null || dentistLabel == null || date == null
                    || start == null || end == null || reason == null || reason.isBlank() || status == null) {
                new Alert(Alert.AlertType.WARNING, "Please complete all required fields.").showAndWait();
                return;
            }

            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");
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
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Database error while saving the appointment.").showAndWait();
            }
        });
    }

    private void handleSearch(String keyword) {
        String search = keyword == null ? "" : keyword.toLowerCase().trim();
        String selectedStatus = view.getStatusFilter().getValue();
        ArrayList<String> results = new ArrayList<>();

        for (String row : appointmentRows) {
            boolean matchesSearch = row.toLowerCase().contains(search);
            boolean matchesStatus = selectedStatus == null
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
            int appointmentID = Integer.parseInt(appointmentInfo.split(" \\| ")[0]);
            repository.deleteAppointment(appointmentID);
            new Alert(Alert.AlertType.INFORMATION, "Appointment deleted successfully!").showAndWait();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Unable to delete appointment from the database.").showAndWait();
        }
    }

    private void handleRescheduleAppointment(String appointmentInfo) {
        Appointment existing = findAppointmentByRow(appointmentInfo);
        if (existing == null) {
            new Alert(Alert.AlertType.ERROR, "Appointment not found.").showAndWait();
            return;
        }

        RescheduleDialog dialog = new RescheduleDialog();
        for (Dentist dentist : repository.getDentists()) {
            dialog.getDentistBox().getItems().add(dentist.getPersonID() + " - " + dentist.getFirstName() + " " + dentist.getLastName());
        }
        for (ClinicStaff staff : repository.getStaff()) {
            dialog.getStaffBox().getItems().add(staff.getPersonID() + " - " + staff.getFirstName() + " " + staff.getLastName());
        }

        Patient patient = existing.getPatient();
        dialog.getPatientField().setText(patient.getPersonID() + " - " + patient.getFirstName() + " " + patient.getLastName());
        dialog.getReasonField().setText(existing.getReasonForVisit());

        Dentist dentist = existing.getDentist();
        dialog.getDentistBox().setValue(dentist.getPersonID() + " - " + dentist.getFirstName() + " " + dentist.getLastName());
        if (existing.getStaff() != null) {
            ClinicStaff staff = existing.getStaff();
            dialog.getStaffBox().setValue(staff.getPersonID() + " - " + staff.getFirstName() + " " + staff.getLastName());
        }

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        dialog.getAppointmentDatePicker().setValue(existing.getAppointmentDate());
        dialog.getStartTimeBox().setValue(existing.getStartTime().format(timeFormatter));
        dialog.getEndTimeBox().setValue(existing.getEndTime().format(timeFormatter));
        dialog.getNotesArea().setText(existing.getNotes());

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            try {
                String dentistLabel = dialog.getDentistBox().getValue();
                String staffLabel = dialog.getStaffBox().getValue();

                if (dentistLabel == null || dialog.getAppointmentDatePicker().getValue() == null || !dialog.hasValidTimeRange()) {
                    new Alert(Alert.AlertType.WARNING, "Please complete the required fields and check the time range.").showAndWait();
                    return;
                }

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
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to reschedule appointment.").showAndWait();
            }
        });
    }
}