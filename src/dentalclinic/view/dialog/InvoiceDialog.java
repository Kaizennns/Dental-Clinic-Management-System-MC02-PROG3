package dentalclinic.view.dialog;

import dentalclinic.view.UiStyle;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class InvoiceDialog extends Dialog<ButtonType> {

    private ButtonType saveBtnType;
    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;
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

        invoiceDatePicker = new DatePicker(LocalDate.now());
        invoiceDatePicker.setMaxWidth(Double.MAX_VALUE);
        dueDatePicker = new DatePicker(LocalDate.now().plusDays(7));
        dueDatePicker.setMaxWidth(Double.MAX_VALUE);

        subtotalField = new TextField("0.00");
        discountAmountField = new TextField("0.00");

        // Total is always subtotal minus discount, so it can't be typed in
        totalAmountField = new TextField("0.00");
        totalAmountField.setEditable(false);
        totalAmountField.setFocusTraversable(false);
        totalAmountField.setStyle("-fx-opacity: 0.7;");

        subtotalField.textProperty().addListener((obs, oldText, newText) -> updateTotal());
        discountAmountField.textProperty().addListener((obs, oldText, newText) -> updateTotal());

        invoiceStatusBox = new ComboBox<>();
        invoiceStatusBox.getItems().addAll("Unpaid", "Partially Paid", "Paid", "Overdue");
        invoiceStatusBox.setValue("Unpaid");
        invoiceStatusBox.setMaxWidth(Double.MAX_VALUE);

        UiStyle.addRow(grid, 0, "Patient *:", patientBox);
        UiStyle.addRow(grid, 1, "Dental Record *:", recordBox);
        UiStyle.addRow(grid, 2, "Invoice Date *:", invoiceDatePicker);
        UiStyle.addRow(grid, 3, "Due Date *:", dueDatePicker);
        UiStyle.addRow(grid, 4, "Subtotal (₱) *:", subtotalField);
        UiStyle.addRow(grid, 5, "Discount Amount (₱):", discountAmountField);
        UiStyle.addRow(grid, 6, "Total Amount (₱):", totalAmountField);
        UiStyle.addRow(grid, 7, "Invoice Status *:", invoiceStatusBox);

        getDialogPane().setContent(grid);
        UiStyle.styleDialog(this, saveBtnType);
    }

    private void updateTotal() {
        BigDecimal total = getSubtotal().subtract(getDiscount()).max(BigDecimal.ZERO);
        totalAmountField.setText(total.setScale(2, RoundingMode.HALF_UP).toPlainString());
    }

    // Anything that isn't a valid non-negative number counts as zero
    private BigDecimal parseMoney(String text) {
        try {
            return new BigDecimal(text.trim()).max(BigDecimal.ZERO);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    public BigDecimal getSubtotal() {
        return parseMoney(subtotalField.getText());
    }

    public BigDecimal getDiscount() {
        return parseMoney(discountAmountField.getText());
    }

    public BigDecimal getTotalAmount() {
        return parseMoney(totalAmountField.getText());
    }

    // The controller can use this to block saving a discount bigger than the subtotal
    public boolean isDiscountValid() {
        return getDiscount().compareTo(getSubtotal()) <= 0;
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