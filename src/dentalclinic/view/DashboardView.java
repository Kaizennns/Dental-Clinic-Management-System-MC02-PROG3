package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class DashboardView {

    private VBox root;
    private Button newApptBtn;
    private TableView<String> appointmentsTable;

    public DashboardView() {
        root = new VBox(20);
        root.setPadding(new Insets(24, 28, 24, 28));
        root.setStyle("-fx-background-color: #F1F5F9;");

        buildDashboard();
    }

    private void buildDashboard() {
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label greeting = new Label("Good morning, Dr. Mapolon");
        greeting.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        greeting.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Here's what's happening at BrightSmile Clinic today — Tuesday, November 24, 2026.");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(greeting, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        newApptBtn = new Button("+ New Appointment");
        newApptBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );

        headerRow.getChildren().addAll(titleBox, headerSpacer, newApptBtn);

        HBox summaryCards = new HBox(16);
        VBox patientsCard = createCard("TOTAL PATIENTS", "6", "#0F172A", "Click to view directory →", "#2563EB");
        VBox appointmentsCard = createCard("TODAY'S APPOINTMENTS", "5", "#0F172A", "Manage schedule →", "#6366F1");
        VBox completedCard = createCard("COMPLETED", "1", "#10B981", "Auto-updates on status change", "#10B981");
        VBox pendingCard = createCard("PENDING", "1", "#F59E0B", "Awaiting confirmation", "#D97706");

        summaryCards.getChildren().addAll(patientsCard, appointmentsCard, completedCard, pendingCard);

        VBox tableCard = new VBox(14);
        tableCard.setPadding(new Insets(20));
        tableCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        HBox tableHeaderRow = new HBox();
        tableHeaderRow.setAlignment(Pos.CENTER_LEFT);

        VBox tableTitleBox = new VBox(2);
        Label appointmentsTitle = new Label("Today's Appointments");
        appointmentsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        appointmentsTitle.setTextFill(Color.web("#0F172A"));

        Label appointmentsSub = new Label("Click a patient's name for full clinical history, change status inline, or remove a booking.");
        appointmentsSub.setFont(Font.font("Arial", 12));
        appointmentsSub.setTextFill(Color.web("#64748B"));
        tableTitleBox.getChildren().addAll(appointmentsTitle, appointmentsSub);

        Region tableSpacer = new Region();
        HBox.setHgrow(tableSpacer, Priority.ALWAYS);

        Label viewAllLabel = new Label("View all →");
        viewAllLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        viewAllLabel.setTextFill(Color.web("#2563EB"));

        tableHeaderRow.getChildren().addAll(tableTitleBox, tableSpacer, viewAllLabel);

        appointmentsTable = new TableView<>();
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        appointmentsTable.setPlaceholder(new Label("Appointments from JDBC will display here"));
        VBox.setVgrow(appointmentsTable, Priority.ALWAYS);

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

        appointmentsTable.getColumns().addAll(
                new TableColumn<>("ID"),
                new TableColumn<>("Patient"),
                new TableColumn<>("Dentist"),
                new TableColumn<>("Managed By (Staff)"),
                new TableColumn<>("Time Slot"),
                new TableColumn<>("Reason for Visit"),
                new TableColumn<>("Status (Editable)"),
                actionsCol
        );

        tableCard.getChildren().addAll(tableHeaderRow, appointmentsTable);
        root.getChildren().addAll(headerRow, summaryCards, tableCard);
    }

    private VBox createCard(String title, String value, String valueColor, String subText, String subColor) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        titleLabel.setTextFill(Color.web("#64748B"));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(valueColor));

        Label subLabel = new Label(subText);
        subLabel.setFont(Font.font("Arial", 12));
        subLabel.setTextFill(Color.web(subColor));

        VBox card = new VBox(8, titleLabel, valueLabel, subLabel);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    public VBox getView() {
        return root;
    }

    public Button getNewApptBtn() {
        return newApptBtn;
    }

    public TableView<String> getAppointmentsTable() {
        return appointmentsTable;
    }
}