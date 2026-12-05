
package dentalclinic.controller;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.enums.PaymentStatus;
import dentalclinic.model.transactions.Invoice;
import dentalclinic.model.transactions.Payment;
import dentalclinic.repository.ClinicRepository;
import dentalclinic.view.PaymentsView;
import dentalclinic.view.dialog.InvoiceDialog;
import dentalclinic.view.dialog.PaymentDialog;
import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

// Connects the Payments screen to the repository and handles invoices and payments
public class BillingController {

    private final PaymentsView view;
    private final ClinicRepository repository;

    // The rows shown in the two tables
    private final ArrayList<String> invoiceRows = new ArrayList<>();
    private final ArrayList<String> paymentRows = new ArrayList<>();

    public BillingController(PaymentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Refreshes the billing tables whenever the repository data changes
        this.repository.addChangeListener(this::showBillingData);

        // Handles creating invoices, recording payments, and deleting records
        view.getNewInvoiceBtn().setOnAction(e -> handleCreateInvoice());
        view.getRecordPaymentBtn().setOnAction(e -> handleRecordPayment());
        view.setOnDeleteInvoiceAction(this::handleDeleteInvoice);
        view.setOnDeletePaymentAction(this::handleDeletePayment);
        view.getPatientFilter().setOnAction(e -> handleFilter());

        showBillingData();
    }

    // Small helper for displaying alert messages
    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Builds the table rows from the invoices and payments in the repository
    private void showBillingData() {
        invoiceRows.clear();
        paymentRows.clear();

        // Builds the rows for the invoices table
        for (Invoice invoice : repository.getInvoices()) {
            String patientName = invoice.getPatient().getFirstName() + " " + invoice.getPatient().getLastName();

            invoiceRows.add(invoice.getTransactionID()
                    + " | " + patientName
                    + " | " + invoice.getDentalRecord().getRecordID()
                    + " | " + invoice.getTransactionDate()
                    + " | " + invoice.getDueDate()
                    + " | " + String.format("%.2f", invoice.getSubtotal())
                    + " | " + String.format("%.2f", invoice.getDiscountAmount())
                    + " | " + String.format("%.2f", invoice.getTotalAmount())
                    + " | " + invoice.getInvoiceStatus());
        }

        // Builds the rows for the payments table
        for (Payment payment : repository.getPayments()) {
            paymentRows.add(payment.getTransactionID()
                    + " | " + payment.getInvoice().getTransactionID()
                    + " | " + payment.getTransactionDate()
                    + " | " + String.format("%.2f", payment.getAmount())
                    + " | " + payment.getPaymentMethod()
                    + " | " + payment.getReferenceNumber()
                    + " | " + payment.getPaymentStatus());
        }

        handleFilter();
    }

