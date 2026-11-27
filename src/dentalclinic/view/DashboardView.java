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

public class DashboardView {

    private VBox root;
    private Button newApptBtn;
    private VBox patientsCard;
    private VBox appointmentsCard;
    private Label viewAllLabel;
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
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        newApptBtn = UiStyle.primaryButton("New Appointment");

        headerRow.getChildren().addAll(greeting, headerSpacer, newApptBtn);

        HBox summaryCards = new HBox(12);
        patientsCard = createCard("Total patients", "6", UiStyle.TEXT, "View directory");
        patientsCard.setCursor(Cursor.HAND);

        appointmentsCard = createCard("Today's appointments", "5", UiStyle.ACCENT, "Manage schedule");
        appointmentsCard.setCursor(Cursor.HAND);

        VBox completedCard = createCard("Completed", "1", "#2E7D5B", "");
        VBox pendingCard = createCard("Pending", "1", "#C9822B", "");

        summaryCards.getChildren().addAll(patientsCard, appointmentsCard, completedCard, pendingCard);

        HBox tableHeaderRow = new HBox();
        tableHeaderRow.setAlignment(Pos.CENTER_LEFT);

        Label appointmentsTitle = UiStyle.sectionTitle("Today's appointments");

        Region tableSpacer = new Region();
        HBox.setHgrow(tableSpacer, Priority.ALWAYS);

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

        appointmentsTable.getColumns().addAll(
                new TableColumn<>("ID"),
                new TableColumn<>("Patient"),
                new TableColumn<>("Dentist"),
                new TableColumn<>("Staff"),
                new TableColumn<>("Time"),
                new TableColumn<>("Reason"),
                new TableColumn<>("Status"),
                actionsCol
        );

        root.getChildren().addAll(headerRow, summaryCards, tableHeaderRow, appointmentsTable);
    }

    // subText can be empty, in which case no third line is shown
    private VBox createCard(String title, String value, String valueColor, String subText) {
        Label titleLabel = UiStyle.muted(title);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(valueColor));

        VBox card = new VBox(4, titleLabel, valueLabel);
        if (!subText.isEmpty()) {
            Label subLabel = UiStyle.muted(subText);
            card.getChildren().add(subLabel);
        }
        card.setPadding(new Insets(14));
        card.setStyle(UiStyle.CARD);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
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