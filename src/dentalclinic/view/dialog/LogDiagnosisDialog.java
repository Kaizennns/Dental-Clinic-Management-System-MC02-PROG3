
package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class LogDiagnosisDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // Allows the user to select the dental record associated with the diagnosis
    private ComboBox<String> recordBox;

    // Input controls for identifying the tooth and recording its condition
    private TextField toothNumberField;
    private ComboBox<String> toothConditionBox;
    private TextField toothNotesField;

    // Input controls for recording the diagnosis details
    private TextField conditionNameField;
    private DatePicker diagnosisDatePicker;
    private ComboBox<String> severityBox;
    private ComboBox<String> diagnosisStatusBox;
    private TextArea diagnosisNotesArea;

    // Creates the diagnosis dialog and initializes its buttons and form
    public LogDiagnosisDialog() {
        setTitle("Log Finding");
        setHeaderText("Record a diagnosis and update the tooth's condition");

        // Adds Cancel and Save Finding buttons to the dialog
        saveBtnType = new ButtonType("Save Finding", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    // Creates and arranges the input controls used to record a diagnosis
    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        // Allows the user to select the dental record where the finding will be recorded
        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select dental record");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        // Accepts the toothNumber being examined
        toothNumberField = new TextField("1"); // default

        // Provides the available tooth conditions and sets Carious as the default
        toothConditionBox = new ComboBox<>();
        toothConditionBox.getItems().addAll("Healthy", "Carious", "Filled", "Crowned", "Root Canal Treated", "Impacted", "Missing");
        toothConditionBox.setValue("Carious");
        toothConditionBox.setMaxWidth(Double.MAX_VALUE);

        // Accepts additional notes about the selected tooth
        toothNotesField = new TextField();
        toothNotesField.setPromptText("Tooth-specific anatomical/clinical note");

        // Accepts the name or description of the diagnosis
        conditionNameField = new TextField();
        conditionNameField.setPromptText("e.g. Deep Occlusal Caries");

        // Sets the diagnosis date to the current date by default
        diagnosisDatePicker = new DatePicker(LocalDate.now());
        diagnosisDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Provides the available diagnosis severity levels and sets Moderate as the default
        severityBox = new ComboBox<>();
        severityBox.getItems().addAll("Mild", "Moderate", "High / Severe");
        severityBox.setValue("Moderate");
        severityBox.setMaxWidth(Double.MAX_VALUE);

        // Provides the available diagnosis statuses and sets Active as the default.
        diagnosisStatusBox = new ComboBox<>();
        diagnosisStatusBox.getItems().addAll("Active", "Monitoring", "Resolved");
        diagnosisStatusBox.setValue("Active");
        diagnosisStatusBox.setMaxWidth(Double.MAX_VALUE);

        // Accepts additional findings and notes about the diagnosis.
        diagnosisNotesArea = new TextArea();
        diagnosisNotesArea.setPromptText("Diagnosis findings & notes...");
        diagnosisNotesArea.setPrefRowCount(2);

        // Adds each input control to the form with its corresponding label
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

    // --- GETTERS ---

    // Returns the Save button type
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the ComboBox used to select the dental record
    public ComboBox<String> getRecordBox() {
        return recordBox;
    }

    // Returns the field used to retrieve the tooth number
    public TextField getToothNumberField() {
        return toothNumberField;
    }

    // Returns the controls used to retrieve the tooth's condition and notes
    public ComboBox<String> getToothConditionBox() {
        return toothConditionBox;
    }

    public TextField getToothNotesField() {
        return toothNotesField;
    }

    // Returns the controls used to retrieve the diagnosis name and date
    public TextField getConditionNameField() {
        return conditionNameField;
    }

    public DatePicker getDiagnosisDatePicker() {
        return diagnosisDatePicker;
    }

    // Returns the controls used to retrieve the diagnosis severity and status
    public ComboBox<String> getSeverityBox() {
        return severityBox;
    }

    public ComboBox<String> getDiagnosisStatusBox() {
        return diagnosisStatusBox;
    }

    // Returns the text area used to retrieve additional diagnosis findings and notes
    public TextArea getDiagnosisNotesArea() {
        return diagnosisNotesArea;
    }
}
