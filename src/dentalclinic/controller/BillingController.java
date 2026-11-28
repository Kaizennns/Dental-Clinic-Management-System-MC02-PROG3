package dentalclinic.controller;

import dentalclinic.view.PaymentsView;

import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import dentalclinic.view.dialog.InvoiceDialog;
import dentalclinic.view.dialog.PaymentDialog;

public class BillingController {

    private final PaymentsView view;

    private final List<String> invoices = new ArrayList<>();
    private final List<String> payments = new ArrayList<>();

    public BillingController(PaymentsView view) {
        this.view = view;

        view.getNewInvoiceBtn().setOnAction(e -> handleCreateInvoice());

        view.getRecordPaymentBtn().setOnAction(e -> handleRecordPayment());

        view.setOnDeleteInvoiceAction(this::handleDeleteInvoice);

        view.setOnDeletePaymentAction(this::handleDeletePayment);

        view.getPatientFilter().setOnAction(e -> handleFilter());
    }

    private void handleCreateInvoice() {
    InvoiceDialog dialog = new InvoiceDialog();

    // Temporary choices until database integration
    dialog.getPatientBox().getItems().addAll("Patient 1", "Patient 2");
    dialog.getRecordBox().getItems().addAll("Record 1", "Record 2");

    dialog.showAndWait().ifPresent(response -> {
        if (response.getButtonData()
                == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            String patient = dialog.getPatientBox().getValue();
            String record = dialog.getRecordBox().getValue();

            java.time.LocalDate invoiceDate =
                dialog.getInvoiceDatePicker().getValue();

            java.time.LocalDate dueDate =
                dialog.getDueDatePicker().getValue();

            String subtotal = dialog.getSubtotalField().getText();
            String discount = dialog.getDiscountAmountField().getText();
            String total = dialog.getTotalAmountField().getText();
            String status = dialog.getInvoiceStatusBox().getValue();

            if (patient == null || record == null
                    || invoiceDate == null || dueDate == null
                    || status == null || subtotal.isBlank()
                    || discount.isBlank() || total.isBlank()) {

                new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields."
                ).showAndWait();
                return;
            }

            try {
                double subtotalAmount = Double.parseDouble(subtotal);
                double discountAmount = Double.parseDouble(discount);
                double totalAmount = Double.parseDouble(total);

                if (subtotalAmount < 0 || discountAmount < 0
                        || totalAmount < 0 || dueDate.isBefore(invoiceDate)) {
                    throw new IllegalArgumentException();
                }

                String invoice = (invoices.size() + 1)
                        + " | " + patient
                        + " | " + record
                        + " | " + invoiceDate
                        + " | " + dueDate
                        + " | " + String.format("%.2f", subtotalAmount)
                        + " | " + String.format("%.2f", discountAmount)
                        + " | " + String.format("%.2f", totalAmount)
                        + " | " + status;

                invoices.add(invoice);

                handleFilter();

                new Alert(Alert.AlertType.INFORMATION,
                    "Invoice created successfully!"
                ).showAndWait();

           } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.WARNING,
                    "Please enter valid amounts and dates."
                ).showAndWait();
            }
        }
    });
}

    private void handleRecordPayment() {
    PaymentDialog dialog = new PaymentDialog();

    // Temporary invoice choices
    List<String> invoiceIds = new ArrayList<>();

    for (String invoice : invoices) {
        String[] details = invoice.split(" \\| ");
        invoiceIds.add(details[0]);
    }

    dialog.getInvoiceBox().getItems().addAll(invoiceIds);

    dialog.showAndWait().ifPresent(response -> {
        if (response.getButtonData()
                == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            String invoiceId = dialog.getInvoiceBox().getValue();
            java.time.LocalDate paymentDate =
                dialog.getPaymentDatePicker().getValue();
            String amountText = dialog.getAmountField().getText();
            String method = dialog.getPaymentMethodBox().getValue();
            String reference = dialog.getReferenceNumberField().getText();
            String status = dialog.getPaymentStatusBox().getValue();

            if (invoiceId == null || paymentDate == null
                    || amountText.isBlank() || method == null
                    || status == null) {
                new Alert(Alert.AlertType.WARNING,
                    "Please complete all required fields."
                ).showAndWait();
                return;
            }

            try {
                double amount = Double.parseDouble(amountText);

                if (amount <= 0) {
                    throw new IllegalArgumentException();
                }

                String payment = (payments.size() + 1)
                        + " | " + invoiceId
                        + " | " + paymentDate
                        + " | " + String.format("%.2f", amount)
                        + " | " + method
                        + " | " + (reference.isBlank()
                            ? "Not provided" : reference)
                        + " | " + status;

                payments.add(payment);

                handleFilter();

                new Alert(Alert.AlertType.INFORMATION,
                    "Payment recorded successfully!"
                ).showAndWait();

            } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.WARNING,
                    "Please enter a valid payment amount."
                ).showAndWait();
            }
        }
    });
}

    private void handleDeleteInvoice(String invoiceInfo) {
        invoices.remove(invoiceInfo);

        handleFilter();

        new Alert(Alert.AlertType.INFORMATION,
                "Invoice deleted successfully!").showAndWait();
    }

    private void handleDeletePayment(String paymentInfo) {
        payments.remove(paymentInfo);

        handleFilter();

        new Alert(Alert.AlertType.INFORMATION,
                "Payment deleted successfully!").showAndWait();
    }

    private void handleFilter() {
        String selectedPatient = view.getPatientFilter().getValue();

        if (selectedPatient == null
                || selectedPatient.equalsIgnoreCase("All patients")) {
            view.getInvoicesTable().getItems().setAll(invoices);
            view.getPaymentsTable().getItems().setAll(payments);
            return;
        }

        List<String> filteredInvoices = new ArrayList<>();
        List<String> filteredPayments = new ArrayList<>();

        List<String> matchingInvoiceIds = new ArrayList<>();

        for (String invoice : invoices) {
            String[] details = invoice.split(" \\| ");

            if (details.length > 1
                    && details[1].equalsIgnoreCase(selectedPatient)) {
                filteredInvoices.add(invoice);
                matchingInvoiceIds.add(details[0]);
            }
        }

        for (String payment : payments) {
            String[] details = payment.split(" \\| ");

            if (details.length > 1
                    && matchingInvoiceIds.contains(details[1])) {
                filteredPayments.add(payment);
            }
        }

        view.getInvoicesTable().getItems().setAll(filteredInvoices);
        view.getPaymentsTable().getItems().setAll(filteredPayments);
    }

}