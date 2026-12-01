package dentalclinic.controller;

import dentalclinic.view.PaymentsView;

import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import dentalclinic.view.dialog.InvoiceDialog;
import dentalclinic.view.dialog.PaymentDialog;
import dentalclinic.database.InvoiceDAO;
import dentalclinic.database.PaymentDAO;
import dentalclinic.model.transactions.Invoice;
import dentalclinic.model.transactions.Payment;
import dentalclinic.model.transactions.Transaction;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.clinical.DentalRecord;

import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.enums.PaymentStatus;

import dentalclinic.database.PatientDAO;
import dentalclinic.database.DentalRecordDAO;

import java.sql.SQLException;
import java.time.LocalDate;

public class BillingController {

    private final PaymentsView view;

    // Database access objects
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();

    // Data loaded from the database
    private final List<Invoice> invoices = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final List<Patient> patients = new ArrayList<>();
    private final List<DentalRecord> dentalRecords = new ArrayList<>();

    // Table display data
    private final List<String> invoiceRows = new ArrayList<>();
    private final List<String> paymentRows = new ArrayList<>();

    public BillingController(PaymentsView view) {
        this.view = view;

        view.getNewInvoiceBtn().setOnAction(e -> handleCreateInvoice());

        view.getRecordPaymentBtn().setOnAction(e -> handleRecordPayment());

        view.setOnDeleteInvoiceAction(this::handleDeleteInvoice);

        view.setOnDeletePaymentAction(this::handleDeletePayment);

        view.getPatientFilter().setOnAction(e -> handleFilter());

        loadBillingData();
    }


    private void loadBillingData() {
        try {
            // Clear old data
            invoices.clear();
            payments.clear();
            patients.clear();
            dentalRecords.clear();

            invoiceRows.clear();
            paymentRows.clear();

            // Load patients, dental records, and invoices
            patients.addAll(patientDAO.getAllPatients());
            dentalRecords.addAll(dentalRecordDAO.getAllDentalRecords());
            invoices.addAll(invoiceDAO.getAllInvoices());

            // Load payments for every invoice
            for (Invoice invoice : invoices) {
                payments.addAll(paymentDAO.getPaymentsByInvoice(invoice));
            }

            // Convert database objects into table rows
            for (Invoice invoice : invoices) {
                String row = invoice.getTransactionID()
                        + " | " + invoice.getPatient().getFirstName()
                        + " " + invoice.getPatient().getLastName()
                        + " | " + invoice.getDentalRecord().getRecordID()
                        + " | " + invoice.getTransactionDate()
                        + " | " + invoice.getDueDate()
                        + " | " + String.format("%.2f", invoice.getSubtotal())
                        + " | " + String.format("%.2f", invoice.getDiscountAmount())
                        + " | " + String.format("%.2f", invoice.getTotalAmount())
                        + " | " + invoice.getInvoiceStatus();

                invoiceRows.add(row);
            }

            for (Payment payment : payments) {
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

        } catch (SQLException e) {
            e.printStackTrace();

            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to load billing data from the database."
            ).showAndWait();
        }
    }

