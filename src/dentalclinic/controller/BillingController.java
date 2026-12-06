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

// responsible for managing invoices and payments
public class BillingController {

    private final PaymentsView view;

    private final ClinicRepository repository;

    // The rows shown in the two tables
    private final ArrayList<String> invoiceRows = new ArrayList<>();
    private final ArrayList<String> paymentRows = new ArrayList<>();

    public BillingController(PaymentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        // Tells the controller what to do when the user clicks on these buttons
        view.getNewInvoiceBtn().setOnAction(e -> handleCreateInvoice());
        view.getRecordPaymentBtn().setOnAction(e -> handleRecordPayment());

        // When the user clicks delete, execute handleDeleteInvoice handleDeletePayment method in our controller
        view.setOnDeleteInvoiceAction(info -> handleDeleteInvoice(info));
        view.setOnDeletePaymentAction(info -> handleDeletePayment(info));

        // When the user interacts with the dropdown list, execute handleFilter
        view.getPatientFilter().setOnAction(e -> handleFilter());

        // The repository calls this when invoices or payments change, so the tables refresh by themselves
        repository.addChangeListener(this::showBillingData);

        showBillingData(); // Displays the existing payments and invoices when the billing screen is opened
    }

    // Small helper so we don't write "new Alert(...)" everywhere
    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    // Builds the table rows from the invoices and payments in the repository
    private void showBillingData() {
        invoiceRows.clear();
        paymentRows.clear();

        // Loops through each invoice and retrieve the full name of the patients
        // Combines all Invoice information in one String format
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

    // Handles the process of creating a new invoice
    // This is what runs when the user clicks on the 'Create Invoice' button
    private void handleCreateInvoice() {
        // Creates the Invoice Dialog for Creating a new Invoice
        InvoiceDialog dialog = new InvoiceDialog();

        // Populates the patient dropdown options
        for (Patient patient : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(patient.getFirstName() + " " + patient.getLastName());
        }

        // Filters the dental records that are shown based on the selected patient
        dialog.getPatientBox().valueProperty().addListener((obs, oldValue, newValue) -> {
            dialog.getRecordBox().getItems().clear();
            dialog.getRecordBox().setValue(null);

            for (DentalRecord dentalRecord : repository.getDentalRecords()) {
                String patientName = dentalRecord.getPatient().getFirstName() + " " + dentalRecord.getPatient().getLastName();

                if (patientName.equals(newValue)) {
                    dialog.getRecordBox().getItems().add(String.valueOf(dentalRecord.getRecordID()));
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
                // Retrieve the actual object of the selected dental record
                DentalRecord record = repository.findRecordById(Integer.parseInt(recordText));

                if (record == null) {
                    dialog.clearBilling();
                    return;
                }

                double subtotal = record.computeTotalCost();
                double discount = record.getPatient().calculateDiscount(subtotal, record.getPatient().getDiscountRate());

                // Sends the calculated information to the dialog so the users can see
                dialog.setSubtotal(subtotal);
                dialog.setDiscount(discount);
                dialog.setBreakdown(record.getBillBreakdown());

            } catch (NumberFormatException e) {
                dialog.clearBilling();
                showAlert(Alert.AlertType.ERROR, "Please select a valid dental record.");
            }
        });

        // Displays the dialog and waits for the customers input
        dialog.showAndWait().ifPresent(response -> {
            // If the user selects cancel, then exit the dialog
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            // Retrieves the values that are selected or entered by the user
            String patient = dialog.getPatientBox().getValue();
            String recordText = dialog.getRecordBox().getValue();
            LocalDate invoiceDate = dialog.getInvoiceDatePicker().getValue();
            LocalDate dueDate = dialog.getDueDatePicker().getValue();
            String status = dialog.getInvoiceStatusBox().getValue();

            // Check for null values
            if (patient == null || recordText == null || invoiceDate == null
                    || dueDate == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                // Retrieves the actual dental record object selected by the user
                DentalRecord selectedRecord = repository.findRecordById(Integer.parseInt(recordText));

                if (selectedRecord == null) {
                    showAlert(Alert.AlertType.ERROR, "Please select a valid dental record.");
                    return;
                }

                InvoiceStatus invoiceStatus;

                // Converts the String invoice status into an actual InvoiceStatus enum
                if (status.equals("Unpaid")) {
                    invoiceStatus = InvoiceStatus.UNPAID;
                } else if (status.equals("Partially Paid")) {
                    invoiceStatus = InvoiceStatus.PARTIALLY_PAID;
                } else if (status.equals("Paid")) {
                    invoiceStatus = InvoiceStatus.PAID;
                } else {
                    // Invalid InvoiceStatus enum constant
                    showAlert(Alert.AlertType.ERROR, "That invoice status is not supported.");
                    return;
                }

                // The model checks the business rules for invoices (one invoice per record, something to bill,
                // discount, due date) then the repository saves it and refreshes the tables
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

    // Handles the process of adding a new payment
    private void handleRecordPayment() {
        // Creates the Payment Dialog
        PaymentDialog dialog = new PaymentDialog();

        // Loops through each invoice to display which invoice the user wishes to pay to
        // Adds the invoices to the dropdown list
        for (Invoice invoice : repository.getInvoices()) {
            dialog.getInvoiceBox().getItems().add(String.valueOf(invoice.getTransactionID()));
        }

        // Waits for input from the user
        dialog.showAndWait().ifPresent(response -> {

            // If the user clicks cancel, exit the dialog
            if (response != dialog.getSaveBtnType()) {
                return;
            }

            // Retrieves the values entered or selected by the user
            String invoiceId = dialog.getInvoiceBox().getValue();
            LocalDate paymentDate = dialog.getPaymentDatePicker().getValue();
            String amountText = dialog.getAmountField().getText();
            String method = dialog.getPaymentMethodBox().getValue();
            String reference = dialog.getReferenceNumberField().getText();
            String status = dialog.getPaymentStatusBox().getValue();

            // Check for null values
            if (invoiceId == null || paymentDate == null || amountText.isBlank() || method == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");

                return;
            }

            try {

                // Converts the String amount into a Double type
                double amount = Double.parseDouble(amountText.trim());

                // Business rule: Payment must be more than 0. If not, display alert warning
                if (amount <= 0) {
                    showAlert(Alert.AlertType.WARNING, "The payment amount must be more than 0.");
                    return;
                }

                // Find the invoice that was picked or selected by the user
                Invoice selectedInvoice = null;

                // Loop through all invoices in our repository and find the actual invoice object
                for (Invoice invoice : repository.getInvoices()) {
                    if (String.valueOf(invoice.getTransactionID()).equals(invoiceId)) {
                        selectedInvoice = invoice;
                        break;
                    }
                }

                // If the invoice does not exist in the system, show alert error
                if (selectedInvoice == null) {
                    showAlert(Alert.AlertType.ERROR, "The selected invoice could not be found.");

                    return;
                }

                // Converts the String Payment Status that was picked by the user and convert it
                // into an actual PaymentStatus enum value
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

                // delegates the actual recording of payment operation to the repository
                // this is where validation of data happens and enforcement of business logic and rules
                // repository then communicates to DAO or MySQL if data is validated
                // Payments Table is then refreshed to update the new values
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

    // Handles the process of deleting an existing invoice
    // This is what runs when the user deletes an invoice from the table
    private void handleDeleteInvoice(String invoiceInfo) {
        try {
            // Retrieves the invoice ID from the first column of the selected row
            // Splits the invoice information and converts the ID from String into an integer
            int invoiceID = Integer.parseInt(invoiceInfo.split(" \\| ")[0]);

            // Retrieves the actual Invoice object using its ID
            Invoice invoice = repository.findInvoiceById(invoiceID);

            // If the invoice does not exist in the system, show an alert error
            if (invoice == null) {
                showAlert(Alert.AlertType.ERROR, "Invoice could not be found.");
                return;
            }

            // Delegates the actual deletion of the invoice operation to the repository
            // The repository checks if the invoice already has payments before deleting it
            // It then deletes the invoice from the database and memory and refreshes the tables
            repository.deleteInvoice(invoice);

            showAlert(Alert.AlertType.INFORMATION, "Invoice deleted successfully!");

        } catch (NumberFormatException ex) {
            // If the invoice ID is not a valid number, show an alert error
            showAlert(Alert.AlertType.ERROR, "Invalid invoice ID.");

        } catch (SQLException e) {
            // If an error occurs while deleting the invoice from the database, show an alert error
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete invoice from the database.");

        } catch (IllegalStateException e) {
            // If the invoice cannot be deleted because of a business rule, show an alert warning
            showAlert(Alert.AlertType.WARNING, e.getMessage());
        }
    }

    // Handles the process of deleting an existing payment
    // This is what runs when the user deletes a payment from the table
    private void handleDeletePayment(String paymentInfo) {
        try {
            // Retrieves the payment ID from the first column of the selected row
            // Splits the payment information and converts the ID from String into an integer
            int paymentID = Integer.parseInt(paymentInfo.split(" \\| ")[0]);

            // Retrieves the actual Payment object using its ID
            Payment payment = repository.findPaymentById(paymentID);

            // If the payment does not exist in the system, show an alert error
            if (payment == null) {
                showAlert(Alert.AlertType.ERROR, "Payment could not be found.");
                return;
            }

            // Delegates the actual deletion of the payment operation to the repository
            // The repository deletes the payment from the database and updates the affected invoice
            // This is necessary because deleting a payment may change the invoice's payment status
            // The tables are then refreshed to display the updated information
            repository.deletePayment(payment);

            showAlert(Alert.AlertType.INFORMATION, "Payment deleted successfully!");

        } catch (NumberFormatException e) {
            // If the payment ID is not a valid number, show an alert error
            showAlert(Alert.AlertType.ERROR, "Invalid payment ID.");

        } catch (SQLException e) {
            // If an error occurs while deleting the payment from the database, show an alert error
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete payment from the database.");
        }
    }

    // Handles the process of filtering invoices and payments based on the selected patient
    // This is what runs when the user selects a patient from the filter dropdown
    private void handleFilter() {
        // Retrieves the patient selected by the user from the filter dropdown
        String selectedPatient = view.getPatientFilter().getValue();

        // If no patient is selected or "All patients" is selected, display all invoices and payments
        if (selectedPatient == null || selectedPatient.equalsIgnoreCase("All patients")) {

            view.getInvoicesTable().getItems().setAll(invoiceRows);
            view.getPaymentsTable().getItems().setAll(paymentRows);

            return;
        }

        // Creates separate lists to store only the invoices and payments of the selected patient
        ArrayList<String> filteredInvoices = new ArrayList<>();
        ArrayList<String> filteredPayments = new ArrayList<>();

        // Loops through all invoice rows and retrieves the patient name from the second column
        // Adds only the invoices that belong to the selected patient
        for (String row : invoiceRows) {
            String[] columns = row.split(" \\| ");

            if (columns[1].equalsIgnoreCase(selectedPatient)) {
                filteredInvoices.add(row);
            }
        }

        // Loops through all payment rows and retrieves the invoice ID from the second column
        // Checks if the payment belongs to one of the invoices of the selected patient
        for (String row : paymentRows) {
            String[] paymentColumns = row.split(" \\| ");

            // Loops through the filtered invoices to find which invoice the payment belongs to
            for (String invoiceRow : filteredInvoices) {
                String[] invoiceColumns = invoiceRow.split(" \\| ");

                // Compares the payment's invoice ID with the invoice ID from the filtered invoices
                // If they match, the payment belongs to the selected patient
                if (paymentColumns[1].equals(invoiceColumns[0])) {
                    filteredPayments.add(row);
                    break;
                }
            }
        }

        // Displays only the filtered invoices and payments in their respective tables
        view.getInvoicesTable().getItems().setAll(filteredInvoices);
        view.getPaymentsTable().getItems().setAll(filteredPayments);
    }
}