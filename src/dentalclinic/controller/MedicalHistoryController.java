
package dentalclinic.controller;

import java.time.LocalDate;

import dentalclinic.view.dialog.PatientClinicalProfileDialog;
import javafx.scene.control.Alert;

public class MedicalHistoryController {

    private final PatientClinicalProfileDialog view;

    public MedicalHistoryController(PatientClinicalProfileDialog view) {
        this.view = view;

        view.getAddAllergyBtn().setOnAction(e -> handleAddAllergy());
        view.getAddConditionBtn().setOnAction(e -> handleAddCondition());
        view.getAddMedicationBtn().setOnAction(e -> handleAddMedication());
        view.getAddSurgeryBtn().setOnAction(e -> handleAddSurgery());
    }

    private void handleAddAllergy() {
    String allergen = view.getAllergenField().getText();
    String severity = view.getAllergySeverityBox().getValue();
    String reaction = view.getReactionField().getText();
    LocalDate date = view.getAllergyDatePicker().getValue();
    String notes = view.getAllergyNotesField().getText();

    if (allergen.isBlank() || date == null || severity == null) {
        new Alert(Alert.AlertType.WARNING,
            "Please enter the allergen, severity, and date."
        ).showAndWait();
        return;
    }

    String allergyInfo = allergen + " | "
            + severity + " | "
            + reaction + " | "
            + date + " | "
            + notes;

    view.getAllergyTable().getItems().add(allergyInfo);

    view.getAllergenField().clear();
    view.getReactionField().clear();
    view.getAllergyNotesField().clear();
    view.getAllergyDatePicker().setValue(null);

    new Alert(Alert.AlertType.INFORMATION,
        "Allergy added successfully!"
    ).showAndWait();
}

   private void handleAddCondition() {
    String condition = view.getConditionNameField().getText();
    LocalDate date = view.getConditionDatePicker().getValue();
    String status = view.getConditionStatusBox().getValue();
    String notes = view.getConditionNotesField().getText();

    if (condition.isBlank() || date == null || status == null) {
        new Alert(Alert.AlertType.WARNING,
            "Please enter the condition, diagnosis date, and status."
        ).showAndWait();
        return;
    }

    String conditionInfo = condition + " | "
            + date + " | "
            + status + " | "
            + notes;

    view.getConditionTable().getItems().add(conditionInfo);

    view.getConditionNameField().clear();
    view.getConditionDatePicker().setValue(null);
    view.getConditionNotesField().clear();
    view.getConditionStatusBox().setValue("Active");

    new Alert(Alert.AlertType.INFORMATION,
        "Medical condition added successfully!"
    ).showAndWait();
}

    private void handleAddMedication() {
    String medication = view.getMedicationNameField().getText();
    String dosage = view.getDosageField().getText();

    if (medication.isBlank() || dosage.isBlank()) {
        new Alert(Alert.AlertType.WARNING,
            "Please enter the medication name and dosage."
        ).showAndWait();
        return;
    }

    String medicationInfo = medication + " | " + dosage;

    view.getMedicationTable().getItems().add(medicationInfo);

    view.getMedicationNameField().clear();
    view.getDosageField().clear();

    new Alert(Alert.AlertType.INFORMATION,
        "Medication added successfully!"
    ).showAndWait();
}

    private void handleAddSurgery() {
    String procedure = view.getProcedureNameField().getText();
    LocalDate date = view.getSurgeryDatePicker().getValue();

    if (procedure.isBlank() || date == null) {
        new Alert(Alert.AlertType.WARNING,
            "Please enter the procedure name and surgery date."
        ).showAndWait();
        return;
    }

    String surgeryInfo = procedure + " | " + date;

    view.getSurgeryTable().getItems().add(surgeryInfo);

    view.getProcedureNameField().clear();
    view.getSurgeryDatePicker().setValue(null);

    new Alert(Alert.AlertType.INFORMATION,
        "Surgery record added successfully!"
    ).showAndWait();
}
}
