package dentalclinic.controller;

import dentalclinic.view.TreatmentsView;

import javafx.scene.control.Alert;
import dentalclinic.view.dialog.AddTreatmentDialog;

import java.util.ArrayList;
import java.util.List;
import dentalclinic.database.TreatmentDAO;
import dentalclinic.database.DentalRecordDAO;
import dentalclinic.database.PatientDAO;

import dentalclinic.model.clinical.Treatment;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.TreatmentStatus;

import java.sql.SQLException;
import java.time.LocalDate;

public class TreatmentController {

private final TreatmentsView view;

private final TreatmentDAO treatmentDAO = new TreatmentDAO();
private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();
private final PatientDAO patientDAO = new PatientDAO();

private final List<Patient> patients = new ArrayList<>();
private final List<DentalRecord> dentalRecords = new ArrayList<>();
private final List<String> treatments = new ArrayList<>();

    public TreatmentController(TreatmentsView view) {
        this.view = view;

        view.getAddProcedureBtn().setOnAction(e -> handleAddProcedure());

        view.getSearchField().textProperty().addListener(
            (observable, oldValue, newValue) -> handleSearch()
        );

        view.getStatusFilter().setOnAction(e -> handleSearch());

        view.getPatientFilter().setOnAction(e -> handleSearch());

        view.setOnDeleteAction(this::handleDeleteTreatment);
        loadTreatmentData();
    }

    private void loadTreatmentData() {
    try {
        patients.clear();
        dentalRecords.clear();
        treatments.clear();

        patients.addAll(patientDAO.getAllPatients());
        dentalRecords.addAll(dentalRecordDAO.getAllDentalRecords());

        for (DentalRecord record : dentalRecords) {
            List<Treatment> recordTreatments =
                    treatmentDAO.getTreatmentsByRecordId(record.getRecordID());

            for (Treatment treatment : recordTreatments) {
                String patientName = record.getPatient().getFirstName()
                        + " " + record.getPatient().getLastName();

                String treatmentRow = treatment.getTreatmentID()
                        + " | " + patientName
                        + " | " + record.getRecordID() + " / No diagnosis"
                        + " | —"
                        + " | " + treatment.getTreatmentName()
                        + " | " + treatment.getTreatmentDescription()
                        + " | " + treatment.getTreatmentDate()
                        + " | —"
                        + " | " + String.format("%.2f", treatment.getCost())
                        + " | " + treatment.getTreatmentStatus().name();

                treatments.add(treatmentRow);
            }
        }

        handleSearch();

    } catch (SQLException ex) {
        new Alert(
            Alert.AlertType.ERROR,
            "Failed to load treatment data: " + ex.getMessage()
        ).showAndWait();
    }
}
   
private void handleAddProcedure() {
    AddTreatmentDialog dialog = new AddTreatmentDialog();

    // Populate patients
    for (Patient patient : patients) {
        String patientName = patient.getPersonID() + " | "
                + patient.getFirstName() + " "
                + patient.getLastName();

        dialog.getPatientBox().getItems().add(patientName);
    }

    // Populate dental records
    for (DentalRecord record : dentalRecords) {
        String recordInfo = record.getRecordID() + " | "
                + record.getPatient().getFirstName() + " "
                + record.getPatient().getLastName();

        dialog.getRecordBox().getItems().add(recordInfo);
    }

    dialog.showAndWait().ifPresent(response -> {
        if (response != dialog.getSaveBtnType()) {
            return;
        }

        String patientValue = dialog.getPatientBox().getValue();
        String recordValue = dialog.getRecordBox().getValue();
        String treatmentName = dialog.getTreatmentNameField().getText();
        LocalDate date = dialog.getTreatmentDatePicker().getValue();
        String actualCostText = dialog.getActualCostField().getText();
        String statusValue = dialog.getTreatmentStatusBox().getValue();
        String description = dialog.getTreatmentDescriptionField().getText();
        String notes = dialog.getNotesArea().getText();

        if (patientValue == null || recordValue == null
                || treatmentName == null || treatmentName.isBlank()
                || date == null || actualCostText == null
                || statusValue == null) {

            new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields.").showAndWait();
            return;
        }

        try {
            int patientID = Integer.parseInt(
                    patientValue.split(" \\| ")[0]);

            int recordID = Integer.parseInt(
                    recordValue.split(" \\| ")[0]);

            double actualCost = Double.parseDouble(actualCostText);

            if (actualCost < 0) {
                throw new IllegalArgumentException();
            }

            Patient selectedPatient = patients.stream()
                    .filter(p -> p.getPersonID() == patientID)
                    .findFirst()
                    .orElse(null);

            DentalRecord selectedRecord = dentalRecords.stream()
                    .filter(r -> r.getRecordID() == recordID)
                    .findFirst()
                    .orElse(null);

            if (selectedPatient == null || selectedRecord == null) {
                throw new IllegalArgumentException(
                        "Selected patient or dental record was not found.");
            }

            if (selectedRecord.getPatient().getPersonID() != patientID) {
                throw new IllegalArgumentException(
                        "The selected dental record does not belong to this patient.");
            }

            // Map dialog status to database enum
            TreatmentStatus treatmentStatus;

            switch (statusValue) {
                case "Completed" ->
                        treatmentStatus = TreatmentStatus.COMPLETED;
                case "Cancelled" ->
                        treatmentStatus = TreatmentStatus.CANCELLED;
                default ->
                        treatmentStatus = TreatmentStatus.PLANNED;
            }

            // Create a generic treatment
            Treatment treatment = new GenericTreatment(
                    1,
                    treatmentName.trim(),
                    date,
                    description,
                    notes,
                    actualCost
            );

            treatment.setTreatmentStatus(treatmentStatus);

            // Save treatment to database
            int generatedID = treatmentDAO.insert(recordID, treatment);

            if (generatedID > 0) {
                loadTreatmentData();

                new Alert(Alert.AlertType.INFORMATION,
                        "Treatment added successfully!").showAndWait();
            } else {
                new Alert(Alert.AlertType.ERROR,
                        "Failed to save treatment.").showAndWait();
            }

        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR,
                    "Database error: " + ex.getMessage()).showAndWait();

        } catch (IllegalArgumentException ex) {
            new Alert(Alert.AlertType.WARNING,
                    "Please enter valid information and a valid actual cost.\n"
                    + ex.getMessage()).showAndWait();
        }
    });
}

