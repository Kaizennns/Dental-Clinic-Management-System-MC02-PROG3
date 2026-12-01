package dentalclinic.view;

import dentalclinic.model.enums.AppointmentStatus;   // CHANGED (new import)
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Arrays;                              // CHANGED (new import)
import java.util.function.Consumer;

// Shows the clinic's appointments schedule
public class AppointmentsView {

    private VBox root;
    private ComboBox<String> patientFilter;
    private ComboBox<String> statusFilter;
    private TextField searchField;
    private Button newApptBtn;
    private TableView<String> appointmentsTable;

    // Callbacks handled by AppointmentsController when row buttons are clicked
    private Consumer<String> onRescheduleAction;
    private Consumer<String> onDeleteAction;

    public AppointmentsView() {
        root = UiStyle.page();
        buildAppointmentsView();
    }

    private void buildAppointmentsView() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Appointments");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = UiStyle.filterBox("All patients");
        newApptBtn = UiStyle.primaryButton("New Appointment");

        header.getChildren().addAll(title, headerSpacer, patientFilter, newApptBtn);

        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        searchField = UiStyle.searchField("Search appointments");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // CHANGED: filter options come from the enum
        statusFilter = UiStyle.filterBox("All statuses",
                Arrays.stream(AppointmentStatus.values()).map(Enum::name).toArray(String[]::new));

        searchRow.getChildren().addAll(searchField, statusFilter);

        appointmentsTable = new TableView<>();
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        appointmentsTable.setPlaceholder(new Label("No appointments scheduled."));
        VBox.setVgrow(appointmentsTable, Priority.ALWAYS);

        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(170);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button rescheduleBtn = UiStyle.smallButton("Reschedule");
            private final Button deleteBtn = MainView.createDeleteButton();
            private final HBox actionButtons = new HBox(6, rescheduleBtn, deleteBtn);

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

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionButtons);
            }
        });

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

        root.getChildren().addAll(header, searchRow, appointmentsTable);
    }

    public void setOnRescheduleAction(Consumer<String> onRescheduleAction) {
        this.onRescheduleAction = onRescheduleAction;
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

    public ComboBox<String> getStatusFilter() {
        return statusFilter;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public Button getNewApptBtn() {
        return newApptBtn;
    }

    public TableView<String> getAppointmentsTable() {
        return appointmentsTable;
    }
}