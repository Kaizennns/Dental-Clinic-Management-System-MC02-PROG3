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
import dentalclinic.model.enums.DiagnosisStatus;
import dentalclinic.model.enums.Severity;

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

    // Initializes the controller and connects the view's actions to their corresponding methods
    public DentalRecordController(DentalRecordsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Runs the search whenever the user types in the search field
        view.getSearchField().textProperty().addListener((observable, oldValue, newValue) -> handleSearch(newValue));

        // Connects the buttons and actions in the view to their corresponding controller methods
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

        // Registers this controller to refresh the dental records whenever the repository data changes
        repository.addChangeListener(this::showDentalRecords);

        // Initially loads the dental records into the table
        showDentalRecords();
    }

    // Displays an alert message to the user
    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Builds the table rows from the records in the repository
    private void showDentalRecords() {
        dentalRecords.clear();
        refreshPatientFilter();

        // Loops through all dental records and creates a formatted row for each record
        for (DentalRecord record : repository.getDentalRecords()) {
            String patientName = record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
            String dentistName = record.getDentist().getFirstName() + " " + record.getDentist().getLastName();

            // Displays a default message if the blood pressure has not been recorded
            String bloodPressure = record.getBloodPressure();

            if (bloodPressure == null) {
                bloodPressure = "Not recorded";
            }

            // Displays a default message if the clinical notes are empty
            String notes = record.getClinicalNotes();

            if (notes == null) {
                notes = "No notes";
            }

            // Combines the record information into one String separated by |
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

        // Applies the current search keyword and patient filter to the records table
        handleSearch(view.getSearchField().getText());
    }

    // Handles the process of adding a new dental record
    // This is what runs when the user clicks the Add Record button
    private void handleAddRecord() {
        AddDentalRecordDialog dialog = new AddDentalRecordDialog();

        // Populates the patient dropdown with the patients from the repository
        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getFirstName() + " " + patient.getLastName());
        }

        // Populates the dentist dropdown with the dentists from the repository
        for (Dentist dentist : repository.getDentists()) {
            dialog.getDentistBox().getItems().add("Dr. " + dentist.getFirstName() + " " + dentist.getLastName());
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            // Retrieves the information entered by the user
            String patientName = dialog.getPatientBox().getValue();
            String dentistName = dialog.getDentistBox().getValue();
            String visitText = dialog.getVisitTypeBox().getValue();

            // Checks if all required dropdown fields have been selected
            if (patientName == null || dentistName == null || visitText == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                // Retrieves the actual Patient object using the selected patient's name
                Patient patient = findPatientByName(patientName);

                // Retrieves the actual Dentist object using the selected dentist's name
                Dentist dentist = null;
                for (Dentist d : repository.getDentists()) {
                    if (dentistName.equals("Dr. " + d.getFirstName() + " " + d.getLastName())) {
                        dentist = d;
                        break;
                    }
                }

                // Checks if the selected patient and dentist exist in the repository
                if (patient == null || dentist == null) {
                    throw new IllegalArgumentException(
                            "Selected patient or dentist could not be found.");
                }

                // Converts the visit type selected in the dialog into its corresponding enum value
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

                // Sends the dental record information to the repository to be saved
                repository.createDentalRecord(patient, dentist, dialog.getBloodPressureField().getText(), visitType, dialog.getClinicalNotesArea().getText());

                showAlert(Alert.AlertType.INFORMATION, "Dental record saved successfully!");

            } catch (SQLException e) {
                // If an error occurs while saving the dental record to the database, show an alert error
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error while saving dental record.");

            } catch (IllegalArgumentException e) {
                // If the selected information is invalid, show an alert warning
                showAlert(Alert.AlertType.WARNING, e.getMessage());
            }
        });
    }

    // Retrieves the latest diagnosis of a record, or "Pending diagnosis" if it has none
    private String diagnosisSummary(int recordID) {
        try {
            // Retrieves all diagnoses associated with the selected dental record
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);

            if (list.isEmpty()) {
                return "Pending diagnosis";
            }

            // Gets the latest diagnosis from the list
            DentalDiagnosis latest = list.get(0);

            // Combines the diagnosis name, severity, and status into one String
            String text = latest.getConditionName().replace("|", "/")
                    + " (" + latest.getSeverity() + ", " + latest.getDiagnosisStatus() + ")";

            // Displays how many additional diagnoses are associated with the record
            if (list.size() > 1) {
                text += " +" + (list.size() - 1) + " more";
            }
            return text;

        } catch (SQLException | IllegalArgumentException | NullPointerException e) {
            // If the diagnoses cannot be retrieved, displays the default message
            return "Pending diagnosis";
        }
    }

    // Handles the process of logging a new finding for a tooth
    // This is what runs when the user clicks the Log Finding button
    private void handleLogFinding() {
        // Checks if there is at least one dental record before allowing a finding to be logged
        if (repository.getDentalRecords().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Add a dental record first before logging a finding.");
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

            // Retrieves the information entered by the user
            String recordText = dialog.getRecordBox().getValue();
            String toothText = dialog.getToothNumberField().getText();
            String toothCondition = dialog.getToothConditionBox().getValue();
            String toothNotes = dialog.getToothNotesField().getText();
            String diagnosisName = dialog.getConditionNameField().getText();
            LocalDate date = dialog.getDiagnosisDatePicker().getValue();
            String severityText = dialog.getSeverityBox().getValue();
            String statusText = dialog.getDiagnosisStatusBox().getValue();
            String diagnosisNotes = dialog.getDiagnosisNotesArea().getText();

            // Checks if all required fields have been provided by the user
            if (recordText == null || toothText == null || toothText.isBlank() || toothCondition == null || diagnosisName == null
                    || diagnosisName.isBlank() || date == null
                    || severityText == null || statusText == null) {

                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");

                return;
            }

            try {
                // Converts the tooth number entered by the user from String into an integer
                int toothNumber = Integer.parseInt(toothText.trim());

                // Retrieves the dental record ID from the selected dropdown item
                int recordID = Integer.parseInt(recordText.split(" \\| ")[0].trim());
                DentalRecord selectedRecord = repository.findRecordById(recordID);

                // Checks if the selected dental record exists
                if (selectedRecord == null) {
                    throw new IllegalArgumentException("The dental record could not be found.");
                }

                // Change the dialog wording into the model's enums
                Severity severity;

                if (severityText.equals("Mild")) {
                    severity = Severity.MILD;
                } else if (severityText.equals("Moderate")) {
                    severity = Severity.MODERATE;
                } else {
                    severity = Severity.SEVERE;
                }

                // The database only has Active and Resolved, so Monitoring becomes Active
                DiagnosisStatus diagnosisStatus = DiagnosisStatus.ACTIVE;
                if (statusText.equals("Resolved")) {
                    diagnosisStatus = DiagnosisStatus.RESOLVED;
                }

                // null means the tooth's condition stays as it is (Impacted)
                ToothCondition newCondition = null;

                // Converts the condition selected in the dialog into its corresponding enum value
                if (toothCondition.equals("Healthy")) {
                    newCondition = ToothCondition.HEALTHY;
                } else if (toothCondition.equals("Carious")) {
                    newCondition = ToothCondition.DECAYED;
                } else if (toothCondition.equals("Filled")
                        || toothCondition.equals("Crowned")
                        || toothCondition.equals("Root Canal Treated")) {
                    newCondition = ToothCondition.FILLED;
                } else if (toothCondition.equals("Missing")) {
                    newCondition = ToothCondition.MISSING;
                }

                // A blank note keeps the tooth's old note (null = no change)
                String notesToSave = null;

                if (toothNotes != null && !toothNotes.isBlank()) {
                    notesToSave = toothNotes.trim();
                }

                // The model checks the tooth number, the diagnosis and the date,
                // then the repository saves everything and refreshes the table
                repository.logFinding(selectedRecord, toothNumber, diagnosisName, date,
                        severity, diagnosisStatus, diagnosisNotes, newCondition, notesToSave);

                // Selects the tooth that was just updated and reloads the patient's tooth chart
                view.selectTooth(toothNumber);
                loadChartFor(selectedRecord.getPatient());
                showAlert(Alert.AlertType.INFORMATION, "Dental finding logged successfully!");

            } catch (NumberFormatException e) {
                // If the tooth number or record ID is not a valid number, show an alert warning
                showAlert(Alert.AlertType.WARNING, "Please enter a valid tooth number from 1 to 32.");

            } catch (IllegalArgumentException e) {
                // If the selected information or diagnosis is invalid, show an alert warning
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                // If an error occurs while saving the finding to the database, show an alert error
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR,
                        "Database error while saving the finding: " + e.getMessage());
            }
        });
    }

    // Creates the text shown in the record dropdown using the record ID and patient's name
    private String recordLabel(DentalRecord record) {
        return record.getRecordID() + " | " + record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
    }

    // Shows only the rows that match the search text and the patient filter
    private void handleSearch(String keyword) {
        String search = keyword.toLowerCase().trim();
        String selectedPatient = view.getPatientFilter().getValue();

        ArrayList<String> results = new ArrayList<>();

        // Loops through all dental record rows and checks if they match the search and patient filter
        for (String row : dentalRecords) {
            boolean matchesSearch = row.toLowerCase().contains(search);

            // The patient name is the second column of the row
            String[] columns = row.split(" \\| ");
            boolean matchesPatient = selectedPatient == null
                    || selectedPatient.equals("All patients")
                    || columns[1].equals(selectedPatient);

            // Adds the row only if it matches both the search keyword and selected patient
            if (matchesSearch && matchesPatient) {
                results.add(row);
            }
        }

        // Displays the matching records and updates the record count in the view
        view.getRecordsTable().getItems().setAll(results);
        view.setRecordCount(results.size());
    }

    // --- TOOTH CHART ---

    // Fills the patient dropdown with the patients in the repository
    private void refreshPatientFilter() {
        String previous = view.getPatientFilter().getValue();

        // Creates a list of patient names and adds the option to display all patients
        ArrayList<String> names = new ArrayList<>();
        names.add("All patients");

        for (Patient patient : repository.getPatients()) {
            names.add(patient.getFirstName() + " " + patient.getLastName());
        }

        // Turn the action off so refilling the list does not trigger the filter
        view.getPatientFilter().setOnAction(null);

        view.getPatientFilter().getItems().setAll(names);

        // Keeps the previously selected patient if they are still in the dropdown
        if (previous != null && names.contains(previous)) {
            view.getPatientFilter().setValue(previous);
        } else {
            view.getPatientFilter().setValue("All patients");
        }

        // Reconnects the dropdown action after updating its items
        view.getPatientFilter().setOnAction(e -> handlePatientFilter());
    }

    // Handles changes to the selected patient in the patient filter dropdown
    private void handlePatientFilter() {
        // Updates the records table using the current search keyword and selected patient
        handleSearch(view.getSearchField().getText());

        // Retrieves the actual Patient object using the selected patient's name
        Patient patient = findPatientByName(view.getPatientFilter().getValue());

        // Clears the tooth chart if "All patients" is selected or no patient is found
        if (patient == null) {
            chartPatient = null;
            chartTeeth.clear();
            view.clearChart();
        } else {
            // Loads the selected patient's teeth into the tooth chart
            loadChartFor(patient);
        }
    }

    // Handles the selection of a dental record from the records table
    // A clicked row starts with the record ID
    private void handleRecordSelected(String row) {
        try {
            // Retrieves the record ID from the first column of the selected row
            int recordID = Integer.parseInt(row.split(" \\| ")[0].trim());
            DentalRecord record = repository.findRecordById(recordID);

            // Loads the tooth chart for the patient associated with the selected record
            if (record != null) {
                loadChartFor(record.getPatient());
            }
        } catch (NumberFormatException e) {
            // If the record ID is not a valid number, prints the error
            e.printStackTrace();
        }
    }

    // Retrieves a Patient object from the repository using the patient's full name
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

            // Stores the condition of each tooth so the chart can display the correct colors
            Map<Integer, ToothCondition> conditions = new HashMap<>();

            // Retrieves the patient's teeth from the database and stores them using their tooth numbers
            for (Tooth tooth : toothDAO.getTeethByPatientId(patient.getPersonID())) {
                chartTeeth.put(tooth.getToothNumber(), tooth);
                conditions.put(tooth.getToothNumber(), tooth.getToothCondition());
            }

            // Displays the patient's name and tooth conditions in the chart
            view.showChart(patient.getFirstName() + " " + patient.getLastName(), conditions);

            // Displays the details of the currently selected tooth
            showToothDetails(view.getSelectedTooth());

        } catch (SQLException | IllegalArgumentException e) {
            // If the patient's teeth cannot be retrieved, show an alert error
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to load the tooth chart: " + e.getMessage());
        }
    }

    // Shows the latest diagnosis and the procedures of the selected tooth
    private void showToothDetails(int toothNumber) {
        // Retrieves the Tooth object using the selected tooth number
        Tooth tooth = chartTeeth.get(toothNumber);

        // Displays a default message if no patient has been selected
        if (chartPatient == null) {
            view.showToothDetails("No recorded diagnosis", "No date", "Select a patient to see tooth details.", new ArrayList<>());

            return;
        }

        // Displays a default message if the selected tooth has no information in the chart
        if (tooth == null) {
            view.showToothDetails("No recorded diagnosis", "No date", "No findings logged for tooth " + toothNumber + ".", new ArrayList<>());

            return;
        }

        try {

            // Retrieves the diagnoses and treatments associated with the selected tooth
            ArrayList<String[]> diagnoses = toothChartDAO.getDiagnosesForTooth(tooth.getToothID());
            ArrayList<String[]> treatments = toothChartDAO.getTreatmentsForTooth(tooth.getToothID());

            // Retrieves the tooth's notes, if any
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

            // Checks if the selected tooth has any recorded diagnoses
            if (diagnoses.isEmpty()) {
                headline = "No recorded diagnosis";
                date = "No date";

                // Includes the tooth's notes if they are available
                if (!toothNotes.isEmpty()) {
                    notes += ". " + toothNotes;
                }
            } else {
                // Each diagnosis is: name, date, severity, status, notes
                String[] latest = diagnoses.get(0);

                // Uses the latest diagnosis to create the headline and display date
                headline = latest[0] + " (" + latest[2] + ", " + latest[3] + ")";
                date = latest[1];

                // Retrieves the notes attached to the latest diagnosis
                String diagnosisNotes = "";
                if (latest[4] != null) {
                    diagnosisNotes = latest[4].trim();
                }

                // Displays the diagnosis notes, or the tooth notes if the diagnosis has none
                if (!diagnosisNotes.isEmpty()) {
                    notes += ". " + diagnosisNotes;
                } else if (!toothNotes.isEmpty()) {
                    notes += ". " + toothNotes;
                }

                // Displays the number of earlier findings if the tooth has multiple diagnoses
                if (diagnoses.size() > 1) {
                    notes += "\n+ " + (diagnoses.size() - 1) + " earlier finding(s)";
                }
            }

            // Creates a list to store the procedures performed on the selected tooth
            ArrayList<String> procedures = new ArrayList<>();

            // Each treatment is: name, date, status, notes
            for (String[] treatment : treatments) {
                // Combines the treatment name, date, and status into one String
                String line = treatment[0] + " (" + treatment[1] + ", " + treatment[2] + ")";

                // Adds the treatment notes if they are available
                if (treatment[3] != null && !treatment[3].isBlank()) {
                    line += ": " + treatment[3];
                }
                procedures.add(line);
            }

            // Sends the diagnosis and treatment information to the view for display
            view.showToothDetails(headline, date, notes, procedures);

        } catch (SQLException e) {
            // If the tooth's diagnoses or treatments cannot be retrieved, show an alert error
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    "Unable to load details for tooth " + toothNumber + ".");
        }
    }

    // Handles the process of deleting an existing dental record
    // This is what runs when the user deletes a dental record from the table
    private void handleDeleteRecord(String recordInfo) {

        // Stops the deletion process if no record information was provided
        if (recordInfo == null || recordInfo.isEmpty()) {
            return;
        }

        try {
            // Retrieves the record ID from the first column of the selected row
            int recordID = Integer.parseInt(recordInfo.split(" \\| ")[0].trim());

            // Retrieves the actual DentalRecord object using its ID
            DentalRecord record = repository.findRecordById(recordID);

            // If the dental record does not exist in the repository, show an alert warning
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
                showAlert(Alert.AlertType.INFORMATION, "Dental record archived successfully!");
            } else {
                // If the database deletion was unsuccessful, show an alert warning
                showAlert(Alert.AlertType.WARNING,
                        "Dental record could not be found or deleted.");
            }

        } catch (NumberFormatException e) {
            // If the record ID is not a valid number, show an alert error
            showAlert(Alert.AlertType.ERROR, "Invalid dental record ID.");

        } catch (SQLException e) {
            // If an error occurs while deleting the dental record from the database, show an alert error
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error while deleting dental record.");

        } catch (IllegalStateException e) {
            // If the record cannot be deleted because of a business rule, show an alert warning
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        }
    }
}