package dentalclinic.controller;

import dentalclinic.view.PaymentsView;
import dentalclinic.view.dialog.InvoiceDialog;
import dentalclinic.view.dialog.PaymentDialog;

import dentalclinic.model.transactions.Invoice;
import dentalclinic.model.transactions.Payment;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.enums.PaymentStatus;

import dentalclinic.repository.ClinicRepository;

import javafx.scene.control.Alert;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class BillingController {

    private final PaymentsView view;

    // Patients, dental records, invoices and payments all come from the shared repository
    private final ClinicRepository repository;

    // The rows shown in the two tables
    private final ArrayList<String> invoiceRows = new ArrayList<>();
    private final ArrayList<String> paymentRows = new ArrayList<>();

    public BillingController(PaymentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        view.getNewInvoiceBtn().setOnAction(e -> handleCreateInvoice());
        view.getRecordPaymentBtn().setOnAction(e -> handleRecordPayment());

        view.setOnDeleteInvoiceAction(info -> handleDeleteInvoice(info));
        view.setOnDeletePaymentAction(info -> handleDeletePayment(info));

        view.getPatientFilter().setOnAction(e -> handleFilter());

        // The repository calls this when invoices or payments change, so the tables refresh by themselves
        repository.addChangeListener(this::showBillingData);

        showBillingData();
    }

    // Small helper so we don't write "new Alert(...)" everywhere
    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Builds the table rows from the invoices and payments in the repository
    private void showBillingData() {
        invoiceRows.clear();
        paymentRows.clear();

        for (Invoice invoice : repository.getInvoices()) {
            String patientName = invoice.getPatient().getFirstName() + " " + invoice.getPatient().getLastName();

            String row = invoice.getTransactionID()
                    + " | " + patientName
                    + " | " + invoice.getDentalRecord().getRecordID()
                    + " | " + invoice.getTransactionDate()
                    + " | " + invoice.getDueDate()
                    + " | " + String.format("%.2f", invoice.getSubtotal())
                    + " | " + String.format("%.2f", invoice.getDiscountAmount())
                    + " | " + String.format("%.2f", invoice.getTotalAmount())
                    + " | " + invoice.getInvoiceStatus();

            invoiceRows.add(row);
        }

        for (Payment payment : repository.getPayments()) {
            String row = payment.getTransactionID()
                    + " | " + payment.getInvoice().getTransactionID()
                    + " | " + payment.getTransactionDate()
                    + " | " + String.format("%.2f", payment.getAmount())
                    + " | " + payment.getPaymentMethod()
                    + " | " + payment.getReferenceNumber()
                    + " | " + payment.getPaymentStatus();

            paymentRows.add(row);
        }

        handleFilter();
    }

    private void handleCreateInvoice() {
        InvoiceDialog dialog = new InvoiceDialog();

        // Patient dropdown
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

        // When a record is picked, show its treatments, subtotal and the patient's discount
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
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String patient = dialog.getPatientBox().getValue();
            String recordText = dialog.getRecordBox().getValue();
            LocalDate invoiceDate = dialog.getInvoiceDatePicker().getValue();
            LocalDate dueDate = dialog.getDueDatePicker().getValue();
            String status = dialog.getInvoiceStatusBox().getValue();

            if (patient == null || recordText == null || invoiceDate == null
                    || dueDate == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                DentalRecord selectedRecord = repository.findRecordById(Integer.parseInt(recordText));

                if (selectedRecord == null) {
                    showAlert(Alert.AlertType.ERROR, "Please select a valid dental record.");
                    return;
                }

                InvoiceStatus invoiceStatus;

                if (status.equals("Unpaid")) {
                    invoiceStatus = InvoiceStatus.UNPAID;
                } else if (status.equals("Partially Paid")) {
                    invoiceStatus = InvoiceStatus.PARTIALLY_PAID;
                } else if (status.equals("Paid")) {
                    invoiceStatus = InvoiceStatus.PAID;
                } else {
                    showAlert(Alert.AlertType.ERROR, "That invoice status is not supported.");
                    return;
                }

                // The model checks the rules (one invoice per record, something to bill,
                // discount, due date), then the repository saves it and refreshes the tables
                repository.createInvoice(selectedRecord, invoiceDate, dialog.getDiscount(), dueDate, invoiceStatus);

                showAlert(Alert.AlertType.INFORMATION, "Invoice created successfully!");

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Unable to save invoice to the database.");
            }
        });
    }

    private void handleRecordPayment() {
        PaymentDialog dialog = new PaymentDialog();

        // The invoice dropdown shows the invoice IDs
        for (Invoice invoice : repository.getInvoices()) {
            dialog.getInvoiceBox().getItems().add(String.valueOf(invoice.getTransactionID()));
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            String invoiceId = dialog.getInvoiceBox().getValue();
            LocalDate paymentDate = dialog.getPaymentDatePicker().getValue();
            String amountText = dialog.getAmountField().getText();
            String method = dialog.getPaymentMethodBox().getValue();
            String reference = dialog.getReferenceNumberField().getText();
            String status = dialog.getPaymentStatusBox().getValue();

            if (invoiceId == null || paymentDate == null || amountText.isBlank() || method == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");

                return;
            }

            try {
                double amount = Double.parseDouble(amountText.trim());

                if (amount <= 0) {
                    showAlert(Alert.AlertType.WARNING, "The payment amount must be more than 0.");
                    return;
                }

                // Find the invoice that was picked
                Invoice selectedInvoice = null;

                for (Invoice invoice : repository.getInvoices()) {
                    if (String.valueOf(invoice.getTransactionID()).equals(invoiceId)) {
                        selectedInvoice = invoice;
                        break;
                    }
                }

                if (selectedInvoice == null) {
                    showAlert(Alert.AlertType.ERROR, "The selected invoice could not be found.");

                    return;
                }

                PaymentStatus paymentStatus;

                if (status.equals("Completed")) {
                    paymentStatus = PaymentStatus.COMPLETED;
                } else if (status.equals("Pending")) {
                    paymentStatus = PaymentStatus.PENDING;
                } else if (status.equals("Refunded")) {
                    paymentStatus = PaymentStatus.REFUNDED;
                } else {
                    showAlert(Alert.AlertType.ERROR, "That payment status is not supported.");
                    return;
                }

                // A blank reference number is saved as null
                if (reference.isBlank()) {
                    reference = null;
                }

                // The invoice checks the balance, the Payment constructor checks the rest,
                // then the repository saves it, updates the invoice status and refreshes the tables
                repository.recordPayment(selectedInvoice, paymentDate, amount, method, paymentStatus, reference);

                showAlert(Alert.AlertType.INFORMATION, "Payment recorded successfully!");

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Please enter a valid payment amount.");

            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.WARNING, e.getMessage());

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Unable to save payment to the database.");
            }
        });
    }

    private void handleDeleteInvoice(String invoiceInfo) {
        try {
            // The invoice ID is the first column of the row
            int invoiceID = Integer.parseInt(invoiceInfo.split(" \\| ")[0]);

            Invoice invoice = repository.findInvoiceById(invoiceID);

            if (invoice == null) {
                showAlert(Alert.AlertType.ERROR, "Invoice could not be found.");
                return;
            }

            // The repository refuses if the invoice already has payments, then deletes it
            // from MySQL and from memory and refreshes the tables
            repository.deleteInvoice(invoice);

            showAlert(Alert.AlertType.INFORMATION, "Invoice deleted successfully!");

        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid invoice ID.");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete invoice from the database.");

        } catch (IllegalStateException e) {
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        }
    }

    private void handleDeletePayment(String paymentInfo) {
        try {
            int paymentID = Integer.parseInt(paymentInfo.split(" \\| ")[0]);

            Payment payment = repository.findPaymentById(paymentID);

            if (payment == null) {
                showAlert(Alert.AlertType.ERROR, "Payment could not be found.");
                return;
            }

            // The repository deletes it from MySQL, reads the invoices again (the status can change)
            // and refreshes the tables
            repository.deletePayment(payment);

            showAlert(Alert.AlertType.INFORMATION, "Payment deleted successfully!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid payment ID.");

        } catch (SQLException e) {
            e.printStackTrace();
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
            String[] columns = row.split(" \\| ");

            if (columns[1].equalsIgnoreCase(selectedPatient)) {
                filteredInvoices.add(row);
            }
        }

        // The invoice ID is the second column of a payment row.
        // A payment is shown if its invoice is one of the filtered invoices.
        for (String row : paymentRows) {
            String[] paymentColumns = row.split(" \\| ");

            for (String invoiceRow : filteredInvoices) {
                String[] invoiceColumns = invoiceRow.split(" \\| ");

                if (paymentColumns[1].equals(invoiceColumns[0])) {
                    filteredPayments.add(row);
                    break;
                }
            }
        }

        view.getInvoicesTable().getItems().setAll(filteredInvoices);
        view.getPaymentsTable().getItems().setAll(filteredPayments);
    }
}