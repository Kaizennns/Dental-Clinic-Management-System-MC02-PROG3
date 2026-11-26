package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// View class for managing and displaying clinical treatments and dental procedures
public class TreatmentsView {

    private VBox root;
    private ComboBox<String> patientFilter;
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private Button addProcedureBtn;
    private TableView<String> treatmentsTable;

    // Initializes the main layout container and builds the treatments UI
    public TreatmentsView() {
        root = new VBox(20);
        root.setPadding(new Insets(24, 28, 24, 28));
        root.setStyle("-fx-background-color: #F1F5F9;");

        buildTreatmentsView();
    }

    // Assembles the header, search/filter bar, and treatments table
    private void buildTreatmentsView() {
        // Header row containing title, patient dropdown filter, and "+ Add Procedure" button
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Treatments & Procedures");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Manage clinical treatments, diagnoses resolved, planned vs. actual costs, and patient procedures.");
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

        addProcedureBtn = new Button("+ Add Procedure");
        addProcedureBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );

        header.getChildren().addAll(titleBox, headerSpacer, patientFilter, addProcedureBtn);

        // Search card containing keyword input, search bar, and treatment status filter
        HBox searchCard = new HBox(12);
        searchCard.setAlignment(Pos.CENTER_LEFT);
        searchCard.setPadding(new Insets(14, 18, 14, 18));
        searchCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        Label findLabel = new Label("Find Treatment:");
        findLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        findLabel.setTextFill(Color.web("#334155"));

        searchField = new TextField();
        searchField.setPromptText("Search by treatment ID, patient name, procedure, diagnosis, tooth #, or notes...");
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
        statusFilter.getItems().addAll("All Statuses", "Planned", "Scheduled", "In Progress", "Completed", "Cancelled");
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

        // Card wrapper for the treatments and procedures table
        VBox tableCard = new VBox();
        tableCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        treatmentsTable = new TableView<>();
        treatmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        treatmentsTable.setPlaceholder(new Label("No treatment records found."));
        VBox.setVgrow(treatmentsTable, Priority.ALWAYS);

        // Custom Actions column with a Delete button for each populated row
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = MainView.createDeleteButton();
            {
                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    getTableView().getItems().remove(item);
                });
            }

            // Show the delete button only on populated rows and leave empty rows blank
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        // Register all 11 table columns in left-to-right order
        treatmentsTable.getColumns().addAll(
                new TableColumn<>("Treatment ID"),
                new TableColumn<>("Patient"),
                new TableColumn<>("Record / Diagnosis"),
                new TableColumn<>("Tooth #"),
                new TableColumn<>("Treatment Name"),
                new TableColumn<>("Description & Notes"),
                new TableColumn<>("Date"),
                new TableColumn<>("Planned Cost (₱)"),
                new TableColumn<>("Actual Cost (₱)"),
                new TableColumn<>("Status"),
                actionsCol
        );

        tableCard.getChildren().add(treatmentsTable);

        // Assemble the header, search bar, and table sections vertically into the root layout
        root.getChildren().addAll(header, searchCard, tableCard);
    }

    // Getter methods exposing UI controls for controller event and filter binding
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