
package dentalclinic.model.transactions;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.interfaces.Billable;
import dentalclinic.model.interfaces.Discountable;
import dentalclinic.model.enums.PaymentStatus;

import java.time.LocalDate;

// Represents a patient's invoice and implements Billable and Discountable.
public class Invoice extends Transaction implements Discountable, Billable {

    // Stores the patient and dental record associated with the invoice.
    private final Patient patient;
    private final DentalRecord dentalRecord;

    // Stores the invoice amounts, discount details, status, and due date.
    private double subtotal;
    private double discountPercentage;
    private double discountAmount;
    private double totalAmount;
    private InvoiceStatus invoiceStatus;
    private LocalDate dueDate;

    // Creates an invoice using the provided patient, dental record, and billing details
    public Invoice(
            int invoiceID,
            Patient patient,
            DentalRecord dentalRecord,
            LocalDate invoiceDate,
            double subtotal,
            double discountPercentage,
            InvoiceStatus invoiceStatus,
            LocalDate dueDate) {

        super(invoiceID, invoiceDate);

        // Validates the required references and invoice details before assigning them
        validateInvoice(patient, dentalRecord, subtotal, discountPercentage, invoiceStatus);

        // Due date cannot be before invoice date
        if (dueDate != null && invoiceDate != null && dueDate.isBefore(invoiceDate)){
            throw new IllegalArgumentException("Due date cannot be before the invoice date");
        }

        this.patient = patient;
        this.dentalRecord = dentalRecord;
        this.subtotal = subtotal;
        this.discountPercentage = discountPercentage;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
        this.invoiceStatus = invoiceStatus;
        this.dueDate = dueDate;
    }

    // Returns the final invoice amount
    @Override
    public double getAmount() {
        return totalAmount;
    }

    // Returns a description of the invoice, including its ID, patient, and status.
    @Override
    public String getDescription() {
        return "Invoice #" + getTransactionID() + " for " +
                patient.getFirstName() + " " + patient.getLastName() +
                " (" + invoiceStatus + ")";
    }

    // --- Billable ---

    // Returns the total invoice amount as the billable cost.
    @Override
    public double getCost() {
        return totalAmount;
    }

    // Returns the invoice ID as its bill label.
    @Override
    public String getBillLabel() {
        return "Invoice #" + getTransactionID();
    }

    // Calculates the remaining balance after subtracting completed payments
    public double computeRemainingBalance(double totalPaid) {

        if (!Double.isFinite(totalPaid) || totalPaid < 0) {
            throw new IllegalArgumentException("Total paid must be a valid non-negative amount.");
        }

        return Math.max(0, totalAmount - totalPaid);
    }

    // Returns the discount amount into a percentage
    // Discount amount cannot be more than the subtotal
    public static double discountToPercentage(double discountAmount, double subtotal){
        if (!Double.isFinite(discountAmount) || discountAmount < 0){
            throw new IllegalArgumentException("The discount cannot be negative");
        }
        if (discountAmount > subtotal){
            throw new IllegalArgumentException("The discount amount cannot be more than the subtotal");
        }
        if (subtotal == 0){
            return 0;
        }
        return (discountAmount / subtotal) * 100;
    }

    // Checks a new payment against this invoice before it is saved
    // totalPaid - what this invoice already received
    public void validatePayment(double amount, double totalPaid, PaymentStatus paymentStatus) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("The payment amount must be more than 0.");
        }
        if (paymentStatus == null) {
            throw new IllegalArgumentException("Payment status is required.");
        }
        if (paymentStatus == PaymentStatus.REFUNDED) {
            return;
        }
        if (invoiceStatus == InvoiceStatus.CANCELLED) {
            throw new IllegalArgumentException("This invoice is cancelled, so it cannot accept payments.");
        }
        if (isOverpayment(amount, totalPaid)) {
            throw new IllegalArgumentException(String.format(
                    "This payment is more than the remaining balance of %.2f.", computeRemainingBalance(totalPaid)));
        }
    }

    // Updates the invoice status after a payment was accepted
    public void applyPayment(double amount, double totalPaid, PaymentStatus paymentStatus) {
        validatePayment(amount, totalPaid, paymentStatus);

        if (paymentStatus != PaymentStatus.COMPLETED) {
            return;
        }
        if (totalPaid + amount >= totalAmount - 0.005) {
            this.invoiceStatus = InvoiceStatus.PAID;
        } else {
            this.invoiceStatus = InvoiceStatus.PARTIALLY_PAID;
        }
    }

    // Checks whether a new payment would exceed the remaining invoice balance
    public boolean isOverpayment(double newPayment, double totalPaid) {
        return newPayment > computeRemainingBalance(totalPaid) + 0.005;
    }

    // --- Getters ---

    public Patient getPatient() {
        return patient;
    }

    public DentalRecord getDentalRecord() {
        return dentalRecord;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    @Override
    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public InvoiceStatus getInvoiceStatus() {
        return invoiceStatus;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    // --- Setters ---

    // Updates the subtotal and recalculates the discount and final invoice amount.
    public void setSubtotal(double subtotal) {

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus);

        this.subtotal = subtotal;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
    }

    // Updates the discount percentage and recalculates the discount and final invoice amount.
    public void setDiscountPercentage(double discountPercentage) {

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus);

        this.discountPercentage = discountPercentage;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
    }

    // Updates the invoice status after checking that it is valid.
    public void setInvoiceStatus(InvoiceStatus invoiceStatus) {

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus);

        this.invoiceStatus = invoiceStatus;
    }

    // Updates the invoice due date.
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    // --- Validation ---

    // Validates the required references and invoice details.
    private void validateInvoice(
            Patient patient,
            DentalRecord dentalRecord,
            double subtotal,
            double discountPercentage,
            InvoiceStatus invoiceStatus) {

        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }

        if (dentalRecord == null) {
            throw new IllegalArgumentException("Dental record cannot be null.");
        }

        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Invalid subtotal.");
        }

        if (!Double.isFinite(discountPercentage)
                || discountPercentage < 0
                || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
        }

        if (invoiceStatus == null) {
            throw new IllegalArgumentException("Invoice status is required.");
        }
    }

    // --- Discountable ---

    // Calculates the discount amount based on the subtotal and discount percentage.
    @Override
    public double calculateDiscount(double subtotal, double discountPercentage) {

        // Ensures the subtotal is a valid, non-negative finite number.
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Invalid subtotal.");
        }

        // Ensures the discount percentage is between 0 and 100.
        if (!Double.isFinite(discountPercentage)
                || discountPercentage < 0
                || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
        }

        return subtotal * (discountPercentage / 100);
    }
}
