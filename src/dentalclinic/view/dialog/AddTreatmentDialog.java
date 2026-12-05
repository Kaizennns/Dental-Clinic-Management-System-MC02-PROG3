package dentalclinic.view.dialog;

import dentalclinic.model.clinical.Cleaning;
import dentalclinic.model.clinical.Extraction;
import dentalclinic.model.clinical.Filling;
import dentalclinic.model.enums.CleaningType;
import dentalclinic.model.enums.ExtractionCategory;
import dentalclinic.model.enums.RestorationClass;
import dentalclinic.view.UiStyle;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class AddTreatmentDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // UI components used to select the patient, dental record, and diagnosis associated with the treatment
    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;
    private ComboBox<String> diagnosisBox;

    // UI components used to select the treatment type and collect shared treatment information
    private ComboBox<String> treatmentTypeBox;
    private TextField toothNumberField;
    private TextField treatmentNameField;
    private DatePicker treatmentDatePicker;

    // Container used to hold the subtype-specific controls for the selected treatment type
    private VBox subtypeContainer;

    // UI components used to collect cleaning-specific options
    private ComboBox<CleaningType> cleaningTypeBox;
    private CheckBox nicotineStainsCheck;

    // UI components used to collect filling-specific options
    private ComboBox<RestorationClass> restorationClassBox;
    private CheckBox withBaseCheck;

    // UI components used to collect extraction-specific options
    private ComboBox<ExtractionCategory> extractionCategoryBox;
    private Spinner<Integer> extraAnesthesiaSpinner;
    private CheckBox requiresSuturingCheck;

    // UI components used to display the computed treatment cost and select the treatment status
    private TextField computedCostField;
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

        // Creates the treatment type selection ComboBox with Cleaning as the default option
        treatmentTypeBox = new ComboBox<>();
        treatmentTypeBox.getItems().addAll("Cleaning", "Filling", "Extraction");
        treatmentTypeBox.setValue("Cleaning");
        treatmentTypeBox.setMaxWidth(Double.MAX_VALUE);

        // Creates the input field for the tooth number associated with the treatment
        toothNumberField = new TextField();
        toothNumberField.setPromptText("1–32 (required for Filling / Extraction)");

        // Creates the input field for the treatment name
        treatmentNameField = new TextField("Oral Prophylaxis");
        treatmentNameField.setPromptText("e.g. Composite Resin Restoration");

        // Creates a DatePicker for selecting the treatment date, with today's date as the default value
        treatmentDatePicker = new DatePicker(LocalDate.now());
        treatmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Creates the cleaning subtype selection ComboBox and nicotine stains CheckBox
        cleaningTypeBox = new ComboBox<>();
        cleaningTypeBox.getItems().addAll(CleaningType.values());
        cleaningTypeBox.setValue(CleaningType.LIGHT);
        cleaningTypeBox.setMaxWidth(Double.MAX_VALUE);
        nicotineStainsCheck = new CheckBox("Has Nicotine Stains (+₱500)");

        // Creates the filling restoration class ComboBox and protective base CheckBox
        restorationClassBox = new ComboBox<>();
        restorationClassBox.getItems().addAll(RestorationClass.values());
        restorationClassBox.setValue(RestorationClass.CLASS_I);
        restorationClassBox.setMaxWidth(Double.MAX_VALUE);
        withBaseCheck = new CheckBox("With Protective Base (+₱200)");

        // Creates the extraction category ComboBox, extra anesthesia Spinner, and suturing CheckBox
        extractionCategoryBox = new ComboBox<>();
        extractionCategoryBox.getItems().addAll(ExtractionCategory.values());
        extractionCategoryBox.setValue(ExtractionCategory.SIMPLE_ANTERIOR);
        extractionCategoryBox.setMaxWidth(Double.MAX_VALUE);
        extraAnesthesiaSpinner = new Spinner<>(0, 10, 0);
        extraAnesthesiaSpinner.setPrefWidth(80);
        requiresSuturingCheck = new CheckBox("Requires Suturing (+₱500)");

        // Creates a vertical container to hold the subtype controls for the chosen treatment type
        subtypeContainer = new VBox(8);

        // Creates a read-only text field to display the automatically computed treatment cost
        computedCostField = new TextField("800.00");
        computedCostField.setEditable(false);
        computedCostField.setStyle("-fx-background-color: #EFECE6; -fx-font-weight: bold;");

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

        // Attaches event listeners so changing the treatment type or its options updates the form and cost
        treatmentTypeBox.setOnAction(e -> onTreatmentTypeChanged());
        cleaningTypeBox.setOnAction(e -> refreshComputedCost());
        nicotineStainsCheck.setOnAction(e -> refreshComputedCost());
        restorationClassBox.setOnAction(e -> refreshComputedCost());
        withBaseCheck.setOnAction(e -> refreshComputedCost());
        extractionCategoryBox.setOnAction(e -> refreshComputedCost());
        extraAnesthesiaSpinner.valueProperty().addListener((obs, o, n) -> refreshComputedCost());
        requiresSuturingCheck.setOnAction(e -> refreshComputedCost());

        // Adds the labels and their corresponding input fields to the GridPane
        // The first number represents the row followed by the label and its corresponding input control
        UiStyle.addRow(grid, 0, "Patient *:", patientBox);
        UiStyle.addRow(grid, 1, "Dental Record *:", recordBox);
        UiStyle.addRow(grid, 2, "Diagnosis:", diagnosisBox);
        UiStyle.addRow(grid, 3, "Treatment Type *:", treatmentTypeBox);
        UiStyle.addRow(grid, 4, "Procedure Options *:", subtypeContainer);
        UiStyle.addRow(grid, 5, "Tooth # (1–32):", toothNumberField);
        UiStyle.addRow(grid, 6, "Treatment Name *:", treatmentNameField);
        UiStyle.addRow(grid, 7, "Treatment Date *:", treatmentDatePicker);
        UiStyle.addRow(grid, 8, "Computed Cost (₱):", computedCostField);
        UiStyle.addRow(grid, 9, "Status *:", treatmentStatusBox);
        UiStyle.addRow(grid, 10, "Description:", treatmentDescriptionField);
        UiStyle.addRow(grid, 11, "Notes:", notesArea);

        onTreatmentTypeChanged(); // Populates the initial subtype controls and computes the default cost

        // Sets the GridPane as the main content of the dialog
        getDialogPane().setContent(grid);

        // Applies the predefined dialog styling and styles the Save and Cancel buttons
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Updates the visible procedure options and default treatment name when the treatment type changes
    private void onTreatmentTypeChanged() {
        subtypeContainer.getChildren().clear(); // Clears the previous subtype controls from the container
        String type = treatmentTypeBox.getValue();

        // Displays the cleaning options and sets a default treatment name when Cleaning is selected
        if ("Cleaning".equals(type)) {
            subtypeContainer.getChildren().addAll(cleaningTypeBox, nicotineStainsCheck);
            if (treatmentNameField.getText().isBlank()
                    || treatmentNameField.getText().equals("Dental Restoration")
                    || treatmentNameField.getText().equals("Tooth Extraction")) {
                treatmentNameField.setText("Oral Prophylaxis");
            }
        } else if ("Filling".equals(type)) { // Displays the filling options when Filling is selected
            subtypeContainer.getChildren().addAll(restorationClassBox, withBaseCheck);
            if (treatmentNameField.getText().isBlank()
                    || treatmentNameField.getText().equals("Oral Prophylaxis")
                    || treatmentNameField.getText().equals("Tooth Extraction")) {
                treatmentNameField.setText("Dental Restoration");
            }
        } else if ("Extraction".equals(type)) { // Displays the extraction options when Extraction is selected
            HBox anesthesiaRow = new HBox(8, new Label("Extra Anesthesia (+₱200 each):"), extraAnesthesiaSpinner);
            anesthesiaRow.setAlignment(Pos.CENTER_LEFT);
            subtypeContainer.getChildren().addAll(extractionCategoryBox, anesthesiaRow, requiresSuturingCheck);
            if (treatmentNameField.getText().isBlank()
                    || treatmentNameField.getText().equals("Oral Prophylaxis")
                    || treatmentNameField.getText().equals("Dental Restoration")) {
                treatmentNameField.setText("Tooth Extraction");
            }
        }

        refreshComputedCost(); // Recalculates the cost to match the newly selected treatment type

        // Resizes the dialog window to fit the updated subtype controls
        if (getDialogPane().getScene() != null && getDialogPane().getScene().getWindow() != null) {
            getDialogPane().getScene().getWindow().sizeToScene();
        }
    }

    // Automatically calculates the estimated cost of a treatment based on the option selected by the user
    private void refreshComputedCost() {
        String type = treatmentTypeBox.getValue(); // Gets the treatment selected by the user
        double cost = 0.0;

        // Checks whether the user selects cleaning and is not a null value, then computes its cost
        if ("Cleaning".equals(type) && cleaningTypeBox.getValue() != null) {
            cost = new Cleaning(0, "Preview", LocalDate.now(), "",
                    cleaningTypeBox.getValue(), nicotineStainsCheck.isSelected()).computeCost();
        } else if ("Filling".equals(type) && restorationClassBox.getValue() != null) { // Checks if user selected filling
            cost = new Filling(0, "Preview", LocalDate.now(), "",
                    restorationClassBox.getValue(), withBaseCheck.isSelected()).computeCost();
        } else if ("Extraction".equals(type) && extractionCategoryBox.getValue() != null) { // Checks if user selected extraction
            cost = new Extraction(0, "Preview", LocalDate.now(), "",
                    extractionCategoryBox.getValue(), extraAnesthesiaSpinner.getValue(),
                    requiresSuturingCheck.isSelected()).computeCost();
        }

        // Formats and displays the computed cost in the read-only cost field
        computedCostField.setText(String.format("%.2f", cost));
    }

    // --- GETTERS ---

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

    // Returns the treatment type selection ComboBox
    public ComboBox<String> getTreatmentTypeBox() {
        return treatmentTypeBox;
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

    // Returns the cleaning type selection ComboBox
    public ComboBox<CleaningType> getCleaningTypeBox() {
        return cleaningTypeBox;
    }

    // Returns the checkbox indicating whether the patient has nicotine stains
    public CheckBox getNicotineStainsCheck() {
        return nicotineStainsCheck;
    }

    // Returns the filling restoration class selection ComboBox
    public ComboBox<RestorationClass> getRestorationClassBox() {
        return restorationClassBox;
    }

    // Returns the checkbox indicating whether a protective base is used
    public CheckBox getWithBaseCheck() {
        return withBaseCheck;
    }

    // Returns the extraction category selection ComboBox
    public ComboBox<ExtractionCategory> getExtractionCategoryBox() {
        return extractionCategoryBox;
    }

    // Returns the spinner for selecting extra anesthesia units
    public Spinner<Integer> getExtraAnesthesiaSpinner() {
        return extraAnesthesiaSpinner;
    }

    // Returns the checkbox indicating whether suturing is required
    public CheckBox getRequiresSuturingCheck() {
        return requiresSuturingCheck;
    }

    // Returns the computed treatment cost display field
    public TextField getComputedCostField() {
        return computedCostField;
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