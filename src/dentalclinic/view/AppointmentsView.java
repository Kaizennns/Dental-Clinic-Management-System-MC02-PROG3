package dentalclinic.view;

import dentalclinic.model.enums.AppointmentStatus;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows the clinic's appointments schedule
public class AppointmentsView {

    private VBox root; // Main layout container that holds all appointment page components
    private ComboBox<String> patientFilter;
    private ComboBox<String> statusFilter;
    private TextField searchField;
    private Button newApptBtn;

    // Table that displays the appointments with each row represented as Strings
    private TableView<String> appointmentsTable;

    // Callbacks handled by AppointmentController when row buttons are clicked
    private Consumer<String> onRescheduleAction;
    private Consumer<String> onDeleteAction;

    // Initializes the appointments root container and UI components
    public AppointmentsView() {
        root = UiStyle.page();
        buildAppointmentsView();
    }

    // Creates all the components to be displayed on the appointments page
    private void buildAppointmentsView() {

        // Creates the header row that holds the title, patient filter, and New Appointment button
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Appointments");

        // Creates an empty space that pushes the filter and button to the right
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = UiStyle.filterBox("All patients");
        newApptBtn = UiStyle.primaryButton("New Appointment");

        header.getChildren().addAll(title, headerSpacer, patientFilter, newApptBtn);

        // Creates the row that holds the search field and the status filter
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        // The search field takes all the free space in the row
        searchField = UiStyle.searchField("Search appointments");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Gets all constants of the AppointmentStatus enum and store it inside an AppointmentStatus array
        AppointmentStatus[] statuses = AppointmentStatus.values();

        // Creates a new String array with the same number of elements as the statuses array
        // The dropdown can only show text, not enum values
        String[] statusNames = new String[statuses.length];

        // Copies the name of each status into the array
        for (int i = 0; i < statuses.length; i++) {
            statusNames[i] = statuses[i].name(); // name() turns the status into String, like "SCHEDULED"
        }

        // Creates the status dropdown, the first item "All statuses" means there is no filter yet
        // The status names we copied are added after it
        statusFilter = UiStyle.filterBox("All statuses", statusNames);

        // Adds the searchField and status filter to its search row HBox container
        searchRow.getChildren().addAll(searchField, statusFilter);

        // Creates the table where each row contains an appointment's details
        appointmentsTable = new TableView<>();
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        appointmentsTable.setPlaceholder(new Label("No appointments scheduled."));
        VBox.setVgrow(appointmentsTable, Priority.ALWAYS);

        // Creates a custom Actions column that contains the Reschedule and Delete buttons for each row
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(170);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            // Creates the reusable buttons for this table cell
            private final Button rescheduleBtn = UiStyle.smallButton("Reschedule");
            private final Button deleteBtn = MainView.createArchiveButton();

            // Puts the two buttons side by side
            private final HBox actionButtons = new HBox(6, rescheduleBtn, deleteBtn);

            // Initializes the event handlers of the buttons
            // Each one passes the text of its row to the controller
            {
                actionButtons.setAlignment(Pos.CENTER);

                rescheduleBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onRescheduleAction != null) {
                        onRescheduleAction.accept(item);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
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
        // Tells JavaFX that your table should have ID, Patient, Dentist, Staff, Date and time, Reason, Notes, and Status columns
        appointmentsTable.getColumns().addAll(
                UiStyle.pipeColumn("ID", 0),
                UiStyle.pipeColumn("Patient", 1),
                UiStyle.pipeColumn("Dentist", 2),
                UiStyle.pipeColumn("Staff", 3),
                UiStyle.pipeColumn("Date and time", 4),
                UiStyle.pipeColumn("Reason", 5),
                UiStyle.pipeColumn("Notes", 6),
                UiStyle.pipeColumn("Status", 7),
                actionsCol
        );

        // Adds the header row, search row, and appointments table to the root container
        root.getChildren().addAll(header, searchRow, appointmentsTable);
    }

    // Sets the action that should be performed when a Reschedule button is clicked
    public void setOnRescheduleAction(Consumer<String> onRescheduleAction) {
        this.onRescheduleAction = onRescheduleAction;
    }

    // Sets the action that should be performed when a Delete button is clicked
    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    // Returns the root VBox container containing the entire Appointments UI
    public VBox getView() {
        return root;
    }

    // Returns the patient filter
    public ComboBox<String> getPatientFilter() {
        return patientFilter;
    }

    // Returns the status filter
    public ComboBox<String> getStatusFilter() {
        return statusFilter;
    }

    // Returns the search field
    public TextField getSearchField() {
        return searchField;
    }

    // Returns the New Appointment button
    public Button getNewApptBtn() {
        return newApptBtn;
    }

    // Returns the appointments table
    public TableView<String> getAppointmentsTable() {
        return appointmentsTable;
    }
}