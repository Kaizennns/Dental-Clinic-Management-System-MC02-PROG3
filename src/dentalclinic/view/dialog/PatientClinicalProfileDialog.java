package dentalclinic.view.dialog;

import dentalclinic.view.MainView;
import dentalclinic.view.UiStyle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class PatientClinicalProfileDialog extends Dialog<ButtonType> {

    private Label patientHeaderLabel;
    private Label historySummaryLabel;

    private TableView<String> allergyTable;
    private TextField allergenField;
    private ComboBox<String> allergySeverityBox;
    private TextField reactionField;
    private DatePicker allergyDatePicker;
    private TextField allergyNotesField;
    private Button addAllergyBtn;

    private TableView<String> conditionTable;
    private TextField conditionNameField;
    private DatePicker conditionDatePicker;
    private ComboBox<String> conditionStatusBox;
    private TextField conditionNotesField;
    private Button addConditionBtn;

    private TableView<String> medicationTable;
    private TextField medicationNameField;
    private TextField dosageField;
    private Button addMedicationBtn;

    private TableView<String> surgeryTable;
    private TextField procedureNameField;
    private DatePicker surgeryDatePicker;
    private Button addSurgeryBtn;

    // Callbacks handled by PatientsController when a row's Delete button is clicked.
    // The controller removes the row from the database and then from the table.
    private Consumer<String> onDeleteAllergyAction;
    private Consumer<String> onDeleteConditionAction;
    private Consumer<String> onDeleteMedicationAction;
    private Consumer<String> onDeleteSurgeryAction;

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

    private Tab buildAllergyTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        allergenField = new TextField();
        allergenField.setPromptText("Allergen (e.g. Penicillin)");
        allergySeverityBox = new ComboBox<>();
        allergySeverityBox.getItems().addAll("Mild", "Moderate", "Severe");
        allergySeverityBox.setValue("Moderate");
        reactionField = new TextField();
        reactionField.setPromptText("Reaction");
        allergyDatePicker = new DatePicker();
        allergyDatePicker.setPrefWidth(120);
        allergyNotesField = new TextField();
        allergyNotesField.setPromptText("Notes");
        addAllergyBtn = createPrimaryMiniBtn("+ Add Allergy");

        HBox formRow = new HBox(8, allergenField, allergySeverityBox, reactionField, allergyDatePicker, allergyNotesField, addAllergyBtn);
        formRow.setAlignment(Pos.CENTER_LEFT);

        allergyTable = new TableView<>();
        allergyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(allergyTable, Priority.ALWAYS);

        allergyTable.getColumns().addAll(
                new TableColumn<>("Allergy ID"),
                new TableColumn<>("Allergen"),
                new TableColumn<>("Severity"),
                new TableColumn<>("Reaction"),
                new TableColumn<>("Date Identified"),
                new TableColumn<>("Notes"),
                createDeleteColumn(() -> onDeleteAllergyAction)
        );

        box.getChildren().addAll(formRow, allergyTable);
        return new Tab("Allergies", box);
    }

    private Tab buildConditionTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        conditionNameField = new TextField();
        conditionNameField.setPromptText("Condition Name (e.g. Hypertension)");
        conditionDatePicker = new DatePicker();
        conditionDatePicker.setPrefWidth(130);
        conditionStatusBox = new ComboBox<>();
        conditionStatusBox.getItems().addAll("Active", "Controlled", "Resolved");
        conditionStatusBox.setValue("Active");
        conditionNotesField = new TextField();
        conditionNotesField.setPromptText("Notes");
        HBox.setHgrow(conditionNotesField, Priority.ALWAYS);
        addConditionBtn = createPrimaryMiniBtn("+ Add Condition");

        HBox formRow = new HBox(8, conditionNameField, conditionDatePicker, conditionStatusBox, conditionNotesField, addConditionBtn);
        formRow.setAlignment(Pos.CENTER_LEFT);

        conditionTable = new TableView<>();
        conditionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(conditionTable, Priority.ALWAYS);

        conditionTable.getColumns().addAll(
                new TableColumn<>("Condition ID"),
                new TableColumn<>("Condition Name"),
                new TableColumn<>("Diagnosis Date"),
                new TableColumn<>("Condition Status"),
                new TableColumn<>("Notes"),
                createDeleteColumn(() -> onDeleteConditionAction)
        );

        box.getChildren().addAll(formRow, conditionTable);
        return new Tab("Medical Conditions", box);
    }

    private Tab buildMedicationTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        medicationNameField = new TextField();
        medicationNameField.setPromptText("Medication Name (e.g. Amoxicillin)");
        HBox.setHgrow(medicationNameField, Priority.ALWAYS);
        dosageField = new TextField();
        dosageField.setPromptText("Dosage (e.g. 500mg TID)");
        HBox.setHgrow(dosageField, Priority.ALWAYS);
        addMedicationBtn = createPrimaryMiniBtn("+ Add Medication");

        HBox formRow = new HBox(8, medicationNameField, dosageField, addMedicationBtn);
        formRow.setAlignment(Pos.CENTER_LEFT);

        medicationTable = new TableView<>();
        medicationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(medicationTable, Priority.ALWAYS);

        medicationTable.getColumns().addAll(
                new TableColumn<>("Medication ID"),
                new TableColumn<>("Medication Name"),
                new TableColumn<>("Dosage"),
                createDeleteColumn(() -> onDeleteMedicationAction)
        );

        box.getChildren().addAll(formRow, medicationTable);
        return new Tab("Medications", box);
    }

    private Tab buildSurgeryTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle(UiStyle.PAGE);

        procedureNameField = new TextField();
        procedureNameField.setPromptText("Surgery / Procedure Name");
        HBox.setHgrow(procedureNameField, Priority.ALWAYS);
        surgeryDatePicker = new DatePicker();
        addSurgeryBtn = createPrimaryMiniBtn("+ Add Surgery");

        HBox formRow = new HBox(8, procedureNameField, surgeryDatePicker, addSurgeryBtn);
        formRow.setAlignment(Pos.CENTER_LEFT);

        surgeryTable = new TableView<>();
        surgeryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(surgeryTable, Priority.ALWAYS);

        surgeryTable.getColumns().addAll(
                new TableColumn<>("Surgery ID"),
                new TableColumn<>("Procedure Name"),
                new TableColumn<>("Surgery Date"),
                createDeleteColumn(() -> onDeleteSurgeryAction)
        );

        box.getChildren().addAll(formRow, surgeryTable);
        return new Tab("Past Surgeries", box);
    }

    private Button createPrimaryMiniBtn(String text) {
        return UiStyle.primaryButton(text);
    }

    // Delete click is passed on to the controller. The handler is looked up at click time,
    // so the setters below can be called after the dialog is built.
    private TableColumn<String, Void> createDeleteColumn(Supplier<Consumer<String>> handler) {
        TableColumn<String, Void> col = new TableColumn<>("Actions");
        col.setCellFactory(c -> new TableCell<>() {
            private final Button deleteBtn = MainView.createDeleteButton();
            {
                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    Consumer<String> action = handler.get();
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

    public void setOnDeleteAllergyAction(Consumer<String> action) {
        this.onDeleteAllergyAction = action;
    }

    public void setOnDeleteConditionAction(Consumer<String> action) {
        this.onDeleteConditionAction = action;
    }

    public void setOnDeleteMedicationAction(Consumer<String> action) {
        this.onDeleteMedicationAction = action;
    }

    public void setOnDeleteSurgeryAction(Consumer<String> action) {
        this.onDeleteSurgeryAction = action;
    }

    public Label getPatientHeaderLabel() {
        return patientHeaderLabel;
    }

    public Label getHistorySummaryLabel() {
        return historySummaryLabel;
    }

    public TableView<String> getAllergyTable() {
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

    public DatePicker getAllergyDatePicker() {
        return allergyDatePicker;
    }

    public TextField getAllergyNotesField() {
        return allergyNotesField;
    }

    public Button getAddAllergyBtn() {
        return addAllergyBtn;
    }

    public TableView<String> getConditionTable() {
        return conditionTable;
    }

    public TextField getConditionNameField() {
        return conditionNameField;
    }

    public DatePicker getConditionDatePicker() {
        return conditionDatePicker;
    }

    public ComboBox<String> getConditionStatusBox() {
        return conditionStatusBox;
    }

    public TextField getConditionNotesField() {
        return conditionNotesField;
    }

    public Button getAddConditionBtn() {
        return addConditionBtn;
    }

    public TableView<String> getMedicationTable() {
        return medicationTable;
    }

    public TextField getMedicationNameField() {
        return medicationNameField;
    }

    public TextField getDosageField() {
        return dosageField;
    }

    public Button getAddMedicationBtn() {
        return addMedicationBtn;
    }

    public TableView<String> getSurgeryTable() {
        return surgeryTable;
    }

    public TextField getProcedureNameField() {
        return procedureNameField;
    }

    public DatePicker getSurgeryDatePicker() {
        return surgeryDatePicker;
    }

    public Button getAddSurgeryBtn() {
        return addSurgeryBtn;
    }
}