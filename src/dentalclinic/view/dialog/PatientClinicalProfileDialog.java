package dentalclinic.view.dialog;

import dentalclinic.model.history.Allergy;
import dentalclinic.model.history.MedicalCondition;
import dentalclinic.model.history.Medication;
import dentalclinic.model.history.PatientPastSurgery;
import dentalclinic.view.MainView;
import dentalclinic.view.UiStyle;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class PatientClinicalProfileDialog extends Dialog<ButtonType> {

    // Labels that display the patient's name and general medical history summary
    private Label patientHeaderLabel;
    private Label historySummaryLabel;

    // ---- Allergies ----
    // Table and input fields used to display and add the patient's allergies.
    private TableView<Allergy> allergyTable;
    private TextField allergenField;
    private ComboBox<String> allergySeverityBox;
    private TextField reactionField;
    private TextField allergyNotesField;
    private Button addAllergyBtn;

    // ---- Medical conditions ----
    // Table and input fields used to display and add the patient's medical conditions.
    private TableView<MedicalCondition> conditionTable;
    private TextField conditionNameField;
    private DatePicker conditionDatePicker;
    private ComboBox<String> conditionSeverityBox;
    private TextField conditionNotesField;
    private Button addConditionBtn;

    // ---- Medications ----
    // Table and input fields used to display and add the patient's medications.
    private TableView<Medication> medicationTable;
    private TextField medicationNameField;
    private TextField dosageField;
    private TextField frequencyField;
    private DatePicker medicationStartDatePicker;
    private TextField medicationNotesField;
    private Button addMedicationBtn;

    // ---- Past surgeries ----
    // Table and input fields used to display and add the patient's previous surgeries.
    private TableView<PatientPastSurgery> surgeryTable;
    private TextField procedureNameField;
    private DatePicker surgeryDatePicker;
    private TextField hospitalNameField;
    private TextField surgeryNotesField;
    private Button addSurgeryBtn;

    // The controller loads the selected row into the input fields so the user can change it
    private Consumer<Allergy> onEditAllergyAction;
    private Consumer<MedicalCondition> onEditConditionAction;
    private Consumer<Medication> onEditMedicationAction;
    private Consumer<PatientPastSurgery> onEditSurgeryAction;

    // The controller removes the row from the database and then from the table
    private Consumer<Allergy> onDeleteAllergyAction;
    private Consumer<MedicalCondition> onDeleteConditionAction;
    private Consumer<Medication> onDeleteMedicationAction;
    private Consumer<PatientPastSurgery> onDeleteSurgeryAction;

    public PatientClinicalProfileDialog() {
        setTitle("Patient Clinical Profile & Medical History");
        setHeaderText("Allergies, medical conditions, medications and past surgeries");
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        buildProfileDialog();
    }

    // Builds the main layout containing the patient's summary and medical history tabs.
    private void buildProfileDialog() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(14));
        container.setPrefSize(840, 480);
        container.setStyle(UiStyle.PAGE);

        // Creates the card that displays the patient's general clinical information.
        VBox summaryCard = new VBox(4);
        summaryCard.setPadding(new Insets(12, 16, 12, 16));
        summaryCard.setStyle("-fx-background-color: white; -fx-border-color: " + UiStyle.BORDER
                + "; -fx-border-radius: 8; -fx-background-radius: 8;");

        patientHeaderLabel = new Label("Patient Clinical Summary");
        patientHeaderLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        patientHeaderLabel.setTextFill(Color.web(UiStyle.TEXT));

        historySummaryLabel = new Label("Blood Type: — | Smoking: — | Alcohol: — | Pregnancy: —");
        historySummaryLabel.setFont(Font.font("Arial", 12));
        historySummaryLabel.setTextFill(Color.web(UiStyle.MUTED));

        summaryCard.getChildren().addAll(patientHeaderLabel, historySummaryLabel);

        // Creates the tab container and prevents users from closing individual tabs
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        // Adds the four sections of the patient's clinical profile
        tabPane.getTabs().addAll(
                buildAllergyTab(),
                buildConditionTab(),
                buildMedicationTab(),
                buildSurgeryTab()
        );

        container.getChildren().addAll(summaryCard, tabPane);
        getDialogPane().setContent(container);

        // Close-only dialog so there is no primary button
        UiStyle.styleDialog(this, null);
    }

    // --- ALLERGIES ---

    // Builds the tab for displaying and adding the patient's allergies
    private Tab buildAllergyTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        // Creates the input fields for adding a new allergy
        allergenField = new TextField();
        allergenField.setPromptText("Allergen (e.g. Penicillin)");
        allergenField.setPrefWidth(180);

        allergySeverityBox = new ComboBox<>();
        allergySeverityBox.getItems().addAll("Mild", "Moderate", "Severe");
        allergySeverityBox.setValue("Moderate");

        reactionField = new TextField();
        reactionField.setPromptText("Reaction");
        reactionField.setPrefWidth(160);

        allergyNotesField = new TextField();
        allergyNotesField.setPromptText("Notes");
        allergyNotesField.setPrefWidth(160);

        addAllergyBtn = createPrimaryMiniBtn("+ Add Allergy");

        // Places the allergy input fields and Add button in one row
        FlowPane formRow = createFormRow(allergenField, allergySeverityBox, reactionField,
                allergyNotesField, addAllergyBtn);

        // Creates the table that displays the patient's saved allergies
        allergyTable = new TableView<>();
        allergyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(allergyTable, Priority.ALWAYS);

        // Adds columns that display allergy information and provide Edit and Delete buttons
        allergyTable.getColumns().addAll(
                textColumn("Allergy ID", (Allergy a) -> String.valueOf(a.getAllergyID())),
                textColumn("Allergen", (Allergy a) -> a.getAllergen()),
                textColumn("Severity", (Allergy a) -> a.getSeverity().name()),
                textColumn("Reaction", (Allergy a) -> a.getReaction()),
                textColumn("Notes", (Allergy a) -> a.getNotes()),
                createActionsColumn(() -> onEditAllergyAction, () -> onDeleteAllergyAction)
        );

        box.getChildren().addAll(formRow, allergyTable);
        return new Tab("Allergies", box);
    }

    // ---MEDICAL CONDITIONS ---
    // Builds the tab for displaying and adding the patient's medical conditions
    private Tab buildConditionTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        // Creates the input fields for adding a medical condition
        conditionNameField = new TextField();
        conditionNameField.setPromptText("Condition Name (e.g. Hypertension)");
        conditionNameField.setPrefWidth(220);

        conditionDatePicker = new DatePicker();
        conditionDatePicker.setPromptText("Diagnosis date");
        conditionDatePicker.setPrefWidth(130);

        conditionSeverityBox = new ComboBox<>();
        conditionSeverityBox.getItems().addAll("Mild", "Moderate", "Severe");
        conditionSeverityBox.setValue("Mild");

        conditionNotesField = new TextField();
        conditionNotesField.setPromptText("Notes");
        conditionNotesField.setPrefWidth(160);

        addConditionBtn = createPrimaryMiniBtn("+ Add Condition");

        // Places the condition input fields and Add button in one row
        FlowPane formRow = createFormRow(conditionNameField, conditionDatePicker,
                conditionSeverityBox, conditionNotesField, addConditionBtn);

        // Creates the table that displays the patient's saved medical conditions.
        conditionTable = new TableView<>();
        conditionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(conditionTable, Priority.ALWAYS);

        // Adds columns that display condition information and provide Edit and Delete buttons
        conditionTable.getColumns().addAll(
                textColumn("Condition ID", (MedicalCondition c) -> String.valueOf(c.getMedicalConditionID())),
                textColumn("Condition Name", (MedicalCondition c) -> c.getConditionName()),
                textColumn("Diagnosis Date", (MedicalCondition c) -> c.getDiagnosisDate() == null ? "" : c.getDiagnosisDate().toString()),
                textColumn("Severity", (MedicalCondition c) -> c.getSeverity() == null ? "" : c.getSeverity().name()),
                textColumn("Notes", (MedicalCondition c) -> c.getNotes()),
                createActionsColumn(() -> onEditConditionAction, () -> onDeleteConditionAction)
        );

        box.getChildren().addAll(formRow, conditionTable);
        return new Tab("Medical Conditions", box);
    }

    // --- MEDICATIONS ---
    // Builds the tab for displaying and adding the patient's medications
    private Tab buildMedicationTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        // Creates the input fields for adding a medication
        medicationNameField = new TextField();
        medicationNameField.setPromptText("Medication Name (e.g. Amoxicillin)");
        medicationNameField.setPrefWidth(210);

        dosageField = new TextField();
        dosageField.setPromptText("Dosage (e.g. 500mg)");
        dosageField.setPrefWidth(140);

        frequencyField = new TextField();
        frequencyField.setPromptText("Frequency (e.g. Twice daily)");
        frequencyField.setPrefWidth(170);

        medicationStartDatePicker = new DatePicker();
        medicationStartDatePicker.setPromptText("Start date");
        medicationStartDatePicker.setPrefWidth(130);

        medicationNotesField = new TextField();
        medicationNotesField.setPromptText("Notes");
        medicationNotesField.setPrefWidth(160);

        addMedicationBtn = createPrimaryMiniBtn("+ Add Medication");

        // Places the medication input fields and Add button in one row
        FlowPane formRow = createFormRow(medicationNameField, dosageField, frequencyField,
                medicationStartDatePicker, medicationNotesField, addMedicationBtn);

        // Creates the table that displays the patient's saved medications
        medicationTable = new TableView<>();
        medicationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(medicationTable, Priority.ALWAYS);

        // Adds columns that display medication information and provide Edit and Delete buttons
        medicationTable.getColumns().addAll(
                textColumn("Medication ID", (Medication m) -> String.valueOf(m.getMedicationID())),
                textColumn("Medication Name", (Medication m) -> m.getMedicationName()),
                textColumn("Dosage", (Medication m) -> m.getDosage()),
                textColumn("Frequency", (Medication m) -> m.getFrequency()),
                textColumn("Start Date", (Medication m) -> m.getStartDate().toString()),
                textColumn("Notes", (Medication m) -> m.getNotes()),
                createActionsColumn(() -> onEditMedicationAction, () -> onDeleteMedicationAction)
        );

        box.getChildren().addAll(formRow, medicationTable);
        return new Tab("Medications", box);
    }

    // --- PAST SURGERIES ---

    // Builds the tab for displaying and adding the patient's previous surgeries
    private Tab buildSurgeryTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        // Creates the input fields for adding a past surgery
        procedureNameField = new TextField();
        procedureNameField.setPromptText("Surgery / Procedure Name");
        procedureNameField.setPrefWidth(200);

        surgeryDatePicker = new DatePicker();
        surgeryDatePicker.setPromptText("Surgery date");
        surgeryDatePicker.setPrefWidth(130);

        hospitalNameField = new TextField();
        hospitalNameField.setPromptText("Hospital name");
        hospitalNameField.setPrefWidth(180);

        surgeryNotesField = new TextField();
        surgeryNotesField.setPromptText("Notes");
        surgeryNotesField.setPrefWidth(160);

        addSurgeryBtn = createPrimaryMiniBtn("+ Add Surgery");

        // Places the surgery input fields and Add button in one row
        FlowPane formRow = createFormRow(procedureNameField, surgeryDatePicker, hospitalNameField,
                surgeryNotesField, addSurgeryBtn);

        // Creates the table that displays the patient's saved past surgeries
        surgeryTable = new TableView<>();
        surgeryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(surgeryTable, Priority.ALWAYS);

        // Adds columns that display surgery information and provide Edit and Delete buttons
        surgeryTable.getColumns().addAll(
                textColumn("Surgery ID", (PatientPastSurgery s) -> String.valueOf(s.getSurgeryID())),
                textColumn("Procedure Name", (PatientPastSurgery s) -> s.getSurgeryName()),
                textColumn("Surgery Date", (PatientPastSurgery s) -> s.getSurgeryDate().toString()),
                textColumn("Hospital", (PatientPastSurgery s) -> s.getHospitalName()),
                textColumn("Notes", (PatientPastSurgery s) -> s.getNotes()),
                createActionsColumn(() -> onEditSurgeryAction, () -> onDeleteSurgeryAction)
        );

        box.getChildren().addAll(formRow, surgeryTable);
        return new Tab("Past Surgeries", box);
    }

    // --- HELPERS ---

    // Creates a small primary button using the shared button style from UiStyle
    private Button createPrimaryMiniBtn(String text) {
        return UiStyle.primaryButton(text);
    }

    // Creates a row of controls that automatically wraps onto another line when needed
    private FlowPane createFormRow(javafx.scene.Node... controls) {
        FlowPane row = new FlowPane(8, 8, controls);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // Creates a table column that displays a String value retrieved from each row object
    private <T> TableColumn<T, String> textColumn(String heading, Function<T, String> getter) {
        TableColumn<T, String> col = new TableColumn<>(heading);
        col.setCellValueFactory(c -> {
            // Gets the value from the current row and displays an empty string if it is null.
            String value = getter.apply(c.getValue());
            return new SimpleStringProperty(value == null ? "" : value);
        });
        return col;
    }

    // Creates a table column containing an Edit and a Delete button for each row
    private <T> TableColumn<T, Void> createActionsColumn(Supplier<Consumer<T>> editHandler,
                                                         Supplier<Consumer<T>> deleteHandler) {
        TableColumn<T, Void> col = new TableColumn<>("Actions");
        col.setMinWidth(130); // Keeps enough room for both buttons
        col.setCellFactory(c -> new TableCell<>() {
            private final Button editBtn = UiStyle.smallButton("Edit");
            private final Button deleteBtn = MainView.createDeleteButton();
            private final HBox actionButtons = new HBox(6, editBtn, deleteBtn);
            {
                actionButtons.setAlignment(Pos.CENTER);

                // Gets the selected row's object and passes it to the controller's edit action.
                editBtn.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    Consumer<T> action = editHandler.get();
                    if (action != null) {
                        action.accept(item);
                    }
                });

                // Gets the selected row's object and passes it to the controller's delete action.
                deleteBtn.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    Consumer<T> action = deleteHandler.get();
                    if (action != null) {
                        action.accept(item);
                    }
                });
            }

            // Displays the Edit and Delete buttons only when the table cell contains a row.
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionButtons);
            }
        });
        return col;
    }

    // --- EDIT CALLBACK SETTERS ---

    // Sets the controller action that will run when an allergy's Edit button is clicked
    public void setOnEditAllergyAction(Consumer<Allergy> action) {
        this.onEditAllergyAction = action;
    }

    // Sets the controller action that will run when a medical condition's Edit button is clicked
    public void setOnEditConditionAction(Consumer<MedicalCondition> action) {
        this.onEditConditionAction = action;
    }

    // Sets the controller action that will run when a medication's Edit button is clicked
    public void setOnEditMedicationAction(Consumer<Medication> action) {
        this.onEditMedicationAction = action;
    }

    // Sets the controller action that will run when a past surgery's Edit button is clicked
    public void setOnEditSurgeryAction(Consumer<PatientPastSurgery> action) {
        this.onEditSurgeryAction = action;
    }

    // --- DELETE CALLBACK SETTERS ---

    // Sets the controller action that will run when an allergy's Delete button is clicked
    public void setOnDeleteAllergyAction(Consumer<Allergy> action) {
        this.onDeleteAllergyAction = action;
    }

    // Sets the controller action that will run when a medical condition's Delete button is clicked
    public void setOnDeleteConditionAction(Consumer<MedicalCondition> action) {
        this.onDeleteConditionAction = action;
    }

    // Sets the controller action that will run when a medication's Delete button is clicked
    public void setOnDeleteMedicationAction(Consumer<Medication> action) {
        this.onDeleteMedicationAction = action;
    }

    // Sets the controller action that will run when a past surgery's Delete button is clicked
    public void setOnDeleteSurgeryAction(Consumer<PatientPastSurgery> action) {
        this.onDeleteSurgeryAction = action;
    }

    // ================= GETTERS =================

    // Returns the labels displaying the patient's name and clinical history summary
    public Label getPatientHeaderLabel() {
        return patientHeaderLabel;
    }
    public Label getHistorySummaryLabel() {
        return historySummaryLabel;
    }

    // ---- Allergies ----
    // Returns the allergy table, input fields, and Add button
    public TableView<Allergy> getAllergyTable() {
        return allergyTable;
    }
    public TextField getAllergenField() {
        return allergenField;
    }
    public ComboBox<String> getAllergySeverityBox() {
        return allergySeverityBox;
    }
    public TextField getReactionField() {
        return reactionField;
    }
    public TextField getAllergyNotesField() {
        return allergyNotesField;
    }
    public Button getAddAllergyBtn() {
        return addAllergyBtn;
    }

    // ---- Medical conditions ----
    // Returns the medical condition table, input fields, and Add button
    public TableView<MedicalCondition> getConditionTable() {
        return conditionTable;
    }
    public TextField getConditionNameField() {
        return conditionNameField;
    }
    public DatePicker getConditionDatePicker() {
        return conditionDatePicker;
    }
    public ComboBox<String> getConditionSeverityBox() {
        return conditionSeverityBox;
    }
    public TextField getConditionNotesField() {
        return conditionNotesField;
    }
    public Button getAddConditionBtn() {
        return addConditionBtn;
    }

    // ---- Medications ----
    // Returns the medication table, input fields, and Add button
    public TableView<Medication> getMedicationTable() {
        return medicationTable;
    }

    public TextField getMedicationNameField() {
        return medicationNameField;
    }

    public TextField getDosageField() {
        return dosageField;
    }

    public TextField getFrequencyField() {
        return frequencyField;
    }

    public DatePicker getMedicationStartDatePicker() {
        return medicationStartDatePicker;
    }

    public TextField getMedicationNotesField() {
        return medicationNotesField;
    }

    public Button getAddMedicationBtn() {
        return addMedicationBtn;
    }

    // ---- Past surgeries ----
    // Returns the past surgery table, input fields, and Add button
    public TableView<PatientPastSurgery> getSurgeryTable() {
        return surgeryTable;
    }

    public TextField getProcedureNameField() {
        return procedureNameField;
    }

    public DatePicker getSurgeryDatePicker() {
        return surgeryDatePicker;
    }

    public TextField getHospitalNameField() {
        return hospitalNameField;
    }

    public TextField getSurgeryNotesField() {
        return surgeryNotesField;
    }

    public Button getAddSurgeryBtn() {
        return addSurgeryBtn;
    }
}