package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PatientsView {

    private VBox root;
    private Button addPatientBtn;
    private TextField searchField;
    private Label patientCountLabel;
    private TableView<String> patientsTable;

    public PatientsView() {
        root = new VBox(20);
        root.setPadding(new Insets(24, 28, 24, 28));
        root.setStyle("-fx-background-color: #F1F5F9;");

        buildPatientsView();
    }

    private void buildPatientsView() {
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Patients Directory");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Manage registered patients, medical history, allergies, medications, conditions, and surgeries.");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        addPatientBtn = new Button("+ Add New Patient");
        addPatientBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );

        header.getChildren().addAll(titleBox, headerSpacer, addPatientBtn);

        HBox searchCard = new HBox(12);
        searchCard.setAlignment(Pos.CENTER_LEFT);
        searchCard.setPadding(new Insets(14, 18, 14, 18));
        searchCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        Label findLabel = new Label("Find Patient:");
        findLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        findLabel.setTextFill(Color.web("#334155"));

        searchField = new TextField();
        searchField.setPromptText("Type patient name, ID (e.g. P-2041), blood type, city, allergy, or condition...");
        searchField.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 8 12;" +
                        "-fx-font-size: 13px;"
        );
        HBox.setHgrow(searchField, Priority.ALWAYS);

        patientCountLabel = new Label("0 patients");
        patientCountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        patientCountLabel.setTextFill(Color.web("#64748B"));

        searchCard.getChildren().addAll(findLabel, searchField, patientCountLabel);

        VBox tableCard = new VBox();
        tableCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        patientsTable = new TableView<>();
        patientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        patientsTable.setPlaceholder(new Label("No patient records found.")); // Gets displayed when theres no records yet
        VBox.setVgrow(patientsTable, Priority.ALWAYS);

        // Creates two interactive buttons inside Actions Column
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button profileBtn = new Button("Clinical Profile");
            private final Button deleteBtn = MainView.createDeleteButton();
            private final HBox actionBox = new HBox(6, profileBtn, deleteBtn);

            {
                actionBox.setAlignment(Pos.CENTER_LEFT);
                profileBtn.setFont(Font.font("Arial", FontWeight.BOLD, 11));
                profileBtn.setPadding(new Insets(5, 10, 5, 10));
                profileBtn.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-background-radius: 5;");

                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    getTableView().getItems().remove(item);
                });
            }

            // Show the delete button only on populated rows and leave empty rows blank
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionBox);
            }
        });

        // Register the 8 patient directory columns in display order
        patientsTable.getColumns().addAll(
                new TableColumn<>("ID"),
                new TableColumn<>("Full Name"),
                new TableColumn<>("Sex / Age"),
                new TableColumn<>("Contact & Email"),
                new TableColumn<>("Blood Type"),
                new TableColumn<>("Allergies"),
                new TableColumn<>("Medical History Summary"),
                actionsCol
        );

        tableCard.getChildren().add(patientsTable);
        root.getChildren().addAll(header, searchCard, tableCard);
    }

    public VBox getView() {
        return root;
    }

    public Button getAddPatientBtn() {
        return addPatientBtn;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public Label getPatientCountLabel() {
        return patientCountLabel;
    }

    public TableView<String> getPatientsTable() {
        return patientsTable;
    }
}