// Populate dental records from the database
for (DentalRecord record : dentalRecords) {
    String recordInfo = record.getRecordID() + " | "
            + record.getPatient().getFirstName() + " "
            + record.getPatient().getLastName();

    dialog.getRecordBox().getItems().add(recordInfo);
}

    dialog.showAndWait().ifPresent(response -> {
        if (response.getButtonData()
                == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            String patient = dialog.getPatientBox().getValue();
            String record = dialog.getRecordBox().getValue();
            String diagnosis = dialog.getDiagnosisBox().getValue();
            String tooth = dialog.getToothNumberField().getText();
            String treatmentName = dialog.getTreatmentNameField().getText();
            java.time.LocalDate date = dialog.getTreatmentDatePicker().getValue();
            String plannedCost = dialog.getPlannedCostField().getText();
            String actualCost = dialog.getActualCostField().getText();
            String status = dialog.getTreatmentStatusBox().getValue();
            String description = dialog.getTreatmentDescriptionField().getText();

            if (patient == null || record == null
                    || treatmentName.isBlank() || date == null
                    || status == null) {
                new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields."
                ).showAndWait();
                return;
            }

            try {
                int toothNumber = tooth.isBlank()
                        ? 0 : Integer.parseInt(tooth);

                double planned = Double.parseDouble(plannedCost);
                double actual = Double.parseDouble(actualCost);

                if ((!tooth.isBlank() && (toothNumber < 1 || toothNumber > 32))
                || planned < 0 || actual < 0) {
                    throw new IllegalArgumentException();
                    }

                String treatment = (treatments.size() + 1)
                        + " | " + patient
                        + " | " + record + " / "
                        + (diagnosis == null ? "No diagnosis" : diagnosis)
                        + " | " + (toothNumber == 0 ? "Full mouth" : toothNumber)
                        + " | " + treatmentName
                        + " | " + description
                        + " | " + date
                        + " | " + String.format("%.2f", planned)
                        + " | " + String.format("%.2f", actual)
                        + " | " + status;

                treatments.add(treatment);

                handleSearch();

                new Alert(Alert.AlertType.INFORMATION,
                    "Treatment added successfully!"
                ).showAndWait();

            } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.WARNING,
                    "Please enter valid tooth numbers and costs."
                ).showAndWait();
            }
        }
    });
}

    private void handleSearch() {
    String keyword = view.getSearchField().getText().toLowerCase().trim();

    String selectedPatient = view.getPatientFilter().getValue();
    String selectedStatus = view.getStatusFilter().getValue();

    List<String> results = new ArrayList<>();

    for (String treatment : treatments) {

        boolean matchesSearch =
            treatment.toLowerCase().contains(keyword);

        String[] details = treatment.split(" \\| ");

        boolean matchesPatient =
            selectedPatient == null
            || selectedPatient.equalsIgnoreCase("All patients")
            || (details.length > 1
                && details[1].equalsIgnoreCase(selectedPatient));

        boolean matchesStatus =
            selectedStatus == null
            || selectedStatus.equalsIgnoreCase("All statuses")
            || (details.length > 9
                && details[9].equalsIgnoreCase(selectedStatus));

        if (matchesSearch && matchesPatient && matchesStatus) {
            results.add(treatment);
        }
    }

    view.getTreatmentsTable().getItems().setAll(results);
}

    private void handleDeleteTreatment(String treatmentInfo) {
    treatments.remove(treatmentInfo);

    handleSearch();

    new Alert(Alert.AlertType.INFORMATION,
        "Treatment deleted successfully!"
    ).showAndWait();
}

private static class GenericTreatment extends Treatment {

    private final double actualCost;

    public GenericTreatment(
            int treatmentID,
            String name,
            LocalDate date,
            String description,
            String notes,
            double actualCost) {

        super(treatmentID, name, date, description, notes);
        this.actualCost = actualCost;
    }

    @Override
    public double computeCost() {
        return actualCost;
    }

    @Override
    public String getTypeName() {
        return "General";
    }

    @Override
    public Object[] getSubtypeColumnValues() {
        return new Object[SUBTYPE_COLUMN_COUNT];
    }
}
}