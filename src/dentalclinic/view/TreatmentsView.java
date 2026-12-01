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

    // Callback handled by TreatmentsController when a row's Delete button is clicked
    private Consumer<String> onDeleteAction;

    public TreatmentsView() {
        root = UiStyle.page();
        buildTreatmentsView();
    }

    private void buildTreatmentsView() {
        // Title, patient filter and the add button
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Treatments");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = UiStyle.filterBox("All patients");
        addProcedureBtn = UiStyle.primaryButton("Add Procedure");

        header.getChildren().addAll(title, headerSpacer, patientFilter, addProcedureBtn);

        // Search box and status filter
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        searchField = UiStyle.searchField("Search treatments");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        statusFilter = UiStyle.filterBox("All statuses",
                "Planned", "Scheduled", "In Progress", "Completed", "Cancelled");

        searchRow.getChildren().addAll(searchField, statusFilter);

        treatmentsTable = new TableView<>();
        treatmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        treatmentsTable.setPlaceholder(new Label("No treatments found."));
        VBox.setVgrow(treatmentsTable, Priority.ALWAYS);

        // Actions column: the Delete click is passed on to TreatmentsController
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = MainView.createDeleteButton();
            {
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
                setGraphic(empty ? null : deleteBtn);
            }
        });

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

        root.getChildren().addAll(header, searchRow, treatmentsTable);
    }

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