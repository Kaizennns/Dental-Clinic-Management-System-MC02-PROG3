package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows the clinic's patient directory and records
public class PatientsView {

    private VBox root;
    private ComboBox<String> bloodTypeFilter;
    private ComboBox<String> sexFilter;
    private TextField searchField;
    private Button addPatientBtn;
    private TableView<String> patientsTable;

    // Callbacks handled by PatientsController when row buttons are clicked
    private Consumer<String> onClinicalProfileAction;
    private Consumer<String> onEditAction;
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

        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        searchField = UiStyle.searchField("Search patients");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        sexFilter = UiStyle.filterBox("All sexes", "Male", "Female");
        bloodTypeFilter = UiStyle.filterBox("All blood types",
                "O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-");

        searchRow.getChildren().addAll(searchField, sexFilter, bloodTypeFilter);

        patientsTable = new TableView<>();
        patientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        patientsTable.setPlaceholder(new Label("No patients registered."));
        VBox.setVgrow(patientsTable, Priority.ALWAYS);

        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(240);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button profileBtn = UiStyle.smallButton("Clinical Profile");
            private final Button editBtn = UiStyle.smallButton("Edit");
            private final Button deleteBtn = MainView.createDeleteButton();
            private final HBox actionButtons = new HBox(6, profileBtn, editBtn, deleteBtn);

            {
                actionButtons.setAlignment(Pos.CENTER);

                profileBtn.setOnAction(e -> {
                    String item = nameOf(getTableView().getItems().get(getIndex()));
                    if (onClinicalProfileAction != null) {
                        onClinicalProfileAction.accept(item);
                    }
                });

                editBtn.setOnAction(e -> {
                    String item = nameOf(getTableView().getItems().get(getIndex()));
                    if (onEditAction != null) {
                        onEditAction.accept(item);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    String item = nameOf(getTableView().getItems().get(getIndex()));
                    if (onDeleteAction != null) {
                        onDeleteAction.accept(item);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionButtons);
            }
        });

        patientsTable.getColumns().addAll(
                textColumn("ID", 0),
                textColumn("Full Name", 1),
                textColumn("Sex", 2),
                textColumn("Date of Birth", 3),
                textColumn("Blood Type", 4),
                textColumn("Contact Number", 5),
                textColumn("Email", 6),
                textColumn("City", 7),
                actionsCol
        );

        root.getChildren().addAll(header, searchRow, patientsTable);
    }

    // Each table row is a string: "ID | Full Name | Sex | DOB | Blood Type | Contact | Email | City".
    // A column shows the piece of that string at its position.
    private TableColumn<String, String> textColumn(String heading, int index) {
        TableColumn<String, String> col = new TableColumn<>(heading);
        col.setCellValueFactory(cell -> {
            String[] parts = cell.getValue().split(" \\| ", -1);
            String value = index < parts.length ? parts[index] : "";
            return new javafx.beans.property.SimpleStringProperty(value);
        });
        return col;
    }

    // The patient's full name is the second piece of the row
    private String nameOf(String row) {
        String[] parts = row.split(" \\| ", -1);
        return parts.length > 1 ? parts[1] : row;
    }

    public void setOnClinicalProfileAction(Consumer<String> onClinicalProfileAction) {
        this.onClinicalProfileAction = onClinicalProfileAction;
    }

    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    public VBox getView() {
        return root;
    }

    public ComboBox<String> getBloodTypeFilter() {
        return bloodTypeFilter;
    }

    public ComboBox<String> getSexFilter() {
        return sexFilter;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public Button getAddPatientBtn() {
        return addPatientBtn;
    }

    public TableView<String> getPatientsTable() {
        return patientsTable;
    }
}