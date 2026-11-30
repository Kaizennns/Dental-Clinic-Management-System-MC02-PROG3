package dentalclinic.controller;

import dentalclinic.database.DentalRecordDAO;
import dentalclinic.database.PatientDAO;
import dentalclinic.database.DentistDAO;

import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.VisitType;

import dentalclinic.view.DentalRecordsView;
import dentalclinic.view.dialog.AddDentalRecordDialog;
import dentalclinic.view.dialog.LogDiagnosisDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DentalRecordController {

    private final DentalRecordsView view;

    private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DentistDAO dentistDAO = new DentistDAO();

    private final List<DentalRecord> records = new ArrayList<>();
    private final List<Patient> patients = new ArrayList<>();
    private final List<Dentist> dentists = new ArrayList<>();

    private final List<String> dentalRecords = new ArrayList<>();
    private int nextFindingId = 1;
    public DentalRecordController(DentalRecordsView view) {
        this.view = view;

        view.getSearchField().textProperty().addListener(
            (observable, oldValue, newValue) -> handleSearch(newValue)
        );

        view.setOnDeleteAction(this::handleDeleteRecord);

    view.getAddRecordBtn().setOnAction(e -> handleAddRecord());

    view.getLogFindingBtn().setOnAction(e -> handleLogFinding());

    loadDentalRecords();
    }

    private void loadDentalRecords() {
    try {
        patients.clear();
        dentists.clear();
        records.clear();
        dentalRecords.clear();

        // Load patients and dentists for the dropdowns
        patients.addAll(patientDAO.getAllPatients());
        dentists.addAll(dentistDAO.getAllDentists());

        // Load existing dental records
        records.addAll(dentalRecordDAO.getAllDentalRecords());

        // Convert database records into table rows
        for (DentalRecord record : records) {

            String patientName =
                    record.getPatient().getFirstName() + " "
                    + record.getPatient().getLastName();

            String dentistName =
                    record.getDentist().getFirstName() + " "
                    + record.getDentist().getLastName();

            String row =
                    record.getRecordID() + " | "
                    + patientName + " | "
                    + dentistName + " | "
                    + record.getVisitType() + " | "
                    + (record.getBloodPressure() == null
                        ? "Not recorded" : record.getBloodPressure())
                    + " | "
                    + record.getRecordDate() + " | "
                    + "Pending diagnosis | "
                    + (record.getClinicalNotes() == null
                        ? "No notes" : record.getClinicalNotes());

            dentalRecords.add(row);
        }

        handleSearch(view.getSearchField().getText());

    } catch (SQLException e) {
        e.printStackTrace();

        new Alert(
            Alert.AlertType.ERROR,
            "Unable to load dental records from the database."
        ).showAndWait();
    }
}
    private void handleAddRecord() {
    AddDentalRecordDialog dialog = new AddDentalRecordDialog();

    // Populate patient dropdown
    for (Patient patient : patients) {
        String patientName = patient.getFirstName() + " "
                + patient.getLastName();

        dialog.getPatientBox().getItems().add(patientName);
    }

    // Populate dentist dropdown
    for (Dentist dentist : dentists) {
        String dentistName = "Dr. " + dentist.getFirstName() + " "
                + dentist.getLastName();

        dialog.getDentistBox().getItems().add(dentistName);
    }

    dialog.showAndWait().ifPresent(response -> {

        if (response != dialog.getSaveBtnType()) {
            return;
        }

        String selectedPatient = dialog.getPatientBox().getValue();
        String selectedDentist = dialog.getDentistBox().getValue();

        String bloodPressure = dialog.getBloodPressureField().getText();
        String visitType = dialog.getVisitTypeBox().getValue();
        String notes = dialog.getClinicalNotesArea().getText();

        if (selectedPatient == null || selectedDentist == null
                || visitType == null) {

            new Alert(
                Alert.AlertType.WARNING,
                "Please complete all required fields."
            ).showAndWait();

            return;
        }

        try {
            Patient patient = null;
            Dentist dentist = null;

            // Find selected patient
            for (Patient p : patients) {
                String name = p.getFirstName() + " " + p.getLastName();

                if (name.equals(selectedPatient)) {
                    patient = p;
                    break;
                }
            }

            // Find selected dentist
            for (Dentist d : dentists) {
                String name = "Dr. " + d.getFirstName() + " "
                        + d.getLastName();

                if (name.equals(selectedDentist)) {
                    dentist = d;
                    break;
                }
            }

            if (patient == null || dentist == null) {
                throw new IllegalArgumentException(
                    "Selected patient or dentist could not be found."
                );
            }

            VisitType selectedVisitType;

            switch (visitType) {
                case "Consultation":
                    selectedVisitType = VisitType.CONSULTATION;
                    break;
                case "Check-up":
                    selectedVisitType = VisitType.CHECKUP;
                    break;
                case "Cleaning":
                    selectedVisitType = VisitType.CLEANING;
                    break;
                case "Treatment":
                    selectedVisitType = VisitType.TREATMENT;
                    break;
                case "Follow-Up":
                    selectedVisitType = VisitType.FOLLOW_UP;
                    break;
                default:
                    throw new IllegalArgumentException("Invalid visit type.");
            }

            DentalRecord record = new DentalRecord(
                1,
                patient,
                dentist,
                bloodPressure,
                selectedVisitType,
                notes
            );

            int generatedID = dentalRecordDAO.insert(record);

            if (generatedID > 0) {
                loadDentalRecords();

                new Alert(
                    Alert.AlertType.INFORMATION,
                    "Dental record saved successfully!"
                ).showAndWait();
            } else {
                new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to save dental record."
                ).showAndWait();
            }

        } catch (SQLException e) {
            e.printStackTrace();

            new Alert(
                Alert.AlertType.ERROR,
                "Database error while saving dental record."
            ).showAndWait();

        } catch (IllegalArgumentException e) {
            new Alert(
                Alert.AlertType.WARNING,
                e.getMessage()
            ).showAndWait();
        }
    });
}

   private void handleLogFinding() {
    LogDiagnosisDialog dialog = new LogDiagnosisDialog();

    // Populate available dental record IDs
   for (String record : dentalRecords) {
    String[] details = record.split(" \\| ");

    if (!details[0].startsWith("F")) {
        dialog.getRecordBox().getItems().add(details[0]);
    }
}

    dialog.showAndWait().ifPresent(response -> {
        if (response.getButtonData()
                == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            String recordId = dialog.getRecordBox().getValue();
            String tooth = dialog.getToothNumberField().getText();
            String toothCondition = dialog.getToothConditionBox().getValue();
            String toothNotes = dialog.getToothNotesField().getText();
            String diagnosis = dialog.getConditionNameField().getText();
            java.time.LocalDate date = dialog.getDiagnosisDatePicker().getValue();
            String severity = dialog.getSeverityBox().getValue();
            String status = dialog.getDiagnosisStatusBox().getValue();
            String notes = dialog.getDiagnosisNotesArea().getText();

            if (recordId == null || tooth.isBlank()
                    || toothCondition == null || diagnosis.isBlank()
                    || date == null || severity == null || status == null) {
                new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields."
                ).showAndWait();
                return;
            }

            try {
                int toothNumber = Integer.parseInt(tooth);

                if (toothNumber < 1 || toothNumber > 32) {
                    throw new IllegalArgumentException();
                }

                String selectedRecord = null;

                for (String record : dentalRecords) {
                    String[] details = record.split(" \\| ");

                    if (details[0].equals(recordId)) {
                        selectedRecord = record;
                        break;
                    }
                }

                if (selectedRecord == null) {
                    return;
                }

                String[] details = selectedRecord.split(" \\| ");

               String finding = "F" + (nextFindingId++)
                        + " | " + details[1]
                        + " | " + details[2]
                        + " | " + details[3]
                        + " | " + details[4]
                        + " | Tooth " + toothNumber + " (" + toothCondition + ")"
                        + " | " + diagnosis + " (" + severity + ", " + status + ")"
                        + " | " + (notes.isBlank() ? toothNotes : notes);

                dentalRecords.add(finding);

                handleSearch(view.getSearchField().getText());

                new Alert(Alert.AlertType.INFORMATION,
                    "Dental finding logged successfully!"
                ).showAndWait();

           } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.WARNING,
                    "Please enter a valid tooth number from 1 to 32."
                ).showAndWait();
            }
        }
    });
}

   private void handleSearch(String keyword) {
    String search = keyword.toLowerCase().trim();

    List<String> results = new ArrayList<>();

    for (String record : dentalRecords) {
        if (record.toLowerCase().contains(search)) {
            results.add(record);
        }
    }

    view.getRecordsTable().getItems().setAll(results);
}

    
private void handleDeleteRecord(String recordInfo) {

    if (recordInfo == null || recordInfo.isEmpty()) {
        return;
    }

    try {
        // Extract the record ID from the beginning of the row
        String[] parts = recordInfo.split("\\s*\\|\\s*", 2);
        int recordID = Integer.parseInt(parts[0]);

        // Delete the record from the database
        boolean deleted = dentalRecordDAO.delete(recordID);

        if (deleted) {
            loadDentalRecords();

            new Alert(
                Alert.AlertType.INFORMATION,
                "Dental record deleted successfully!"
            ).showAndWait();

        } else {
            new Alert(
                Alert.AlertType.WARNING,
                "Dental record could not be found or deleted."
            ).showAndWait();
        }

    } catch (NumberFormatException e) {
        new Alert(
            Alert.AlertType.ERROR,
            "Invalid dental record ID."
        ).showAndWait();

    } catch (SQLException e) {
        e.printStackTrace();

        new Alert(
            Alert.AlertType.ERROR,
            "Database error while deleting dental record."
        ).showAndWait();
    }
}

}
