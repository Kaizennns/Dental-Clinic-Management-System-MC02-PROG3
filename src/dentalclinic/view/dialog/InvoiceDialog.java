package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class InvoiceDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;
    private TextArea breakdownArea;
    private DatePicker invoiceDatePicker;
    private DatePicker dueDatePicker;
    private TextField subtotalField;
    private TextField discountAmountField;
    private TextField totalAmountField;
    private ComboBox<String> invoiceStatusBox;

    public InvoiceDialog() {
        setTitle("Create Invoice");
        setHeaderText("Create a bill for a patient's dental record");

        saveBtnType = new ButtonType("Save Invoice", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = UiStyle.formGrid();

        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select dental record");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        // Shows the treatments of the selected record and their costs
        breakdownArea = new TextArea();
        breakdownArea.setEditable(false);
        breakdownArea.setPrefRowCount(5);
        breakdownArea.setPromptText("Select a dental record to see its treatments");

        invoiceDatePicker = new DatePicker(LocalDate.now());
        invoiceDatePicker.setMaxWidth(Double.MAX_VALUE);

        // Due date is a week after the invoice date by default
        dueDatePicker = new DatePicker(LocalDate.now().plusDays(7));
        dueDatePicker.setMaxWidth(Double.MAX_VALUE);

        // The subtotal comes from the record's treatments, so it can't be typed
        subtotalField = new TextField("0.00");
        subtotalField.setEditable(false);
        subtotalField.setFocusTraversable(false);
        subtotalField.setStyle("-fx-opacity: 0.7;");

        // Starts as the patient's discount but the staff can still change it
        discountAmountField = new TextField("0.00");

        // The total is subtotal minus discount, so it can't be typed either
        totalAmountField = new TextField("0.00");
        totalAmountField.setEditable(false);
        totalAmountField.setFocusTraversable(false);
        totalAmountField.setStyle("-fx-opacity: 0.7;");

        // Recompute the total whenever the subtotal or discount changes
        subtotalField.textProperty().addListener((obs, oldText, newText) -> updateTotal());
        discountAmountField.textProperty().addListener((obs, oldText, newText) -> updateTotal());

        // Same choices the controller can handle (Cancelled is not offered here)
        invoiceStatusBox = new ComboBox<>();
        invoiceStatusBox.getItems().addAll("Unpaid", "Partially Paid", "Paid");
        invoiceStatusBox.setValue("Unpaid");
        invoiceStatusBox.setMaxWidth(Double.MAX_VALUE);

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

    // Total = subtotal - discount, and it never goes below zero
    private void updateTotal() {
        double total = getSubtotal() - getDiscount();

        if (total < 0) {
            total = 0;
        }

        totalAmountField.setText(String.format("%.2f", total));
    }

    // Turns the text of a field into a number.
    // If it isn't a valid number (or it is negative) we just use 0.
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

    // The controller calls these two after a dental record is picked
    public void setSubtotal(double subtotal) {
        subtotalField.setText(String.format("%.2f", subtotal));
    }

    public void setDiscount(double discount) {
        discountAmountField.setText(String.format("%.2f", discount));
    }

    public void setBreakdown(String text) {
        breakdownArea.setText(text);
    }

    // Puts everything back to zero when no record is selected
    public void clearBilling() {
        setSubtotal(0);
        setDiscount(0);
        setBreakdown("");
    }

    public double getSubtotal() {
        return readAmount(subtotalField.getText());
    }

    public double getDiscount() {
        return readAmount(discountAmountField.getText());
    }

    public double getTotalAmount() {
        return readAmount(totalAmountField.getText());
    }

    public ButtonType getSaveBtnType() {
        return saveBtnType;
    }

    public ComboBox<String> getPatientBox() {
        return patientBox;
    }

    public ComboBox<String> getRecordBox() {
        return recordBox;
    }

    public DatePicker getInvoiceDatePicker() {
        return invoiceDatePicker;
    }

    public DatePicker getDueDatePicker() {
        return dueDatePicker;
    }

    public TextField getSubtotalField() {
        return subtotalField;
    }

    public TextField getDiscountAmountField() {
        return discountAmountField;
    }

    public TextField getTotalAmountField() {
        return totalAmountField;
    }

    public ComboBox<String> getInvoiceStatusBox() {
        return invoiceStatusBox;
    }
}