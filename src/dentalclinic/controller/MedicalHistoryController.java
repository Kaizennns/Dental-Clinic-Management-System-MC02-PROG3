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

    // Remembers which one the user is currently editing
    private Allergy editingAllergy = null;
    private MedicalCondition editingCondition = null;
    private Medication editingMedication = null;
    private PatientPastSurgery editingSurgery = null;

    public MedicalHistoryController(PatientClinicalProfileDialog view, Patient patient) {
        this.view = view;
        this.patient = patient;
        this.medicalHistoryID = patient.getMedicalHistory().getMedicalHistoryID();

        // defines what happens when the user clcisk on add buttons
        view.getAddAllergyBtn().setOnAction(e -> handleAddAllergy());
        view.getAddConditionBtn().setOnAction(e -> handleAddCondition());
        view.getAddMedicationBtn().setOnAction(e -> handleAddMedication());
        view.getAddSurgeryBtn().setOnAction(e -> handleAddSurgery());

        // Defines what happens when the user clicks edit button
        view.setOnEditAllergyAction(this::handleEditAllergy);
        view.setOnEditConditionAction(this::handleEditCondition);
        view.setOnEditMedicationAction(this::handleEditMedication);
        view.setOnEditSurgeryAction(this::handleEditSurgery);

        view.setOnDeleteAllergyAction(this::handleDeleteAllergy);
        view.setOnDeleteConditionAction(this::handleDeleteCondition);
        view.setOnDeleteMedicationAction(this::handleDeleteMedication);
        view.setOnDeleteSurgeryAction(this::handleDeleteSurgery);

        loadAll();
    }

    // --- LOAD ---

    private void loadAll() {
        if (medicalHistoryID <= 0) {
            return; // this patient has no medical history row yet
        }
        try {
            view.getAllergyTable().getItems().setAll(
                    allergyDAO.getAllergiesByMedicalHistoryId(medicalHistoryID));
            view.getConditionTable().getItems().setAll(
                    conditionDAO.getConditionsByMedicalHistoryId(medicalHistoryID));
            view.getMedicationTable().getItems().setAll(
                    medicationDAO.getMedicationsByMedicalHistoryId(medicalHistoryID));
            view.getSurgeryTable().getItems().setAll(
                    surgeryDAO.getSurgeriesByMedicalHistoryId(medicalHistoryID));
        } catch (SQLException ex) {
            showError("Failed to load medical history: " + ex.getMessage());
        }
    }

    private boolean hasHistory() {
        if (medicalHistoryID <= 0) {
            showWarning("This patient has no medical history record yet.");
            return false;
        }
        return true;
    }

    // --- ADD ---

    private void handleAddAllergy() {
        // You cannot add a new allergy if you dont have a medical history yet
        if (!hasHistory()) {
            return;
        }

        String allergen = view.getAllergenField().getText();
        String severityText = view.getAllergySeverityBox().getValue();
        String reaction = view.getReactionField().getText();
        String notes = view.getAllergyNotesField().getText();

        if (allergen == null || allergen.isBlank() || severityText == null) {
            showWarning("Please enter the allergen and severity.");
            return;
        }

        try {
            // If an allergy is being edited, save the changes instead of adding a new one
            if (editingAllergy != null) {
                updateAllergy(allergen, severityText, reaction, notes); // update value on sql
                return;
            }

            Allergy allergy = new Allergy(0, allergen.trim(),
                    Severity.valueOf(severityText.toUpperCase()), reaction, notes);

            if (allergyDAO.insert(medicalHistoryID, allergy) > 0) {
                view.getAllergenField().clear();
                view.getReactionField().clear();
                view.getAllergyNotesField().clear();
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

    private void handleAddCondition() {
        // You cannot add a new condition if you dont have a medical history yet
        if (!hasHistory()) {
            return;
        }

        String name = view.getConditionNameField().getText();
        LocalDate date = view.getConditionDatePicker().getValue();
        String severityText = view.getConditionSeverityBox().getValue();
        String notes = view.getConditionNotesField().getText();

        if (name == null || name.isBlank() || date == null || severityText == null) {
            showWarning("Please enter the condition, diagnosis date, and severity.");
            return;
        }
        if (date.isAfter(LocalDate.now())) {
            showWarning("Diagnosis date cannot be in the future.");
            return;
        }

        try {
            // If a condition is being edited, save the changes instead of adding a new one
            if (editingCondition != null) {
                updateCondition(name, date, severityText, notes);
                return;
            }

            MedicalCondition condition = new MedicalCondition(0, name.trim(), date,
                    Severity.valueOf(severityText.toUpperCase()), notes);

            if (conditionDAO.insert(medicalHistoryID, condition) > 0) {
                view.getConditionNameField().clear();
                view.getConditionDatePicker().setValue(null);
                view.getConditionNotesField().clear();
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

    private void handleAddMedication() {
        // You cannot add a new medication if you dont have a medical history yet
        if (!hasHistory()) {
            return;
        }

        String name = view.getMedicationNameField().getText();
        String dosage = view.getDosageField().getText();
        String frequency = view.getFrequencyField().getText();
        LocalDate startDate = view.getMedicationStartDatePicker().getValue();
        String notes = view.getMedicationNotesField().getText();

        if (name == null || name.isBlank() || dosage == null || dosage.isBlank()
                || frequency == null || frequency.isBlank() || startDate == null) {
            showWarning("Please enter the medication name, dosage, frequency, and start date.");
            return;
        }

        try {
            // If a medication is being edited, save the changes instead of adding a new one
            if (editingMedication != null) {
                updateMedication(name, dosage, frequency, startDate, notes);
                return;
            }

            // ID 1 is only a placeholder
            Medication medication = new Medication(1, name.trim(), dosage.trim(),
                    frequency.trim(), startDate, notes);

            if (medicationDAO.insert(medicalHistoryID, medication) > 0) {
                view.getMedicationNameField().clear();
                view.getDosageField().clear();
                view.getFrequencyField().clear();
                view.getMedicationStartDatePicker().setValue(null);
                view.getMedicationNotesField().clear();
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

    private void handleAddSurgery() {
        // You cannot add a new surgery if you dont have a medical history yet
        if (!hasHistory()) {
            return;
        }

        String procedure = view.getProcedureNameField().getText();
        LocalDate date = view.getSurgeryDatePicker().getValue();
        String hospital = view.getHospitalNameField().getText();
        String notes = view.getSurgeryNotesField().getText();

        if (procedure == null || procedure.isBlank() || date == null
                || hospital == null || hospital.isBlank()) {
            showWarning("Please enter the procedure name, surgery date, and hospital name.");
            return;
        }

        try {
            // If a surgery is being edited, save the changes instead of adding a new one
            if (editingSurgery != null) {
                updateSurgery(procedure, date, hospital, notes);
                return;
            }

            // ID 1 is only a placeholder, the database assign the real ID
            PatientPastSurgery surgery = new PatientPastSurgery(1, procedure.trim(),
                    date, hospital.trim(), notes);

            if (surgeryDAO.insert(medicalHistoryID, surgery) > 0) {
                view.getProcedureNameField().clear();
                view.getSurgeryDatePicker().setValue(null);
                view.getHospitalNameField().clear();
                view.getSurgeryNotesField().clear();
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

    // ================= EDIT =================

    // Converts a Severity  into the text used in the dropdown
    private String severityLabel(Severity severity) {
        if (severity == null) {
            return null;
        }
        String name = severity.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    // --- Allergies ---

    // Loads the selected allergy into the input fields and changes the Add button into a Save button
    private void handleEditAllergy(Allergy allergy) {
        // Remembers which allergy we are editing
        editingAllergy = allergy;

        view.getAllergenField().setText(allergy.getAllergen());
        view.getAllergySeverityBox().setValue(severityLabel(allergy.getSeverity()));
        view.getReactionField().setText(allergy.getReaction());
        view.getAllergyNotesField().setText(allergy.getNotes());
        view.getAddAllergyBtn().setText("Save Changes");
    }

    // Saves the edited allergy in MySQL
    private void updateAllergy(String allergen, String severityText, String reaction, String notes)
            throws SQLException {
        // Builds the changed allergy with the same ID so the database updates the right row
        Allergy updated = new Allergy(editingAllergy.getAllergyID(), allergen.trim(),
                Severity.valueOf(severityText.toUpperCase()), reaction, notes);

        if (allergyDAO.update(updated)) {
            stopEditingAllergy();
            loadAll();
            showInfo("Allergy updated successfully!");
        } else {
            showError("Failed to update allergy.");
        }
    }

    // Leaves edit mode by clearing the input fields and changes the button back to Add
    // This executes after you are done editing
    private void stopEditingAllergy() {
        editingAllergy = null;
        view.getAllergenField().clear();
        view.getReactionField().clear();
        view.getAllergyNotesField().clear();
        view.getAddAllergyBtn().setText("+ Add Allergy");
    }

    // --- Medical conditions ---

    // Loads the selected condition into the input fields and changes the Add button into a Save button
    private void handleEditCondition(MedicalCondition condition) {
        // Remembers the medical condition you are trying to edit
        editingCondition = condition;

        view.getConditionNameField().setText(condition.getConditionName());
        view.getConditionDatePicker().setValue(condition.getDiagnosisDate());
        view.getConditionSeverityBox().setValue(severityLabel(condition.getSeverity()));
        view.getConditionNotesField().setText(condition.getNotes());
        view.getAddConditionBtn().setText("Save Changes");
    }

    // Saves the edited condition in MySQL
    private void updateCondition(String name, LocalDate date, String severityText, String notes)
            throws SQLException {
        // Builds the changed condition with the same ID so the database updates the right row
        MedicalCondition updated = new MedicalCondition(editingCondition.getMedicalConditionID(),
                name.trim(), date, Severity.valueOf(severityText.toUpperCase()), notes);

        // tries to update medical condition values stored in SQL
        if (conditionDAO.update(updated)) {
            stopEditingCondition();
            loadAll();
            showInfo("Medical condition updated successfully!");
        } else {
            showError("Failed to update medical condition.");
        }
    }

    // Leaves edit mode by clearing the input fields and changes the button back to Add
    private void stopEditingCondition() {
        editingCondition = null;
        view.getConditionNameField().clear();
        view.getConditionDatePicker().setValue(null);
        view.getConditionNotesField().clear();
        view.getAddConditionBtn().setText("+ Add Condition");
    }

    // --- Medications ---

    // Loads the selected medication into the input fields and changes the Add button into a Save button
    private void handleEditMedication(Medication medication) {
        // Remembers the medication you are trying to edit
        editingMedication = medication;

        view.getMedicationNameField().setText(medication.getMedicationName());
        view.getDosageField().setText(medication.getDosage());
        view.getFrequencyField().setText(medication.getFrequency());
        view.getMedicationStartDatePicker().setValue(medication.getStartDate());
        view.getMedicationNotesField().setText(medication.getNotes());
        view.getAddMedicationBtn().setText("Save Changes");
    }

    // Saves the edited medication in MySQL. The Medication class checks every value.
    private void updateMedication(String name, String dosage, String frequency,
                                  LocalDate startDate, String notes) throws SQLException {
        // Builds the changed medication with the same ID so the database updates the right row
        Medication updated = new Medication(editingMedication.getMedicationID(), name.trim(),
                dosage.trim(), frequency.trim(), startDate, notes);

        // Tries to update the value stored in sql
        if (medicationDAO.update(updated)) {
            stopEditingMedication();
            loadAll();
            showInfo("Medication updated successfully!");
        } else {
            showError("Failed to update medication.");
        }
    }

    // Leaves edit mode by clearing the input fields and changes the button back to Add
    private void stopEditingMedication() {
        editingMedication = null;
        view.getMedicationNameField().clear();
        view.getDosageField().clear();
        view.getFrequencyField().clear();
        view.getMedicationStartDatePicker().setValue(null);
        view.getMedicationNotesField().clear();
        view.getAddMedicationBtn().setText("+ Add Medication");
    }

    // --- Past surgeries ---

    // Loads the selected surgery into the input fields and changes the Add button into a Save button
    private void handleEditSurgery(PatientPastSurgery surgery) {
        // Remembers the surgery you are trying to edit
        editingSurgery = surgery;

        view.getProcedureNameField().setText(surgery.getSurgeryName());
        view.getSurgeryDatePicker().setValue(surgery.getSurgeryDate());
        view.getHospitalNameField().setText(surgery.getHospitalName());
        view.getSurgeryNotesField().setText(surgery.getNotes());
        view.getAddSurgeryBtn().setText("Save Changes");
    }

    // Saves the edited surgery in MySQL
    private void updateSurgery(String procedure, LocalDate date, String hospital, String notes)
            throws SQLException {
        // Builds the changed surgery with the same ID so the database updates the right row
        PatientPastSurgery updated = new PatientPastSurgery(editingSurgery.getSurgeryID(),
                procedure.trim(), date, hospital.trim(), notes);

        // Try to update the value stored in SQL
        if (surgeryDAO.update(updated)) {
            stopEditingSurgery();
            loadAll();
            showInfo("Surgery record updated successfully!");
        } else {
            showError("Failed to update surgery record.");
        }
    }

    // Leaves edit mode by clearing the input fields and changes the button back to Add
    private void stopEditingSurgery() {
        editingSurgery = null;
        view.getProcedureNameField().clear();
        view.getSurgeryDatePicker().setValue(null);
        view.getHospitalNameField().clear();
        view.getSurgeryNotesField().clear();
        view.getAddSurgeryBtn().setText("+ Add Surgery");
    }

    // ================= DELETE =================

    private void handleDeleteAllergy(Allergy allergy) {
        try {
            if (allergyDAO.delete(allergy.getAllergyID())) {
                // If the deleted allergy was being edited, leave edit mode
                if (editingAllergy != null && editingAllergy.getAllergyID() == allergy.getAllergyID()) {
                    stopEditingAllergy();
                }
                loadAll();
            } else {
                showError("Failed to delete allergy.");
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void handleDeleteCondition(MedicalCondition condition) {
        try {
            if (conditionDAO.delete(condition.getMedicalConditionID())) {
                // If the deleted condition was being edited, leave edit mode
                if (editingCondition != null
                        && editingCondition.getMedicalConditionID() == condition.getMedicalConditionID()) {
                    stopEditingCondition();
                }
                loadAll();
            } else {
                showError("Failed to delete medical condition.");
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void handleDeleteMedication(Medication medication) {
        try {
            if (medicationDAO.delete(medication.getMedicationID())) {
                // If the deleted medication was being edited, leave edit mode
                if (editingMedication != null
                        && editingMedication.getMedicationID() == medication.getMedicationID()) {
                    stopEditingMedication();
                }
                loadAll();
            } else {
                showError("Failed to delete medication.");
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void handleDeleteSurgery(PatientPastSurgery surgery) {
        try {
            if (surgeryDAO.delete(surgery.getSurgeryID())) {
                // If the deleted surgery was being edited, leave edit mode
                if (editingSurgery != null && editingSurgery.getSurgeryID() == surgery.getSurgeryID()) {
                    stopEditingSurgery();
                }
                loadAll();
            } else {
                showError("Failed to delete surgery record.");
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    // ================= ALERT HELPERS =================

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}