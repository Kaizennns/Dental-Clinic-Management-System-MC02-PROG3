package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class AddTreatmentDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;
    private ComboBox<String> diagnosisBox;
    private TextField toothNumberField;
    private TextField treatmentNameField;
    private DatePicker treatmentDatePicker;
    private TextField plannedCostField;
    private TextField actualCostField;
    private ComboBox<String> treatmentStatusBox;
    private TextField treatmentDescriptionField;
    private TextArea notesArea;

    public AddTreatmentDialog() {
        setTitle("Add Treatment / Procedure");
        setHeaderText("Record a treatment for a patient's dental record");

        saveBtnType = new ButtonType("Save Treatment", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select dental record");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        diagnosisBox = new ComboBox<>();
        diagnosisBox.setPromptText("Select diagnosis (optional)");
        diagnosisBox.setMaxWidth(Double.MAX_VALUE);

        toothNumberField = new TextField();
        toothNumberField.setPromptText("1–32 (leave blank for full mouth)");

        treatmentNameField = new TextField();
        treatmentNameField.setPromptText("e.g. Composite Resin Restoration");

        treatmentDatePicker = new DatePicker(LocalDate.now());
        treatmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        plannedCostField = new TextField("0.00");
        actualCostField = new TextField("0.00");

        treatmentStatusBox = new ComboBox<>();
        treatmentStatusBox.getItems().addAll("Planned", "Scheduled", "In Progress", "Completed", "Cancelled");
        treatmentStatusBox.setValue("Planned");
        treatmentStatusBox.setMaxWidth(Double.MAX_VALUE);

        treatmentDescriptionField = new TextField();
        treatmentDescriptionField.setPromptText("Procedure details & materials used");

        notesArea = new TextArea();
        notesArea.setPromptText("Post-op or clinical treatment notes...");
        notesArea.setPrefRowCount(2);

        UiStyle.addRow(grid, 0, "Patient *:", patientBox);
        UiStyle.addRow(grid, 1, "Dental Record *:", recordBox);
        UiStyle.addRow(grid, 2, "Diagnosis:", diagnosisBox);
        UiStyle.addRow(grid, 3, "Tooth # (1–32):", toothNumberField);
        UiStyle.addRow(grid, 4, "Treatment Name *:", treatmentNameField);
        UiStyle.addRow(grid, 5, "Treatment Date *:", treatmentDatePicker);
        UiStyle.addRow(grid, 6, "Planned Cost (₱):", plannedCostField);
        UiStyle.addRow(grid, 7, "Actual Cost (₱):", actualCostField);
        UiStyle.addRow(grid, 8, "Status *:", treatmentStatusBox);
        UiStyle.addRow(grid, 9, "Description:", treatmentDescriptionField);
        UiStyle.addRow(grid, 10, "Notes:", notesArea);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    public ComboBox<String> getPatientBox() {
        return patientBox;
    }

    public ComboBox<String> getRecordBox() {
        return recordBox;
    }

    public ComboBox<String> getDiagnosisBox() {
        return diagnosisBox;
    }

    public TextField getToothNumberField() {
        return toothNumberField;
    }

    public TextField getTreatmentNameField() {
        return treatmentNameField;
    }

    public DatePicker getTreatmentDatePicker() {
        return treatmentDatePicker;
    }

    public TextField getPlannedCostField() {
        return plannedCostField;
    }

    public TextField getActualCostField() {
        return actualCostField;
    }

    public ComboBox<String> getTreatmentStatusBox() {
        return treatmentStatusBox;
    }

    public TextField getTreatmentDescriptionField() {
        return treatmentDescriptionField;
    }

    public TextArea getNotesArea() {
        return notesArea;
    }
}