
package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class InvoiceDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;

    // Input controls for selecting the patient and dental record
    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;

    // Displays the treatments and their costs from the selected dental record
    private TextArea breakdownArea;

    // Input controls for the invoice dates and amounts
    private DatePicker invoiceDatePicker;
    private DatePicker dueDatePicker;
    private TextField subtotalField;
    private TextField discountAmountField;
    private TextField totalAmountField;

    // Allows the user to select the invoice's payment status
    private ComboBox<String> invoiceStatusBox;

    // Creates the invoice dialog and initializes its buttons and form.
    public InvoiceDialog() {
        setTitle("Create Invoice");
        setHeaderText("Create a bill for a patient's dental record");

        // Adds Cancel and Save Invoice buttons to the dialog
        saveBtnType = new ButtonType("Save Invoice", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    // Creates and arranges the input controls used to create an invoice
    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        // Allows the user to select the patient who will receive the invoice
        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        // Allows the user to select the dental record to be billed
        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select dental record");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        // Shows the treatments of the selected record and their costs
        breakdownArea = new TextArea();
        breakdownArea.setEditable(false); // Users can view contents of computation breakdown but cannot edit it
        breakdownArea.setPrefRowCount(5);
        breakdownArea.setPromptText("Select a dental record to see its treatments");

        // Sets the invoice date to the current date by default.
        invoiceDatePicker = new DatePicker(LocalDate.now());
        invoiceDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Due date is a week after the invoice date by default
        dueDatePicker = new DatePicker(LocalDate.now().plusDays(7));
        dueDatePicker.setMaxWidth(Double.MAX_VALUE);

        // The subtotal comes from the record's treatments so it can't be typed
        subtotalField = new TextField("0.00");
        subtotalField.setEditable(false);
        subtotalField.setFocusTraversable(false);
        // subtotalField.setStyle("-fx-opacity: 0.7;");

        // Starts as the patient's discount but the staff can still change it
        discountAmountField = new TextField("0.00");

        // The total is subtotal minus discount so it can't be typed either
        totalAmountField = new TextField("0.00");
        totalAmountField.setEditable(false);
        totalAmountField.setFocusTraversable(false);
        // totalAmountField.setStyle("-fx-opacity: 0.7;");

        // Recompute the total whenever the subtotal or discount changes
        subtotalField.textProperty().addListener((obs, oldText, newText) -> updateTotal());
        discountAmountField.textProperty().addListener((obs, oldText, newText) -> updateTotal());

        // Same choices the controller can handle (Cancelled is not offered here)
        invoiceStatusBox = new ComboBox<>();
        invoiceStatusBox.getItems().addAll("Unpaid", "Partially Paid", "Paid");
        invoiceStatusBox.setValue("Unpaid");
        invoiceStatusBox.setMaxWidth(Double.MAX_VALUE);

        // Adds each input control to the form with its corresponding label.
        UiStyle.addRow(grid, 0, "Patient *:", patientBox);
        UiStyle.addRow(grid, 1, "Dental Record *:", recordBox);
        UiStyle.addRow(grid, 2, "Breakdown:", breakdownArea);
        UiStyle.addRow(grid, 3, "Invoice Date *:", invoiceDatePicker);
        UiStyle.addRow(grid, 4, "Due Date *:", dueDatePicker);
        UiStyle.addRow(grid, 5, "Subtotal (₱):", subtotalField);
        UiStyle.addRow(grid, 6, "Discount Amount (₱):", discountAmountField);
        UiStyle.addRow(grid, 7, "Total Amount (₱):", totalAmountField);
        UiStyle.addRow(grid, 8, "Invoice Status *:", invoiceStatusBox);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    // Calculates the total amount by subtracting the discount from the subtotal
    // The total is set to zero if the discount is greater than the subtotal
    private void updateTotal() {
        double total = getSubtotal() - getDiscount();

        if (total < 0) {
            total = 0;
        }

        totalAmountField.setText(String.format("%.2f", total));
    }

    // Converts the text from an amount field into a double value
    // Returns 0 if the input is invalid or the amount is negative
    private double readAmount(String text) {
        try {
            double amount = Double.parseDouble(text.trim());

            if (amount < 0) {
                return 0;
            }
            return amount;

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // --- SETTERS ---

    // Updates the subtotal field with the amount calculated from the selected record
    public void setSubtotal(double subtotal) {
        subtotalField.setText(String.format("%.2f", subtotal));
    }

    // Updates the discount field with the patient's discount amount
    public void setDiscount(double discount) {
        discountAmountField.setText(String.format("%.2f", discount));
    }

    // Displays the treatment breakdown provided by the controller
    public void setBreakdown(String text) {
        breakdownArea.setText(text);
    }

    // Resets the billing information when no dental record is selected
    public void clearBilling() {
        setSubtotal(0);
        setDiscount(0);
        setBreakdown("");
    }

    // --- GETTERS ---

    // Returns the subtotal after converting its text into a double
    public double getSubtotal() {
        return readAmount(subtotalField.getText());
    }

    // Returns the discount amount after converting its text into a double
    public double getDiscount() {
        return readAmount(discountAmountField.getText());
    }

    // Returns the calculated total amount after converting its text into a double
    public double getTotalAmount() {
        return readAmount(totalAmountField.getText());
    }

    // Returns the Save button type
    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    // Returns the PatientBox ComboBox dropdown list
    public ComboBox<String> getPatientBox() {
        return patientBox;
    }

    // Returns the DentalRecord ComboBox dropdown list
    public ComboBox<String> getRecordBox() {
        return recordBox;
    }

    // Returns the controls used to retrieve the invoice and due dates
    public DatePicker getInvoiceDatePicker() {
        return invoiceDatePicker;
    }

    public DatePicker getDueDatePicker() {
        return dueDatePicker;
    }

    // Returns the field displaying the invoice amount
    public TextField getSubtotalField() {
        return subtotalField;
    }

    // Returns the field displaying the discount amount
    public TextField getDiscountAmountField() {
        return discountAmountField;
    }

    // Returns the field displaying the total amount
    public TextField getTotalAmountField() {
        return totalAmountField;
    }

    // Returns the ComboBox used to retrieve the selected invoice status
    public ComboBox<String> getInvoiceStatusBox() {
        return invoiceStatusBox;
    }
}
