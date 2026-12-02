package dentalclinic.controller;

import dentalclinic.view.TreatmentsView;

import javafx.scene.control.Alert;
import dentalclinic.view.dialog.AddTreatmentDialog;

import java.util.ArrayList;
import java.util.List;
import dentalclinic.database.TreatmentDAO;
import dentalclinic.database.DentalRecordDAO;
import dentalclinic.database.PatientDAO;
import dentalclinic.database.DentalDiagnosisDAO;
import dentalclinic.database.ToothChartDAO;
import dentalclinic.database.ToothDAO;

import dentalclinic.model.clinical.Treatment;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.TreatmentStatus;

import java.sql.SQLException;
import java.time.LocalDate;

public class TreatmentController {

    private final TreatmentsView view;

    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DentalDiagnosisDAO diagnosisDAO = new DentalDiagnosisDAO();
    private final ToothChartDAO toothChartDAO = new ToothChartDAO();
    private final ToothDAO toothDAO = new ToothDAO();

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
                            + " | " + record.getRecordID() + " / " + diagnosisText(record.getRecordID())
                            + " | " + toothNumbersText(treatment.getTreatmentID())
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

    // name of the record's latest diagnosis, or "No diagnosis"
    private String diagnosisText(int recordID) {
        try {
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);
            if (list.isEmpty()) {
                return "No diagnosis";
            }
            // the "|" is the column separator in the row text, so it can't appear in the name
            return list.get(0).getConditionName().replace("|", "/");
        } catch (SQLException | IllegalArgumentException | NullPointerException e) {
            return "No diagnosis";
        }
    }

    // tooth numbers of a treatment, or "—"
    private String toothNumbersText(int treatmentID) {
        try {
            return toothChartDAO.getToothNumbersForTreatment(treatmentID);
        } catch (SQLException e) {
            return "—";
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

        // when a dental record is chosen, list its diagnoses
        dialog.getRecordBox().setOnAction(e -> {
            dialog.getDiagnosisBox().getItems().clear();

            String selected = dialog.getRecordBox().getValue();
            if (selected == null) {
                return;
            }

            try {
                int recordID = Integer.parseInt(selected.split(" \\| ")[0].trim());
                for (DentalDiagnosis d : diagnosisDAO.getDiagnosesByRecordId(recordID)) {
                    dialog.getDiagnosisBox().getItems().add(
                            d.getDiagnosisID() + " | " + d.getConditionName());
                }
            } catch (SQLException | NumberFormatException ex) {
                ex.printStackTrace();
            }
        });

        // when a diagnosis is chosen, fill in its tooth number
        dialog.getDiagnosisBox().setOnAction(e -> {
            String selected = dialog.getDiagnosisBox().getValue();
            if (selected == null) {
                return;
            }

            try {
                int diagnosisID = Integer.parseInt(selected.split(" \\| ")[0].trim());
                ArrayList<Integer> teeth = toothChartDAO.getToothNumbersForDiagnosis(diagnosisID);
                if (!teeth.isEmpty()) {
                    dialog.getToothNumberField().setText(String.valueOf(teeth.get(0)));
                }
            } catch (SQLException | NumberFormatException ex) {
                ex.printStackTrace();
            }
        });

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

                // optional tooth number: must be 1 to 32 and exist for this patient
                Tooth selectedTooth = null;
                String toothText = dialog.getToothNumberField().getText();

                if (toothText != null && !toothText.isBlank()) {
                    int toothNumber = Integer.parseInt(toothText.trim());

                    if (toothNumber < 1 || toothNumber > 32) {
                        throw new IllegalArgumentException("Tooth number must be from 1 to 32.");
                    }

                    for (Tooth t : toothDAO.getTeethByPatientId(patientID)) {
                        if (t.getToothNumber() == toothNumber) {
                            selectedTooth = t;
                            break;
                        }
                    }
                    if (selectedTooth == null) {
                        throw new IllegalArgumentException(
                                "Tooth " + toothNumber + " was not found for this patient.");
                    }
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
                    // link the treatment to its tooth
                    if (selectedTooth != null) {
                        toothChartDAO.linkTreatmentToTooth(selectedTooth.getToothID(), generatedID);
                    }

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
        if (treatmentInfo == null || treatmentInfo.isEmpty()) {
            return;
        }

        try {
            // the treatment ID is the first column of the row
            int treatmentID = Integer.parseInt(treatmentInfo.split(" \\| ")[0].trim());

            // delete in MySQL, then reload the table
            if (treatmentDAO.delete(treatmentID)) {
                loadTreatmentData();

                new Alert(Alert.AlertType.INFORMATION,
                        "Treatment deleted successfully!").showAndWait();
            } else {
                new Alert(Alert.AlertType.WARNING,
                        "Treatment could not be found or deleted.").showAndWait();
            }

        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR, "Invalid treatment ID.").showAndWait();

        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR,
                    "Database error: " + ex.getMessage()).showAndWait();
        }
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