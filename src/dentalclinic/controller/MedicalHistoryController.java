package dentalclinic.controller;

import dentalclinic.database.AllergyDAO;
import dentalclinic.database.MedicalConditionDAO;
import dentalclinic.database.MedicationDAO;
import dentalclinic.database.PatientPastSurgeryDAO;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.Severity;
import dentalclinic.model.history.Allergy;
import dentalclinic.model.history.MedicalCondition;
import dentalclinic.model.history.Medication;
import dentalclinic.model.history.PatientPastSurgery;
import dentalclinic.view.dialog.PatientClinicalProfileDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;

public class MedicalHistoryController {

    private final PatientClinicalProfileDialog view;
    private final Patient patient;
    private final int medicalHistoryID;

    private final AllergyDAO allergyDAO = new AllergyDAO();
    private final MedicalConditionDAO conditionDAO = new MedicalConditionDAO();
    private final MedicationDAO medicationDAO = new MedicationDAO();
    private final PatientPastSurgeryDAO surgeryDAO = new PatientPastSurgeryDAO();

    public MedicalHistoryController(PatientClinicalProfileDialog view, Patient patient) {
        this.view = view;
        this.patient = patient;
        // Retrieve the patient's medical history ID for database operations.
        this.medicalHistoryID = patient.getMedicalHistory().getMedicalHistoryID();

         // Connect the Add buttons to their corresponding event handlers.
        view.getAddAllergyBtn().setOnAction(e -> handleAddAllergy());
        view.getAddConditionBtn().setOnAction(e -> handleAddCondition());
        view.getAddMedicationBtn().setOnAction(e -> handleAddMedication());
        view.getAddSurgeryBtn().setOnAction(e -> handleAddSurgery());

         // Connect the Delete actions to their corresponding handlers.
        view.setOnDeleteAllergyAction(this::handleDeleteAllergy);
        view.setOnDeleteConditionAction(this::handleDeleteCondition);
        view.setOnDeleteMedicationAction(this::handleDeleteMedication);
        view.setOnDeleteSurgeryAction(this::handleDeleteSurgery);

        // Load the patient's existing medical history when the controller is initialized.
        loadAll();
    }

     // Loads all medical history records belonging to the selected patient.
    private void loadAll() {
        // Stop loading if the patient does not have a valid medical history ID.
        if (medicalHistoryID <= 0) {
            return; // this patient has no medical history row yet
        }
        try {
            // Retrieve records from the database and display them in their respective tables.
            view.getAllergyTable().getItems().setAll(
                    allergyDAO.getAllergiesByMedicalHistoryId(medicalHistoryID));
            view.getConditionTable().getItems().setAll(
                    conditionDAO.getConditionsByMedicalHistoryId(medicalHistoryID));
            view.getMedicationTable().getItems().setAll(
                    medicationDAO.getMedicationsByMedicalHistoryId(medicalHistoryID));
            view.getSurgeryTable().getItems().setAll(
                    surgeryDAO.getSurgeriesByMedicalHistoryId(medicalHistoryID));
        } catch (SQLException ex) {
            // Display an error if retrieving the records from the database fails.
            showError("Failed to load medical history: " + ex.getMessage());
        }
    }
    // Checks whether the patient has a valid medical history record before adding data.
    private boolean hasHistory() {
        if (medicalHistoryID <= 0) {
            showWarning("This patient has no medical history record yet.");
            return false;
        }
        return true;
    }

