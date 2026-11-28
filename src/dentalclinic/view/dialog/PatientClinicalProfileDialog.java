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

    public PatientClinicalProfileDialog() {
        setTitle("Patient Clinical Profile & Medical History");
        setHeaderText("Detailed Clinical Record, Allergies, Conditions, Medications & Surgeries");
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        buildProfileDialog();
    }

    private void buildProfileDialog() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(14));
        container.setPrefSize(840, 480);
        container.setStyle("-fx-background-color: #F6F4EF;");

        VBox summaryCard = new VBox(4);
        summaryCard.setPadding(new Insets(12, 16, 12, 16));
        summaryCard.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-radius: 8; -fx-background-radius: 8;");

        patientHeaderLabel = new Label("Patient Clinical Summary");
        patientHeaderLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        patientHeaderLabel.setTextFill(Color.web("#0F172A"));

        historySummaryLabel = new Label("MedicalHistory ID: — | Blood Type: — | Smoking: — | Alcohol: — | Pregnancy: —");
        historySummaryLabel.setFont(Font.font("Arial", 12));
        historySummaryLabel.setTextFill(Color.web("#475569"));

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

        Button closeBtn = (Button) getDialogPane().lookupButton(ButtonType.CLOSE);
        if (closeBtn != null) {
            closeBtn.setStyle(UiStyle.SECONDARY);
        }
    }

    private Tab buildAllergyTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #F6F4EF;");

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
                createDeleteColumn()
        );

        box.getChildren().addAll(formRow, allergyTable);
        return new Tab("Allergies", box);
    }

    private Tab buildConditionTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #F6F4EF;");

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
                createDeleteColumn()
        );

        box.getChildren().addAll(formRow, conditionTable);
        return new Tab("Medical Conditions", box);
    }

    private Tab buildMedicationTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #F6F4EF;");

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
                createDeleteColumn()
        );

        box.getChildren().addAll(formRow, medicationTable);
        return new Tab("Medications", box);
    }

    private Tab buildSurgeryTab() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #F6F4EF;");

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
                createDeleteColumn()
        );

        box.getChildren().addAll(formRow, surgeryTable);
        return new Tab("Past Surgeries", box);
    }

    private Button createPrimaryMiniBtn(String text) {
        Button btn = new Button(text);
        btn.setStyle(UiStyle.PRIMARY);
        return btn;
    }

    private TableColumn<String, Void> createDeleteColumn() {
        TableColumn<String, Void> col = new TableColumn<>("Actions");
        col.setCellFactory(c -> new TableCell<>() {
            private final Button deleteBtn = MainView.createDeleteButton();
            {
                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    getTableView().getItems().remove(item);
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

    public Label getPatientHeaderLabel() { return patientHeaderLabel; }
    public Label getHistorySummaryLabel() { return historySummaryLabel; }
    public TableView<String> getAllergyTable() { return allergyTable; }
    public TextField getAllergenField() { return allergenField; }
    public ComboBox<String> getAllergySeverityBox() { return allergySeverityBox; }
    public TextField getReactionField() { return reactionField; }
    public DatePicker getAllergyDatePicker() { return allergyDatePicker; }
    public TextField getAllergyNotesField() { return allergyNotesField; }
    public Button getAddAllergyBtn() { return addAllergyBtn; }
    public TableView<String> getConditionTable() { return conditionTable; }
    public TextField getConditionNameField() { return conditionNameField; }
    public DatePicker getConditionDatePicker() { return conditionDatePicker; }
    public ComboBox<String> getConditionStatusBox() { return conditionStatusBox; }
    public TextField getConditionNotesField() { return conditionNotesField; }
    public Button getAddConditionBtn() { return addConditionBtn; }
    public TableView<String> getMedicationTable() { return medicationTable; }
    public TextField getMedicationNameField() { return medicationNameField; }
    public TextField getDosageField() { return dosageField; }
    public Button getAddMedicationBtn() { return addMedicationBtn; }
    public TableView<String> getSurgeryTable() { return surgeryTable; }
    public TextField getProcedureNameField() { return procedureNameField; }
    public DatePicker getSurgeryDatePicker() { return surgeryDatePicker; }
    public Button getAddSurgeryBtn() { return addSurgeryBtn; }
}