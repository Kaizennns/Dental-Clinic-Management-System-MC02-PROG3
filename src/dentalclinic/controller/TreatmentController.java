package dentalclinic.controller;

import dentalclinic.view.TreatmentsView;

import javafx.scene.control.Alert;
import dentalclinic.view.dialog.AddTreatmentDialog;

import java.util.ArrayList;
import java.util.List;

public class TreatmentController {

    private final TreatmentsView view;

    private final List<String> treatments = new ArrayList<>();

    public TreatmentController(TreatmentsView view) {
        this.view = view;

        view.getAddProcedureBtn().setOnAction(e -> handleAddProcedure());

        view.getSearchField().textProperty().addListener(
            (observable, oldValue, newValue) -> handleSearch()
        );

        view.getStatusFilter().setOnAction(e -> handleSearch());

        view.getPatientFilter().setOnAction(e -> handleSearch());

        view.setOnDeleteAction(this::handleDeleteTreatment);
    }

   private void handleAddProcedure() {
    AddTreatmentDialog dialog = new AddTreatmentDialog();

    // Temporary choices until database integration
    dialog.getPatientBox().getItems().addAll("Patient 1", "Patient 2");
    dialog.getRecordBox().getItems().addAll("Record 1", "Record 2");
    dialog.getDiagnosisBox().getItems().addAll("Diagnosis 1", "Diagnosis 2");

    dialog.showAndWait().ifPresent(response -> {
        if (response.getButtonData()
                == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            String patient = dialog.getPatientBox().getValue();
            String record = dialog.getRecordBox().getValue();
            String diagnosis = dialog.getDiagnosisBox().getValue();
            String tooth = dialog.getToothNumberField().getText();
            String treatmentName = dialog.getTreatmentNameField().getText();
            java.time.LocalDate date = dialog.getTreatmentDatePicker().getValue();
            String plannedCost = dialog.getPlannedCostField().getText();
            String actualCost = dialog.getActualCostField().getText();
            String status = dialog.getTreatmentStatusBox().getValue();
            String description = dialog.getTreatmentDescriptionField().getText();

            if (patient == null || record == null
                    || treatmentName.isBlank() || date == null
                    || status == null) {
                new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields."
                ).showAndWait();
                return;
            }

            try {
                int toothNumber = tooth.isBlank()
                        ? 0 : Integer.parseInt(tooth);

                double planned = Double.parseDouble(plannedCost);
                double actual = Double.parseDouble(actualCost);

                if ((!tooth.isBlank() && (toothNumber < 1 || toothNumber > 32))
                || planned < 0 || actual < 0) {
                    throw new IllegalArgumentException();
                    }

                String treatment = (treatments.size() + 1)
                        + " | " + patient
                        + " | " + record + " / "
                        + (diagnosis == null ? "No diagnosis" : diagnosis)
                        + " | " + (toothNumber == 0 ? "Full mouth" : toothNumber)
                        + " | " + treatmentName
                        + " | " + description
                        + " | " + date
                        + " | " + String.format("%.2f", planned)
                        + " | " + String.format("%.2f", actual)
                        + " | " + status;

                treatments.add(treatment);

                handleSearch();

                new Alert(Alert.AlertType.INFORMATION,
                    "Treatment added successfully!"
                ).showAndWait();

            } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.WARNING,
                    "Please enter valid tooth numbers and costs."
                ).showAndWait();
            }
        }
    });
}

    private void handleSearch() {
    String keyword = view.getSearchField().getText().toLowerCase().trim();

    String selectedPatient = view.getPatientFilter().getValue();
    String selectedStatus = view.getStatusFilter().getValue();

    List<String> results = new ArrayList<>();

    for (String treatment : treatments) {

        boolean matchesSearch =
            treatment.toLowerCase().contains(keyword);

        String[] details = treatment.split(" \\| ");

        boolean matchesPatient =
            selectedPatient == null
            || selectedPatient.equalsIgnoreCase("All patients")
            || (details.length > 1
                && details[1].equalsIgnoreCase(selectedPatient));

        boolean matchesStatus =
            selectedStatus == null
            || selectedStatus.equalsIgnoreCase("All statuses")
            || (details.length > 9
                && details[9].equalsIgnoreCase(selectedStatus));

        if (matchesSearch && matchesPatient && matchesStatus) {
            results.add(treatment);
        }
    }

    view.getTreatmentsTable().getItems().setAll(results);
}
    private void handleDeleteTreatment(String treatmentInfo) {
    treatments.remove(treatmentInfo);

    handleSearch();

    new Alert(Alert.AlertType.INFORMATION,
        "Treatment deleted successfully!"
    ).showAndWait();
}
}