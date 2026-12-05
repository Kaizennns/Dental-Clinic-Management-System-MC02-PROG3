package dentalclinic.controller;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.*;
import dentalclinic.model.enums.TreatmentStatus;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.TreatmentsView;
import dentalclinic.view.dialog.AddTreatmentDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class TreatmentController {

    private final TreatmentsView view;
    private final ClinicRepository repository;
    private final ArrayList<String> treatments = new ArrayList<>();

    public TreatmentController(TreatmentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        this.repository.addChangeListener(this::loadTreatmentData);

        view.getAddProcedureBtn().setOnAction(e -> handleAddProcedure());
        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        view.getStatusFilter().setOnAction(e -> handleSearch());
        view.getPatientFilter().setOnAction(e -> handleSearch());
        view.setOnDeleteAction(this::handleDeleteTreatment);

        loadTreatmentData();
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    private void loadTreatmentData() {
        try {
            treatments.clear();

            for (DentalRecord record : repository.getDentalRecords()) {
                String patientName = record.getPatient().getFirstName() + " " + record.getPatient().getLastName();
                String recordText = record.getRecordID() + " / " + repository.getRecordPrimaryDiagnosisName(record.getRecordID());

                for (Treatment treatment : record.getTreatments()) {
                    String toothNumbers = repository.getToothNumbersForTreatment(treatment.getTreatmentID());
                    String formattedCost = String.format("%.2f", treatment.computeCost());

                    treatments.add(treatment.getTreatmentID()
                            + " | " + patientName
                            + " | " + recordText
                            + " | " + toothNumbers
                            + " | " + treatment.getTreatmentName()
                            + " | " + treatment.getTreatmentDescription()
                            + " | " + treatment.getTreatmentDate()
                            + " | " + formattedCost
                            + " | " + formattedCost
                            + " | " + treatment.getTreatmentStatus().name());
                }
            }
            handleSearch();
        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR, "Failed to load treatment data: " + ex.getMessage());
        }
    }

    private void fillRecordBox(AddTreatmentDialog dialog, int patientID) {
        dialog.getRecordBox().getItems().clear();
        dialog.getRecordBox().setValue(null);
        dialog.getDiagnosisBox().getItems().clear();
        dialog.getDiagnosisBox().setValue(null);

        for (DentalRecord record : repository.getDentalRecords()) {
            if (record.getPatient().getPersonID() == patientID) {
                dialog.getRecordBox().getItems().add(record.getRecordID() + " | "
                        + record.getPatient().getFirstName() + " " + record.getPatient().getLastName());
            }
        }
    }

    private void fillDiagnosisBox(AddTreatmentDialog dialog, int recordID) {
        dialog.getDiagnosisBox().getItems().clear();
        dialog.getDiagnosisBox().setValue(null);

        try {
            for (DentalDiagnosis diagnosis : repository.getDiagnosesForRecord(recordID)) {
                dialog.getDiagnosisBox().getItems().add(diagnosis.getDiagnosisID() + " | " + diagnosis.getConditionName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleAddProcedure() {
        AddTreatmentDialog dialog = new AddTreatmentDialog();

        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getPersonID() + " | " + patient.getFirstName() + " " + patient.getLastName());
        }

        dialog.getPatientBox().setOnAction(e -> {
            String val = dialog.getPatientBox().getValue();
            if (val != null) fillRecordBox(dialog, Integer.parseInt(val.split(" \\| ")[0]));
        });

        dialog.getRecordBox().setOnAction(e -> {
            String val = dialog.getRecordBox().getValue();
            if (val != null) fillDiagnosisBox(dialog, Integer.parseInt(val.split(" \\| ")[0]));
        });

        dialog.getDiagnosisBox().setOnAction(e -> {
            String val = dialog.getDiagnosisBox().getValue();
            if (val != null) {
                int diagnosisID = Integer.parseInt(val.split(" \\| ")[0]);
                try {
                    ArrayList<Integer> teeth = repository.getToothNumbersForDiagnosis(diagnosisID);
                    if (!teeth.isEmpty()) {
                        dialog.getToothNumberField().setText(String.valueOf(teeth.get(0)));
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            String patientValue = dialog.getPatientBox().getValue();
            String recordValue = dialog.getRecordBox().getValue();
            String treatmentType = dialog.getTreatmentTypeBox().getValue();
            String toothText = dialog.getToothNumberField().getText();
            String treatmentName = dialog.getTreatmentNameField().getText();
            LocalDate date = dialog.getTreatmentDatePicker().getValue();
            String statusValue = dialog.getTreatmentStatusBox().getValue();
            String description = dialog.getTreatmentDescriptionField().getText();
            String notes = dialog.getNotesArea().getText();

            if (patientValue == null || recordValue == null || treatmentType == null
                    || treatmentName == null || treatmentName.isBlank()
                    || date == null || statusValue == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                int patientID = Integer.parseInt(patientValue.split(" \\| ")[0]);
                int recordID = Integer.parseInt(recordValue.split(" \\| ")[0]);

                Integer toothNumber = (toothText != null && !toothText.isBlank())
                        ? Integer.parseInt(toothText.trim())
                        : null;

                // Filling and Extraction operate on a specific tooth
                if (("Filling".equals(treatmentType) || "Extraction".equals(treatmentType)) && toothNumber == null) {
                    showAlert(Alert.AlertType.WARNING, treatmentType + " requires a tooth number (1–32).");
                    return;
                }

                Treatment treatment = switch (treatmentType) {
                    case "Cleaning" -> new Cleaning(
                            0, treatmentName.trim(), date, description, notes,
                            dialog.getCleaningTypeBox().getValue(),
                            dialog.getNicotineStainsCheck().isSelected()
                    );
                    case "Filling" -> new Filling(
                            0, treatmentName.trim(), date, description, notes,
                            dialog.getRestorationClassBox().getValue(),
                            dialog.getWithBaseCheck().isSelected()
                    );
                    case "Extraction" -> new Extraction(
                            0, treatmentName.trim(), date, description, notes,
                            dialog.getExtractionCategoryBox().getValue(),
                            dialog.getExtraAnesthesiaSpinner().getValue(),
                            dialog.getRequiresSuturingCheck().isSelected()
                    );
                    default -> throw new IllegalArgumentException("Unsupported treatment type: " + treatmentType);
                };

                TreatmentStatus status = switch (statusValue) {
                    case "Completed" -> TreatmentStatus.COMPLETED;
                    case "Cancelled" -> TreatmentStatus.CANCELLED;
                    default -> TreatmentStatus.PLANNED;
                };
                treatment.setTreatmentStatus(status);

                repository.addTreatmentToRecord(patientID, recordID, toothNumber, treatment);
                showAlert(Alert.AlertType.INFORMATION,
                        treatmentType + " added successfully! Computed Cost: ₱" + String.format("%.2f", treatment.computeCost()));

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Please enter a valid tooth number from 1 to 32.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                showAlert(Alert.AlertType.WARNING, ex.getMessage());
            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage());
            }
        });
    }

    private void handleSearch() {
        String keyword = view.getSearchField().getText().toLowerCase().trim();
        String selectedPatient = view.getPatientFilter().getValue();
        String selectedStatus = view.getStatusFilter().getValue();
        ArrayList<String> results = new ArrayList<>();

        for (String row : treatments) {
            boolean matchesSearch = row.toLowerCase().contains(keyword);
            String[] columns = row.split(" \\| ");
            boolean matchesPatient = selectedPatient == null
                    || selectedPatient.equalsIgnoreCase("All patients")
                    || columns[1].equalsIgnoreCase(selectedPatient);
            boolean matchesStatus = selectedStatus == null
                    || selectedStatus.equalsIgnoreCase("All statuses")
                    || columns[9].equalsIgnoreCase(selectedStatus);

            if (matchesSearch && matchesPatient && matchesStatus) {
                results.add(row);
            }
        }
        view.getTreatmentsTable().getItems().setAll(results);
    }

    private void handleDeleteTreatment(String treatmentInfo) {
        try {
            int treatmentID = Integer.parseInt(treatmentInfo.split(" \\| ")[0].trim());
            repository.deleteTreatment(treatmentID);
            showAlert(Alert.AlertType.INFORMATION, "Treatment deleted successfully!");
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid treatment ID.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage());
        }
    }
}