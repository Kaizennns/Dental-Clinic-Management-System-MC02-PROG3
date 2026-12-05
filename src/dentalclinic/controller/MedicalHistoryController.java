
package dentalclinic.controller;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.Severity;
import dentalclinic.model.history.*;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.dialog.PatientClinicalProfileDialog;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;


// Connects the patient's clinical profile screen to the repository.
public class MedicalHistoryController {

    private final PatientClinicalProfileDialog dialog;
    private final Patient patient;
    private final ClinicRepository repository;


    public MedicalHistoryController(PatientClinicalProfileDialog dialog, Patient patient,
                                    ClinicRepository repository) {
        this.dialog = dialog;
        this.patient = patient;
        this.repository = repository;

        // Listens for repository changes so the clinical profile stays updated.
        Runnable listener = this::refreshProfileView;
        this.repository.addChangeListener(listener);

        // Removes the listener when the dialog is closed to prevent unnecessary updates.
        dialog.setOnHidden(e -> this.repository.removeChangeListener(listener));

        // Connects the buttons and table actions to their corresponding methods.
        wireActions();

        // Loads the patient's medical history from the database.
        loadMedicalHistory();
    }

    // Connects the buttons and delete actions to their event handlers.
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

    // Reads the patient's medical history from the database and refreshes the profile.
    private void loadMedicalHistory() {
        try {
            repository.loadPatientMedicalHistory(patient);
            refreshProfileView();

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to load medical history: " + e.getMessage());
        }
    }

    // Updates the patient's information and medical history tables in the dialog.
    private void refreshProfileView() {
        // Displays the patient's name and sex in the header.
        dialog.getPatientHeaderLabel().setText(
                patient.getFullName() + " (" + patient.getSex() + ")");

        MedicalHistory history = patient.getMedicalHistory();

        if (history == null) {
            return;
        }

        // Converts the patient's medical history values into readable text.
        String blood = (patient.getBloodType() == null || patient.getBloodType().isEmpty())
                ? "—" : patient.getBloodType();

        String smoking = history.getSmokingStatus() ? "Yes" : "No";
        String alcohol = history.getAlcoholUse() ? "Yes" : "No";
        String pregnant = history.getIsPregnant() ? "Yes" : "No";

        dialog.getHistorySummaryLabel().setText(
                "Blood Type: " + blood
                        + " | Smoking: " + smoking
                        + " | Alcohol: " + alcohol
                        + " | Pregnant: " + pregnant
        );

        // Displays the patient's allergies, conditions, medications, and past surgeries.
        dialog.getAllergyTable().getItems().setAll(history.getAllergies());
        dialog.getConditionTable().getItems().setAll(history.getConditions());
        dialog.getMedicationTable().getItems().setAll(history.getMedications());
        dialog.getSurgeryTable().getItems().setAll(history.getSurgeries());
    }


    // ================= ALLERGIES =================

    // Adds a new allergy to the patient's medical history.
    private void handleAddAllergy() {
        try {
            String allergen = dialog.getAllergenField().getText();
            String severityStr = dialog.getAllergySeverityBox().getValue();
            String reaction = dialog.getReactionField().getText();
            String notes = dialog.getAllergyNotesField().getText();

            if (severityStr == null) {
                showAlert(Alert.AlertType.WARNING, "Missing Field",
                        "Please select a severity level.");
                return;
            }

            // Creates an allergy with a temporary ID. The repository handles saving it.
            Allergy draft = new Allergy(
                    0,
                    allergen,
                    Severity.valueOf(severityStr.toUpperCase()),
                    reaction,
                    notes
            );

            repository.addAllergy(patient, draft);

            // Clears the fields after the allergy has been saved successfully.
            dialog.getAllergenField().clear();
            dialog.getReactionField().clear();
            dialog.getAllergyNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to save allergy: " + e.getMessage());
        }
    }

    // Deletes the selected allergy from the patient's medical history.
    private void handleDeleteAllergy(Allergy allergy) {
        if (allergy == null) {
            return;
        }

        try {
            repository.deleteAllergy(patient, allergy);

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to delete allergy: " + e.getMessage());
        }
    }


