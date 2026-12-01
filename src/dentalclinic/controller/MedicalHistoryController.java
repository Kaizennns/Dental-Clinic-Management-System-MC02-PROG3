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
        this.medicalHistoryID = patient.getMedicalHistory().getMedicalHistoryID();

        view.getAddAllergyBtn().setOnAction(e -> handleAddAllergy());
        view.getAddConditionBtn().setOnAction(e -> handleAddCondition());
        view.getAddMedicationBtn().setOnAction(e -> handleAddMedication());
        view.getAddSurgeryBtn().setOnAction(e -> handleAddSurgery());

        view.setOnDeleteAllergyAction(this::handleDeleteAllergy);
        view.setOnDeleteConditionAction(this::handleDeleteCondition);
        view.setOnDeleteMedicationAction(this::handleDeleteMedication);
        view.setOnDeleteSurgeryAction(this::handleDeleteSurgery);

        loadAll();
    }

    // ================= LOAD =================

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

    // ================= ADD =================

    private void handleAddAllergy() {
        if (!hasHistory()) return;

        String allergen = view.getAllergenField().getText();
        String severityText = view.getAllergySeverityBox().getValue();
        String reaction = view.getReactionField().getText();
        String notes = view.getAllergyNotesField().getText();

        if (allergen == null || allergen.isBlank() || severityText == null) {
            showWarning("Please enter the allergen and severity.");
            return;
        }

        try {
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
        if (!hasHistory()) return;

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
        if (!hasHistory()) return;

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
            // ID 1 is only a placeholder (the model requires a positive ID); the database assigns the real one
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
        if (!hasHistory()) return;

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
            // ID 1 is only a placeholder; the database assigns the real one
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

    // ================= DELETE =================

    private void handleDeleteAllergy(Allergy allergy) {
        try {
            if (allergyDAO.delete(allergy.getAllergyID())) {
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