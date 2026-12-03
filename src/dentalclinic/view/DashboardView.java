package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

import static javafx.scene.layout.HBox.*;

public class DashboardView {

    private VBox root;
    private Button newApptBtn;
    private VBox patientsCard;
    private VBox appointmentsCard;
    private Label viewAllLabel;

    // The numbers on the summary cards (filled in by DashboardController)
    private Label totalPatientsValue;
    private Label todaysAppointmentsValue;
    private Label completedValue;
    private Label pendingValue;
    private TableView<String> appointmentsTable;

    // Callback handled by DashboardController when a row's Delete button is clicked
    private Consumer<String> onDeleteAction;

    public DashboardView() {
        root = UiStyle.page();
        buildDashboard();
    }

    private void buildDashboard() {
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label greeting = UiStyle.title("Good morning, Dr. Mapolon");

        Region headerSpacer = new Region();
        setHgrow(headerSpacer, Priority.ALWAYS);

        newApptBtn = UiStyle.primaryButton("New Appointment");

        headerRow.getChildren().addAll(greeting, headerSpacer, newApptBtn);

        HBox summaryCards = new HBox(12);
        patientsCard = createCard("Total patients", "0", UiStyle.TEXT, "View directory");
        patientsCard.setCursor(Cursor.HAND);
        totalPatientsValue = valueLabelOf(patientsCard);

        appointmentsCard = createCard("Today's appointments", "0", UiStyle.ACCENT, "Manage schedule");
        appointmentsCard.setCursor(Cursor.HAND);
        todaysAppointmentsValue = valueLabelOf(appointmentsCard);

        VBox completedCard = createCard("Completed", "0", "#2E7D5B", "");
        completedValue = valueLabelOf(completedCard);

        VBox pendingCard = createCard("Pending", "0", "#C9822B", "");
        pendingValue = valueLabelOf(pendingCard);

        summaryCards.getChildren().addAll(patientsCard, appointmentsCard, completedCard, pendingCard);

        HBox tableHeaderRow = new HBox();
        tableHeaderRow.setAlignment(Pos.CENTER_LEFT);

        Label appointmentsTitle = UiStyle.sectionTitle("Today's appointments");

        Region tableSpacer = new Region();
        setHgrow(tableSpacer, Priority.ALWAYS);

        viewAllLabel = new Label("View all");
        viewAllLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        viewAllLabel.setTextFill(Color.web(UiStyle.ACCENT));
        viewAllLabel.setCursor(Cursor.HAND);

        tableHeaderRow.getChildren().addAll(appointmentsTitle, tableSpacer, viewAllLabel);

        appointmentsTable = new TableView<>();
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        appointmentsTable.setPlaceholder(new Label("No appointments today."));
        VBox.setVgrow(appointmentsTable, Priority.ALWAYS);

        // Actions column: the Delete click is passed on to DashboardController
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

            // Show the button only on rows that have data
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        // Each row is "ID | Patient | Dentist | Staff | Time | Reason | Status"
        appointmentsTable.getColumns().addAll(
                UiStyle.pipeColumn("ID", 0),
                UiStyle.pipeColumn("Patient", 1),
                UiStyle.pipeColumn("Dentist", 2),
                UiStyle.pipeColumn("Staff", 3),
                UiStyle.pipeColumn("Time", 4),
                UiStyle.pipeColumn("Reason", 5),
                UiStyle.pipeColumn("Status", 6),
                actionsCol
        );

        root.getChildren().addAll(headerRow, summaryCards, tableHeaderRow, appointmentsTable);
    }

    // subText can be empty, in which case no third line is shown
    private VBox createCard(String title, String value, String valueColor, String subText) {
        Label titleLabel = UiStyle.secondaryText(title);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(valueColor));

        VBox card = new VBox(4, titleLabel, valueLabel);
        if (!subText.isEmpty()) {
            Label subLabel = UiStyle.secondaryText(subText);
            card.getChildren().add(subLabel);
        }
        card.setPadding(new Insets(14));
        card.setStyle(UiStyle.CARD);
        setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // The number is the second item of a card (the first is the title)
    private Label valueLabelOf(VBox card) {
        return (Label) card.getChildren().get(1);
    }

    // Updates the four numbers on the summary cards
    public void setSummary(int totalPatients, int todaysAppointments, int completed, int pending) {
        totalPatientsValue.setText(String.valueOf(totalPatients));
        todaysAppointmentsValue.setText(String.valueOf(todaysAppointments));
        completedValue.setText(String.valueOf(completed));
        pendingValue.setText(String.valueOf(pending));
    }

    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    public VBox getView() {
        return root;
    }

    public Button getNewApptBtn() {
        return newApptBtn;
    }

    public VBox getPatientsCard() {
        return patientsCard;
    }

    public VBox getAppointmentsCard() {
        return appointmentsCard;
    }

    public Label getViewAllLabel() {
        return viewAllLabel;
    }

    public TableView<String> getAppointmentsTable() {
        return appointmentsTable;
    }
}