
package dentalclinic.controller;

import dentalclinic.view.DentalRecordsView;

import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import dentalclinic.view.dialog.AddDentalRecordDialog;
import dentalclinic.view.dialog.LogDiagnosisDialog;

public class DentalRecordController {

    private final DentalRecordsView view;

    private final List<String> dentalRecords = new ArrayList<>();

    private int nextRecordId = 1;
    private int nextFindingId = 1;

    public DentalRecordController(DentalRecordsView view) {
        this.view = view;

        view.getSearchField().textProperty().addListener(
            (observable, oldValue, newValue) -> handleSearch(newValue)
        );

        view.setOnDeleteAction(this::handleDeleteRecord);

        view.getAddRecordBtn().setOnAction(e -> handleAddRecord());

        view.getLogFindingBtn().setOnAction(e -> handleLogFinding());
    }

    private void handleAddRecord() {
    AddDentalRecordDialog dialog = new AddDentalRecordDialog();

    // Temporary choices until database integration
    dialog.getPatientBox().getItems().addAll("Patient 1", "Patient 2");
    dialog.getDentistBox().getItems().addAll("Dentist 1", "Dentist 2");

    dialog.showAndWait().ifPresent(response -> {

        if (response.getButtonData()
                == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            String patient = dialog.getPatientBox().getValue();
            String dentist = dialog.getDentistBox().getValue();
            String bloodPressure = dialog.getBloodPressureField().getText();
            String visitType = dialog.getVisitTypeBox().getValue();
            String notes = dialog.getClinicalNotesArea().getText();

            if (patient == null || dentist == null || visitType == null) {
                new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields."
                ).showAndWait();
                return;
            }
            

            String record = (nextRecordId++)
                    + " | " + patient
                    + " | " + dentist
                    + " | " + visitType
                    + " | " + (bloodPressure.isBlank()
                        ? "Not recorded" : bloodPressure)
                    + " | Not selected"
                    + " | Pending diagnosis"
                    + " | " + (notes.isBlank() ? "No notes" : notes);

            dentalRecords.add(record);

            handleSearch(view.getSearchField().getText());

            new Alert(Alert.AlertType.INFORMATION,
                "Dental record added successfully!"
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
    dentalRecords.remove(recordInfo);

    handleSearch(view.getSearchField().getText());

    new Alert(Alert.AlertType.INFORMATION,
        "Dental record deleted successfully!"
    ).showAndWait();
}
}
