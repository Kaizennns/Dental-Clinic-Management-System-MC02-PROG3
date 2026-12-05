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

public class BillingController {

    private final PaymentsView view;
    private final ClinicRepository repository;
    private final ArrayList<String> invoiceRows = new ArrayList<>();
    private final ArrayList<String> paymentRows = new ArrayList<>();

    public BillingController(PaymentsView view, ClinicRepository repository) {
        this.view = view;
        this.repository = repository;

        this.repository.addChangeListener(this::showBillingData);

        view.getNewInvoiceBtn().setOnAction(e -> handleCreateInvoice());
        view.getRecordPaymentBtn().setOnAction(e -> handleRecordPayment());
        view.setOnDeleteInvoiceAction(this::handleDeleteInvoice);
        view.setOnDeletePaymentAction(this::handleDeletePayment);
        view.getPatientFilter().setOnAction(e -> handleFilter());

        showBillingData();
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    private void showBillingData() {
        invoiceRows.clear();
        paymentRows.clear();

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

    private void handleCreateInvoice() {
        InvoiceDialog dialog = new InvoiceDialog();

        for (Patient p : repository.getPatients()) {
            dialog.getPatientBox().getItems().add(p.getFirstName() + " " + p.getLastName());
        }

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

            String patient = dialog.getPatientBox().getValue();
            String recordText = dialog.getRecordBox().getValue();
            LocalDate invoiceDate = dialog.getInvoiceDatePicker().getValue();
            LocalDate dueDate = dialog.getDueDatePicker().getValue();
            String status = dialog.getInvoiceStatusBox().getValue();

            if (patient == null || recordText == null || invoiceDate == null || dueDate == null || status == null) {
                showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
                return;
            }

            try {
                DentalRecord selectedRecord = repository.findRecordById(Integer.parseInt(recordText));
                InvoiceStatus invoiceStatus = InvoiceStatus.fromDb(status);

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

    private void handleRecordPayment() {
        PaymentDialog dialog = new PaymentDialog();

        for (Invoice invoice : repository.getInvoices()) {
            dialog.getInvoiceBox().getItems().add(String.valueOf(invoice.getTransactionID()));
        }

        dialog.showAndWait().ifPresent(response -> {
            if (response != dialog.getSaveBtnType()) return;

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
                int parsedInvoiceId = Integer.parseInt(invoiceId);
                double amount = Double.parseDouble(amountText.trim());
                PaymentStatus paymentStatus = PaymentStatus.fromDb(status);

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

    private void handleDeleteInvoice(String invoiceInfo) {
        try {
            int invoiceID = Integer.parseInt(invoiceInfo.split(" \\| ")[0]);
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

    private void handleDeletePayment(String paymentInfo) {
        try {
            int paymentID = Integer.parseInt(paymentInfo.split(" \\| ")[0]);
            repository.deletePayment(paymentID);
            showAlert(Alert.AlertType.INFORMATION, "Payment deleted successfully!");
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid payment ID.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Unable to delete payment from the database.");
        }
    }

    private void handleFilter() {
        String selectedPatient = view.getPatientFilter().getValue();
        if (selectedPatient == null || selectedPatient.equalsIgnoreCase("All patients")) {
            view.getInvoicesTable().getItems().setAll(invoiceRows);
            view.getPaymentsTable().getItems().setAll(paymentRows);
            return;
        }

        ArrayList<String> filteredInvoices = new ArrayList<>();
        ArrayList<String> filteredPayments = new ArrayList<>();

        for (String row : invoiceRows) {
            if (row.split(" \\| ")[1].equalsIgnoreCase(selectedPatient)) {
                filteredInvoices.add(row);
            }
        }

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