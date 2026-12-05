package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows the list of clinic staff with search, add, edit and delete
public class StaffView {

    private VBox root; // Main layout container that holds all clinic staff page components
    private TextField searchField;
    private Button addStaffBtn;

    // Table that displays the clinic staff with each row represented as Strings
    private TableView<String> staffTable;

    // Callbacks handled by StaffController when row buttons are clicked
    private Consumer<String> onEditAction;
    private Consumer<String> onDeleteAction;

    // Initializes the clinic staff root container and UI components
    public StaffView() {
        root = UiStyle.page();
        buildStaffView();
    }

    // Creates all the components to be displayed on the clinic staff page
    private void buildStaffView() {

        // Creates the header row that holds the title and the Add Staff button
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Clinic Staff");

        // Creates an empty space that pushes the Add Staff button to the right
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        addStaffBtn = UiStyle.primaryButton("Add Staff");

        header.getChildren().addAll(title, headerSpacer, addStaffBtn);

        // Creates the search field where the users can type in and filter staff
        searchField = UiStyle.searchField("Search staff");

        // Creates the table where each row contains a staff member's details
        staffTable = new TableView<>();
        staffTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        staffTable.setPlaceholder(new Label("No staff found."));
        VBox.setVgrow(staffTable, Priority.ALWAYS);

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

        // Each row looks like: ID | Full Name | Sex | Date of Birth | Contact | Email | Role | Hire Date
        // Used to define the columns of your table
        // Tells JavaFX that your table should have ID, Full Name, Sex, Date of Birth, Contact Number, Email, Role, and Hire Date columns
        staffTable.getColumns().addAll(
                UiStyle.pipeColumn("ID", 0),
                UiStyle.pipeColumn("Full Name", 1),
                UiStyle.pipeColumn("Sex", 2),
                UiStyle.pipeColumn("Date of Birth", 3),
                UiStyle.pipeColumn("Contact Number", 4),
                UiStyle.pipeColumn("Email", 5),
                UiStyle.pipeColumn("Role", 6),
                UiStyle.pipeColumn("Hire Date", 7),
                actionsCol
        );

        // Adds the header row, search field, and staff table to the root container
        root.getChildren().addAll(header, searchField, staffTable);
    }

    // Sets the action that should be performed when an Edit button is clicked
    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    // Sets the action that should be performed when a Delete button is clicked
    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    // Returns the root VBox container containing the entire Clinic Staff UI
    public VBox getView() {
        return root;
    }

    // Returns the search field
    public TextField getSearchField() {
        return searchField;
    }

    // Returns the Add Staff button
    public Button getAddStaffBtn() {
        return addStaffBtn;
    }

    // Returns the clinic staff table
    public TableView<String> getStaffTable() {
        return staffTable;
    }
}