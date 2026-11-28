package dentalclinic.view.dialog;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class InvoiceDialog extends Dialog<ButtonType> {

    private ComboBox<String> patientBox;
    private ComboBox<String> recordBox;
    private DatePicker invoiceDatePicker;
    private DatePicker dueDatePicker;
    private TextField subtotalField;
    private TextField discountAmountField;
    private TextField totalAmountField;
    private ComboBox<String> invoiceStatusBox;

    public InvoiceDialog() {
        setTitle("Create Patient Invoice");
        setHeaderText("Generate a billing Invoice linked to a Patient and DentalRecord");

        ButtonType saveBtnType = new ButtonType("Save Invoice", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        buildForm();
    }

    private void buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select Patient (patientID)");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        recordBox = new ComboBox<>();
        recordBox.setPromptText("Select Dental Record (recordID)");
        recordBox.setMaxWidth(Double.MAX_VALUE);

        invoiceDatePicker = new DatePicker(LocalDate.now());
        dueDatePicker = new DatePicker(LocalDate.now().plusDays(7));

        subtotalField = new TextField("0.00");
        discountAmountField = new TextField("0.00");
        totalAmountField = new TextField("0.00");

        invoiceStatusBox = new ComboBox<>();
        invoiceStatusBox.getItems().addAll("Unpaid", "Partially Paid", "Paid", "Overdue");
        invoiceStatusBox.setValue("Unpaid");
        invoiceStatusBox.setMaxWidth(Double.MAX_VALUE);

        grid.add(new Label("Patient *:"), 0, 0);           grid.add(patientBox, 1, 0);
        grid.add(new Label("Dental Record *:"), 0, 1);     grid.add(recordBox, 1, 1);
        grid.add(new Label("Invoice Date *:"), 0, 2);      grid.add(invoiceDatePicker, 1, 2);
        grid.add(new Label("Due Date *:"), 0, 3);          grid.add(dueDatePicker, 1, 3);
        grid.add(new Label("Subtotal (₱) *:"), 0, 4);      grid.add(subtotalField, 1, 4);
        grid.add(new Label("Discount Amount (₱):"), 0, 5); grid.add(discountAmountField, 1, 5);
        grid.add(new Label("Total Amount (₱) *:"), 0, 6);  grid.add(totalAmountField, 1, 6);
        grid.add(new Label("Invoice Status *:"), 0, 7);    grid.add(invoiceStatusBox, 1, 7);

        getDialogPane().setContent(grid);
    }

    public ComboBox<String> getPatientBox() { return patientBox; }
    public ComboBox<String> getRecordBox() { return recordBox; }
    public DatePicker getInvoiceDatePicker() { return invoiceDatePicker; }
    public DatePicker getDueDatePicker() { return dueDatePicker; }
    public TextField getSubtotalField() { return subtotalField; }
    public TextField getDiscountAmountField() { return discountAmountField; }
    public TextField getTotalAmountField() { return totalAmountField; }
    public ComboBox<String> getInvoiceStatusBox() { return invoiceStatusBox; }
}