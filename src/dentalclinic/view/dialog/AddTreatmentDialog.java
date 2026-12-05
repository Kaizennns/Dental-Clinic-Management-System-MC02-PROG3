
package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class AddTreatmentDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // UI components used to select the patient, dental record, and diagnosis associated with the treatment
    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;
    private ComboBox<String> diagnosisBox;

    // UI components used to collect the tooth number and treatment information
    private TextField toothNumberField;
    private TextField treatmentNameField;
    private DatePicker treatmentDatePicker;

    // UI components used to collect the treatment costs and status
    private TextField plannedCostField;
    private TextField actualCostField;
    private ComboBox<String> treatmentStatusBox;

    // UI components used to collect additional treatment details and notes
    private TextField treatmentDescriptionField;
    private TextArea notesArea;

    // Constructor for creating a new Treatment
    public AddTreatmentDialog() {
        setTitle("Add Treatment / Procedure"); // Sets the title displayed on the dialog window
        setHeaderText("Record a treatment for a patient's dental record"); // Sets the heading displayed inside the dialog

        // Creates a custom Save Treatment button with an OK_DONE button role
        saveBtnType = new ButtonType("Save Treatment", ButtonBar.ButtonData.OK_DONE);

        // Adds the Cancel and Save buttons to the dialog
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm(); // Creates and arranges the input fields inside the dialog
    }

    // Creates and arranges the input fields used for recording a new Treatment
    private void buildForm() {

        // Uses a grid pane layout control
        GridPane grid = UiStyle.formGrid();

        // Creates the patient selection ComboBox
        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the dental record selection ComboBox
        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select dental record");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the diagnosis selection ComboBox
        diagnosisBox = new ComboBox<>();
        diagnosisBox.setPromptText("Select diagnosis (optional)");
        diagnosisBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the input field for the tooth number associated with the treatment
        toothNumberField = new TextField();
        toothNumberField.setPromptText("1–32 (leave blank for full mouth)");

        // Creates the input field for the treatment name
        treatmentNameField = new TextField();
        treatmentNameField.setPromptText("e.g. Composite Resin Restoration");

        // Creates a DatePicker for selecting the treatment date, with today's date as the default value
        treatmentDatePicker = new DatePicker(LocalDate.now());
        treatmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Creates the input fields for the planned and actual treatment costs with 0.00 as their default values
        plannedCostField = new TextField("0.00");
        actualCostField = new TextField("0.00");

        // Creates the treatment status selection ComboBox
        treatmentStatusBox = new ComboBox<>();

        // Adds the available treatment statuses to the ComboBox
        treatmentStatusBox.getItems().addAll("Planned", "Scheduled", "In Progress", "Completed", "Cancelled");

        treatmentStatusBox.setValue("Planned");
        treatmentStatusBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the input field for the treatment description
        treatmentDescriptionField = new TextField();
        treatmentDescriptionField.setPromptText("Procedure details & materials used");

        // Creates the input area for additional treatment notes
        notesArea = new TextArea();
        notesArea.setPromptText("Post-op or clinical treatment notes...");
        notesArea.setPrefRowCount(2); // Sets the preferred number of visible text rows

        // Adds the labels and their corresponding input fields to the GridPane
        // The first number represents the row followed by the label and its corresponding input control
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

        // Sets the GridPane as the main content of the dialog
        getDialogPane().setContent(grid);

        // Applies the predefined dialog styling and styles the Save and Cancel buttons
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Returns the custom Save button type
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the patient selection ComboBox
    public ComboBox<String> getPatientBox() {
        return patientBox;
    }

    // Returns the dental record selection ComboBox
    public ComboBox<String> getRecordBox() {
        return recordBox;
    }

    // Returns the diagnosis selection ComboBox
    public ComboBox<String> getDiagnosisBox() {
        return diagnosisBox;
    }

    // Returns the tooth number input field
    public TextField getToothNumberField() {
        return toothNumberField;
    }

    // Returns the treatment name input field
    public TextField getTreatmentNameField() {
        return treatmentNameField;
    }

    // Returns the treatment date DatePicker
    public DatePicker getTreatmentDatePicker() {
        return treatmentDatePicker;
    }

    // Returns the planned treatment cost input field
    public TextField getPlannedCostField() {
        return plannedCostField;
    }

    // Returns the actual treatment cost input field
    public TextField getActualCostField() {
        return actualCostField;
    }

    // Returns the treatment status selection ComboBox
    public ComboBox<String> getTreatmentStatusBox() {
        return treatmentStatusBox;
    }

    // Returns the treatment description input field
    public TextField getTreatmentDescriptionField() {
        return treatmentDescriptionField;
    }

    // Returns the treatment notes input area
    public TextArea getNotesArea() {
        return notesArea;
    }
}
