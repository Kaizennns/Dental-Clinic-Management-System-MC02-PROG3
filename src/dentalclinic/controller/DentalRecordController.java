package dentalclinic.controller;

import dentalclinic.database.DentalDiagnosisDAO;
import dentalclinic.database.DentalRecordDAO;
import dentalclinic.database.ToothChartDAO;
import dentalclinic.database.ToothDAO;

import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.clinical.Tooth;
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

public class DentalRecordController {

    private final DentalRecordsView view;
    private final ClinicRepository repository;

    private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();
    private final DentalDiagnosisDAO diagnosisDAO = new DentalDiagnosisDAO();
    private final ToothDAO toothDAO = new ToothDAO();
    private final ToothChartDAO toothChartDAO = new ToothChartDAO();

    // The patient shown in the tooth chart and that patient's teeth
    private Patient chartPatient = null;
    private final Map<Integer, Tooth> chartTeeth = new HashMap<>();

    // The rows of the records table
    private final ArrayList<String> dentalRecords = new ArrayList<>();

    public DentalRecordController(DentalRecordsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> handleSearch(newValue));

        view.setOnDeleteAction(this::handleDeleteRecord);
        view.getAddRecordBtn().setOnAction(e -> handleAddRecord());
        view.getLogFindingBtn().setOnAction(e -> handleLogFinding());
        view.getPatientFilter().setOnAction(e -> handlePatientFilter());

