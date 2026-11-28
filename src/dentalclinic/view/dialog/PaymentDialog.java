package dentalclinic.view.dialog;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class PaymentDialog extends Dialog<ButtonType> {

    private ComboBox<String> invoiceBox;
    private DatePicker paymentDatePicker;
    private TextField amountField;
    private ComboBox<String> paymentMethodBox;
    private TextField referenceNumberField;
    private ComboBox<String> paymentStatusBox;

    public PaymentDialog() {
        setTitle("Record Payment Transaction");
        setHeaderText("Log a Payment against an existing Invoice");

        ButtonType saveBtnType = new ButtonType("Save Payment", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        invoiceBox = new ComboBox<>();
        invoiceBox.setPromptText("Select Invoice (invoiceID)");
        invoiceBox.setMaxWidth(Double.MAX_VALUE);

        paymentDatePicker = new DatePicker(LocalDate.now());
        amountField = new TextField();
        amountField.setPromptText("0.00");

        paymentMethodBox = new ComboBox<>();
        paymentMethodBox.getItems().addAll("Cash", "GCash", "Maya", "Credit / Debit Card", "Bank Transfer");
        paymentMethodBox.setValue("Cash");
        paymentMethodBox.setMaxWidth(Double.MAX_VALUE);

        referenceNumberField = new TextField();
        referenceNumberField.setPromptText("e.g. GCASH-8839201");

        paymentStatusBox = new ComboBox<>();
        paymentStatusBox.getItems().addAll("Completed", "Pending", "Refunded");
        paymentStatusBox.setValue("Completed");
        paymentStatusBox.setMaxWidth(Double.MAX_VALUE);

        grid.add(new Label("Invoice *:"), 0, 0);          grid.add(invoiceBox, 1, 0);
        grid.add(new Label("Payment Date *:"), 0, 1);     grid.add(paymentDatePicker, 1, 1);
        grid.add(new Label("Amount Paid (₱) *:"), 0, 2);  grid.add(amountField, 1, 2);
        grid.add(new Label("Payment Method *:"), 0, 3);   grid.add(paymentMethodBox, 1, 3);
        grid.add(new Label("Reference Number:"), 0, 4);   grid.add(referenceNumberField, 1, 4);
        grid.add(new Label("Payment Status *:"), 0, 5);   grid.add(paymentStatusBox, 1, 5);

        getDialogPane().setContent(grid);
    }

    public ComboBox<String> getInvoiceBox() { return invoiceBox; }
    public DatePicker getPaymentDatePicker() { return paymentDatePicker; }
    public TextField getAmountField() { return amountField; }
    public ComboBox<String> getPaymentMethodBox() { return paymentMethodBox; }
    public TextField getReferenceNumberField() { return referenceNumberField; }
    public ComboBox<String> getPaymentStatusBox() { return paymentStatusBox; }
}