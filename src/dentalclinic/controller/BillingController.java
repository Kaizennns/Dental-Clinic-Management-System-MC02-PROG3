package dentalclinic.controller;

import dentalclinic.view.PaymentsView;
import dentalclinic.view.dialog.InvoiceDialog;
import dentalclinic.view.dialog.PaymentDialog;

import dentalclinic.database.InvoiceDAO;
import dentalclinic.database.PaymentDAO;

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

    // Database access objects
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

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
            String patientName = invoice.getPatient().getFirstName() + " "
                    + invoice.getPatient().getLastName();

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

    // Reads the invoices and payments from MySQL again and puts them in the repository.
    // We need this after a change because saving a payment can change its invoice's status.
    private void reloadBilling() throws SQLException {
        ArrayList<Invoice> loadedInvoices = invoiceDAO.getAllInvoices();
        ArrayList<Payment> loadedPayments = new ArrayList<>();

        for (Invoice invoice : loadedInvoices) {
            loadedPayments.addAll(paymentDAO.getPaymentsByInvoice(invoice));
        }

        repository.loadInvoices(loadedInvoices);
        repository.loadPayments(loadedPayments);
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
                String patientName = r.getPatient().getFirstName() + " "
                        + r.getPatient().getLastName();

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
                double discount = record.getPatient().calculateDiscount(
                        subtotal, record.getPatient().getDiscountRate());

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
                DentalRecord selectedRecord =
                        repository.findRecordById(Integer.parseInt(recordText));

                if (selectedRecord == null) {
                    showAlert(Alert.AlertType.ERROR, "Please select a valid dental record.");
                    return;
                }

                // Business rule: one invoice per dental record
                if (repository.findInvoiceByRecord(selectedRecord) != null) {
                    showAlert(Alert.AlertType.WARNING,
                            "This dental record already has an invoice.");
                    return;
                }

                // Business rule: a record with no treatments can't be invoiced
                if (!selectedRecord.hasBillableTreatments()) {
                    showAlert(Alert.AlertType.WARNING,
                            "This dental record has no treatments to bill.");
                    return;
                }

                // The subtotal is computed from the record, not read from the dialog
                double subtotalAmount = selectedRecord.computeTotalCost();
                double discountAmount = dialog.getDiscount();

                if (discountAmount > subtotalAmount) {
                    showAlert(Alert.AlertType.WARNING,
                            "The discount cannot be more than the subtotal.");
                    return;
                }

                if (dueDate.isBefore(invoiceDate)) {
                    showAlert(Alert.AlertType.WARNING,
                            "The due date cannot be before the invoice date.");
                    return;
                }

                // The Invoice class wants the discount as a percentage
                double discountPercentage = 0;
                if (subtotalAmount > 0) {
                    discountPercentage = (discountAmount / subtotalAmount) * 100;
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

                // Use the record's patient so two patients with the same name don't get mixed up
                Invoice newInvoice = new Invoice(
                        1,
                        selectedRecord.getPatient(),
                        selectedRecord,
                        invoiceDate,
                        subtotalAmount,
                        discountPercentage,
                        invoiceStatus,
                        dueDate);

                int generatedID = invoiceDAO.insert(newInvoice);

                if (generatedID > 0) {
                    reloadBilling();
                    showBillingData();
                    showAlert(Alert.AlertType.INFORMATION, "Invoice created successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Failed to create invoice.");
                }

            } catch (IllegalArgumentException ex) {
                showAlert(Alert.AlertType.WARNING, "Please enter valid amounts and dates.");

            } catch (SQLException ex) {
                ex.printStackTrace();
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

            if (invoiceId == null || paymentDate == null || amountText.isBlank()
                    || method == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                double amount = Double.parseDouble(amountText.trim());

                if (amount <= 0) {
                    showAlert(Alert.AlertType.WARNING,
                            "The payment amount must be more than 0.");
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

                // Business rule: a payment can't be more than the remaining balance.
                // Refunds are not checked.
                if (paymentStatus != PaymentStatus.REFUNDED) {

                    if (selectedInvoice.getInvoiceStatus() == InvoiceStatus.CANCELLED) {
                        showAlert(Alert.AlertType.WARNING,
                                "This invoice is cancelled, so it cannot accept payments.");
                        return;
                    }

                    double totalPaid = repository.getTotalPaid(selectedInvoice);

                    if (selectedInvoice.isOverpayment(amount, totalPaid)) {
                        double balance = selectedInvoice.computeBalance(totalPaid);
                        showAlert(Alert.AlertType.WARNING, String.format(
                                "This payment is more than the remaining balance of %.2f.",
                                balance));
                        return;
                    }
                }

                // A blank reference number is saved as null
                if (reference.isBlank()) {
                    reference = null;
                }

                Payment newPayment = new Payment(
                        1,
                        selectedInvoice,
                        paymentDate,
                        amount,
                        method,
                        paymentStatus,
                        reference);

                int generatedID = paymentDAO.recordPayment(newPayment);

                if (generatedID > 0) {
                    reloadBilling();
                    showBillingData();
                    showAlert(Alert.AlertType.INFORMATION, "Payment recorded successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Failed to record payment.");
                }

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Please enter a valid payment amount.");

            } catch (IllegalArgumentException ex) {
                showAlert(Alert.AlertType.WARNING, ex.getMessage());

            } catch (SQLException ex) {
                ex.printStackTrace();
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

            // An invoice that already has payments cannot be deleted
            int payments = repository.countLinks(invoice);

            if (payments > 0) {
                showAlert(Alert.AlertType.WARNING,
                        "This invoice cannot be deleted because it already has "
                                + payments + " payment(s).");
                return;
            }

            if (invoiceDAO.delete(invoiceID)) {
                repository.removeInvoice(invoice);
                showBillingData();
                showAlert(Alert.AlertType.INFORMATION, "Invoice deleted successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Invoice could not be deleted.");
            }

        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid invoice ID.");

        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete invoice from the database.");

        } catch (IllegalStateException ex) {
            showAlert(Alert.AlertType.WARNING, ex.getMessage());
        }
    }

    private void handleDeletePayment(String paymentInfo) {
        try {
            int paymentID = Integer.parseInt(paymentInfo.split(" \\| ")[0]);

            if (paymentDAO.delete(paymentID)) {
                // Deleting a payment can change the invoice status, so reload everything
                reloadBilling();
                showBillingData();
                showAlert(Alert.AlertType.INFORMATION, "Payment deleted successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Payment could not be deleted.");
            }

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