package dentalclinic.controller;

import dentalclinic.database.DentalDiagnosisDAO;
import dentalclinic.database.ToothChartDAO;
import dentalclinic.database.ToothDAO;
import dentalclinic.database.TreatmentDAO;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.clinical.Tooth;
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
    private final ToothDAO toothDAO = new ToothDAO();

    // The rows of the treatments table
    private final ArrayList<String> treatments = new ArrayList<>();

    public TreatmentController(TreatmentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getAddProcedureBtn().setOnAction(e -> handleAddProcedure());

        // Defines what happens when the user enters a keyword inside our search Field
        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> handleSearch());

        // Defines what happens when user changes status or patient filter
        // automatically updates the displayed records visible to the user
        view.getStatusFilter().setOnAction(e -> handleSearch());
        view.getPatientFilter().setOnAction(e -> handleSearch());

        view.setOnEditAction(this::handleEditTreatment);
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
                TreatmentStatus treatmentStatus = treatmentStatusFromText(statusValue);

                // The constructor of the chosen class checks the values.
                // The cost is computed by the class (computeCost), not typed in
                Treatment treatment = createTreatment(dialog, 0, typeValue, treatmentName, date, description, notes);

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

    // Builds a Filling, Cleaning or Extraction using the details typed in the dialog
    // The ID is 0 for a new treatment, or the existing ID when a treatment is being edited
    private Treatment createTreatment(AddTreatmentDialog dialog, int treatmentID, String typeValue,
                                      String treatmentName, LocalDate date, String description, String notes) {

        if (typeValue.equals("Filling")) {
            return new Filling(treatmentID, treatmentName.trim(), date, description, notes,
                    RestorationClass.valueOf(dialog.getRestorationClassBox().getValue().replace(" ", "_")),
                    dialog.getWithBaseCheck().isSelected());

        } else if (typeValue.equals("Cleaning")) {
            return new Cleaning(treatmentID, treatmentName.trim(), date, description, notes,
                    CleaningType.valueOf(dialog.getCleaningTypeBox().getValue()),
                    dialog.getNicotineStainsCheck().isSelected());
        }

        int extraAnesthesia = Integer.parseInt(dialog.getExtraAnesthesiaField().getText().trim());

        return new Extraction(treatmentID, treatmentName.trim(), date, description, notes,
                ExtractionCategory.valueOf(dialog.getExtractionCategoryBox().getValue().replace(" ", "_")),
                extraAnesthesia,
                dialog.getSuturingCheck().isSelected());
    }

    // Changes the wording of the status dropdown into the status of the database
    private TreatmentStatus treatmentStatusFromText(String statusValue) {
        if (statusValue.equals("Completed")) {
            return TreatmentStatus.COMPLETED;
        } else if (statusValue.equals("Cancelled")) {
            return TreatmentStatus.CANCELLED;
        }
        return TreatmentStatus.PLANNED;
    }

    // Opens the Edit Treatment dialog for the selected row and saves the changes to MySQL
    // Only the details of the treatment can change. Its patient, dental record, tooth and type stay the same
    private void handleEditTreatment(String treatmentInfo) {
        int treatmentID;

        try {
            // The first piece of a table row is the treatment ID
            treatmentID = Integer.parseInt(treatmentInfo.split(" \\| ")[0].trim());

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid treatment ID.");
            return;
        }

        // Looks for the treatment and its dental record inside the repository
        DentalRecord foundRecord = null;
        Treatment foundTreatment = null;

        for (DentalRecord record : repository.getDentalRecords()) {
            for (Treatment treatment : record.getTreatments()) {
                if (treatment.getTreatmentID() == treatmentID) {
                    foundRecord = record;
                    foundTreatment = treatment;
                    break;
                }
            }

            if (foundTreatment != null) {
                break;
            }
        }

        if (foundTreatment == null) {
            showAlert(Alert.AlertType.WARNING, "The selected treatment could not be found.");
            return;
        }

        // Only a Filling, Cleaning or Extraction has details that can be edited
        // Each treatment tells its own type through getTypeName()
        String typeName = foundTreatment.getTypeName();

        if (!typeName.equals("Filling") && !typeName.equals("Cleaning") && !typeName.equals("Extraction")) {
            showAlert(Alert.AlertType.WARNING, "This type of treatment cannot be edited.");
            return;
        }

        // The tooth of the treatment is shown in the dialog but cannot be changed
        String toothNumbers;

        try {
            toothNumbers = toothChartDAO.getToothNumbersForTreatment(treatmentID);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to load the tooth of the treatment.");
            return;
        }

        // The lambda below needs variables that do not change
        DentalRecord selectedRecord = foundRecord;
        Treatment selected = foundTreatment;
        String toothText = toothNumbers;

        // The dialog starts with the treatment's current information
        AddTreatmentDialog dialog = new AddTreatmentDialog(selected);

        // The patient and the dental record are only displayed because the dialog locks them
        String patientName = selectedRecord.getPatient().getFirstName() + " " + selectedRecord.getPatient().getLastName();
        String patientValue = selectedRecord.getPatient().getPersonID() + " | " + patientName;
        String recordValue = selectedRecord.getRecordID() + " | " + patientName;

        dialog.getPatientBox().getItems().add(patientValue);
        dialog.getPatientBox().setValue(patientValue);

        dialog.getRecordBox().getItems().add(recordValue);
        dialog.getRecordBox().setValue(recordValue);

        if (!toothText.equals("—")) {
            dialog.getToothNumberField().setText(toothText);
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String treatmentName = dialog.getTreatmentNameField().getText();
            LocalDate date = dialog.getTreatmentDatePicker().getValue();
            String typeValue = dialog.getTreatmentTypeBox().getValue();
            String statusValue = dialog.getTreatmentStatusBox().getValue();
            String description = dialog.getTreatmentDescriptionField().getText();
            String notes = dialog.getNotesArea().getText();

            if (treatmentName == null || treatmentName.isBlank() || date == null || typeValue == null
                    || statusValue == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                TreatmentStatus newStatus = treatmentStatusFromText(statusValue);

                // Build the changed treatment first. The constructor of the chosen class checks the values
                // The cost is computed again by the class (computeCost), not typed in
                Treatment updated = createTreatment(dialog, selected.getTreatmentID(), typeValue,
                        treatmentName, date, description, notes);

                Tooth tooth = null;

                if (newStatus == TreatmentStatus.COMPLETED
                        && selected.getTreatmentStatus() != TreatmentStatus.COMPLETED) {

                    // A treatment that has just been completed is performed on its tooth
                    // (filling -> FILLED, extraction -> MISSING), the same as when it is added as Completed
                    if (!toothText.equals("—")) {
                        int toothNumber = Integer.parseInt(toothText.split(",")[0].trim());
                        tooth = repository.findTooth(selectedRecord.getPatient(), toothNumber);
                    }

                    updated.perform(tooth);

                } else {
                    updated.setTreatmentStatus(newStatus);
                }

                if (treatmentDAO.update(updated)) {

                    // The tooth condition is only saved if the treatment was performed on a tooth
                    if (tooth != null) {
                        toothDAO.updateCondition(tooth.getToothID(), tooth.getToothCondition(), tooth.getNotes());
                    }

                    // The repository reads the treatments again and refreshes the tables
                    repository.notifyDataChanged();

                    showAlert(Alert.AlertType.INFORMATION, "Treatment updated successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to update the treatment.");
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage());

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING,
                        "Please enter a valid number for the extra anesthesia count.");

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

        // Temporary arraylist of strings that will hold the treatment details that match the criteria (statusFilter, patientFilter, searchField)
        ArrayList<String> filteredTreatments = new ArrayList<>();

        for (String row : treatments) {
            boolean matchesSearch = row.toLowerCase().contains(keyword);

            // Splits the treatment information into separate pieces of information and
            // store them inside a String array
            String[] columns = row.split(" \\| ");

            boolean matchesPatient = selectedPatient == null || selectedPatient.equalsIgnoreCase("All patients")
                    || columns[1].equalsIgnoreCase(selectedPatient);

            boolean matchesStatus = selectedStatus == null || selectedStatus.equalsIgnoreCase("All statuses")
                    || columns[9].equalsIgnoreCase(selectedStatus);

            if (matchesSearch && matchesPatient && matchesStatus) {
                filteredTreatments.add(row);
            }
        }

        // Update the Treatments TableView to display only the treatment records that are stored in our filteredTreatments ArrayList
        view.getTreatmentsTable().getItems().setAll(filteredTreatments);
    }

    private void handleDeleteTreatment(String treatmentInfo) {
        try {
            int treatmentID = Integer.parseInt(treatmentInfo.split(" \\| ")[0].trim());

            // The repository deletes it from MySQL, reads the treatments again and refreshes the table
            repository.deleteTreatment(treatmentID);

            showAlert(Alert.AlertType.INFORMATION, "Treatment archived successfully!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid treatment ID.");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error: " + e.getMessage());
        }
    }
}