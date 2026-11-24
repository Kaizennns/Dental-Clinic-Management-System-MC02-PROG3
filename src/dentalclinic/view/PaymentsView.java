package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// View class for managing and displaying patient billing invoices and payment transactions
public class PaymentsView {

    private ScrollPane scrollPane;
    private VBox contentBox;
    private ComboBox<String> patientFilter;
    private Button newInvoiceBtn;
    private Button recordPaymentBtn;
    private TableView<String> invoicesTable;
    private TableView<String> paymentsTable;

    // Initializes the scrollable container and builds the invoices and payments UI
    public PaymentsView() {
        contentBox = new VBox(20);
        contentBox.setPadding(new Insets(24, 28, 28, 28));
        contentBox.setStyle("-fx-background-color: #F1F5F9;");

        buildPaymentsView();

        // Wrap content in a vertical-only ScrollPane so both tables fit cleanly on smaller screens
        scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    }

    // Assembles the header bar, Patient Invoices card, and Payment Transactions card
    private void buildPaymentsView() {
        // Header row with title, patient dropdown filter, and invoice/payment action buttons
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Invoices & Payments");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Manage patient billing invoices, discounts, balances, and payment transactions.");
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

        newInvoiceBtn = new Button("+ Create Invoice");
        newInvoiceBtn.setStyle(
                "-fx-background-color: #EFF6FF;" +
                        "-fx-text-fill: #2563EB;" +
                        "-fx-border-color: #BFDBFE;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 9 16;"
        );

        recordPaymentBtn = new Button("+ Record Payment");
        recordPaymentBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );

        header.getChildren().addAll(titleBox, headerSpacer, patientFilter, newInvoiceBtn, recordPaymentBtn);

        // Card container for the Patient Invoices table
        VBox invoiceCard = new VBox(12);
        invoiceCard.setPadding(new Insets(20));
        invoiceCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        Label invTitle = new Label("Patient Invoices");
        invTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        invTitle.setTextFill(Color.web("#0F172A"));

        invoicesTable = new TableView<>();
        invoicesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        invoicesTable.setPlaceholder(new Label("No invoices found."));
        invoicesTable.setPrefHeight(240);

        // Custom Actions column rendering a Delete button on each populated invoice row
        TableColumn<String, Void> invActionsCol = new TableColumn<>("Actions");
        invActionsCol.setCellFactory(col -> new TableCell<>() {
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

        // Register all 10 invoice columns in left-to-right order
        invoicesTable.getColumns().addAll(
                new TableColumn<>("Invoice ID"),
                new TableColumn<>("Patient"),
                new TableColumn<>("Record ID"),
                new TableColumn<>("Invoice Date"),
                new TableColumn<>("Due Date"),
                new TableColumn<>("Subtotal (₱)"),
                new TableColumn<>("Discount (₱)"),
                new TableColumn<>("Total Amount (₱)"),
                new TableColumn<>("Invoice Status"),
                invActionsCol
        );

        invoiceCard.getChildren().addAll(invTitle, invoicesTable);

        // Card container for the Payment Transactions table
        VBox paymentCard = new VBox(12);
        paymentCard.setPadding(new Insets(20));
        paymentCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        Label payTitle = new Label("Payment Transactions");
        payTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        payTitle.setTextFill(Color.web("#0F172A"));

        paymentsTable = new TableView<>();
        paymentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        paymentsTable.setPlaceholder(new Label("No payment transactions recorded."));
        paymentsTable.setPrefHeight(240);

        // Custom Actions column with a Delete button for each populated row
        TableColumn<String, Void> payActionsCol = new TableColumn<>("Actions");
        payActionsCol.setCellFactory(col -> new TableCell<>() {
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

        // Register all 8 payment columns in left-to-right order
        paymentsTable.getColumns().addAll(
                new TableColumn<>("Payment ID"),
                new TableColumn<>("Invoice ID"),
                new TableColumn<>("Payment Date"),
                new TableColumn<>("Amount Paid (₱)"),
                new TableColumn<>("Payment Method"),
                new TableColumn<>("Reference Number"),
                new TableColumn<>("Payment Status"),
                payActionsCol
        );

        paymentCard.getChildren().addAll(payTitle, paymentsTable);

        // Assemble the header, invoice table card, and payment table card vertically
        contentBox.getChildren().addAll(header, invoiceCard, paymentCard);
    }

    // Getter methods exposing UI controls for controller event and filter binding
    public ScrollPane getView() {
        return scrollPane;
    }

    public ComboBox<String> getPatientFilter() {
        return patientFilter;
    }

    public Button getNewInvoiceBtn() {
        return newInvoiceBtn;
    }

    public Button getRecordPaymentBtn() {
        return recordPaymentBtn;
    }

    public TableView<String> getInvoicesTable() {
        return invoicesTable;
    }

    public TableView<String> getPaymentsTable() {
        return paymentsTable;
    }
}