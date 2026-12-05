package dentalclinic.controller;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.Severity;
import dentalclinic.model.history.*;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.dialog.PatientClinicalProfileDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;

public class MedicalHistoryController {

    private final PatientClinicalProfileDialog dialog;
    private final Patient patient;
    private final ClinicRepository repository;

    public MedicalHistoryController(PatientClinicalProfileDialog dialog, Patient patient, ClinicRepository repository) {
        this.dialog = dialog;
        this.patient = patient;
        this.repository = repository;

        Runnable listener = this::refreshProfileView;
        this.repository.addChangeListener(listener);
        dialog.setOnHidden(e -> this.repository.removeChangeListener(listener));

        wireActions();
        loadMedicalHistory();
    }

    private void wireActions() {
        dialog.getAddAllergyBtn().setOnAction(e -> handleAddAllergy());
        dialog.setOnDeleteAllergyAction(this::handleDeleteAllergy);

        dialog.getAddConditionBtn().setOnAction(e -> handleAddCondition());
        dialog.setOnDeleteConditionAction(this::handleDeleteCondition);

        dialog.getAddMedicationBtn().setOnAction(e -> handleAddMedication());
        dialog.setOnDeleteMedicationAction(this::handleDeleteMedication);

        dialog.getAddSurgeryBtn().setOnAction(e -> handleAddSurgery());
        dialog.setOnDeleteSurgeryAction(this::handleDeleteSurgery);
    }

    private void loadMedicalHistory() {
        try {
            repository.loadPatientMedicalHistory(patient);
            refreshProfileView();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to load medical history: " + e.getMessage());
        }
    }

    private void refreshProfileView() {
        dialog.getPatientHeaderLabel().setText(patient.getFullName() + " (" + patient.getSex() + ")");

        MedicalHistory history = patient.getMedicalHistory();
        if (history == null) return;

        String blood = (patient.getBloodType() == null || patient.getBloodType().isEmpty()) ? "—" : patient.getBloodType();
        String smoking = history.getSmokingStatus() ? "Yes" : "No";
        String alcohol = history.getAlcoholUse() ? "Yes" : "No";
        String pregnant = history.getIsPregnant() ? "Yes" : "No";

        dialog.getHistorySummaryLabel().setText(
                "Blood Type: " + blood
                        + " | Smoking: " + smoking
                        + " | Alcohol: " + alcohol
                        + " | Pregnant: " + pregnant
        );

        dialog.getAllergyTable().getItems().setAll(history.getAllergies());
        dialog.getConditionTable().getItems().setAll(history.getConditions());
        dialog.getMedicationTable().getItems().setAll(history.getMedications());
        dialog.getSurgeryTable().getItems().setAll(history.getSurgeries());
    }

    // --- ALLERGIES ---

    private void handleAddAllergy() {
        try {
            String allergen = dialog.getAllergenField().getText();
            String severityStr = dialog.getAllergySeverityBox().getValue();
            String reaction = dialog.getReactionField().getText();
            String notes = dialog.getAllergyNotesField().getText();

            if (severityStr == null) {
                showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a severity level.");
                return;
            }

            Allergy draft = new Allergy(0, allergen, Severity.valueOf(severityStr.toUpperCase()), reaction, notes);
            repository.addAllergy(patient, draft);

            dialog.getAllergenField().clear();
            dialog.getReactionField().clear();
            dialog.getAllergyNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to save allergy: " + e.getMessage());
        }
    }

    private void handleDeleteAllergy(Allergy allergy) {
        if (allergy == null) return;
        try {
            repository.deleteAllergy(patient, allergy);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to delete allergy: " + e.getMessage());
        }
    }

    // --- MEDICAL CONDITIONS ---

    private void handleAddCondition() {
        try {
            String name = dialog.getConditionNameField().getText();
            LocalDate date = dialog.getConditionDatePicker().getValue();
            String severityStr = dialog.getConditionSeverityBox().getValue();
            String notes = dialog.getConditionNotesField().getText();

            Severity severity = (severityStr == null) ? null : Severity.valueOf(severityStr.toUpperCase());
            MedicalCondition draft = new MedicalCondition(0, name, date, severity, notes);
            repository.addMedicalCondition(patient, draft);

            dialog.getConditionNameField().clear();
            dialog.getConditionDatePicker().setValue(null);
            dialog.getConditionNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to save condition: " + e.getMessage());
        }
    }

    private void handleDeleteCondition(MedicalCondition condition) {
        if (condition == null) return;
        try {
            repository.deleteMedicalCondition(patient, condition);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to delete condition: " + e.getMessage());
        }
    }

    // --- MEDICATIONS ---

    private void handleAddMedication() {
        try {
            String name = dialog.getMedicationNameField().getText();
            String dosage = dialog.getDosageField().getText();
            String frequency = dialog.getFrequencyField().getText();
            LocalDate startDate = dialog.getMedicationStartDatePicker().getValue();
            String notes = dialog.getMedicationNotesField().getText();

            Medication draft = new Medication(0, name, dosage, frequency, startDate, notes);
            repository.addMedication(patient, draft);

            dialog.getMedicationNameField().clear();
            dialog.getDosageField().clear();
            dialog.getFrequencyField().clear();
            dialog.getMedicationStartDatePicker().setValue(null);
            dialog.getMedicationNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to save medication: " + e.getMessage());
        }
    }

    private void handleDeleteMedication(Medication medication) {
        if (medication == null) return;
        try {
            repository.deleteMedication(patient, medication);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to delete medication: " + e.getMessage());
        }
    }

    // --- PAST SURGERIES ---

    private void handleAddSurgery() {
        try {
            String procedureName = dialog.getProcedureNameField().getText();
            LocalDate date = dialog.getSurgeryDatePicker().getValue();
            String hospital = dialog.getHospitalNameField().getText();
            String notes = dialog.getSurgeryNotesField().getText();

            PatientPastSurgery draft = new PatientPastSurgery(0, procedureName, date, hospital, notes);
            repository.addSurgery(patient, draft);

            dialog.getProcedureNameField().clear();
            dialog.getSurgeryDatePicker().setValue(null);
            dialog.getHospitalNameField().clear();
            dialog.getSurgeryNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to save surgery: " + e.getMessage());
        }
    }

    private void handleDeleteSurgery(PatientPastSurgery surgery) {
        if (surgery == null) return;
        try {
            repository.deleteSurgery(patient, surgery);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to delete surgery: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}