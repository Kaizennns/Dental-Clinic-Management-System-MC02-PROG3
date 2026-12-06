package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import dentalclinic.model.clinical.Treatment;
import dentalclinic.model.enums.CleaningType;
import dentalclinic.model.enums.ExtractionCategory;
import dentalclinic.model.enums.RestorationClass;
import dentalclinic.model.enums.TreatmentStatus;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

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

    // The type of procedure. The cost is computed by the chosen treatment class, so no cost is typed
    private ComboBox<String> treatmentTypeBox;

    // Filling details
    private ComboBox<String> restorationClassBox;
    private CheckBox withBaseCheck;
    private VBox fillingPane;

    // Cleaning details
    private ComboBox<String> cleaningTypeBox;
    private CheckBox nicotineStainsCheck;
    private VBox cleaningPane;

    // Extraction details
    private ComboBox<String> extractionCategoryBox;
    private TextField extraAnesthesiaField;
    private CheckBox suturingCheck;
    private VBox extractionPane;

    // UI components used to collect the treatment status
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

    // Overloaded constructor for editing an existing Treatment
    public AddTreatmentDialog(Treatment treatment) {
        setTitle("Edit Treatment / Procedure"); // Sets the title displayed on the dialog window
        setHeaderText("Update the details of this treatment"); // Sets the heading displayed inside the dialog

        // Creates a custom Save Changes button with an OK_DONE button role
        saveBtnType = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);

        // Adds the Cancel and Save Changes buttons to the dialog
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm(); // Creates and arranges the input fields inside the dialog

        populateFields(treatment); // Fills the input fields with the existing treatment information
    }

    // Populates the input fields with the information of an existing Treatment
    private void populateFields(Treatment treatment) {
        // Stops the method if no Treatment was provided
        if (treatment == null) {
            return;
        }

        // Lock the patient, dental record, diagnosis, tooth and treatment type
        // so an existing treatment isn't moved to another patient or changed into another type
        patientBox.setDisable(true);
        recordBox.setDisable(true);
        diagnosisBox.setDisable(true);
        toothNumberField.setDisable(true);
        treatmentTypeBox.setDisable(true);

        // Displays the treatment's name, date, description and notes
        treatmentNameField.setText(treatment.getTreatmentName());
        treatmentDatePicker.setValue(treatment.getTreatmentDate());
        treatmentDescriptionField.setText(treatment.getTreatmentDescription());
        notesArea.setText(treatment.getNotes());

        // Sets the treatment type and displays the details that belong to that type
        // Each treatment provides its own type-specific values in fixed positions through getSubtypeColumnValues()
        // 0 restorationClass, 1 withBase, 2 cleaningType, 3 hasNicotineStains,
        // 4 extractionCategory, 5 extraAnesthesiaCount, 6 requiresSuturing
        String type = treatment.getTypeName();
        Object[] details = treatment.getSubtypeColumnValues();

        treatmentTypeBox.setValue(type);

        if (type.equals("Filling") && details[0] != null) {
            restorationClassBox.setValue(details[0].toString().replace("_", " "));
            withBaseCheck.setSelected(Boolean.TRUE.equals(details[1]));

        } else if (type.equals("Cleaning") && details[2] != null) {
            cleaningTypeBox.setValue(details[2].toString());
            nicotineStainsCheck.setSelected(Boolean.TRUE.equals(details[3]));

        } else if (type.equals("Extraction") && details[4] != null) {
            extractionCategoryBox.setValue(details[4].toString().replace("_", " "));
            extraAnesthesiaField.setText(String.valueOf(details[5]));
            suturingCheck.setSelected(Boolean.TRUE.equals(details[6]));
        }

        showTypeDetails(); // Shows only the details of this treatment's type

        // Displays the treatment's current status
        treatmentStatusBox.setValue(formatStatus(treatment.getTreatmentStatus()));
    }

    // Converts a TreatmentStatus enum value into a String
    private String formatStatus(TreatmentStatus status) {
        if (status == TreatmentStatus.COMPLETED) {
            return "Completed";
        } else if (status == TreatmentStatus.CANCELLED) {
            return "Cancelled";
        }
        return "Planned";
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

        // Treatment type selection
        treatmentTypeBox = new ComboBox<>();
        treatmentTypeBox.getItems().addAll("Filling", "Cleaning", "Extraction");
        treatmentTypeBox.setValue("Filling");
        treatmentTypeBox.setMaxWidth(Double.MAX_VALUE);

        // Filling details (the choices come from the enum)
        restorationClassBox = new ComboBox<>();
        for (RestorationClass r : RestorationClass.values()) {
            restorationClassBox.getItems().add(r.name().replace("_", " "));
        }
        restorationClassBox.setValue(restorationClassBox.getItems().get(0));
        restorationClassBox.setMaxWidth(Double.MAX_VALUE);
        withBaseCheck = new CheckBox("With base");
        fillingPane = new VBox(6, restorationClassBox, withBaseCheck);

        // Cleaning details
        cleaningTypeBox = new ComboBox<>();
        for (CleaningType c : CleaningType.values()) {
            cleaningTypeBox.getItems().add(c.name());
        }
        cleaningTypeBox.setValue(cleaningTypeBox.getItems().get(0));
        cleaningTypeBox.setMaxWidth(Double.MAX_VALUE);
        nicotineStainsCheck = new CheckBox("Has nicotine stains");
        cleaningPane = new VBox(6, cleaningTypeBox, nicotineStainsCheck);

        // Extraction details
        extractionCategoryBox = new ComboBox<>();
        for (ExtractionCategory x : ExtractionCategory.values()) {
            extractionCategoryBox.getItems().add(x.name().replace("_", " "));
        }
        extractionCategoryBox.setValue(extractionCategoryBox.getItems().get(0));
        extractionCategoryBox.setMaxWidth(Double.MAX_VALUE);
        extraAnesthesiaField = new TextField("0");
        extraAnesthesiaField.setPromptText("Extra anesthesia count");
        suturingCheck = new CheckBox("Requires suturing");
        extractionPane = new VBox(6, extractionCategoryBox, extraAnesthesiaField, suturingCheck);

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

        // Only the details of the chosen treatment type are shown
        treatmentTypeBox.setOnAction(e -> showTypeDetails());
        showTypeDetails();

        // Adds the labels and their corresponding input fields to the GridPane
        // The first number represents the row followed by the label and its corresponding input control
        UiStyle.addRow(grid, 0, "Patient *:", patientBox);
        UiStyle.addRow(grid, 1, "Dental Record *:", recordBox);
        UiStyle.addRow(grid, 2, "Diagnosis:", diagnosisBox);
        UiStyle.addRow(grid, 3, "Tooth # (1–32):", toothNumberField);
        UiStyle.addRow(grid, 4, "Treatment Name *:", treatmentNameField);
        UiStyle.addRow(grid, 5, "Treatment Date *:", treatmentDatePicker);
        UiStyle.addRow(grid, 6, "Treatment Type *:", treatmentTypeBox);
        UiStyle.addRow(grid, 7, "Details:", new VBox(6, fillingPane, cleaningPane, extractionPane));
        UiStyle.addRow(grid, 8, "Status *:", treatmentStatusBox);
        UiStyle.addRow(grid, 9, "Description:", treatmentDescriptionField);
        UiStyle.addRow(grid, 10, "Notes:", notesArea);

        // Sets the GridPane as the main content of the dialog
        getDialogPane().setContent(grid);

        // Applies the predefined dialog styling and styles the Save and Cancel buttons
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Shows only the detail fields of the chosen treatment type based on the value inside treatmentType ComboBox
    private void showTypeDetails() {
        String type = treatmentTypeBox.getValue();

        fillingPane.setVisible("Filling".equals(type));
        fillingPane.setManaged("Filling".equals(type));

        cleaningPane.setVisible("Cleaning".equals(type));
        cleaningPane.setManaged("Cleaning".equals(type));

        extractionPane.setVisible("Extraction".equals(type));
        extractionPane.setManaged("Extraction".equals(type));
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

    public ComboBox<String> getTreatmentTypeBox() {
        return treatmentTypeBox;
    }

    public ComboBox<String> getRestorationClassBox() {
        return restorationClassBox;
    }

    public CheckBox getWithBaseCheck() {
        return withBaseCheck;
    }

    public ComboBox<String> getCleaningTypeBox() {
        return cleaningTypeBox;
    }

    public CheckBox getNicotineStainsCheck() {
        return nicotineStainsCheck;
    }

    public ComboBox<String> getExtractionCategoryBox() {
        return extractionCategoryBox;
    }

    public TextField getExtraAnesthesiaField() {
        return extraAnesthesiaField;
    }

    public CheckBox getSuturingCheck() {
        return suturingCheck;
    }
}