    private void handleCreateInvoice() {
        InvoiceDialog dialog = new InvoiceDialog();

        // Patients come from the database
        for (Patient p : patients) {
            dialog.getPatientBox().getItems().add(
                    p.getFirstName() + " " + p.getLastName());
        }

        // The record list only shows the selected patient's dental records
        dialog.getPatientBox().valueProperty().addListener((obs, oldValue, newValue) -> {
            dialog.getRecordBox().getItems().clear();
            dialog.getRecordBox().setValue(null);

            for (DentalRecord r : dentalRecords) {
                String patientName = r.getPatient().getFirstName() + " "
                        + r.getPatient().getLastName();

                if (patientName.equals(newValue)) {
                    dialog.getRecordBox().getItems().add(
                            String.valueOf(r.getRecordID()));
                }
            }
        });

        dialog.showAndWait().ifPresent(response -> {
            if (response.getButtonData()
                    == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

                String patient = dialog.getPatientBox().getValue();
                String record = dialog.getRecordBox().getValue();

                java.time.LocalDate invoiceDate =
                        dialog.getInvoiceDatePicker().getValue();

                java.time.LocalDate dueDate =
                        dialog.getDueDatePicker().getValue();

                double subtotalAmount = dialog.getSubtotal().doubleValue();
                double discountAmount = dialog.getDiscount().doubleValue();
                double totalAmount = dialog.getTotalAmount().doubleValue();
                String status = dialog.getInvoiceStatusBox().getValue();

                if (patient == null || record == null
                        || invoiceDate == null || dueDate == null
                        || status == null) {

                    new Alert(Alert.AlertType.WARNING,
                            "Please complete all required fields."
                    ).showAndWait();
                    return;
                }

                try {


                    if (subtotalAmount < 0 || discountAmount < 0
                            || totalAmount < 0 || dueDate.isBefore(invoiceDate)) {
                        throw new IllegalArgumentException();
                    }

                    if (subtotalAmount < 0 || discountAmount < 0
                            || totalAmount < 0 || dueDate.isBefore(invoiceDate)
                            || discountAmount > subtotalAmount) {
                        throw new IllegalArgumentException();
                    }

                    Patient selectedPatient = patients.stream()
                            .filter(p -> (p.getFirstName() + " " + p.getLastName()).equals(patient))
                            .findFirst()
                            .orElse(null);

                    DentalRecord selectedRecord = dentalRecords.stream()
                            .filter(r -> String.valueOf(r.getRecordID()).equals(record))
                            .findFirst()
                            .orElse(null);

                    if (selectedPatient == null || selectedRecord == null) {
                        new Alert(Alert.AlertType.ERROR,
                                "Please select a valid patient and dental record.").showAndWait();
                        return;
                    }

                    double discountPercentage = subtotalAmount == 0
                            ? 0
                            : (discountAmount / subtotalAmount) * 100;

                    InvoiceStatus invoiceStatus;

                    switch (status) {
                        case "Unpaid":
                            invoiceStatus = InvoiceStatus.UNPAID;
                            break;
                        case "Partially Paid":
                            invoiceStatus = InvoiceStatus.PARTIALLY_PAID;
                            break;
                        case "Paid":
                            invoiceStatus = InvoiceStatus.PAID;
                            break;
                        default:
                            new Alert(Alert.AlertType.ERROR,
                                    "The selected invoice status is not supported yet.").showAndWait();
                            return;
                    }

                    Invoice newInvoice = new Invoice(
                            1,
                            selectedPatient,
                            selectedRecord,
                            invoiceDate,
                            subtotalAmount,
                            discountPercentage,
                            invoiceStatus,
                            dueDate
                    );

                    int generatedID = invoiceDAO.insert(newInvoice);

                    if (generatedID > 0) {
                        loadBillingData();
                        new Alert(Alert.AlertType.INFORMATION,
                                "Invoice created successfully!").showAndWait();
                    } else {
                        new Alert(Alert.AlertType.ERROR,
                                "Failed to create invoice.").showAndWait();
                    }


                } catch (IllegalArgumentException ex) {
                    new Alert(Alert.AlertType.WARNING,
                            "Please enter valid amounts and dates."
                    ).showAndWait();
                }

                catch (SQLException ex) {
                    ex.printStackTrace();

                    new Alert(Alert.AlertType.ERROR,
                            "Unable to save invoice to the database.")
                            .showAndWait();
                }
            }
        });
    }

