package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class PaymentDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private ComboBox<String> invoiceBox;
    private DatePicker paymentDatePicker;
    private TextField amountField;
    private ComboBox<String> paymentMethodBox;
    private TextField referenceNumberField;
    private ComboBox<String> paymentStatusBox;

    public PaymentDialog() {
        setTitle("Record Payment");
        setHeaderText("Log a payment against an existing invoice");

        saveBtnType = new ButtonType("Save Payment", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        invoiceBox = new ComboBox<>();
        invoiceBox.setPromptText("Select invoice");
        invoiceBox.setMaxWidth(Double.MAX_VALUE);

        paymentDatePicker = new DatePicker(LocalDate.now());
        paymentDatePicker.setMaxWidth(Double.MAX_VALUE);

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

        UiStyle.addRow(grid, 0, "Invoice *:", invoiceBox);
        UiStyle.addRow(grid, 1, "Payment Date *:", paymentDatePicker);
        UiStyle.addRow(grid, 2, "Amount Paid (₱) *:", amountField);
        UiStyle.addRow(grid, 3, "Payment Method *:", paymentMethodBox);
        UiStyle.addRow(grid, 4, "Reference Number:", referenceNumberField);
        UiStyle.addRow(grid, 5, "Payment Status *:", paymentStatusBox);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    public ComboBox<String> getInvoiceBox() {
        return invoiceBox;
    }

    public DatePicker getPaymentDatePicker() {
        return paymentDatePicker;
    }

    public TextField getAmountField() {
        return amountField;
    }

    public ComboBox<String> getPaymentMethodBox() {
        return paymentMethodBox;
    }

    public TextField getReferenceNumberField() {
        return referenceNumberField;
    }

    public ComboBox<String> getPaymentStatusBox() {
        return paymentStatusBox;
    }
}