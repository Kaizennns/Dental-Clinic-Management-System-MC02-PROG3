package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows clinical treatments and dental procedures
public class TreatmentsView {

    private VBox root;
    private ComboBox<String> patientFilter;
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private Button addProcedureBtn;
    private TableView<String> treatmentsTable;

    // Callback handled by TreatmentsController when a row's Edit button is clicked
    private Consumer<String> onEditAction;

    // Callback handled by TreatmentsController when a row's Delete button is clicked
    private Consumer<String> onDeleteAction;

    // Initializes the treatments root container and UI components
    public TreatmentsView() {
        root = UiStyle.page();
        buildTreatmentsView();
    }

    // Creates all the components to be displayed on the treatments page
    private void buildTreatmentsView() {
        // Title, patient filter and the add button
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Treatments");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = UiStyle.filterBox("All patients"); // Creates the dropdown patient filter box
        addProcedureBtn = UiStyle.primaryButton("Add Procedure");

        header.getChildren().addAll(title, headerSpacer, patientFilter, addProcedureBtn);

        // Creates the row that holds the search field and the status filter
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        searchField = UiStyle.searchField("Search treatments");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        statusFilter = UiStyle.filterBox("All statuses",
                "Planned", "Scheduled", "In Progress", "Completed", "Cancelled");

        searchRow.getChildren().addAll(searchField, statusFilter);

        // Creates the table where each row contains a treatment's details
        treatmentsTable = new TableView<>();
        treatmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        treatmentsTable.setPlaceholder(new Label("No treatments found."));
        VBox.setVgrow(treatmentsTable, Priority.ALWAYS);

        // Actions column: the Edit and Delete clicks are passed on to TreatmentsController
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(130);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = UiStyle.smallButton("Edit");
            private final Button deleteBtn = MainView.createDeleteButton();

            // Puts the two buttons side by side
            private final HBox actionButtons = new HBox(6, editBtn, deleteBtn);
            {
                actionButtons.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onEditAction != null) {
                        onEditAction.accept(item);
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
        // Tells JavaFX that your table should have ID, Patient, Record / Diagnosis, Tooth, Treatment, Description, Date, Planned, Actual, and Status columns
        treatmentsTable.getColumns().addAll(
                UiStyle.pipeColumn("ID", 0),
                UiStyle.pipeColumn("Patient", 1),
                UiStyle.pipeColumn("Record / Diagnosis", 2),
                UiStyle.pipeColumn("Tooth", 3),
                UiStyle.pipeColumn("Treatment", 4),
                UiStyle.pipeColumn("Description", 5),
                UiStyle.pipeColumn("Date", 6),
                UiStyle.pipeColumn("Planned (₱)", 7),
                UiStyle.pipeColumn("Actual (₱)", 8),
                UiStyle.pipeColumn("Status", 9),
                actionsCol
        );

        // Adds the header row, search row, and treatments table to the root container
        root.getChildren().addAll(header, searchRow, treatmentsTable);
    }

    // Sets the action that should be performed when an Edit button is clicked
    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    // Sets the action that should be performed when a Delete button is clicked
    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    public VBox getView() {
        return root;
    }

    public ComboBox<String> getPatientFilter() {
        return patientFilter;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public ComboBox<String> getStatusFilter() {
        return statusFilter;
    }

    public Button getAddProcedureBtn() {
        return addProcedureBtn;
    }

    public TableView<String> getTreatmentsTable() {
        return treatmentsTable;
    }
}