        // Clicking a row shows that patient's teeth
        view.getRecordsTable().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        handleRecordSelected(newValue);
                    }
                });

        // Clicking a tooth shows its diagnosis and procedures
        view.setOnToothSelected(toothNumber -> showToothDetails(toothNumber));

        showDentalRecords();
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Builds the table rows from the records in the repository
    private void showDentalRecords() {
        dentalRecords.clear();
        refreshPatientFilter();

        for (DentalRecord record : repository.getDentalRecords()) {
            String patientName = record.getPatient().getFirstName() + " "
                    + record.getPatient().getLastName();
            String dentistName = record.getDentist().getFirstName() + " "
                    + record.getDentist().getLastName();

            String bloodPressure = record.getBloodPressure();
            if (bloodPressure == null) {
                bloodPressure = "Not recorded";
            }

            String notes = record.getClinicalNotes();
            if (notes == null) {
                notes = "No notes";
            }

            String row = record.getRecordID() + " | "
                    + patientName + " | "
                    + dentistName + " | "
                    + record.getVisitType() + " | "
                    + bloodPressure + " | "
                    + record.getRecordDate() + " | "
                    + diagnosisSummary(record.getRecordID()) + " | "
                    + notes;

            dentalRecords.add(row);
        }

        handleSearch(view.getSearchField().getText());
    }

    private void handleAddRecord() {
        AddDentalRecordDialog dialog = new AddDentalRecordDialog();

        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(
                    patient.getFirstName() + " " + patient.getLastName());
        }

        for (Dentist dentist : repository.getDentists()) {
            dialog.getDentistBox().getItems().add(
                    "Dr. " + dentist.getFirstName() + " " + dentist.getLastName());
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String patientName = dialog.getPatientBox().getValue();
            String dentistName = dialog.getDentistBox().getValue();
            String visitText = dialog.getVisitTypeBox().getValue();

            if (patientName == null || dentistName == null || visitText == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                Patient patient = findPatientByName(patientName);

                Dentist dentist = null;
                for (Dentist d : repository.getDentists()) {
                    if (dentistName.equals("Dr. " + d.getFirstName() + " " + d.getLastName())) {
                        dentist = d;
                        break;
                    }
                }

                if (patient == null || dentist == null) {
                    throw new IllegalArgumentException(
                            "Selected patient or dentist could not be found.");
                }

                VisitType visitType;

                if (visitText.equals("Consultation")) {
                    visitType = VisitType.CONSULTATION;
                } else if (visitText.equals("Check-up")) {
                    visitType = VisitType.CHECKUP;
                } else if (visitText.equals("Cleaning")) {
                    visitType = VisitType.CLEANING;
                } else if (visitText.equals("Treatment")) {
                    visitType = VisitType.TREATMENT;
                } else if (visitText.equals("Follow-Up")) {
                    visitType = VisitType.FOLLOW_UP;
                } else {
                    throw new IllegalArgumentException("Invalid visit type.");
                }

                DentalRecord record = new DentalRecord(
                        1,
                        patient,
                        dentist,
                        dialog.getBloodPressureField().getText(),
                        visitType,
                        dialog.getClinicalNotesArea().getText());

                int generatedID = dentalRecordDAO.insert(record);

                if (generatedID > 0) {
                    // The database sets the record date, so load the records again
                    repository.loadDentalRecords(dentalRecordDAO.getAllDentalRecords());
                    showDentalRecords();
                    showAlert(Alert.AlertType.INFORMATION, "Dental record saved successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to save dental record.");
                }

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error while saving dental record.");

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());
            }
        });
    }

    // Latest diagnosis of a record, or "Pending diagnosis" if it has none
    private String diagnosisSummary(int recordID) {
        try {
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);

            if (list.isEmpty()) {
                return "Pending diagnosis";
            }

            DentalDiagnosis latest = list.get(0);

            String text = latest.getConditionName().replace("|", "/")
                    + " (" + latest.getSeverity() + ", " + latest.getDiagnosisStatus() + ")";

            if (list.size() > 1) {
                text += " +" + (list.size() - 1) + " more";
            }
            return text;

        } catch (SQLException | IllegalArgumentException | NullPointerException e) {
            return "Pending diagnosis";
        }
    }

    // Saves a diagnosis for a tooth and updates the tooth's condition
    private void handleLogFinding() {
        if (repository.getDentalRecords().isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Add a dental record first before logging a finding.");
            return;
        }

        LogDiagnosisDialog dialog = new LogDiagnosisDialog();

        // Records are shown as "ID | Patient name"
        for (DentalRecord record : repository.getDentalRecords()) {
            dialog.getRecordBox().getItems().add(recordLabel(record));
        }

        // Start with the tooth that is selected in the chart
        dialog.getToothNumberField().setText(String.valueOf(view.getSelectedTooth()));

        // And the record of the patient shown in the chart
        if (chartPatient != null) {
            for (DentalRecord record : repository.getDentalRecords()) {
                if (record.getPatient().getPersonID() == chartPatient.getPersonID()) {
                    dialog.getRecordBox().setValue(recordLabel(record));
                    break;
                }
            }
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String recordText = dialog.getRecordBox().getValue();
            String toothText = dialog.getToothNumberField().getText();
            String toothCondition = dialog.getToothConditionBox().getValue();
            String toothNotes = dialog.getToothNotesField().getText();
            String diagnosisName = dialog.getConditionNameField().getText();
            LocalDate date = dialog.getDiagnosisDatePicker().getValue();
            String severityText = dialog.getSeverityBox().getValue();
            String statusText = dialog.getDiagnosisStatusBox().getValue();
            String diagnosisNotes = dialog.getDiagnosisNotesArea().getText();

            if (recordText == null || toothText == null || toothText.isBlank()
                    || toothCondition == null || diagnosisName == null
                    || diagnosisName.isBlank() || date == null
                    || severityText == null || statusText == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                int toothNumber = Integer.parseInt(toothText.trim());

                if (toothNumber < 1 || toothNumber > 32) {
                    throw new IllegalArgumentException(
                            "Please enter a valid tooth number from 1 to 32.");
                }
                if (date.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "Diagnosis date cannot be in the future.");
                }

                int recordID = Integer.parseInt(recordText.split(" \\| ")[0].trim());
                DentalRecord selectedRecord = repository.findRecordById(recordID);

                if (selectedRecord == null) {
                    throw new IllegalArgumentException("The dental record could not be found.");
                }

                Patient patient = selectedRecord.getPatient();

                // Find the patient's tooth with that number
                Tooth tooth = null;
                for (Tooth t : toothDAO.getTeethByPatientId(patient.getPersonID())) {
                    if (t.getToothNumber() == toothNumber) {
                        tooth = t;
                        break;
                    }
                }
                if (tooth == null) {
                    throw new IllegalArgumentException(
                            "Tooth " + toothNumber + " was not found for this patient.");
                }

                // Change the dialog wording into the values the database uses
                String severity;

                if (severityText.equals("Mild")) {
                    severity = "MILD";
                } else if (severityText.equals("Moderate")) {
                    severity = "MODERATE";
                } else {
                    severity = "SEVERE";
                }

                // The database only has Active and Resolved, so Monitoring becomes Active
                String diagnosisStatus = "ACTIVE";
                if (statusText.equals("Resolved")) {
                    diagnosisStatus = "RESOLVED";
                }

                // null means the tooth's condition stays as it is (Impacted)
                String newCondition = null;

                if (toothCondition.equals("Healthy")) {
                    newCondition = "HEALTHY";
                } else if (toothCondition.equals("Carious")) {
                    newCondition = "DECAYED";
                } else if (toothCondition.equals("Filled")
                        || toothCondition.equals("Crowned")
                        || toothCondition.equals("Root Canal Treated")) {
                    newCondition = "FILLED";
                } else if (toothCondition.equals("Missing")) {
                    newCondition = "MISSING";
                }

                String notesToSave = tooth.getNotes();
                if (toothNotes != null && !toothNotes.isBlank()) {
                    notesToSave = toothNotes.trim();
                }

                int diagnosisID = toothChartDAO.logFinding(
                        recordID, tooth.getToothID(), diagnosisName.trim(), date,
                        severity, diagnosisStatus, diagnosisNotes, newCondition, notesToSave);

                if (diagnosisID > 0) {
                    showDentalRecords();
                    view.selectTooth(toothNumber);
                    loadChartFor(patient);
                    showAlert(Alert.AlertType.INFORMATION, "Dental finding logged successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Unable to save the finding.");
                }

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING,
                        "Please enter a valid tooth number from 1 to 32.");

            } catch (IllegalArgumentException ex) {
                showAlert(Alert.AlertType.WARNING, ex.getMessage());

            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR,
                        "Database error while saving the finding: " + ex.getMessage());
            }
        });
    }

    // Text shown in the record dropdown: "ID | Patient name"
    private String recordLabel(DentalRecord record) {
        return record.getRecordID() + " | "
                + record.getPatient().getFirstName() + " "
                + record.getPatient().getLastName();
    }

    // Shows only the rows that match the search text and the patient filter
    private void handleSearch(String keyword) {
        String search = keyword.toLowerCase().trim();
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

        // Turn the action off so refilling the list does not trigger the filter
        view.getPatientFilter().setOnAction(null);
        view.getPatientFilter().getItems().setAll(names);

        if (previous != null && names.contains(previous)) {
            view.getPatientFilter().setValue(previous);
        } else {
            view.getPatientFilter().setValue("All patients");
        }

        view.getPatientFilter().setOnAction(e -> handlePatientFilter());
    }

    private void handlePatientFilter() {
        handleSearch(view.getSearchField().getText());

        Patient patient = findPatientByName(view.getPatientFilter().getValue());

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

    private Patient findPatientByName(String name) {
        for (Patient patient : repository.getPatients()) {
            if ((patient.getFirstName() + " " + patient.getLastName()).equals(name)) {
                return patient;
            }
        }
        return null;
    }

    // Loads the patient's 32 teeth and colors the chart
    private void loadChartFor(Patient patient) {
        try {
            chartPatient = patient;
            chartTeeth.clear();

            Map<Integer, ToothCondition> conditions = new HashMap<>();

            for (Tooth tooth : toothDAO.getTeethByPatientId(patient.getPersonID())) {
                chartTeeth.put(tooth.getToothNumber(), tooth);
                conditions.put(tooth.getToothNumber(), tooth.getToothCondition());
            }

            view.showChart(patient.getFirstName() + " " + patient.getLastName(), conditions);
            showToothDetails(view.getSelectedTooth());

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to load the tooth chart: " + e.getMessage());
        }
    }

    // Shows the latest diagnosis and the procedures of the selected tooth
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
            ArrayList<String[]> diagnoses = toothChartDAO.getDiagnosesForTooth(tooth.getToothID());
            ArrayList<String[]> treatments = toothChartDAO.getTreatmentsForTooth(tooth.getToothID());

            String toothNotes = "";
            if (tooth.getNotes() != null) {
                toothNotes = tooth.getNotes().trim();
            }

            // Example: DECAYED becomes Decayed
            String condition = tooth.getToothCondition().name();
            condition = condition.charAt(0) + condition.substring(1).toLowerCase();

            String headline;
            String date;
            String notes = "Condition: " + condition;

            if (diagnoses.isEmpty()) {
                headline = "No recorded diagnosis";
                date = "No date";

                if (!toothNotes.isEmpty()) {
                    notes += ". " + toothNotes;
                }
            } else {
                // Each diagnosis is: name, date, severity, status, notes
                String[] latest = diagnoses.get(0);

                headline = latest[0] + " (" + latest[2] + ", " + latest[3] + ")";
                date = latest[1];

                String diagnosisNotes = "";
                if (latest[4] != null) {
                    diagnosisNotes = latest[4].trim();
                }

                if (!diagnosisNotes.isEmpty()) {
                    notes += ". " + diagnosisNotes;
                } else if (!toothNotes.isEmpty()) {
                    notes += ". " + toothNotes;
                }

                if (diagnoses.size() > 1) {
                    notes += "\n+ " + (diagnoses.size() - 1) + " earlier finding(s)";
                }
            }

            ArrayList<String> procedures = new ArrayList<>();

            // Each treatment is: name, date, status, notes
            for (String[] treatment : treatments) {
                String line = treatment[0] + " (" + treatment[1] + ", " + treatment[2] + ")";

                if (treatment[3] != null && !treatment[3].isBlank()) {
                    line += ": " + treatment[3];
                }
                procedures.add(line);
            }

            view.showToothDetails(headline, date, notes, procedures);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    "Unable to load details for tooth " + toothNumber + ".");
        }
    }

    private void handleDeleteRecord(String recordInfo) {
        if (recordInfo == null || recordInfo.isEmpty()) {
            return;
        }

        try {
            int recordID = Integer.parseInt(recordInfo.split(" \\| ")[0].trim());
            DentalRecord record = repository.findRecordById(recordID);

            if (record == null) {
                showAlert(Alert.AlertType.WARNING, "Dental record could not be found.");
                return;
            }

            // A record that already has an invoice cannot be deleted
            if (repository.countLinks(record) > 0) {
                showAlert(Alert.AlertType.WARNING,
                        "This dental record cannot be deleted because it already has an invoice.");
                return;
            }

            // Delete in MySQL first, then in the repository
            if (dentalRecordDAO.delete(recordID)) {
                repository.removeDentalRecord(record);
                showDentalRecords();
                showAlert(Alert.AlertType.INFORMATION, "Dental record deleted successfully!");
            } else {
                showAlert(Alert.AlertType.WARNING,
                        "Dental record could not be found or deleted.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid dental record ID.");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error while deleting dental record.");

        } catch (IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        }
    }
}