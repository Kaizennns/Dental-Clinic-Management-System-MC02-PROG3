package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// View class for managing and displaying the clinic's appointments schedule
public class AppointmentsView {

    private VBox root;
    private ComboBox<String> patientFilter;
    private ComboBox<String> statusFilter;
    private TextField searchField;
    private Button newApptBtn;
    private TableView<String> appointmentsTable;

    // Initializes the main layout container and builds the appointments UI
    public AppointmentsView() {
        root = new VBox(20);
        root.setPadding(new Insets(24, 28, 24, 28));
        root.setStyle("-fx-background-color: #F1F5F9;");

        buildAppointmentsView();
    }

    // Assembles the header, search/filter bar, and appointments table
    private void buildAppointmentsView() {
        // Header row containing title, patient dropdown filter, and "+ New Appointment" button
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Appointments Schedule");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Schedule patient visits, assign dentists and clinic staff, and manage booking statuses.");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = new ComboBox<>();
        patientFilter.getItems().addAll("All Patients (Clinic-Wide)");
        patientFilter.setValue("All Patients (Clinic-Wide)");
        patientFilter.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 6 10;" +
                        "-fx-font-size: 13px;"
        );

        newApptBtn = new Button("+ New Appointment");
        newApptBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );

        header.getChildren().addAll(titleBox, headerSpacer, patientFilter, newApptBtn);

        // Search card containing keyword input, search bar, and appointment status filter
        HBox searchCard = new HBox(12);
        searchCard.setAlignment(Pos.CENTER_LEFT);
        searchCard.setPadding(new Insets(14, 18, 14, 18));
        searchCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        Label findLabel = new Label("Find Booking:");
        findLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        findLabel.setTextFill(Color.web("#334155"));

        searchField = new TextField();
        searchField.setPromptText("Search by appointment ID, patient, dentist, staff, or reason for visit...");
        searchField.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 8 12;" +
                        "-fx-font-size: 13px;"
        );
        HBox.setHgrow(searchField, Priority.ALWAYS);

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Statuses", "Pending", "Confirmed", "In Progress", "Completed", "Cancelled", "No-Show");
        statusFilter.setValue("All Statuses");
        statusFilter.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 6 10;" +
                        "-fx-font-size: 13px;"
        );

        searchCard.getChildren().addAll(findLabel, searchField, statusFilter);

        // Card wrapper for the appointments schedule table
        VBox tableCard = new VBox();
        tableCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        appointmentsTable = new TableView<>();
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        appointmentsTable.setPlaceholder(new Label("No appointments scheduled."));
        VBox.setVgrow(appointmentsTable, Priority.ALWAYS);

        // Custom Actions column rendering a Delete button on each populated row
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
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

        // Register all 10 table columns in left-to-right order
        appointmentsTable.getColumns().addAll(
                new TableColumn<>("Appointment ID"),
                new TableColumn<>("Patient"),
                new TableColumn<>("Dentist"),
                new TableColumn<>("Clinic Staff"),
                new TableColumn<>("Date / Time"),
                new TableColumn<>("Reason for Visit"),
                new TableColumn<>("Notes"),
                new TableColumn<>("Status"),
                new TableColumn<>("Created At"),
                actionsCol
        );

        tableCard.getChildren().add(appointmentsTable);
        root.getChildren().addAll(header, searchCard, tableCard);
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