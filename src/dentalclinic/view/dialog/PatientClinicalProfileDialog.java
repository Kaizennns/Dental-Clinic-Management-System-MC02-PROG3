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
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class PatientClinicalProfileDialog extends Dialog<ButtonType> {

    private Label patientHeaderLabel;
    private Label historySummaryLabel;

    // ---- Allergies ----
    private TableView<Allergy> allergyTable;
    private TextField allergenField;
    private ComboBox<String> allergySeverityBox;
    private TextField reactionField;
    private TextField allergyNotesField;
    private Button addAllergyBtn;

    // ---- Medical conditions ----
    private TableView<MedicalCondition> conditionTable;
    private TextField conditionNameField;
    private DatePicker conditionDatePicker;
    private ComboBox<String> conditionSeverityBox;
    private TextField conditionNotesField;
    private Button addConditionBtn;

    // ---- Medications ----
    private TableView<Medication> medicationTable;
    private TextField medicationNameField;
    private TextField dosageField;
    private TextField frequencyField;
    private DatePicker medicationStartDatePicker;
    private TextField medicationNotesField;
    private Button addMedicationBtn;

    // ---- Past surgeries ----
    private TableView<PatientPastSurgery> surgeryTable;
    private TextField procedureNameField;
    private DatePicker surgeryDatePicker;
    private TextField hospitalNameField;
    private TextField surgeryNotesField;
    private Button addSurgeryBtn;

    // Callbacks handled by PatientsController when a row's Delete button is clicked.
    // The controller removes the row from the database and then from the table.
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

    private void buildProfileDialog() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(14));
        container.setPrefSize(840, 480);
        container.setStyle(UiStyle.PAGE);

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

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        tabPane.getTabs().addAll(
                buildAllergyTab(),
                buildConditionTab(),
                buildMedicationTab(),
                buildSurgeryTab()
        );

        container.getChildren().addAll(summaryCard, tabPane);
        getDialogPane().setContent(container);

        // Close-only dialog, so there is no primary button
        UiStyle.styleDialog(this, null);
    }

    // ================= ALLERGIES =================

    private Tab buildAllergyTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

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

        FlowPane formRow = createFormRow(allergenField, allergySeverityBox, reactionField,
                allergyNotesField, addAllergyBtn);

        allergyTable = new TableView<>();
        allergyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(allergyTable, Priority.ALWAYS);

        allergyTable.getColumns().addAll(
                textColumn("Allergy ID", (Allergy a) -> String.valueOf(a.getAllergyID())),
                textColumn("Allergen", (Allergy a) -> a.getAllergen()),
                textColumn("Severity", (Allergy a) -> a.getSeverity().name()),
                textColumn("Reaction", (Allergy a) -> a.getReaction()),
                textColumn("Notes", (Allergy a) -> a.getNotes()),
                createDeleteColumn(() -> onDeleteAllergyAction)
        );

        box.getChildren().addAll(formRow, allergyTable);
        return new Tab("Allergies", box);
    }

    // ================= MEDICAL CONDITIONS =================

    private Tab buildConditionTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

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

        FlowPane formRow = createFormRow(conditionNameField, conditionDatePicker,
                conditionSeverityBox, conditionNotesField, addConditionBtn);

        conditionTable = new TableView<>();
        conditionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(conditionTable, Priority.ALWAYS);

        conditionTable.getColumns().addAll(
                textColumn("Condition ID", (MedicalCondition c) -> String.valueOf(c.getMedicalConditionID())),
                textColumn("Condition Name", (MedicalCondition c) -> c.getConditionName()),
                textColumn("Diagnosis Date", (MedicalCondition c) -> c.getDiagnosisDate() == null ? "" : c.getDiagnosisDate().toString()),
                textColumn("Severity", (MedicalCondition c) -> c.getSeverity() == null ? "" : c.getSeverity().name()),
                textColumn("Notes", (MedicalCondition c) -> c.getNotes()),
                createDeleteColumn(() -> onDeleteConditionAction)
        );

        box.getChildren().addAll(formRow, conditionTable);
        return new Tab("Medical Conditions", box);
    }

    // ================= MEDICATIONS =================

    private Tab buildMedicationTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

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

        FlowPane formRow = createFormRow(medicationNameField, dosageField, frequencyField,
                medicationStartDatePicker, medicationNotesField, addMedicationBtn);

        medicationTable = new TableView<>();
        medicationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(medicationTable, Priority.ALWAYS);

        medicationTable.getColumns().addAll(
                textColumn("Medication ID", (Medication m) -> String.valueOf(m.getMedicationID())),
                textColumn("Medication Name", (Medication m) -> m.getMedicationName()),
                textColumn("Dosage", (Medication m) -> m.getDosage()),
                textColumn("Frequency", (Medication m) -> m.getFrequency()),
                textColumn("Start Date", (Medication m) -> m.getStartDate().toString()),
                textColumn("Notes", (Medication m) -> m.getNotes()),
                createDeleteColumn(() -> onDeleteMedicationAction)
        );

        box.getChildren().addAll(formRow, medicationTable);
        return new Tab("Medications", box);
    }

    // ================= PAST SURGERIES =================

    private Tab buildSurgeryTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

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

        FlowPane formRow = createFormRow(procedureNameField, surgeryDatePicker, hospitalNameField,
                surgeryNotesField, addSurgeryBtn);

        surgeryTable = new TableView<>();
        surgeryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(surgeryTable, Priority.ALWAYS);

        surgeryTable.getColumns().addAll(
                textColumn("Surgery ID", (PatientPastSurgery s) -> String.valueOf(s.getSurgeryID())),
                textColumn("Procedure Name", (PatientPastSurgery s) -> s.getSurgeryName()),
                textColumn("Surgery Date", (PatientPastSurgery s) -> s.getSurgeryDate().toString()),
                textColumn("Hospital", (PatientPastSurgery s) -> s.getHospitalName()),
                textColumn("Notes", (PatientPastSurgery s) -> s.getNotes()),
                createDeleteColumn(() -> onDeleteSurgeryAction)
        );

        box.getChildren().addAll(formRow, surgeryTable);
        return new Tab("Past Surgeries", box);
    }

    // ================= HELPERS =================

    private Button createPrimaryMiniBtn(String text) {
        return UiStyle.primaryButton(text);
    }

    // A form row that wraps onto a second line if the controls do not fit in one
    private FlowPane createFormRow(javafx.scene.Node... controls) {
        FlowPane row = new FlowPane(8, 8, controls);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // One text column: the heading plus a function that picks the value out of the row object
    private <T> TableColumn<T, String> textColumn(String heading, Function<T, String> getter) {
        TableColumn<T, String> col = new TableColumn<>(heading);
        col.setCellValueFactory(c -> {
            String value = getter.apply(c.getValue());
            return new SimpleStringProperty(value == null ? "" : value);
        });
        return col;
    }

    // Delete click is passed on to the controller. The handler is looked up at click time,
    // so the setters below can be called after the dialog is built.
    private <T> TableColumn<T, Void> createDeleteColumn(Supplier<Consumer<T>> handler) {
        TableColumn<T, Void> col = new TableColumn<>("Actions");
        col.setCellFactory(c -> new TableCell<>() {
            private final Button deleteBtn = MainView.createDeleteButton();
            {
                deleteBtn.setOnAction(e -> {
                    T item = getTableView().getItems().get(getIndex());
                    Consumer<T> action = handler.get();
                    if (action != null) {
                        action.accept(item);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
        return col;
    }

    // ================= DELETE CALLBACK SETTERS =================

    public void setOnDeleteAllergyAction(Consumer<Allergy> action) {
        this.onDeleteAllergyAction = action;
    }

    public void setOnDeleteConditionAction(Consumer<MedicalCondition> action) {
        this.onDeleteConditionAction = action;
    }

    public void setOnDeleteMedicationAction(Consumer<Medication> action) {
        this.onDeleteMedicationAction = action;
    }

    public void setOnDeleteSurgeryAction(Consumer<PatientPastSurgery> action) {
        this.onDeleteSurgeryAction = action;
    }

    // ================= GETTERS =================

    public Label getPatientHeaderLabel() {
        return patientHeaderLabel;
    }

    public Label getHistorySummaryLabel() {
        return historySummaryLabel;
    }

    // ---- Allergies ----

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