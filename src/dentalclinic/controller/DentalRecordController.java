
package dentalclinic.controller;

import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.enums.DiagnosisStatus;
import dentalclinic.model.enums.Severity;
import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.VisitType;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.DentalRecordsView;
import dentalclinic.view.dialog.AddDentalRecordDialog;
import dentalclinic.view.dialog.LogDiagnosisDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// Connects the Dental Records screen to the repository and handles dental records and tooth chart operations
public class DentalRecordController {

    private final DentalRecordsView view;
    private final ClinicRepository repository;

    // The patient currently shown in the tooth chart and that patient's teeth
    private Patient chartPatient = null;
    private final Map<Integer, Tooth> chartTeeth = new HashMap<>();

    // The rows displayed in the dental records table
    private final ArrayList<String> dentalRecords = new ArrayList<>();

    public DentalRecordController(DentalRecordsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Refreshes the screen whenever the repository data changes
        this.repository.addChangeListener(this::onModelChanged);

        // Handles searching, deleting, adding records, and logging findings
        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleSearch(newVal));
        view.setOnDeleteAction(this::handleDeleteRecord);
        view.getAddRecordBtn().setOnAction(e -> handleAddRecord());
        view.getLogFindingBtn().setOnAction(e -> handleLogFinding());
        view.getPatientFilter().setOnAction(e -> handlePatientFilter());

