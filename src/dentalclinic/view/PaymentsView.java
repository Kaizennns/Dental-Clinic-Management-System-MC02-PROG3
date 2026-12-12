package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows patient invoices and payment transactions
public class PaymentsView {

    private ScrollPane scrollPane;
    private VBox contentBox;
    private ComboBox<String> patientFilter;
    private Button newInvoiceBtn;
    private Button recordPaymentBtn;
    private TableView<String> invoicesTable;
    private TableView<String> paymentsTable;

    // Callbacks handled by PaymentsController when row Delete buttons are clicked
    private Consumer<String> onDeleteInvoiceAction;
    private Consumer<String> onDeletePaymentAction;

    public PaymentsView() {
        contentBox = UiStyle.page();

        buildPaymentsView();

        // Vertical-only scrolling so both tables fit on smaller screens
        scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(UiStyle.SCROLL);
    }

    private void buildPaymentsView() {
        // Title, patient filter and the two action buttons
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Invoices and Payments");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = UiStyle.filterBox("All patients");
        newInvoiceBtn = UiStyle.secondaryButton("Create Invoice");
        recordPaymentBtn = UiStyle.primaryButton("Record Payment");

        header.getChildren().addAll(title, headerSpacer, patientFilter, newInvoiceBtn, recordPaymentBtn);

        // Invoices
        Label invTitle = UiStyle.sectionTitle("Invoices");

        invoicesTable = new TableView<>();
        invoicesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        invoicesTable.setPlaceholder(new Label("No invoices found."));
        invoicesTable.setPrefHeight(230);

        TableColumn<String, Void> invActionsCol = new TableColumn<>("Actions");
        invActionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = MainView.createArchiveButton();
            {
                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onDeleteInvoiceAction != null) {
                        onDeleteInvoiceAction.accept(item);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        invoicesTable.getColumns().addAll(
                UiStyle.pipeColumn("Invoice ID", 0),
                UiStyle.pipeColumn("Patient", 1),
                UiStyle.pipeColumn("Record ID", 2),
                UiStyle.pipeColumn("Invoice date", 3),
                UiStyle.pipeColumn("Due date", 4),
                UiStyle.pipeColumn("Subtotal (₱)", 5),
                UiStyle.pipeColumn("Discount (₱)", 6),
                UiStyle.pipeColumn("Total (₱)", 7),
                UiStyle.pipeColumn("Status", 8),
                invActionsCol
        );

        // Payments
        Label payTitle = UiStyle.sectionTitle("Payments");

        paymentsTable = new TableView<>();
        paymentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        paymentsTable.setPlaceholder(new Label("No payments recorded."));
        paymentsTable.setPrefHeight(230);

        TableColumn<String, Void> payActionsCol = new TableColumn<>("Actions");
        payActionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = MainView.createArchiveButton();
            {
                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onDeletePaymentAction != null) {
                        onDeletePaymentAction.accept(item);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        paymentsTable.getColumns().addAll(
                UiStyle.pipeColumn("Payment ID", 0),
                UiStyle.pipeColumn("Invoice ID", 1),
                UiStyle.pipeColumn("Payment date", 2),
                UiStyle.pipeColumn("Amount (₱)", 3),
                UiStyle.pipeColumn("Method", 4),
                UiStyle.pipeColumn("Reference no.", 5),
                UiStyle.pipeColumn("Status", 6),
                payActionsCol
        );

        contentBox.getChildren().addAll(header, invTitle, invoicesTable, payTitle, paymentsTable);
    }

    public void setOnDeleteInvoiceAction(Consumer<String> onDeleteInvoiceAction) {
        this.onDeleteInvoiceAction = onDeleteInvoiceAction;
    }

    public void setOnDeletePaymentAction(Consumer<String> onDeletePaymentAction) {
        this.onDeletePaymentAction = onDeletePaymentAction;
    }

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