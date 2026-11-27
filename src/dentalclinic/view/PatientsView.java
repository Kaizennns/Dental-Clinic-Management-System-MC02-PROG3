package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

public class PatientsView {

    private VBox root;
    private Button addPatientBtn;
    private TextField searchField;
    private Label patientCountLabel;
    private TableView<String> patientsTable;

    // Callbacks handled by PatientsController when row buttons are clicked
    private Consumer<String> onClinicalProfileAction;
    private Consumer<String> onDeleteAction;

    public PatientsView() {
        root = UiStyle.page();
        buildPatientsView();
    }

    private void buildPatientsView() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Patients");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        addPatientBtn = UiStyle.primaryButton("Add Patient");

        header.getChildren().addAll(title, headerSpacer, addPatientBtn);

        // Search box with the number of patients shown
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        searchField = UiStyle.searchField("Search by name, ID, blood type or city");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        patientCountLabel = UiStyle.muted("0 patients");

        searchRow.getChildren().addAll(searchField, patientCountLabel);

        patientsTable = new TableView<>();
        patientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        patientsTable.setPlaceholder(new Label("No patients found."));
        VBox.setVgrow(patientsTable, Priority.ALWAYS);

        // Actions column: Clinical Profile and Delete buttons, handled by PatientsController
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(185);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button profileBtn = UiStyle.smallButton("Clinical Profile");
            private final Button deleteBtn = MainView.createDeleteButton();
            private final HBox actionBox = new HBox(6, profileBtn, deleteBtn);

            {
                actionBox.setAlignment(Pos.CENTER_LEFT);

                profileBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onClinicalProfileAction != null) {
                        onClinicalProfileAction.accept(item);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onDeleteAction != null) {
                        onDeleteAction.accept(item);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionBox);
            }
        });

        patientsTable.getColumns().addAll(
                new TableColumn<>("ID"),
                new TableColumn<>("Name"),
                new TableColumn<>("Sex / Age"),
                new TableColumn<>("Contact"),
                new TableColumn<>("Blood type"),
                new TableColumn<>("Allergies"),
                new TableColumn<>("Medical history"),
                actionsCol
        );

        root.getChildren().addAll(header, searchRow, patientsTable);
    }

    public void setOnClinicalProfileAction(Consumer<String> onClinicalProfileAction) {
        this.onClinicalProfileAction = onClinicalProfileAction;
    }

    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    public VBox getView() {
        return root;
    }

    public Button getAddPatientBtn() {
        return addPatientBtn;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public Label getPatientCountLabel() {
        return patientCountLabel;
    }

    public TableView<String> getPatientsTable() {
        return patientsTable;
    }
}