        // Clicking a record shows the tooth chart of that patient's teeth
        view.getRecordsTable().getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) handleRecordSelected(newVal);
                });

        // Clicking a tooth shows its diagnosis and procedures
        view.setOnToothSelected(this::showToothDetails);

        showDentalRecords();
    }

    // Refreshes the records table and the currently displayed tooth chart when repository data changes
    private void onModelChanged() {
        showDentalRecords();
        if (chartPatient != null) {
            loadChartFor(chartPatient);
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Builds the table rows using the dental records in the repository
    private void showDentalRecords() {
        dentalRecords.clear();
        refreshPatientFilter();

        for (DentalRecord record : repository.getDentalRecords()) {
            String patientName = record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
            String dentistName = record.getDentist().getFirstName() + " " + record.getDentist().getLastName();
            String bloodPressure = record.getBloodPressure() == null ? "Not recorded" : record.getBloodPressure();
            String notes = record.getClinicalNotes() == null ? "No notes" : record.getClinicalNotes();

            dentalRecords.add(record.getRecordID() + " | "
                    + patientName + " | "
                    + dentistName + " | "
                    + record.getVisitType() + " | "
                    + bloodPressure + " | "
                    + record.getRecordDate() + " | "
                    + repository.getRecordDiagnosisSummary(record.getRecordID()) + " | "
                    + notes);
        }

        handleSearch(view.getSearchField().getText());
    }

    // Opens the form for adding a new dental record
    private void handleAddRecord() {
        AddDentalRecordDialog dialog = new AddDentalRecordDialog();

        // Adds the available patients to the patient dropdown
        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getFirstName() + " " + patient.getLastName());
        }

        // Adds the available dentists to the dentist dropdown
        for (Dentist dentist : repository.getDentists()) {
            dialog.getDentistBox().getItems().add("Dr. " + dentist.getFirstName() + " " + dentist.getLastName());
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            // Gets the values entered in the form
            String patientName = dialog.getPatientBox().getValue();
            String dentistName = dialog.getDentistBox().getValue();
            String visitText = dialog.getVisitTypeBox().getValue();

            // Checks whether all required fields have been completed
            if (patientName == null || dentistName == null || visitText == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                // Finds the selected patient and dentist in the repository
                Patient patient = repository.findPatient(patientName);
                Dentist dentist = null;
                for (Dentist d : repository.getDentists()) {
                    if (dentistName.equals("Dr. " + d.getFirstName() + " " + d.getLastName())) {
                        dentist = d;
                        break;
                    }
                }

                // Converts the visit type selected in the form into its enum value
                VisitType visitType = switch (visitText) {
                    case "Consultation" -> VisitType.CONSULTATION;
                    case "Check-up" -> VisitType.CHECKUP;
                    case "Cleaning" -> VisitType.CLEANING;
                    case "Treatment" -> VisitType.TREATMENT;
                    case "Follow-Up" -> VisitType.FOLLOW_UP;
                    default -> throw new IllegalArgumentException("Invalid visit type.");
                };

                // The repository saves the new dental record and updates its in-memory data
                repository.createDentalRecord(
                        patient, dentist,
                        dialog.getBloodPressureField().getText(),
                        visitType,
                        dialog.getClinicalNotesArea().getText()
                );
                showAlert(Alert.AlertType.INFORMATION, "Dental record saved successfully!");

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error while saving dental record.");
            }
        });
    }

    // Saves a diagnosis for a tooth and updates the tooth's condition
    private void handleLogFinding() {
        if (repository.getDentalRecords().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Add a dental record first before logging a finding.");
            return;
        }

        LogDiagnosisDialog dialog = new LogDiagnosisDialog();

        // Adds the available dental records to the record dropdown
        for (DentalRecord record : repository.getDentalRecords()) {
            dialog.getRecordBox().getItems().add(recordLabel(record));
        }

        // Starts with the tooth currently selected in the chart
        dialog.getToothNumberField().setText(String.valueOf(view.getSelectedTooth()));

        // Selects a record belonging to the patient currently shown in the chart
        if (chartPatient != null) {
            for (DentalRecord record : repository.getDentalRecords()) {
                if (record.getPatient().getPersonID() == chartPatient.getPersonID()) {
                    dialog.getRecordBox().setValue(recordLabel(record));
                    break;
                }
            }
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            // Gets the values entered in the diagnosis form
            String recordText = dialog.getRecordBox().getValue();
            String toothText = dialog.getToothNumberField().getText();
            String toothCondition = dialog.getToothConditionBox().getValue();
            String toothNotes = dialog.getToothNotesField().getText();
            String diagnosisName = dialog.getConditionNameField().getText();
            LocalDate date = dialog.getDiagnosisDatePicker().getValue();
            String severityText = dialog.getSeverityBox().getValue();
            String statusText = dialog.getDiagnosisStatusBox().getValue();
            String diagnosisNotes = dialog.getDiagnosisNotesArea().getText();

            // Checks whether all required fields have been completed
            if (recordText == null || toothText == null || toothText.isBlank()
                    || toothCondition == null || diagnosisName == null || diagnosisName.isBlank()
                    || date == null || severityText == null || statusText == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                int toothNumber = Integer.parseInt(toothText.trim());
                int recordID = Integer.parseInt(recordText.split(" \\| ")[0].trim());

                // Converts the selected severity and status into their enum values
                Severity severity = Severity.valueOf(severityText.trim().toUpperCase());
                DiagnosisStatus status = statusText.equals("Resolved") ? DiagnosisStatus.RESOLVED : DiagnosisStatus.ACTIVE;

                // Converts the selected tooth condition into its enum value
                ToothCondition mappedCondition = switch (toothCondition) {
                    case "Healthy" -> ToothCondition.HEALTHY;
                    case "Decayed" -> ToothCondition.DECAYED;
                    case "Filled" -> ToothCondition.FILLED;
                    case "Missing" -> ToothCondition.MISSING;
                    default -> null;
                };

                // The repository saves the diagnosis and updates the tooth's condition and notes
                repository.logToothFinding(
                        recordID, toothNumber, diagnosisName, date,
                        severity, status, diagnosisNotes, mappedCondition, toothNotes
                );

                // Refreshes the tooth chart after the finding has been saved
                DentalRecord rec = repository.findRecordById(recordID);
                if (rec != null) {
                    chartPatient = rec.getPatient();
                    view.selectTooth(toothNumber);
                    loadChartFor(chartPatient);
                }
                showAlert(Alert.AlertType.INFORMATION, "Dental finding logged successfully!");

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Please enter a valid tooth number from 1 to 32.");
            } catch (IllegalArgumentException ex) {
                showAlert(Alert.AlertType.WARNING, ex.getMessage());
            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error while saving the finding: " + ex.getMessage());
            }
        });
    }

    // Text shown in the record dropdown: "ID | Patient name"
    private String recordLabel(DentalRecord record) {
        return record.getRecordID() + " | " + record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
    }

    // Shows only the rows that match the search text and selected patient
    private void handleSearch(String keyword) {
        String search = keyword == null ? "" : keyword.toLowerCase().trim();
        String selectedPatient = view.getPatientFilter().getValue();
        ArrayList<String> results = new ArrayList<>();

        for (String row : dentalRecords) {
            boolean matchesSearch = row.toLowerCase().contains(search);

            // The patient name is the second column of the row
            String[] columns = row.split(" \\| ");
            boolean matchesPatient = selectedPatient == null
                    || selectedPatient.equals("All patients")
                    || columns[1].equals(selectedPatient);

            if (matchesSearch && matchesPatient) {
                results.add(row);
            }
        }

        view.getRecordsTable().getItems().setAll(results);
        view.setRecordCount(results.size());
    }

    // ================= TOOTH CHART =================

    // Fills the patient dropdown with the patients in the repository
    private void refreshPatientFilter() {
        String previous = view.getPatientFilter().getValue();
        ArrayList<String> names = new ArrayList<>();
        names.add("All patients");

        for (Patient patient : repository.getPatients()) {
            names.add(patient.getFirstName() + " " + patient.getLastName());
        }

        // Temporarily disables the action so refilling the list does not trigger the filter
        view.getPatientFilter().setOnAction(null);
        view.getPatientFilter().getItems().setAll(names);

        // Keeps the previously selected patient if that patient is still in the list
        view.getPatientFilter().setValue(previous != null && names.contains(previous) ? previous : "All patients");
        view.getPatientFilter().setOnAction(e -> handlePatientFilter());
    }

    // Filters the records and updates the tooth chart based on the selected patient
    private void handlePatientFilter() {
        handleSearch(view.getSearchField().getText());
        Patient patient = repository.findPatient(view.getPatientFilter().getValue());

        if (patient == null) {
            chartPatient = null;
            chartTeeth.clear();
            view.clearChart();
        } else {
            loadChartFor(patient);
        }
    }

    // A clicked row starts with the record ID
    private void handleRecordSelected(String row) {
        try {
            int recordID = Integer.parseInt(row.split(" \\| ")[0].trim());
            DentalRecord record = repository.findRecordById(recordID);
            if (record != null) {
                loadChartFor(record.getPatient());
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    // Loads the patient's teeth and displays their conditions in the tooth chart
    private void loadChartFor(Patient patient) {
        try {
            chartPatient = patient;
            chartTeeth.clear();
            Map<Integer, ToothCondition> conditions = new HashMap<>();

            // Gets the patient's teeth from the repository
            for (Tooth tooth : repository.getPatientTeeth(patient.getPersonID())) {
                chartTeeth.put(tooth.getToothNumber(), tooth);
                conditions.put(tooth.getToothNumber(), tooth.getToothCondition());
            }

            view.showChart(patient.getFirstName() + " " + patient.getLastName(), conditions);
            showToothDetails(view.getSelectedTooth());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to load the tooth chart: " + e.getMessage());
        }
    }

    // Shows the latest diagnosis and procedures of the selected tooth
    private void showToothDetails(int toothNumber) {
        Tooth tooth = chartTeeth.get(toothNumber);

        if (chartPatient == null) {
            view.showToothDetails("No recorded diagnosis", "No date",
                    "Select a patient to see tooth details.", new ArrayList<>());
            return;
        }

        if (tooth == null) {
            view.showToothDetails("No recorded diagnosis", "No date",
                    "No findings logged for tooth " + toothNumber + ".", new ArrayList<>());
            return;
        }

        try {
            // Gets the diagnosis and treatment history of the selected tooth
            ArrayList<String[]> diagnoses = repository.getToothDiagnosesHistory(tooth.getToothID());
            ArrayList<String[]> treatments = repository.getToothTreatmentsHistory(tooth.getToothID());

            String toothNotes = tooth.getNotes() != null ? tooth.getNotes().trim() : "";

            // Example: DECAYED becomes Decayed
            String condition = tooth.getToothCondition().name();
            condition = condition.charAt(0) + condition.substring(1).toLowerCase();

            String headline;
            String date;
            String notes = "Condition: " + condition;

            if (diagnoses.isEmpty()) {
                headline = "No recorded diagnosis";
                date = "No date";
                if (!toothNotes.isEmpty()) notes += ". " + toothNotes;
            } else {
                // Each diagnosis contains its name, date, severity, status, and notes
                String[] latest = diagnoses.get(0);
                headline = latest[0] + " (" + latest[2] + ", " + latest[3] + ")";
                date = latest[1];

                String diagnosisNotes = latest[4] != null ? latest[4].trim() : "";
                if (!diagnosisNotes.isEmpty()) notes += ". " + diagnosisNotes;
                else if (!toothNotes.isEmpty()) notes += ". " + toothNotes;

                if (diagnoses.size() > 1) notes += "\n+ " + (diagnoses.size() - 1) + " earlier finding(s)";
            }

            ArrayList<String> procedures = new ArrayList<>();

            // Each treatment contains its name, date, status, and notes
            for (String[] treatment : treatments) {
                String line = treatment[0] + " (" + treatment[1] + ", " + treatment[2] + ")";
                if (treatment[3] != null && !treatment[3].isBlank()) line += ": " + treatment[3];
                procedures.add(line);
            }

            view.showToothDetails(headline, date, notes, procedures);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to load details for tooth " + toothNumber + ".");
        }
    }

    // Deletes the selected dental record
    private void handleDeleteRecord(String recordInfo) {
        if (recordInfo == null || recordInfo.isEmpty()) return;

        try {
            // Gets the record ID from the selected table row
            int recordID = Integer.parseInt(recordInfo.split(" \\| ")[0].trim());

            // The repository handles the deletion and updates its in-memory data
            repository.deleteDentalRecord(recordID);
            showAlert(Alert.AlertType.INFORMATION, "Dental record deleted successfully!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid dental record ID.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error while deleting dental record.");
        }
    }
}