    // ================= MEDICAL CONDITIONS =================

    // Adds a new medical condition to the patient's medical history.
    private void handleAddCondition() {
        try {
            String name = dialog.getConditionNameField().getText();
            LocalDate date = dialog.getConditionDatePicker().getValue();
            String severityStr = dialog.getConditionSeverityBox().getValue();
            String notes = dialog.getConditionNotesField().getText();

            // Converts the selected severity into a Severity enum value.
            Severity severity = (severityStr == null)
                    ? null : Severity.valueOf(severityStr.toUpperCase());

            // Creates a medical condition with a temporary ID. The repository handles saving it.
            MedicalCondition draft = new MedicalCondition(
                    0,
                    name,
                    date,
                    severity,
                    notes
            );

            repository.addMedicalCondition(patient, draft);

            // Clears the fields after the condition has been saved successfully.
            dialog.getConditionNameField().clear();
            dialog.getConditionDatePicker().setValue(null);
            dialog.getConditionNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to save condition: " + e.getMessage());
        }
    }

    // Deletes the selected medical condition from the patient's medical history.
    private void handleDeleteCondition(MedicalCondition condition) {
        if (condition == null) {
            return;
        }

        try {
            repository.deleteMedicalCondition(patient, condition);

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to delete condition: " + e.getMessage());
        }
    }


    // ================= MEDICATIONS =================

    // Adds a new medication to the patient's medical history.
    private void handleAddMedication() {
        try {
            String name = dialog.getMedicationNameField().getText();
            String dosage = dialog.getDosageField().getText();
            String frequency = dialog.getFrequencyField().getText();
            LocalDate startDate = dialog.getMedicationStartDatePicker().getValue();
            String notes = dialog.getMedicationNotesField().getText();

            // Creates a medication with a temporary ID. The repository handles saving it.
            Medication draft = new Medication(
                    0,
                    name,
                    dosage,
                    frequency,
                    startDate,
                    notes
            );

            repository.addMedication(patient, draft);

            // Clears the fields after the medication has been saved successfully.
            dialog.getMedicationNameField().clear();
            dialog.getDosageField().clear();
            dialog.getFrequencyField().clear();
            dialog.getMedicationStartDatePicker().setValue(null);
            dialog.getMedicationNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to save medication: " + e.getMessage());
        }
    }

    // Deletes the selected medication from the patient's medical history.
    private void handleDeleteMedication(Medication medication) {
        if (medication == null) {
            return;
        }

        try {
            repository.deleteMedication(patient, medication);

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to delete medication: " + e.getMessage());
        }
    }


    // ================= PAST SURGERIES =================

    // Adds a new surgery record to the patient's medical history.
    private void handleAddSurgery() {
        try {
            String procedureName = dialog.getProcedureNameField().getText();
            LocalDate date = dialog.getSurgeryDatePicker().getValue();
            String hospital = dialog.getHospitalNameField().getText();
            String notes = dialog.getSurgeryNotesField().getText();

            // Creates a surgery record with a temporary ID. The repository handles saving it.
            PatientPastSurgery draft = new PatientPastSurgery(
                    0,
                    procedureName,
                    date,
                    hospital,
                    notes
            );

            repository.addSurgery(patient, draft);

            // Clears the fields after the surgery record has been saved successfully.
            dialog.getProcedureNameField().clear();
            dialog.getSurgeryDatePicker().setValue(null);
            dialog.getHospitalNameField().clear();
            dialog.getSurgeryNotesField().clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to save surgery: " + e.getMessage());
        }
    }

    // Deletes the selected surgery record from the patient's medical history.
    private void handleDeleteSurgery(PatientPastSurgery surgery) {
        if (surgery == null) {
            return;
        }

        try {
            repository.deleteSurgery(patient, surgery);

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Unable to delete surgery: " + e.getMessage());
        }
    }


    // ================= ALERT HELPERS =================

    // Displays an alert dialog with the specified type, title, and message.
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
