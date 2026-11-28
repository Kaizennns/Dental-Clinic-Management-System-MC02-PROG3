
package dentalclinic.controller;

import dentalclinic.view.AppointmentsView;
import dentalclinic.view.dialog.AppointmentDialog;


import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;


public class AppointmentController {

    private AppointmentsView view;
    
    private final List<String> appointmentRows = new ArrayList<>();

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
    }

   

private void handleNewAppointment() {
    AppointmentDialog dialog = new AppointmentDialog();

    dialog.getPatientBox().getItems().addAll("Patient 1", "Patient 2");
    dialog.getDentistBox().getItems().addAll("Dentist 1", "Dentist 2");
    dialog.getStaffBox().getItems().addAll("Staff 1", "Staff 2");

    dialog.showAndWait().ifPresent(response -> {
        if (response.getButtonData()
                == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            String patient = dialog.getPatientBox().getValue();
            String dentist = dialog.getDentistBox().getValue();
            String staff = dialog.getStaffBox().getValue();

            LocalDate date = dialog.getAppointmentDatePicker().getValue();
            String start = dialog.getStartTimeField().getText();
            String end = dialog.getEndTimeField().getText();
            String reason = dialog.getReasonForVisitField().getText();
            String status = dialog.getAppointmentStatusBox().getValue();
            String notes = dialog.getNotesArea().getText();

            if (patient == null || dentist == null || date == null
                    || start.isBlank() || end.isBlank()
                    || reason.isBlank() || status == null) {

                new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields."
                ).showAndWait();
                return;
            }

            try {
                LocalTime startTime = LocalTime.parse(start);
                LocalTime endTime = LocalTime.parse(end);

                if (!endTime.isAfter(startTime)) {
                    throw new IllegalArgumentException(
                        "End time must be later than start time."
                    );
                }

               String appointmentInfo =
                (appointmentRows.size() + 1) + " | "
                + patient + " | "
                + dentist + " | "
                + (staff == null ? "Unassigned" : staff) + " | "
                + date + " " + startTime + " - " + endTime + " | "
                + reason + " | "
                + notes + " | "
                + status;

            appointmentRows.add(appointmentInfo);

           handleSearch(view.getSearchField().getText());
            new Alert(
                Alert.AlertType.INFORMATION,
                "Appointment added to the table!"
            ).showAndWait();

            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                    "Invalid time. Use HH:mm format (example: 09:00)."
                ).showAndWait();
            }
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
    appointmentRows.remove(appointmentInfo);

    handleSearch(view.getSearchField().getText());
}


    
private void handleRescheduleAppointment(String appointmentInfo) {
    new Alert(
        Alert.AlertType.INFORMATION,
        "Rescheduling will be available pag connected na sa  database ."
    ).showAndWait();
}

}
