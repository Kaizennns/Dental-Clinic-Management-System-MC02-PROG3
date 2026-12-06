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

// Connects the Treatments screen to the repository and database
public class TreatmentController {

    private final TreatmentsView view;
    private final ClinicRepository repository;

     // Used to save, update, and delete treatments in the database
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final DentalDiagnosisDAO diagnosisDAO = new DentalDiagnosisDAO();
    private final ToothChartDAO toothChartDAO = new ToothChartDAO();

    // The rows of the treatments table
    private final ArrayList<String> treatments = new ArrayList<>();

    public TreatmentController(TreatmentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;
        // Run the add method when the Add Procedure button is clicked
        view.getAddProcedureBtn().setOnAction(e -> handleAddProcedure());
        // Update the table when the user types in the search field
        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> handleSearch());
        // Update the table when the patient or status filter changes
        view.getStatusFilter().setOnAction(e -> handleSearch());
        view.getPatientFilter().setOnAction(e -> handleSearch());
        // Run the delete method when the user deletes a treatment
        view.setOnDeleteAction(this::handleDeleteTreatment);

        // The repository calls this when treatments change, so the table refreshes by itself
        repository.addChangeListener(this::loadTreatmentData);

        loadTreatmentData();
    }

    // Shows a message to the user
    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Reads the treatments of every dental record and builds the table rows
    private void loadTreatmentData() {
        try {
             // Clear the old rows before loading the latest data
            treatments.clear();
             // Get all dental records from the repository
            for (DentalRecord record : repository.getDentalRecords()) {
                String patientName = record.getPatient().getFirstName() + " "
                        + record.getPatient().getLastName();

                // Same diagnosis text for every treatment of this record
                String recordText = record.getRecordID() + " / " + diagnosisName(record.getRecordID());
                // Get all treatments that belong to this dental record
                ArrayList<Treatment> recordTreatments =
                        treatmentDAO.getTreatmentsByRecordId(record.getRecordID());

                // Keep the record in the repository up to date so it can work out its own total
                record.setTreatments(recordTreatments);
                 // Create a table row for each treatment
                for (Treatment treatment : recordTreatments) {
                    // Get the tooth numbers connected to this treatment
                    String toothNumbers = toothChartDAO.getToothNumbersForTreatment(treatment.getTreatmentID());

                    // Combine the treatment information into one table row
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
            // Show the rows that match the current search and filters
            handleSearch();

        } catch (SQLException ex) {
            // Show an error if the treatments cannot be loaded
            showAlert(Alert.AlertType.ERROR,
                    "Failed to load treatment data: " + ex.getMessage());
        }
    }

    // Name of the latest diagnosis of a record, or "No diagnosis" if it has none
    private String diagnosisName(int recordID) {
        try {
            // Get the diagnoses connected to this record
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);

            // Return this message if the record has no diagnosis
            if (list.isEmpty()) {
                return "No diagnosis";
            }
            // "|" would break the table columns, so it is replaced
            return list.get(0).getConditionName().replace("|", "/");

        } catch (SQLException e) {
            // Return this message if the diagnoses cannot be loaded
            return "No diagnosis";
        }
    }

    // Fills the record dropdown with the records of one patient
    private void fillRecordBox(AddTreatmentDialog dialog, int patientID) {
        // Clear the old records and diagnosis choices
        dialog.getRecordBox().getItems().clear();
        dialog.getRecordBox().setValue(null);
        dialog.getDiagnosisBox().getItems().clear();
        dialog.getDiagnosisBox().setValue(null);
         // Check all dental records in the repository
        for (DentalRecord record : repository.getDentalRecords()) {
            // Add the record only if it belongs to the selected patient
            if (record.getPatient().getPersonID() == patientID) {
                dialog.getRecordBox().getItems().add(record.getRecordID() + " | " + record.getPatient().getFirstName() + " " + record.getPatient().getLastName());
            }
        }
    }

    // Fills the diagnosis dropdown with the diagnoses of one record
    private void fillDiagnosisBox(AddTreatmentDialog dialog, int recordID) {
        // Clear the old diagnosis choices
        dialog.getDiagnosisBox().getItems().clear();
        dialog.getDiagnosisBox().setValue(null);

        try {
             // Get the diagnoses connected to this dental record
            for (DentalDiagnosis diagnosis : diagnosisDAO.getDiagnosesByRecordId(recordID)) {
                dialog.getDiagnosisBox().getItems().add(
                        diagnosis.getDiagnosisID() + " | " + diagnosis.getConditionName());
            }
        } catch (SQLException e) {
            // Show the error details if the diagnoses cannot be loaded
            e.printStackTrace();
        }
    }
    // Handles adding a new treatment
    private void handleAddProcedure() {
        AddTreatmentDialog dialog = new AddTreatmentDialog();

        // Add all patients to the patient dropdown
        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getPersonID() + " | "
                    + patient.getFirstName() + " " + patient.getLastName());
        }

        // Show only the selected patient's dental records
        dialog.getPatientBox().setOnAction(e -> {
            String patientValue = dialog.getPatientBox().getValue();

            if (patientValue != null) {
                 // Get the patient ID from the selected dropdown value 
                int patientID = Integer.parseInt(patientValue.split(" \\| ")[0]);
                fillRecordBox(dialog, patientID);
            }
        });

        // Choosing a record shows the diagnoses of that record
        dialog.getRecordBox().setOnAction(e -> {

            String recordValue = dialog.getRecordBox().getValue();

            if (recordValue != null) {
                 // Get the record ID from the selected dropdown value
                int recordID = Integer.parseInt(recordValue.split(" \\| ")[0]);
                fillDiagnosisBox(dialog, recordID);
            }
        });

        // Fill in the tooth number when a diagnosis is selected
        dialog.getDiagnosisBox().setOnAction(e -> {
            String diagnosisValue = dialog.getDiagnosisBox().getValue();

            if (diagnosisValue != null) {
                // Get the diagnosis ID from the selected dropdown value
                int diagnosisID = Integer.parseInt(diagnosisValue.split(" \\| ")[0]);

                try {
                    // Get the tooth numbers connected to this diagnosis
                    ArrayList<Integer> teeth = toothChartDAO.getToothNumbersForDiagnosis(diagnosisID);

                    // Use the first tooth number if one is available
                    if (!teeth.isEmpty()) {
                        dialog.getToothNumberField().setText(String.valueOf(teeth.get(0)));
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });
        // Wait for the user to save the treatment
        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }
             // Get the values entered in the form
            String patientValue = dialog.getPatientBox().getValue();
            String recordValue = dialog.getRecordBox().getValue();
            String toothText = dialog.getToothNumberField().getText();
            String treatmentName = dialog.getTreatmentNameField().getText();
            LocalDate date = dialog.getTreatmentDatePicker().getValue();
            String typeValue = dialog.getTreatmentTypeBox().getValue();
            String statusValue = dialog.getTreatmentStatusBox().getValue();
            String description = dialog.getTreatmentDescriptionField().getText();
            String notes = dialog.getNotesArea().getText();

            // Check if all required fields have values
            if (patientValue == null || recordValue == null || treatmentName == null || treatmentName.isBlank() || date == null || typeValue == null
                    || statusValue == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                // Get the patient ID and dental record ID
                int patientID = Integer.parseInt(patientValue.split(" \\| ")[0]);
                int recordID = Integer.parseInt(recordValue.split(" \\| ")[0]);
                DentalRecord selectedRecord = repository.findRecordById(recordID);

                // Check if the selected dental record exists
                if (selectedRecord == null) {
                    throw new IllegalArgumentException("Selected dental record was not found.");
                }

                 // Check if the dental record belongs to the selected patient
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

                // Create the treatment based on the selected type
                Treatment treatment;
                // Create a Filling treatment
                if (typeValue.equals("Filling")) {
                    treatment = new Filling(0, treatmentName.trim(), date, description, notes,
                            RestorationClass.valueOf(dialog.getRestorationClassBox().getValue().replace(" ", "_")),
                            dialog.getWithBaseCheck().isSelected());

                // Create a Cleaning treatment
                } else if (typeValue.equals("Cleaning")) {
                    treatment = new Cleaning(0, treatmentName.trim(), date, description, notes,
                            CleaningType.valueOf(dialog.getCleaningTypeBox().getValue()),
                            dialog.getNicotineStainsCheck().isSelected());
                    // Create an Extraction treatment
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
                // Show an error if saving to the database fails
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage());

            } catch (NumberFormatException ex) {
                 // Show a warning if the entered number is not valid
                showAlert(Alert.AlertType.WARNING,
                        "Please enter a valid number for the tooth number and the extra anesthesia count.");

            } catch (IllegalArgumentException | IllegalStateException ex) {
                 // Show a warning if the entered information is not valid
                showAlert(Alert.AlertType.WARNING, ex.getMessage());
            }
        });
    }

    // Shows only the rows that match the search text, the patient and the status
    private void handleSearch() {
        // Get the search text and selected filters
        String keyword = view.getSearchField().getText().toLowerCase().trim();
        String selectedPatient = view.getPatientFilter().getValue();
        String selectedStatus = view.getStatusFilter().getValue();

        ArrayList<String> results = new ArrayList<>();

        // Check each treatment row
        for (String row : treatments) {
            // Check if the row contains the search text
            boolean matchesSearch = row.toLowerCase().contains(keyword);

            // Get each column from the row
            String[] columns = row.split(" \\| ");
            // Check if the row matches the selected patient
            boolean matchesPatient = selectedPatient == null || selectedPatient.equalsIgnoreCase("All patients")
                    || columns[1].equalsIgnoreCase(selectedPatient);

            boolean matchesStatus = selectedStatus == null || selectedStatus.equalsIgnoreCase("All statuses")
                    || columns[9].equalsIgnoreCase(selectedStatus);

            // Add the row only if it matches all conditions
            if (matchesSearch && matchesPatient && matchesStatus) {
                results.add(row);
            }
        }
        // Show the matching rows in the table
        view.getTreatmentsTable().getItems().setAll(results);
    }
    // Handles deleting a treatment
    private void handleDeleteTreatment(String treatmentInfo) {
        try {
            // Get the treatment ID from the selected table row
            int treatmentID = Integer.parseInt(treatmentInfo.split(" \\| ")[0].trim());

            // The repository deletes it from MySQL, reads the treatments again and refreshes the table
            repository.deleteTreatment(treatmentID);

            showAlert(Alert.AlertType.INFORMATION, "Treatment deleted successfully!");

        } catch (NumberFormatException e) {
            // Show an error if the treatment ID is not valid
            showAlert(Alert.AlertType.ERROR, "Invalid treatment ID.");

        } catch (SQLException e) {
            // Show an error if deleting the treatment from the database fails
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error: " + e.getMessage());
        }
    }
}