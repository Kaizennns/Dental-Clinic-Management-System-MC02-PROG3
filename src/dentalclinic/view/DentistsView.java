package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows the list of dentists with search, add, edit and delete
public class DentistsView {

    private VBox root; // Main layout container that holds all dentist page components
    private TextField searchField;
    private Button addDentistBtn;

    // Table that displays the dentists with each row represented as Strings
    private TableView<String> dentistsTable;

    // Callbacks handled by DentistController when row buttons are clicked
    private Consumer<String> onEditAction;
    private Consumer<String> onDeleteAction;

    // Initializes the dentists root container and UI components
    public DentistsView() {
        root = UiStyle.page();
        buildDentistsView();
    }

    // Creates all the components to be displayed on the dentists page
    private void buildDentistsView() {

        // Creates the header row that holds the title and the Add Dentist button
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Dentists");

        // Creates an empty space that pushes the Add Dentist button to the right
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        addDentistBtn = UiStyle.primaryButton("Add Dentist");

        header.getChildren().addAll(title, headerSpacer, addDentistBtn);

        // Creates the search field where the users can type in and filter dentists
        searchField = UiStyle.searchField("Search dentists");

        // Creates the table where each row contains a dentist's details
        dentistsTable = new TableView<>();
        dentistsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        dentistsTable.setPlaceholder(new Label("No dentists found."));
        VBox.setVgrow(dentistsTable, Priority.ALWAYS);

        // Creates a custom Actions column that contains the Edit and Delete buttons for each row
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(150);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            // Creates the reusable buttons for this table cell
            private final Button editBtn = UiStyle.smallButton("Edit");
            private final Button deleteBtn = MainView.createDeleteButton();

            // Puts the two buttons side by side
            private final HBox actionButtons = new HBox(6, editBtn, deleteBtn);

            // Initializes the event handlers of the buttons
            // Each one passes the text of its row to the controller
            {
                actionButtons.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> {
                    String row = getTableView().getItems().get(getIndex());
                    if (onEditAction != null) {
                        onEditAction.accept(row);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    String row = getTableView().getItems().get(getIndex());
                    if (onDeleteAction != null) {
                        onDeleteAction.accept(row);
                    }
                });
            }

            // Show the buttons only on rows that have data
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(actionButtons);
                }
            }
        });

        // Each row looks like: ID | Full Name | Sex | Date of Birth | Contact | Email | License | Specialization
        // Used to define the columns of your table
        // Tells JavaFX that your table should have ID, Full Name, Sex, Date of Birth, Contact Number, Email, License No., and Specialization columns
        dentistsTable.getColumns().addAll(
                UiStyle.pipeColumn("ID", 0),
                UiStyle.pipeColumn("Full Name", 1),
                UiStyle.pipeColumn("Sex", 2),
                UiStyle.pipeColumn("Date of Birth", 3),
                UiStyle.pipeColumn("Contact Number", 4),
                UiStyle.pipeColumn("Email", 5),
                UiStyle.pipeColumn("License No.", 6),
                UiStyle.pipeColumn("Specialization", 7),
                actionsCol
        );

        // Adds the header row, search field, and dentists table to the root container
        root.getChildren().addAll(header, searchField, dentistsTable);
    }

    // Sets the action that should be performed when an Edit button is clicked
    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    // Sets the action that should be performed when a Delete button is clicked
    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    // Returns the root VBox container containing the entire Dentists UI
    public VBox getView() {
        return root;
    }

    // Returns the search field
    public TextField getSearchField() {
        return searchField;
    }

    // Returns the Add Dentist button
    public Button getAddDentistBtn() {
        return addDentistBtn;
    }

    // Returns the dentists table
    public TableView<String> getDentistsTable() {
        return dentistsTable;
    }
}