     // Handles adding a new allergy record for the selected patient.
    private void handleAddAllergy() {
        // Make sure the patient has an existing medical history record.
        if (!hasHistory()) return;

         // Retrieve the allergy information entered in the dialog.
        String allergen = view.getAllergenField().getText();
        String severityText = view.getAllergySeverityBox().getValue();
        String reaction = view.getReactionField().getText();
        String notes = view.getAllergyNotesField().getText();

        // Validate the required allergy information.
        if (allergen == null || allergen.isBlank() || severityText == null) {
            showWarning("Please enter the allergen and severity.");
            return;
        }

        try {
            // Create an Allergy object using the information entered by the user.
            Allergy allergy = new Allergy(0, allergen.trim(),
                    Severity.valueOf(severityText.toUpperCase()), reaction, notes);

            // Save the allergy to the database using the patient's medical history ID.
            if (allergyDAO.insert(medicalHistoryID, allergy) > 0) {

                // Clear the input fields after successfully saving the record.
                view.getAllergenField().clear();
                view.getReactionField().clear();
                view.getAllergyNotesField().clear();

                // Refresh the table to display the newly saved allergy.
                loadAll();
                showInfo("Allergy added successfully!");
            } else {
                showError("Failed to save allergy.");
            }
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }
// ================= ADD =================

    // Handles adding a new medical condition for the selected patient.
    private void handleAddCondition() {

        // Check if the patient has an existing medical history record.
        if (!hasHistory()) return;

         // Retrieve the medical condition information entered in the dialog.
        String name = view.getConditionNameField().getText();
        LocalDate date = view.getConditionDatePicker().getValue();
        String severityText = view.getConditionSeverityBox().getValue();
        String notes = view.getConditionNotesField().getText();

         // Validate the required fields before saving.
        if (name == null || name.isBlank() || date == null || severityText == null) {
            showWarning("Please enter the condition, diagnosis date, and severity.");
            return;
        }
        // Prevent the user from entering a diagnosis date in the future.
        if (date.isAfter(LocalDate.now())) {
            showWarning("Diagnosis date cannot be in the future.");
            return;
        }

        try {
            // Create a MedicalCondition object using the entered information.
            MedicalCondition condition = new MedicalCondition(0, name.trim(), date,
                    Severity.valueOf(severityText.toUpperCase()), notes);

                // Save the medical condition to the database.
            if (conditionDAO.insert(medicalHistoryID, condition) > 0) {
                // Clear the input fields after successfully saving the record.
                view.getConditionNameField().clear();
                view.getConditionDatePicker().setValue(null);
                view.getConditionNotesField().clear();
                // Refresh the tables to display the newly saved condition.
                loadAll();
                showInfo("Medical condition added successfully!");
            } else {
                showError("Failed to save medical condition.");
            }
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    // Handles adding a new medication record for the selected patient.
    private void handleAddMedication() {
        // Check if the patient has an existing medical history record.
        if (!hasHistory()) return;
        // Retrieve the medication information entered in the dialog.
        String name = view.getMedicationNameField().getText();
        String dosage = view.getDosageField().getText();
        String frequency = view.getFrequencyField().getText();
        LocalDate startDate = view.getMedicationStartDatePicker().getValue();
        String notes = view.getMedicationNotesField().getText();

        // Validate the required medication information.
        if (name == null || name.isBlank() || dosage == null || dosage.isBlank()
                || frequency == null || frequency.isBlank() || startDate == null) {
            showWarning("Please enter the medication name, dosage, frequency, and start date.");
            return;
        }

        try {
           
            Medication medication = new Medication(1, name.trim(), dosage.trim(),
                    frequency.trim(), startDate, notes);
            // Save the medication to the database using the patient's medical history ID.
            if (medicationDAO.insert(medicalHistoryID, medication) > 0) {
                // Clear the input fields after successfully saving the record.
                view.getMedicationNameField().clear();
                view.getDosageField().clear();
                view.getFrequencyField().clear();
                view.getMedicationStartDatePicker().setValue(null);
                view.getMedicationNotesField().clear();
                // Refresh the tables to display the newly saved medication.
                loadAll();
                showInfo("Medication added successfully!");
            } else {
                showError("Failed to save medication.");
            }
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }
    // Handles adding a new past surgery record for the selected patient.
    private void handleAddSurgery() {
        // Check if the patient has an existing medical history record.
        if (!hasHistory()) return;
        // Retrieve the surgery information entered in the dialog.
        String procedure = view.getProcedureNameField().getText();
        LocalDate date = view.getSurgeryDatePicker().getValue();
        String hospital = view.getHospitalNameField().getText();
        String notes = view.getSurgeryNotesField().getText();

         // Validate the required surgery information.
        if (procedure == null || procedure.isBlank() || date == null
                || hospital == null || hospital.isBlank()) {
            showWarning("Please enter the procedure name, surgery date, and hospital name.");
            return;
        }

        try {
            // ID 1 is only a placeholder; the database assigns the real one
            PatientPastSurgery surgery = new PatientPastSurgery(1, procedure.trim(),
                    date, hospital.trim(), notes);
            // Save the surgery record to the database using the patient's medical history ID.
            if (surgeryDAO.insert(medicalHistoryID, surgery) > 0) {
                // Clear the input fields after successfully saving the record.
                view.getProcedureNameField().clear();
                view.getSurgeryDatePicker().setValue(null);
                view.getHospitalNameField().clear();
                view.getSurgeryNotesField().clear();
                // Refresh the tables to display the newly saved surgery record.
                loadAll();
                showInfo("Surgery record added successfully!");
            } else {
                showError("Failed to save surgery record.");
            }
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    // ================= DELETE =================

    // Handles deleting an allergy record from the patient's medical history.
    private void handleDeleteAllergy(Allergy allergy) {
        try {
            // Delete the allergy from the database using its unique ID.
            if (allergyDAO.delete(allergy.getAllergyID())) {
                // Reload the tables to reflect the deletion.
                loadAll();
            } else {
                showError("Failed to delete allergy.");
            }
        } catch (SQLException ex) {
            // Display an error if the database operation fails.
            showError("Database error: " + ex.getMessage());
        }
    }

    // Handles deleting a medical condition from the patient's medical history.
    private void handleDeleteCondition(MedicalCondition condition) {
        try {
            // Delete the condition from the database using its unique ID.
            if (conditionDAO.delete(condition.getMedicalConditionID())) {
                // Reload the tables to reflect the deletion.
                loadAll();
            } else {
                showError("Failed to delete medical condition.");
            }
        } catch (SQLException ex) {
            // Display an error if the database operation fails.
            showError("Database error: " + ex.getMessage());
        }
    }
// Handles deleting a medication record from the patient's medical history.
    private void handleDeleteMedication(Medication medication) {
        try {
            // Delete the medication from the database using its unique ID.
            if (medicationDAO.delete(medication.getMedicationID())) {
                // Reload the tables to reflect the deletion.
                loadAll();
            } else {
                showError("Failed to delete medication.");
            }
        } catch (SQLException ex) {
            // Display an error if the database operation fails.
            showError("Database error: " + ex.getMessage());
        }
    }
// Handles deleting a past surgery record from the patient's medical history.
    private void handleDeleteSurgery(PatientPastSurgery surgery) {
        try {
            // Delete the surgery record from the database using its unique ID
            if (surgeryDAO.delete(surgery.getSurgeryID())) {
                // Reload the tables to reflect the deletion.
                loadAll();
            } else {
                showError("Failed to delete surgery record.");
            }
        } catch (SQLException ex) {
            // Display an error if the database operation fails.
            showError("Database error: " + ex.getMessage());
        }
    }

    // ================= ALERT HELPERS =================

    // Displays an informational message when an operation is successful.
    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
    // Displays a warning when the user enters incomplete or invalid information.
    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }
    // Displays an error message when an operation fails.
    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}