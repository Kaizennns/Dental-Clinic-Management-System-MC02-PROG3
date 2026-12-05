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

    // Patient, dental record, and diagnosis selectors
    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;
    private ComboBox<String> diagnosisBox;

    // Treatment type and shared fields
    private ComboBox<String> treatmentTypeBox;
    private TextField toothNumberField;
    private TextField treatmentNameField;
    private DatePicker treatmentDatePicker;

    // Subtype-specific controls
    private VBox subtypeContainer;

    // Cleaning controls
    private ComboBox<CleaningType> cleaningTypeBox;
    private CheckBox nicotineStainsCheck;

    // Filling controls
    private ComboBox<RestorationClass> restorationClassBox;
    private CheckBox withBaseCheck;

    // Extraction controls
    private ComboBox<ExtractionCategory> extractionCategoryBox;
    private Spinner<Integer> extraAnesthesiaSpinner;
    private CheckBox requiresSuturingCheck;

    // Computed cost and status
    private TextField computedCostField;
    private ComboBox<String> treatmentStatusBox;

    // Description and notes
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

        treatmentTypeBox = new ComboBox<>();
        treatmentTypeBox.getItems().addAll("Cleaning", "Filling", "Extraction");
        treatmentTypeBox.setValue("Cleaning");
        treatmentTypeBox.setMaxWidth(Double.MAX_VALUE);

        toothNumberField = new TextField();
        toothNumberField.setPromptText("1–32 (required for Filling / Extraction)");

        treatmentNameField = new TextField("Oral Prophylaxis");
        treatmentNameField.setPromptText("e.g. Composite Resin Restoration");

        treatmentDatePicker = new DatePicker(LocalDate.now());
        treatmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Initialize subtype controls
        cleaningTypeBox = new ComboBox<>();
        cleaningTypeBox.getItems().addAll(CleaningType.values());
        cleaningTypeBox.setValue(CleaningType.LIGHT);
        cleaningTypeBox.setMaxWidth(Double.MAX_VALUE);
        nicotineStainsCheck = new CheckBox("Has Nicotine Stains (+₱500)");

        restorationClassBox = new ComboBox<>();
        restorationClassBox.getItems().addAll(RestorationClass.values());
        restorationClassBox.setValue(RestorationClass.CLASS_I);
        restorationClassBox.setMaxWidth(Double.MAX_VALUE);
        withBaseCheck = new CheckBox("With Protective Base (+₱200)");

        extractionCategoryBox = new ComboBox<>();
        extractionCategoryBox.getItems().addAll(ExtractionCategory.values());
        extractionCategoryBox.setValue(ExtractionCategory.SIMPLE_ANTERIOR);
        extractionCategoryBox.setMaxWidth(Double.MAX_VALUE);
        extraAnesthesiaSpinner = new Spinner<>(0, 10, 0);
        extraAnesthesiaSpinner.setPrefWidth(80);
        requiresSuturingCheck = new CheckBox("Requires Suturing (+₱500)");

        subtypeContainer = new VBox(8);

        computedCostField = new TextField("800.00");
        computedCostField.setEditable(false);
        computedCostField.setStyle("-fx-background-color: #EFECE6; -fx-font-weight: bold;");

        treatmentStatusBox = new ComboBox<>();
        treatmentStatusBox.getItems().addAll("Planned", "Scheduled", "In Progress", "Completed", "Cancelled");
        treatmentStatusBox.setValue("Planned");
        treatmentStatusBox.setMaxWidth(Double.MAX_VALUE);

        treatmentDescriptionField = new TextField();
        treatmentDescriptionField.setPromptText("Procedure details & materials used");

        notesArea = new TextArea();
        notesArea.setPromptText("Post-op or clinical treatment notes...");
        notesArea.setPrefRowCount(2);

        // Wire live pricing updates from the actual domain models
        treatmentTypeBox.setOnAction(e -> onTreatmentTypeChanged());
        cleaningTypeBox.setOnAction(e -> refreshComputedCost());
        nicotineStainsCheck.setOnAction(e -> refreshComputedCost());
        restorationClassBox.setOnAction(e -> refreshComputedCost());
        withBaseCheck.setOnAction(e -> refreshComputedCost());
        extractionCategoryBox.setOnAction(e -> refreshComputedCost());
        extraAnesthesiaSpinner.valueProperty().addListener((obs, o, n) -> refreshComputedCost());
        requiresSuturingCheck.setOnAction(e -> refreshComputedCost());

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

        onTreatmentTypeChanged();

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    private void onTreatmentTypeChanged() {
        subtypeContainer.getChildren().clear();
        String type = treatmentTypeBox.getValue();

        if ("Cleaning".equals(type)) {
            subtypeContainer.getChildren().addAll(cleaningTypeBox, nicotineStainsCheck);
            if (treatmentNameField.getText().isBlank()
                    || treatmentNameField.getText().equals("Dental Restoration")
                    || treatmentNameField.getText().equals("Tooth Extraction")) {
                treatmentNameField.setText("Oral Prophylaxis");
            }
        } else if ("Filling".equals(type)) {
            subtypeContainer.getChildren().addAll(restorationClassBox, withBaseCheck);
            if (treatmentNameField.getText().isBlank()
                    || treatmentNameField.getText().equals("Oral Prophylaxis")
                    || treatmentNameField.getText().equals("Tooth Extraction")) {
                treatmentNameField.setText("Dental Restoration");
            }
        } else if ("Extraction".equals(type)) {
            HBox anesthesiaRow = new HBox(8, new Label("Extra Anesthesia (+₱200 each):"), extraAnesthesiaSpinner);
            anesthesiaRow.setAlignment(Pos.CENTER_LEFT);
            subtypeContainer.getChildren().addAll(extractionCategoryBox, anesthesiaRow, requiresSuturingCheck);
            if (treatmentNameField.getText().isBlank()
                    || treatmentNameField.getText().equals("Oral Prophylaxis")
                    || treatmentNameField.getText().equals("Dental Restoration")) {
                treatmentNameField.setText("Tooth Extraction");
            }
        }

        refreshComputedCost();
        if (getDialogPane().getScene() != null && getDialogPane().getScene().getWindow() != null) {
            getDialogPane().getScene().getWindow().sizeToScene();
        }
    }

    // Autmatically calculates the estimated cost of a treatment based on the option selected by the user
    private void refreshComputedCost() {
        String type = treatmentTypeBox.getValue(); // gets the treatment selected by the user
        double cost = 0.0;

        // Checks whether the user selects cleaning and is not a null value, then compute its cost
        if ("Cleaning".equals(type) && cleaningTypeBox.getValue() != null) {
            cost = new Cleaning(0, "Preview", LocalDate.now(), "",
                    cleaningTypeBox.getValue(), nicotineStainsCheck.isSelected()).computeCost();
        } else if ("Filling".equals(type) && restorationClassBox.getValue() != null) { // checks if user selected filling
            cost = new Filling(0, "Preview", LocalDate.now(), "",
                    restorationClassBox.getValue(), withBaseCheck.isSelected()).computeCost();
        } else if ("Extraction".equals(type) && extractionCategoryBox.getValue() != null) { // checks if user selected extraction
            cost = new Extraction(0, "Preview", LocalDate.now(), "",
                    extractionCategoryBox.getValue(), extraAnesthesiaSpinner.getValue(),
                    requiresSuturingCheck.isSelected()).computeCost();
        }

        computedCostField.setText(String.format("%.2f", cost));
    }

    // --- GETTERS ---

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

    public ComboBox<String> getTreatmentTypeBox() {
        return treatmentTypeBox;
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

    public ComboBox<CleaningType> getCleaningTypeBox() {
        return cleaningTypeBox;
    }

    public CheckBox getNicotineStainsCheck() {
        return nicotineStainsCheck;
    }

    public ComboBox<RestorationClass> getRestorationClassBox() {
        return restorationClassBox;
    }

    public CheckBox getWithBaseCheck() {
        return withBaseCheck;
    }

    public ComboBox<ExtractionCategory> getExtractionCategoryBox() {
        return extractionCategoryBox;
    }

    public Spinner<Integer> getExtraAnesthesiaSpinner() {
        return extraAnesthesiaSpinner;
    }

    public CheckBox getRequiresSuturingCheck() {
        return requiresSuturingCheck;
    }

    public TextField getComputedCostField() {
        return computedCostField;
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