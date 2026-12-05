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

    private VBox root; // Main layout container that holds all dashboard components
    private Button newApptBtn;
    private VBox patientsCard;
    private VBox appointmentsCard;
    private Label viewAllLabel;

    // The numbers on the summary cards (filled in by DashboardController)
    private Label totalPatientsValue;
    private Label todaysAppointmentsValue;
    private Label completedValue;
    private Label pendingValue;

    // Table that displays today's appointments with each row represented as Strings
    private TableView<String> appointmentsTable;

    // Callback handled by DashboardController when a row's Delete button is clicked
    private Consumer<String> onDeleteAction;

    // Initializes the dashboards root container and UI components
    public DashboardView() {
        root = UiStyle.page();
        buildDashboard();
    }

    // Creates all the components to be displayed on the dashboard
    private void buildDashboard() {
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label greeting = UiStyle.title("Good morning, Dr. Mapolon");

        Region headerSpacer = new Region();
        setHgrow(headerSpacer, Priority.ALWAYS);

        newApptBtn = UiStyle.primaryButton("New Appointment");

        headerRow.getChildren().addAll(greeting, headerSpacer, newApptBtn);

        // Creates a horizontal container for the summary cards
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

        // Adds all four summary cards to the horizontal container
        summaryCards.getChildren().addAll(patientsCard, appointmentsCard, completedCard, pendingCard);

        // Creates the header row above the appointments table
        HBox tableHeaderRow = new HBox();
        tableHeaderRow.setAlignment(Pos.CENTER_LEFT);

        Label appointmentsTitle = UiStyle.sectionTitle("Today's appointments");

        Region tableSpacer = new Region();
        setHgrow(tableSpacer, Priority.ALWAYS);

        // Creates and styles the clickable View All label
        viewAllLabel = new Label("View all");
        viewAllLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        viewAllLabel.setTextFill(Color.web(UiStyle.ACCENT));
        viewAllLabel.setCursor(Cursor.HAND); // Changes the mouse cursor into a hand to make it look clickable

        // Adds the title, spacer, and View All label to the table header row
        tableHeaderRow.getChildren().addAll(appointmentsTitle, tableSpacer, viewAllLabel);

        // Creates the table where each row contains appointment details
        appointmentsTable = new TableView<>();
        appointmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        appointmentsTable.setPlaceholder(new Label("No appointments today."));
        VBox.setVgrow(appointmentsTable, Priority.ALWAYS);

        // Creates a custom Actions column that contains a Delete button for each row
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            // Creates a reusable Delete button for this table cell
            private final Button deleteBtn = MainView.createDeleteButton();

            // Initializes the Delete button's event handler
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

        // Used to define the columns of your table
        // Tells JavaFX that your table should have ID, Patient, Dentist, Staff, Time, Reason, and Status columns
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

        // Adds the header row, summary cards, table headers, and appointsment table to the root container
        root.getChildren().addAll(headerRow, summaryCards, tableHeaderRow, appointmentsTable);
    }

    // Creates a reusable summary card with a title, value, color, and optional subtitle
    private VBox createCard(String title, String value, String valueColor, String subText) {
        Label titleLabel = UiStyle.secondaryText(title);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(valueColor));

        VBox card = new VBox(4, titleLabel, valueLabel);

        // Adds a subtitle (optional)
        if (!subText.isEmpty()) {
            Label subLabel = UiStyle.secondaryText(subText);
            card.getChildren().add(subLabel);
        }

        card.setPadding(new Insets(14));
        card.setStyle(UiStyle.CARD);
        setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // Gets and returns the numerical value label from a summary card
    private Label valueLabelOf(VBox card) {
        return (Label) card.getChildren().get(1); // Index 1 is the valueLabel
    }

    // Updates the four values on the summary cards
    public void setSummary(int totalPatients, int todaysAppointments, int completed, int pending) {
        totalPatientsValue.setText(String.valueOf(totalPatients));
        todaysAppointmentsValue.setText(String.valueOf(todaysAppointments));
        completedValue.setText(String.valueOf(completed));
        pendingValue.setText(String.valueOf(pending));
    }

    // Sets the action that should be performed when a Delete button is clicked
    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    // Returns the root VBox container containing the entire Dashboard UI
    public VBox getView() {
        return root;
    }

    // Returns the Appoinment Button
    public Button getNewApptBtn() {
        return newApptBtn;
    }

    // Returns the total patients card
    public VBox getPatientsCard() {
        return patientsCard;
    }

    // Returns the Today's Appointments card
    public VBox getAppointmentsCard() {
        return appointmentsCard;
    }

    // Returns the View All Label
    public Label getViewAllLabel() {
        return viewAllLabel;
    }

    // Returns the appointments table
    public TableView<String> getAppointmentsTable() {
        return appointmentsTable;
    }
}