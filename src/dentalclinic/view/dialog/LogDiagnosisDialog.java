package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class LogDiagnosisDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private ComboBox<String> recordBox;
    private TextField toothNumberField;
    private ComboBox<String> toothConditionBox;
    private TextField toothNotesField;
    private TextField conditionNameField;
    private DatePicker diagnosisDatePicker;
    private ComboBox<String> severityBox;
    private ComboBox<String> diagnosisStatusBox;
    private TextArea diagnosisNotesArea;

    public LogDiagnosisDialog() {
        setTitle("Log Finding");
        setHeaderText("Record a diagnosis and update the tooth's condition");

        saveBtnType = new ButtonType("Save Finding", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select dental record");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        toothNumberField = new TextField("1");

        toothConditionBox = new ComboBox<>();
        toothConditionBox.getItems().addAll("Healthy", "Carious", "Filled", "Crowned", "Root Canal Treated", "Impacted", "Missing");
        toothConditionBox.setValue("Carious");
        toothConditionBox.setMaxWidth(Double.MAX_VALUE);

        toothNotesField = new TextField();
        toothNotesField.setPromptText("Tooth-specific anatomical/clinical note");

        conditionNameField = new TextField();
        conditionNameField.setPromptText("e.g. Deep Occlusal Caries");

        diagnosisDatePicker = new DatePicker(LocalDate.now());
        diagnosisDatePicker.setMaxWidth(Double.MAX_VALUE);

        severityBox = new ComboBox<>();
        severityBox.getItems().addAll("Mild", "Moderate", "High / Severe");
        severityBox.setValue("Moderate");
        severityBox.setMaxWidth(Double.MAX_VALUE);

        diagnosisStatusBox = new ComboBox<>();
        diagnosisStatusBox.getItems().addAll("Active", "Monitoring", "Resolved");
        diagnosisStatusBox.setValue("Active");
        diagnosisStatusBox.setMaxWidth(Double.MAX_VALUE);

        diagnosisNotesArea = new TextArea();
        diagnosisNotesArea.setPromptText("Diagnosis findings & notes...");
        diagnosisNotesArea.setPrefRowCount(2);

        UiStyle.addRow(grid, 0, "Dental Record *:", recordBox);
        UiStyle.addRow(grid, 1, "Tooth # (1–32) *:", toothNumberField);
        UiStyle.addRow(grid, 2, "Tooth Condition *:", toothConditionBox);
        UiStyle.addRow(grid, 3, "Tooth Notes:", toothNotesField);
        UiStyle.addRow(grid, 4, "Diagnosis Name *:", conditionNameField);
        UiStyle.addRow(grid, 5, "Diagnosis Date *:", diagnosisDatePicker);
        UiStyle.addRow(grid, 6, "Severity *:", severityBox);
        UiStyle.addRow(grid, 7, "Diagnosis Status *:", diagnosisStatusBox);
        UiStyle.addRow(grid, 8, "Diagnosis Notes:", diagnosisNotesArea);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    public ComboBox<String> getRecordBox() {
        return recordBox;
    }

    public TextField getToothNumberField() {
        return toothNumberField;
    }

    public ComboBox<String> getToothConditionBox() {
        return toothConditionBox;
    }

    public TextField getToothNotesField() {
        return toothNotesField;
    }

    public TextField getConditionNameField() {
        return conditionNameField;
    }

    public DatePicker getDiagnosisDatePicker() {
        return diagnosisDatePicker;
    }

    public ComboBox<String> getSeverityBox() {
        return severityBox;
    }

    public ComboBox<String> getDiagnosisStatusBox() {
        return diagnosisStatusBox;
    }

    public TextArea getDiagnosisNotesArea() {
        return diagnosisNotesArea;
    }
}