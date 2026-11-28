package dentalclinic.view.dialog;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class AddTreatmentDialog extends Dialog<ButtonType> {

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
        setHeaderText("Record a clinical Treatment linked to a DentalRecord & DentalDiagnosis");

        ButtonType saveBtnType = new ButtonType("Save Treatment", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select Patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select Dental Record (recordID)");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        diagnosisBox = new ComboBox<>();
        diagnosisBox.setPromptText("Select Diagnosis (dentalDiagnosisID - Optional)");
        diagnosisBox.setMaxWidth(Double.MAX_VALUE);

        toothNumberField = new TextField();
        toothNumberField.setPromptText("1–32 (leave blank for full mouth)");

        treatmentNameField = new TextField();
        treatmentNameField.setPromptText("e.g. Composite Resin Restoration");

        treatmentDatePicker = new DatePicker(LocalDate.now());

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

        grid.add(new Label("Patient *:"), 0, 0);          grid.add(patientBox, 1, 0);
        grid.add(new Label("Dental Record *:"), 0, 1);    grid.add(recordBox, 1, 1);
        grid.add(new Label("Diagnosis (FK):"), 0, 2);     grid.add(diagnosisBox, 1, 2);
        grid.add(new Label("Tooth # (1–32):"), 0, 3);     grid.add(toothNumberField, 1, 3);
        grid.add(new Label("Treatment Name *:"), 0, 4);   grid.add(treatmentNameField, 1, 4);
        grid.add(new Label("Treatment Date *:"), 0, 5);   grid.add(treatmentDatePicker, 1, 5);
        grid.add(new Label("Planned Cost (₱):"), 0, 6);   grid.add(plannedCostField, 1, 6);
        grid.add(new Label("Actual Cost (₱):"), 0, 7);    grid.add(actualCostField, 1, 7);
        grid.add(new Label("Status *:"), 0, 8);           grid.add(treatmentStatusBox, 1, 8);
        grid.add(new Label("Description:"), 0, 9);        grid.add(treatmentDescriptionField, 1, 9);
        grid.add(new Label("Notes:"), 0, 10);             grid.add(notesArea, 1, 10);

        getDialogPane().setContent(grid);
    }

    public ComboBox<String> getPatientBox() { return patientBox; }
    public ComboBox<String> getRecordBox() { return recordBox; }
    public ComboBox<String> getDiagnosisBox() { return diagnosisBox; }
    public TextField getToothNumberField() { return toothNumberField; }
    public TextField getTreatmentNameField() { return treatmentNameField; }
    public DatePicker getTreatmentDatePicker() { return treatmentDatePicker; }
    public TextField getPlannedCostField() { return plannedCostField; }
    public TextField getActualCostField() { return actualCostField; }
    public ComboBox<String> getTreatmentStatusBox() { return treatmentStatusBox; }
    public TextField getTreatmentDescriptionField() { return treatmentDescriptionField; }
    public TextArea getNotesArea() { return notesArea; }
}