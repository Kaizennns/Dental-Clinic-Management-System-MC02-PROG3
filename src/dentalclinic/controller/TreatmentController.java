package dentalclinic.controller;

import dentalclinic.database.DentalDiagnosisDAO;
import dentalclinic.database.ToothChartDAO;
import dentalclinic.database.TreatmentDAO;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.clinical.Cleaning;
import dentalclinic.model.clinical.Extraction;
import dentalclinic.model.clinical.Filling;
import dentalclinic.model.enums.CleaningType;
import dentalclinic.model.enums.ExtractionCategory;
import dentalclinic.model.enums.RestorationClass;
import dentalclinic.model.clinical.Treatment;
import dentalclinic.model.enums.TreatmentStatus;

import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.TreatmentsView;
import dentalclinic.view.dialog.AddTreatmentDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class TreatmentController {

    private final TreatmentsView view;
    private final ClinicRepository repository;

    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final DentalDiagnosisDAO diagnosisDAO = new DentalDiagnosisDAO();
    private final ToothChartDAO toothChartDAO = new ToothChartDAO();

    // The rows of the treatments table
    private final ArrayList<String> treatments = new ArrayList<>();

    public TreatmentController(TreatmentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getAddProcedureBtn().setOnAction(e -> handleAddProcedure());

        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> handleSearch());

        view.getStatusFilter().setOnAction(e -> handleSearch());
        view.getPatientFilter().setOnAction(e -> handleSearch());

        view.setOnDeleteAction(this::handleDeleteTreatment);

        // The repository calls this when treatments change, so the table refreshes by itself
        repository.addChangeListener(this::loadTreatmentData);

        loadTreatmentData();
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Reads the treatments of every dental record and builds the table rows
    private void loadTreatmentData() {
        try {
            treatments.clear();

            for (DentalRecord record : repository.getDentalRecords()) {
                String patientName = record.getPatient().getFirstName() + " "
                        + record.getPatient().getLastName();

                // Same diagnosis text for every treatment of this record
                String recordText = record.getRecordID() + " / " + diagnosisName(record.getRecordID());

                ArrayList<Treatment> recordTreatments =
                        treatmentDAO.getTreatmentsByRecordId(record.getRecordID());

                // Keep the record in the repository up to date so it can work out its own total
                record.setTreatments(recordTreatments);

                for (Treatment treatment : recordTreatments) {
                    String toothNumbers = toothChartDAO.getToothNumbersForTreatment(treatment.getTreatmentID());

                    String row = treatment.getTreatmentID()
                            + " | " + patientName
                            + " | " + recordText
                            + " | " + toothNumbers
                            + " | " + treatment.getTreatmentName()
                            + " | " + treatment.getTreatmentDescription()
                            + " | " + treatment.getTreatmentDate()
                            + " | —"
                            + " | " + String.format("%.2f", treatment.getCost())
                            + " | " + treatment.getTreatmentStatus().name();

                    treatments.add(row);
                }
            }

            handleSearch();

        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR,
                    "Failed to load treatment data: " + ex.getMessage());
        }
    }

    // Name of the latest diagnosis of a record, or "No diagnosis" if it has none
    private String diagnosisName(int recordID) {
        try {
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);

            if (list.isEmpty()) {
                return "No diagnosis";
            }
            // "|" would break the table columns, so it is replaced
            return list.get(0).getConditionName().replace("|", "/");

        } catch (SQLException e) {
            return "No diagnosis";
        }
    }

    // Fills the record dropdown with the records of one patient
    private void fillRecordBox(AddTreatmentDialog dialog, int patientID) {
        dialog.getRecordBox().getItems().clear();
        dialog.getRecordBox().setValue(null);
        dialog.getDiagnosisBox().getItems().clear();
        dialog.getDiagnosisBox().setValue(null);

        for (DentalRecord record : repository.getDentalRecords()) {
            if (record.getPatient().getPersonID() == patientID) {
                dialog.getRecordBox().getItems().add(record.getRecordID() + " | " + record.getPatient().getFirstName() + " " + record.getPatient().getLastName());
            }
        }
    }

    // Fills the diagnosis dropdown with the diagnoses of one record
    private void fillDiagnosisBox(AddTreatmentDialog dialog, int recordID) {

        dialog.getDiagnosisBox().getItems().clear();
        dialog.getDiagnosisBox().setValue(null);

        try {
            for (DentalDiagnosis diagnosis : diagnosisDAO.getDiagnosesByRecordId(recordID)) {
                dialog.getDiagnosisBox().getItems().add(
                        diagnosis.getDiagnosisID() + " | " + diagnosis.getConditionName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleAddProcedure() {
        AddTreatmentDialog dialog = new AddTreatmentDialog();

        // Patients
        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getPersonID() + " | "
                    + patient.getFirstName() + " " + patient.getLastName());
        }

        // Choosing a patient shows only that patient's dental records
        dialog.getPatientBox().setOnAction(e -> {
            String patientValue = dialog.getPatientBox().getValue();

            if (patientValue != null) {
                int patientID = Integer.parseInt(patientValue.split(" \\| ")[0]);
                fillRecordBox(dialog, patientID);
            }
        });

        // Choosing a record shows the diagnoses of that record
        dialog.getRecordBox().setOnAction(e -> {

            String recordValue = dialog.getRecordBox().getValue();

            if (recordValue != null) {
                int recordID = Integer.parseInt(recordValue.split(" \\| ")[0]);
                fillDiagnosisBox(dialog, recordID);
            }
        });

        // Choosing a diagnosis fills in the tooth number of that diagnosis
        dialog.getDiagnosisBox().setOnAction(e -> {
            String diagnosisValue = dialog.getDiagnosisBox().getValue();

            if (diagnosisValue != null) {
                int diagnosisID = Integer.parseInt(diagnosisValue.split(" \\| ")[0]);

                try {
                    ArrayList<Integer> teeth = toothChartDAO.getToothNumbersForDiagnosis(diagnosisID);

                    if (!teeth.isEmpty()) {
                        dialog.getToothNumberField().setText(String.valueOf(teeth.get(0)));
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String patientValue = dialog.getPatientBox().getValue();
            String recordValue = dialog.getRecordBox().getValue();
            String toothText = dialog.getToothNumberField().getText();
            String treatmentName = dialog.getTreatmentNameField().getText();
            LocalDate date = dialog.getTreatmentDatePicker().getValue();
            String typeValue = dialog.getTreatmentTypeBox().getValue();
            String statusValue = dialog.getTreatmentStatusBox().getValue();
            String description = dialog.getTreatmentDescriptionField().getText();
            String notes = dialog.getNotesArea().getText();

            if (patientValue == null || recordValue == null || treatmentName == null || treatmentName.isBlank() || date == null || typeValue == null
                    || statusValue == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                int patientID = Integer.parseInt(patientValue.split(" \\| ")[0]);
                int recordID = Integer.parseInt(recordValue.split(" \\| ")[0]);
                DentalRecord selectedRecord = repository.findRecordById(recordID);

                if (selectedRecord == null) {
                    throw new IllegalArgumentException("Selected dental record was not found.");
                }

                if (selectedRecord.getPatient().getPersonID() != patientID) {
                    throw new IllegalArgumentException(
                            "The selected dental record does not belong to this patient.");
                }

                // The tooth number is optional (0 = no tooth). The repository checks it with the model.
                int toothNumber = 0;

                if (toothText != null && !toothText.isBlank()) {
                    toothNumber = Integer.parseInt(toothText.trim());
                }

                // Change the dialog wording into the status of the database
                TreatmentStatus treatmentStatus;

                if (statusValue.equals("Completed")) {
                    treatmentStatus = TreatmentStatus.COMPLETED;
                } else if (statusValue.equals("Cancelled")) {
                    treatmentStatus = TreatmentStatus.CANCELLED;
                } else {
                    treatmentStatus = TreatmentStatus.PLANNED;
                }

                // The constructor of the chosen class checks the values.
                // The cost is computed by the class (computeCost), not typed in
                Treatment treatment;

                if (typeValue.equals("Filling")) {
                    treatment = new Filling(0, treatmentName.trim(), date, description, notes,
                            RestorationClass.valueOf(dialog.getRestorationClassBox().getValue().replace(" ", "_")),
                            dialog.getWithBaseCheck().isSelected());

                } else if (typeValue.equals("Cleaning")) {
                    treatment = new Cleaning(0, treatmentName.trim(), date, description, notes,
                            CleaningType.valueOf(dialog.getCleaningTypeBox().getValue()),
                            dialog.getNicotineStainsCheck().isSelected());

                } else {
                    int extraAnesthesia = Integer.parseInt(dialog.getExtraAnesthesiaField().getText().trim());

                    treatment = new Extraction(0, treatmentName.trim(), date, description, notes,
                            ExtractionCategory.valueOf(dialog.getExtractionCategoryBox().getValue().replace(" ", "_")),
                            extraAnesthesia,
                            dialog.getSuturingCheck().isSelected());
                }

                // The model performs the treatment on the tooth, the repository saves everything
                // and refreshes the table
                repository.addTreatment(selectedRecord, treatment, toothNumber, treatmentStatus);

                showAlert(Alert.AlertType.INFORMATION, "Treatment added successfully!");

            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage());

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING,
                        "Please enter a valid number for the tooth number and the extra anesthesia count.");

            } catch (IllegalArgumentException | IllegalStateException ex) {
                showAlert(Alert.AlertType.WARNING, ex.getMessage());
            }
        });
    }

    // Shows only the rows that match the search text, the patient and the status
    private void handleSearch() {
        String keyword = view.getSearchField().getText().toLowerCase().trim();
        String selectedPatient = view.getPatientFilter().getValue();
        String selectedStatus = view.getStatusFilter().getValue();

        ArrayList<String> results = new ArrayList<>();

        for (String row : treatments) {
            boolean matchesSearch = row.toLowerCase().contains(keyword);

            // The patient is the second column and the status is the last (tenth) column
            String[] columns = row.split(" \\| ");

            boolean matchesPatient = selectedPatient == null || selectedPatient.equalsIgnoreCase("All patients")
                    || columns[1].equalsIgnoreCase(selectedPatient);

            boolean matchesStatus = selectedStatus == null || selectedStatus.equalsIgnoreCase("All statuses")
                    || columns[9].equalsIgnoreCase(selectedStatus);

            if (matchesSearch && matchesPatient && matchesStatus) {
                results.add(row);
            }
        }

        view.getTreatmentsTable().getItems().setAll(results);
    }

    private void handleDeleteTreatment(String treatmentInfo) {
        try {
            int treatmentID = Integer.parseInt(treatmentInfo.split(" \\| ")[0].trim());

            // The repository deletes it from MySQL, reads the treatments again and refreshes the table
            repository.deleteTreatment(treatmentID);

            showAlert(Alert.AlertType.INFORMATION, "Treatment deleted successfully!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid treatment ID.");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error: " + e.getMessage());
        }
    }
}