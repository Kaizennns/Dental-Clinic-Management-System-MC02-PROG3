
package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class PaymentDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // Input controls for the invoice, payment date, amount, method, reference number, and status
    private ComboBox<String> invoiceBox;
    private DatePicker paymentDatePicker;
    private TextField amountField;
    private ComboBox<String> paymentMethodBox;
    private TextField referenceNumberField;
    private ComboBox<String> paymentStatusBox;

    // Creates the payment dialog and initializes its buttons and form.
    public PaymentDialog() {
        setTitle("Record Payment");
        setHeaderText("Log a payment against an existing invoice");

        // Adds Cancel and Save Payment buttons to the dialog
        saveBtnType = new ButtonType("Save Payment", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    // Creates and arranges the input controls used to record a payment
    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        // Allows the user to select the invoice receiving the payment
        invoiceBox = new ComboBox<>();
        invoiceBox.setPromptText("Select invoice");
        invoiceBox.setMaxWidth(Double.MAX_VALUE);

        // Sets the payment date to the current date by default
        paymentDatePicker = new DatePicker(LocalDate.now());
        paymentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Accepts the amount paid by the patient
        amountField = new TextField();
        amountField.setPromptText("0.00");

        // Provides the available payment methods and sets Cash as the default
        paymentMethodBox = new ComboBox<>();
        paymentMethodBox.getItems().addAll("Cash", "GCash", "Maya", "Credit / Debit Card", "Bank Transfer");
        paymentMethodBox.setValue("Cash");
        paymentMethodBox.setMaxWidth(Double.MAX_VALUE);

        // Accepts an optional reference number for the payment transaction
        referenceNumberField = new TextField();
        referenceNumberField.setPromptText("e.g. GCASH-8839201");

        // Provides the available payment statuses and sets Completed as the default
        paymentStatusBox = new ComboBox<>();
        paymentStatusBox.getItems().addAll("Completed", "Pending", "Refunded");
        paymentStatusBox.setValue("Completed");
        paymentStatusBox.setMaxWidth(Double.MAX_VALUE);

        // Adds each input control to the form with its corresponding label
        UiStyle.addRow(grid, 0, "Invoice *:", invoiceBox);
        UiStyle.addRow(grid, 1, "Payment Date *:", paymentDatePicker);
        UiStyle.addRow(grid, 2, "Amount Paid (₱) *:", amountField);
        UiStyle.addRow(grid, 3, "Payment Method *:", paymentMethodBox);
        UiStyle.addRow(grid, 4, "Reference Number:", referenceNumberField);
        UiStyle.addRow(grid, 5, "Payment Status *:", paymentStatusBox);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // ---GETTERS ---

    // Returns the Save button type so the controller can identify when it is clicked
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the input controls so the controller can retrieve the user's selections and values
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