    // Opens the form for creating a new invoice
    private void handleCreateInvoice() {
        InvoiceDialog dialog = new InvoiceDialog();

        // Adds the available patients to the patient dropdown
        for (Patient p : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(p.getFirstName() + " " + p.getLastName());
        }

        // When a patient is picked, the record dropdown only shows that patient's records
        dialog.getPatientBox().valueProperty().addListener((obs, oldValue, newValue) -> {
            dialog.getRecordBox().getItems().clear();
            dialog.getRecordBox().setValue(null);

            for (DentalRecord r : repository.getDentalRecords()) {
                String patientName = r.getPatient().getFirstName() + " " + r.getPatient().getLastName();
                if (patientName.equals(newValue)) {
                    dialog.getRecordBox().getItems().add(String.valueOf(r.getRecordID()));
                }
            }
        });

        // When a record is picked, shows its treatments, subtotal, and the patient's discount
        dialog.getRecordBox().valueProperty().addListener((obs, oldValue, recordText) -> {
            if (recordText == null) {
                dialog.clearBilling();
                return;
            }

            try {
                DentalRecord record = repository.findRecordById(Integer.parseInt(recordText));

                if (record == null) {
                    dialog.clearBilling();
                    return;
                }

                double subtotal = record.computeTotalCost();
                double discount = record.getPatient().calculateDiscount(subtotal, record.getPatient().getDiscountRate());

                dialog.setSubtotal(subtotal);
                dialog.setDiscount(discount);
                dialog.setBreakdown(record.getBillBreakdown());

            } catch (NumberFormatException ex) {
                dialog.clearBilling();
                showAlert(Alert.AlertType.ERROR, "Please select a valid dental record.");
            }
        });

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            // Gets the values entered in the invoice form
            String patient = dialog.getPatientBox().getValue();
            String recordText = dialog.getRecordBox().getValue();
            LocalDate invoiceDate = dialog.getInvoiceDatePicker().getValue();
            LocalDate dueDate = dialog.getDueDatePicker().getValue();
            String status = dialog.getInvoiceStatusBox().getValue();

            // Checks whether all required fields have been completed
            if (patient == null || recordText == null || invoiceDate == null || dueDate == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                // Finds the selected dental record and converts the invoice status
                DentalRecord selectedRecord = repository.findRecordById(Integer.parseInt(recordText));
                InvoiceStatus invoiceStatus = InvoiceStatus.fromDb(status);

                // The repository creates the invoice and updates its in-memory data
                repository.createInvoice(selectedRecord, invoiceDate, dueDate, dialog.getDiscount(), invoiceStatus);
                showAlert(Alert.AlertType.INFORMATION, "Invoice created successfully!");

            } catch (IllegalArgumentException | IllegalStateException ex) {
                showAlert(Alert.AlertType.WARNING, ex.getMessage());
            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Unable to save invoice to the database.");
            }
        });
    }

    // Opens the form for recording a payment
    private void handleRecordPayment() {
        PaymentDialog dialog = new PaymentDialog();

        // Adds the available invoice IDs to the invoice dropdown
        for (Invoice invoice : repository.getInvoices()) {
            dialog.getInvoiceBox().getItems().add(String.valueOf(invoice.getTransactionID()));
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

            // Gets the values entered in the payment form
            String invoiceId = dialog.getInvoiceBox().getValue();
            LocalDate paymentDate = dialog.getPaymentDatePicker().getValue();
            String amountText = dialog.getAmountField().getText();
            String method = dialog.getPaymentMethodBox().getValue();
            String reference = dialog.getReferenceNumberField().getText();
            String status = dialog.getPaymentStatusBox().getValue();

            // Checks whether all required fields have been completed
            if (invoiceId == null || paymentDate == null || amountText.isBlank() || method == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                // Converts the entered invoice ID and payment amount into their proper types
                int parsedInvoiceId = Integer.parseInt(invoiceId);
                double amount = Double.parseDouble(amountText.trim());

                // Converts the selected payment status into its enum value
                PaymentStatus paymentStatus = PaymentStatus.fromDb(status);

                // The repository saves the payment and updates the invoice's payment status
                repository.recordPayment(parsedInvoiceId, paymentDate, amount, method, paymentStatus, reference);
                showAlert(Alert.AlertType.INFORMATION, "Payment recorded successfully!");

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Please enter a valid payment amount.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                showAlert(Alert.AlertType.WARNING, ex.getMessage());
            } catch (SQLException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Unable to save payment to the database.");
            }
        });
    }

    // Deletes the selected invoice
    private void handleDeleteInvoice(String invoiceInfo) {
        try {
            // Gets the invoice ID from the selected table row
            int invoiceID = Integer.parseInt(invoiceInfo.split(" \\| ")[0]);

            // The repository handles the deletion and updates its in-memory data
            repository.deleteInvoice(invoiceID);
            showAlert(Alert.AlertType.INFORMATION, "Invoice deleted successfully!");

        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid invoice ID.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showAlert(Alert.AlertType.WARNING, ex.getMessage());
        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete invoice from the database.");
        }
    }

    // Deletes the selected payment
    private void handleDeletePayment(String paymentInfo) {
        try {
            // Gets the payment ID from the selected table row
            int paymentID = Integer.parseInt(paymentInfo.split(" \\| ")[0]);

            // The repository handles the deletion and updates the invoice's payment status
            repository.deletePayment(paymentID);
            showAlert(Alert.AlertType.INFORMATION, "Payment deleted successfully!");

        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid payment ID.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete payment from the database.");
        }
    }

    // Shows only the invoices and payments of the patient picked in the filter
    private void handleFilter() {
        String selectedPatient = view.getPatientFilter().getValue();

        if (selectedPatient == null || selectedPatient.equalsIgnoreCase("All patients")) {
            view.getInvoicesTable().getItems().setAll(invoiceRows);
            view.getPaymentsTable().getItems().setAll(paymentRows);
            return;
        }

        ArrayList<String> filteredInvoices = new ArrayList<>();
        ArrayList<String> filteredPayments = new ArrayList<>();

        // The patient name is the second column of an invoice row
        for (String row : invoiceRows) {
            if (row.split(" \\| ")[1].equalsIgnoreCase(selectedPatient)) {
                filteredInvoices.add(row);
            }
        }

        // The invoice ID is the second column of a payment row.
        // A payment is shown if its invoice belongs to the selected patient
        for (String row : paymentRows) {
            String[] paymentColumns = row.split(" \\| ");

            for (String invoiceRow : filteredInvoices) {
                if (paymentColumns[1].equals(invoiceRow.split(" \\| ")[0])) {
                    filteredPayments.add(row);
                    break;
                }
            }
        }

        view.getInvoicesTable().getItems().setAll(filteredInvoices);
        view.getPaymentsTable().getItems().setAll(filteredPayments);
    }
}
