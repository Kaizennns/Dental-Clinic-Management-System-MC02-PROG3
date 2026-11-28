package dentalclinic.view.dialog;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class LogDiagnosisDialog extends Dialog<ButtonType> {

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
        setTitle("Log Dental Diagnosis & Tooth Finding");
        setHeaderText("Record a DentalDiagnosis and update Tooth condition/notes");

        ButtonType saveBtnType = new ButtonType("Save Finding", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select Dental Record (recordID)");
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

        grid.add(new Label("Dental Record *:"), 0, 0);    grid.add(recordBox, 1, 0);
        grid.add(new Label("Tooth # (1–32) *:"), 0, 1);   grid.add(toothNumberField, 1, 1);
        grid.add(new Label("Tooth Condition *:"), 0, 2);  grid.add(toothConditionBox, 1, 2);
        grid.add(new Label("Tooth Notes:"), 0, 3);        grid.add(toothNotesField, 1, 3);
        grid.add(new Label("Diagnosis Name *:"), 0, 4);   grid.add(conditionNameField, 1, 4);
        grid.add(new Label("Diagnosis Date *:"), 0, 5);   grid.add(diagnosisDatePicker, 1, 5);
        grid.add(new Label("Severity *:"), 0, 6);         grid.add(severityBox, 1, 6);
        grid.add(new Label("Diagnosis Status *:"), 0, 7); grid.add(diagnosisStatusBox, 1, 7);
        grid.add(new Label("Diagnosis Notes:"), 0, 8);    grid.add(diagnosisNotesArea, 1, 8);

        getDialogPane().setContent(grid);
    }

    public ComboBox<String> getRecordBox() { return recordBox; }
    public TextField getToothNumberField() { return toothNumberField; }
    public ComboBox<String> getToothConditionBox() { return toothConditionBox; }
    public TextField getToothNotesField() { return toothNotesField; }
    public TextField getConditionNameField() { return conditionNameField; }
    public DatePicker getDiagnosisDatePicker() { return diagnosisDatePicker; }
    public ComboBox<String> getSeverityBox() { return severityBox; }
    public ComboBox<String> getDiagnosisStatusBox() { return diagnosisStatusBox; }
    public TextArea getDiagnosisNotesArea() { return diagnosisNotesArea; }
}