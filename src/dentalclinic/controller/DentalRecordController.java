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
import java.util.List;
import java.util.Map;

public class DentalRecordController {

    private final DentalRecordsView view;

    private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();

    // Patients, dentists and dental records all come from the shared repository
    private final ClinicRepository repository;
    private final DentalDiagnosisDAO diagnosisDAO = new DentalDiagnosisDAO();
    private final ToothDAO toothDAO = new ToothDAO();
    private final ToothChartDAO toothChartDAO = new ToothChartDAO();

    // The patient whose teeth are shown in the chart, and those teeth by tooth number
    private Patient chartPatient = null;
    private final Map<Integer, Tooth> chartTeeth = new HashMap<>();

    private final ArrayList<String> dentalRecords = new ArrayList<>();

    public DentalRecordController(DentalRecordsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> handleSearch(newValue)
        );

        view.setOnDeleteAction(this::handleDeleteRecord);

        view.getAddRecordBtn().setOnAction(e -> handleAddRecord());

        view.getLogFindingBtn().setOnAction(e -> handleLogFinding());

        // Choosing a patient in the filter shows only that patient's records and teeth
        view.getPatientFilter().setOnAction(e -> handlePatientFilter());

        // Clicking a record row shows that patient's tooth chart
        view.getRecordsTable().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        handleRecordSelected(newValue);
                    }
                }
        );

        // Clicking a tooth shows that tooth's diagnosis and procedures
        view.setOnToothSelected(toothNumber -> showToothDetails(toothNumber));

        showDentalRecords();
    }

    // Builds the table rows from the dental records in the repository
    private void showDentalRecords() {
        dentalRecords.clear();

        refreshPatientFilter();

        for (DentalRecord record : repository.getDentalRecords()) {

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
                            + diagnosisSummary(record.getRecordID()) + " | "
                            + (record.getClinicalNotes() == null
                            ? "No notes" : record.getClinicalNotes());

            dentalRecords.add(row);
        }

        handleSearch(view.getSearchField().getText());
    }

    private void handleAddRecord() {
        AddDentalRecordDialog dialog = new AddDentalRecordDialog();

        // Populate patient dropdown
        for (Patient patient : repository.getPatients()) {
            String patientName = patient.getFirstName() + " "
                    + patient.getLastName();

            dialog.getPatientBox().getItems().add(patientName);
        }

        // Populate dentist dropdown
        for (Dentist dentist : repository.getDentists()) {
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
                for (Patient p : repository.getPatients()) {
                    String name = p.getFirstName() + " " + p.getLastName();

                    if (name.equals(selectedPatient)) {
                        patient = p;
                        break;
                    }
                }

                // Find selected dentist
                for (Dentist d : repository.getDentists()) {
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
                    // The record date is set by the database, so read the records again
                    repository.loadDentalRecords(dentalRecordDAO.getAllDentalRecords());
                    showDentalRecords();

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

    // Shows the record's latest saved diagnosis, or "Pending diagnosis" if it has none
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

    // Saves a finding to the database: a diagnosis on the chosen record, linked to the tooth,
    // and the tooth's condition is updated so the chart changes color
    private void handleLogFinding() {
        if (repository.getDentalRecords().isEmpty()) {
            new Alert(Alert.AlertType.WARNING,
                    "Add a dental record first before logging a finding.").showAndWait();
            return;
        }

        LogDiagnosisDialog dialog = new LogDiagnosisDialog();

        // Real dental records from the database, shown as "ID | Patient name"
        for (DentalRecord record : repository.getDentalRecords()) {
            dialog.getRecordBox().getItems().add(record.getRecordID() + " | "
                    + record.getPatient().getFirstName() + " "
                    + record.getPatient().getLastName());
        }

        // Start from the tooth selected in the chart and the chart patient's record
        dialog.getToothNumberField().setText(String.valueOf(view.getSelectedTooth()));

        if (chartPatient != null) {
            for (DentalRecord record : repository.getDentalRecords()) {
                if (record.getPatient().getPersonID() == chartPatient.getPersonID()) {
                    dialog.getRecordBox().setValue(record.getRecordID() + " | "
                            + record.getPatient().getFirstName() + " "
                            + record.getPatient().getLastName());
                    break;
                }
            }
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String recordItem = dialog.getRecordBox().getValue();
            String toothText = dialog.getToothNumberField().getText();
            String toothCondition = dialog.getToothConditionBox().getValue();
            String toothNotes = dialog.getToothNotesField().getText();
            String diagnosisName = dialog.getConditionNameField().getText();
            LocalDate date = dialog.getDiagnosisDatePicker().getValue();
            String severityText = dialog.getSeverityBox().getValue();
            String statusText = dialog.getDiagnosisStatusBox().getValue();
            String diagnosisNotes = dialog.getDiagnosisNotesArea().getText();

            if (recordItem == null || toothText == null || toothText.isBlank()
                    || toothCondition == null || diagnosisName == null
                    || diagnosisName.isBlank() || date == null
                    || severityText == null || statusText == null) {
                new Alert(Alert.AlertType.WARNING,
                        "Please complete all required fields.").showAndWait();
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

                int recordID = Integer.parseInt(recordItem.split(" \\| ")[0].trim());

                DentalRecord selectedRecord = null;
                for (DentalRecord record : repository.getDentalRecords()) {
                    if (record.getRecordID() == recordID) {
                        selectedRecord = record;
                        break;
                    }
                }
                if (selectedRecord == null) {
                    throw new IllegalArgumentException("The dental record could not be found.");
                }

                Patient patient = selectedRecord.getPatient();

                // Find this patient's tooth with that number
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

                // Map the dialog's wording to the values the database accepts
                String severity = switch (severityText) {
                    case "Mild" -> "MILD";
                    case "Moderate" -> "MODERATE";
                    default -> "SEVERE";
                };

                // The database only has Active and Resolved, so Monitoring is saved as Active
                String diagnosisStatus = statusText.equals("Resolved") ? "RESOLVED" : "ACTIVE";

                // null = leave the tooth's condition as it is (used for Impacted)
                String newCondition = switch (toothCondition) {
                    case "Healthy" -> "HEALTHY";
                    case "Carious" -> "DECAYED";
                    case "Filled", "Crowned", "Root Canal Treated" -> "FILLED";
                    case "Missing" -> "MISSING";
                    default -> null;
                };

                String notesToSave = (toothNotes == null || toothNotes.isBlank())
                        ? tooth.getNotes() : toothNotes.trim();

                int diagnosisID = toothChartDAO.logFinding(
                        recordID, tooth.getToothID(), diagnosisName.trim(), date,
                        severity, diagnosisStatus, diagnosisNotes, newCondition, notesToSave);

                if (diagnosisID > 0) {
                    // Redraw the table, then show the updated tooth in the chart
                    showDentalRecords();
                    view.selectTooth(toothNumber);
                    loadChartFor(patient);

                    new Alert(Alert.AlertType.INFORMATION,
                            "Dental finding logged successfully!").showAndWait();
                } else {
                    new Alert(Alert.AlertType.ERROR,
                            "Unable to save the finding.").showAndWait();
                }

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.WARNING,
                        "Please enter a valid tooth number from 1 to 32.").showAndWait();

            } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.WARNING, ex.getMessage()).showAndWait();

            } catch (SQLException ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR,
                        "Database error while saving the finding: " + ex.getMessage()).showAndWait();
            }
        });
    }

    private void handleSearch(String keyword) {
        String search = keyword.toLowerCase().trim();

        ArrayList<String> results = new ArrayList<>();

        String selectedPatient = view.getPatientFilter().getValue();

        for (String record : dentalRecords) {
            boolean matchesSearch = record.toLowerCase().contains(search);

            String[] details = record.split(" \\| ");

            boolean matchesPatient =
                    selectedPatient == null
                            || selectedPatient.equals("All patients")
                            || (details.length > 1 && details[1].equals(selectedPatient));

            if (matchesSearch && matchesPatient) {
                results.add(record);
            }
        }

        view.getRecordsTable().getItems().setAll(results);
        view.setRecordCount(dentalRecords.size());
    }

    // ================= TOOTH CHART =================

    // Fills the patient dropdown with the patients from the database
    private void refreshPatientFilter() {
        String previous = view.getPatientFilter().getValue();

        ArrayList<String> names = new ArrayList<>();
        names.add("All patients");

        for (Patient patient : repository.getPatients()) {
            names.add(patient.getFirstName() + " " + patient.getLastName());
        }

        view.getPatientFilter().setOnAction(null);
        view.getPatientFilter().getItems().setAll(names);
        view.getPatientFilter().setValue(
                previous != null && names.contains(previous) ? previous : "All patients");
        view.getPatientFilter().setOnAction(e -> handlePatientFilter());
    }

    private void handlePatientFilter() {
        handleSearch(view.getSearchField().getText());

        String selected = view.getPatientFilter().getValue();
        Patient patient = findPatientByName(selected);

        if (patient == null) {
            chartPatient = null;
            chartTeeth.clear();
            view.clearChart();
        } else {
            loadChartFor(patient);
        }
    }

    // A clicked table row starts with "recordID | patient name | ..."
    private void handleRecordSelected(String row) {
        String[] details = row.split(" \\| ");
        Patient patient = null;

        try {
            int recordID = Integer.parseInt(details[0].trim());

            for (DentalRecord record : repository.getDentalRecords()) {
                if (record.getRecordID() == recordID) {
                    patient = record.getPatient();
                    break;
                }
            }
        } catch (NumberFormatException e) {
            if (details.length > 1) {
                patient = findPatientByName(details[1]);
            }
        }

        if (patient != null) {
            loadChartFor(patient);
        }
    }

    private Patient findPatientByName(String name) {
        if (name == null) {
            return null;
        }

        for (Patient patient : repository.getPatients()) {
            if ((patient.getFirstName() + " " + patient.getLastName()).equals(name)) {
                return patient;
            }
        }
        return null;
    }

    // Loads the patient's 32 teeth from the database and colors the chart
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

            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to load the tooth chart: " + e.getMessage()
            ).showAndWait();
        }
    }

    // Shows the selected tooth's latest diagnosis and its procedures in the inspector
    private void showToothDetails(int toothNumber) {
        Tooth tooth = chartTeeth.get(toothNumber);

        if (chartPatient == null || tooth == null) {
            view.showToothDetails("No recorded diagnosis", "No date",
                    chartPatient == null
                            ? "Select a patient to see tooth details."
                            : "No findings logged for tooth " + toothNumber + ".",
                    new ArrayList<>());
            return;
        }

        try {
            ArrayList<String[]> diagnoses = toothChartDAO.getDiagnosesForTooth(tooth.getToothID());
            ArrayList<String[]> treatments = toothChartDAO.getTreatmentsForTooth(tooth.getToothID());

            String toothNotes = tooth.getNotes() == null ? "" : tooth.getNotes().trim();
            String conditionText = tooth.getToothCondition().name().charAt(0)
                    + tooth.getToothCondition().name().substring(1).toLowerCase();

            String headline;
            String date;
            String notes;

            if (diagnoses.isEmpty()) {
                headline = "No recorded diagnosis";
                date = "No date";
                notes = "Condition: " + conditionText
                        + (toothNotes.isEmpty() ? "" : ". " + toothNotes);
            } else {
                String[] latest = diagnoses.get(0);

                headline = latest[0] + " (" + latest[2] + ", " + latest[3] + ")";
                date = latest[1];

                notes = "Condition: " + conditionText;

                String diagnosisNotes = latest[4] == null ? "" : latest[4].trim();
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

            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to load details for tooth " + toothNumber + "."
            ).showAndWait();
        }
    }


    private void handleDeleteRecord(String recordInfo) {

        if (recordInfo == null || recordInfo.isEmpty()) {
            return;
        }

        try {
            // Extract the record ID from the beginning of the row
            String[] parts = recordInfo.split("\\s*\\|\\s*", 2);
            int recordID = Integer.parseInt(parts[0]);

            DentalRecord record = repository.findRecordById(recordID);

            if (record == null) {
                new Alert(
                        Alert.AlertType.WARNING,
                        "Dental record could not be found."
                ).showAndWait();
                return;
            }

            // A record that already has an invoice cannot be deleted
            if (repository.countLinks(record) > 0) {
                new Alert(
                        Alert.AlertType.WARNING,
                        "This dental record cannot be deleted because it already has an invoice."
                ).showAndWait();
                return;
            }

            // Delete the record from the database, then from the repository
            boolean deleted = dentalRecordDAO.delete(recordID);

            if (deleted) {
                repository.removeDentalRecord(record);
                showDentalRecords();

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

        } catch (IllegalStateException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }
}