    private void handleRecordPayment() {
        PaymentDialog dialog = new PaymentDialog();

        // Temporary invoice choices
        List<String> invoiceIds = new ArrayList<>();

        for (Invoice invoice : invoices) {
            invoiceIds.add(String.valueOf(invoice.getTransactionID()));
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

                    Invoice selectedInvoice = invoices.stream()
                            .filter(invoice -> String.valueOf(invoice.getTransactionID())
                                    .equals(invoiceId))
                            .findFirst()
                            .orElse(null);

                    if (selectedInvoice == null) {
                        new Alert(Alert.AlertType.ERROR,
                                "Selected invoice could not be found.").showAndWait();
                        return;
                    }

                    if (amount <= 0) {
                        throw new IllegalArgumentException();
                    }



                    PaymentStatus paymentStatus;

                    switch (status) {
                        case "Completed":
                            paymentStatus = PaymentStatus.COMPLETED;
                            break;
                        case "Pending":
                            paymentStatus = PaymentStatus.PENDING;
                            break;
                        case "Refunded":
                            paymentStatus = PaymentStatus.REFUNDED;
                            break;
                        default:
                            throw new IllegalArgumentException();
                    }

                    Payment newPayment = new Payment(
                            1,
                            selectedInvoice,
                            paymentDate,
                            amount,
                            method,
                            paymentStatus,
                            reference.isBlank() ? null : reference
                    );

                    int generatedID = paymentDAO.recordPayment(newPayment);

                    if (generatedID > 0) {
                        loadBillingData();

                        new Alert(Alert.AlertType.INFORMATION,
                                "Payment recorded successfully!").showAndWait();
                    } else {
                        new Alert(Alert.AlertType.ERROR,
                                "Failed to record payment.").showAndWait();
                    }

                } catch (IllegalArgumentException ex) {
                    new Alert(Alert.AlertType.WARNING,
                            "Please enter a valid payment amount."
                    ).showAndWait();
                }

                catch (SQLException ex) {
                    ex.printStackTrace();

                    new Alert(Alert.AlertType.ERROR,
                            "Unable to save payment to the database.")
                            .showAndWait();
                }


            }
        });
    }

    private void handleDeleteInvoice(String invoiceInfo) {
        try {
            int invoiceID = Integer.parseInt(invoiceInfo.split(" \\| ")[0]);

            boolean deleted = invoiceDAO.delete(invoiceID);

            if (deleted) {
                loadBillingData();

                new Alert(Alert.AlertType.INFORMATION,
                        "Invoice deleted successfully!").showAndWait();
            } else {
                new Alert(Alert.AlertType.ERROR,
                        "Invoice could not be deleted.").showAndWait();
            }

        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR,
                    "Invalid invoice ID.").showAndWait();

        } catch (SQLException ex) {
            ex.printStackTrace();

            new Alert(Alert.AlertType.ERROR,
                    "Unable to delete invoice from the database.").showAndWait();
        }
    }

    private void handleDeletePayment(String paymentInfo) {
        try {
            int paymentID = Integer.parseInt(paymentInfo.split(" \\| ")[0]);

            boolean deleted = paymentDAO.delete(paymentID);

            if (deleted) {
                loadBillingData();

                new Alert(Alert.AlertType.INFORMATION,
                        "Payment deleted successfully!").showAndWait();
            } else {
                new Alert(Alert.AlertType.ERROR,
                        "Payment could not be deleted.").showAndWait();
            }

        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR,
                    "Invalid payment ID.").showAndWait();

        } catch (SQLException ex) {
            ex.printStackTrace();

            new Alert(Alert.AlertType.ERROR,
                    "Unable to delete payment from the database.").showAndWait();
        }
    }

    private void handleFilter() {
        String selectedPatient = view.getPatientFilter().getValue();

        if (selectedPatient == null
                || selectedPatient.equalsIgnoreCase("All patients")) {
            view.getInvoicesTable().getItems().setAll(invoiceRows);
            view.getPaymentsTable().getItems().setAll(paymentRows);
            return;
        }

        List<String> filteredInvoices = new ArrayList<>();
        List<String> filteredPayments = new ArrayList<>();

        List<String> matchingInvoiceIds = new ArrayList<>();

        for (Invoice invoice : invoices) {
            if ((invoice.getPatient().getFirstName() + " "
                    + invoice.getPatient().getLastName())
                    .equalsIgnoreCase(selectedPatient)) {

                filteredInvoices.add(invoiceRows.stream()
                        .filter(row -> row.startsWith(
                                invoice.getTransactionID() + " | "))
                        .findFirst()
                        .orElse(""));

                matchingInvoiceIds.add(
                        String.valueOf(invoice.getTransactionID()));
            }
        }

        for (Payment payment : payments) {
            String invoiceID = String.valueOf(
                    payment.getInvoice().getTransactionID());

            if (matchingInvoiceIds.contains(invoiceID)) {
                filteredPayments.add(paymentRows.stream()
                        .filter(row -> row.startsWith(
                                payment.getTransactionID() + " | "))
                        .findFirst()
                        .orElse(""));
            }
        }

        view.getInvoicesTable().getItems().setAll(filteredInvoices);
        view.getPaymentsTable().getItems().setAll(filteredPayments);
    }

}