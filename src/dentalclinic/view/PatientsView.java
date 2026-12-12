package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows the clinic's patient directory and records
public class PatientsView {

    private VBox root; // Main layout container that holds all patient page components
    private ComboBox<String> bloodTypeFilter;
    private ComboBox<String> sexFilter;
    private TextField searchField;
    private Button addPatientBtn;

    // Table that displays the patients with each row represented as Strings
    private TableView<String> patientsTable;

    // Callbacks handled by PatientController when row buttons are clicked
    private Consumer<String> onClinicalProfileAction;
    private Consumer<String> onEditAction;
    private Consumer<String> onDeleteAction;

    // Initializes the patients root container and UI components
    public PatientsView() {
        root = UiStyle.page();
        buildPatientsView();
    }

    // Creates all the components to be displayed on the patients page
    private void buildPatientsView() {

        // Creates the header row that holds the title and the Add Patient button
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Patients");

        // Creates an empty space that pushes the Add Patient button to the right
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        addPatientBtn = UiStyle.primaryButton("Add Patient");

        header.getChildren().addAll(title, headerSpacer, addPatientBtn);

        // Creates the row that holds the search field and the filters
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        // The search field takes all the free space in the row
        searchField = UiStyle.searchField("Search patients");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Creates the dropdown filters, the first item is the "show all" choice
        sexFilter = UiStyle.filterBox("All sexes", "Male", "Female");
        bloodTypeFilter = UiStyle.filterBox("All blood types",
                "O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-");

        searchRow.getChildren().addAll(searchField, sexFilter, bloodTypeFilter);

        // Creates the table where each row contains a patient's details
        patientsTable = new TableView<>();
        patientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        patientsTable.setPlaceholder(new Label("No patients registered."));
        VBox.setVgrow(patientsTable, Priority.ALWAYS);

        // Creates a custom Actions column that contains the Clinical Profile, Edit, and Delete buttons for each row
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(240);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            // Creates the reusable buttons for this table cell
            private final Button profileBtn = UiStyle.smallButton("Clinical Profile");
            private final Button editBtn = UiStyle.smallButton("Edit");
            private final Button deleteBtn = MainView.createArchiveButton();

            // Puts the three buttons side by side
            private final HBox actionButtons = new HBox(6, profileBtn, editBtn, deleteBtn);

            // Initializes the event handlers of the buttons
            // Each one passes the patient's full name of its row to the controller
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

            // Show the buttons only on rows that have data
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionButtons);
            }
        });

        // Used to define the columns of your table
        // Tells JavaFX that your table should have ID, Full Name, Sex, Date of Birth, Blood Type, Contact Number, Email, and City columns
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

        // Adds the header row, search row, and patients table to the root container
        root.getChildren().addAll(header, searchRow, patientsTable);
    }

    // Each table row is a string: "ID | Full Name | Sex | DOB | Blood Type | Contact | Email | City".
    // A column shows the piece of that string at its position.
    private TableColumn<String, String> textColumn(String heading, int index) {
        TableColumn<String, String> col = new TableColumn<>(heading);
        col.setCellValueFactory(cell -> {
            // Splits the row at every " | " to get its pieces
            String[] parts = cell.getValue().split(" \\| ", -1);

            // Takes the piece at this column's position, or empty text if the row is too short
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

    // Sets the action that should be performed when a Clinical Profile button is clicked
    public void setOnClinicalProfileAction(Consumer<String> onClinicalProfileAction) {
        this.onClinicalProfileAction = onClinicalProfileAction;
    }

    // Sets the action that should be performed when an Edit button is clicked
    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    // Sets the action that should be performed when a Delete button is clicked
    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    // Returns the root VBox container containing the entire Patients UI
    public VBox getView() {
        return root;
    }

    // Returns the blood type filter dropdown list
    public ComboBox<String> getBloodTypeFilter() {
        return bloodTypeFilter;
    }

    // Returns the sex filter dropdown list
    public ComboBox<String> getSexFilter() {
        return sexFilter;
    }

    // Returns the search field
    public TextField getSearchField() {
        return searchField;
    }

    // Returns the Add Patient button
    public Button getAddPatientBtn() {
        return addPatientBtn;
    }

    // Returns the patients table
    public TableView<String> getPatientsTable() {
        return patientsTable;
    }
}