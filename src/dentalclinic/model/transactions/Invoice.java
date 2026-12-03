package dentalclinic.model.transactions;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.interfaces.Billable;
import dentalclinic.model.interfaces.Discountable;

import java.time.LocalDate;

// Implements Billable (also implemented by Treatment, a different hierarchy)
// and Discountable, so the shared-interface requirement is met.
public class Invoice extends Transaction implements Discountable, Billable {

    private final Patient patient;
    private final DentalRecord dentalRecord;

    private double subtotal;
    private double discountPercentage;
    private double discountAmount;
    private double totalAmount;
    private InvoiceStatus invoiceStatus;
    private LocalDate dueDate;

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

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus,
                dueDate);
        this.patient = patient;
        this.dentalRecord = dentalRecord;
        this.subtotal = subtotal;
        this.discountPercentage = discountPercentage;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
        this.invoiceStatus = invoiceStatus;
        this.dueDate = dueDate;
    }

    @Override
    public double getAmount() {
        return totalAmount;
    }

    @Override
    public String getDescription(){
        return "Invoice #" + getTransactionID() + " for " +
                patient.getFirstName() + " " + patient.getLastName() +
                " (" + invoiceStatus + ")";
    }

    // --- Billable ---
    @Override
    public double getCost() {
        return totalAmount;
    }

    @Override
    public String getBillLabel() {
        return "Invoice #" + getTransactionID();
    }

    // Amount still owed, given how much has already been paid
    public double computeBalance(double totalPaid) {
        return Math.max(0, totalAmount - totalPaid);
    }

    // Business rule helper: true when a new payment would push the total paid above the invoice total
    public boolean isOverpayment(double newPayment, double totalPaid) {
        return newPayment > computeBalance(totalPaid) + 0.005; // small tolerance for rounding
    }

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

    public void setSubtotal(double subtotal) {

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus,
                dueDate);

        this.subtotal = subtotal;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
    }

    public void setDiscountPercentage(double discountPercentage) {

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus,
                dueDate);

        this.discountPercentage = discountPercentage;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
    }

    public void setInvoiceStatus(InvoiceStatus invoiceStatus) {

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus,
                dueDate);

        this.invoiceStatus = invoiceStatus;
    }

    public void setDueDate(LocalDate dueDate) {

        validateInvoice(
                patient,
                dentalRecord,
                subtotal,
                discountPercentage,
                invoiceStatus,
                dueDate);

        this.dueDate = dueDate;
    }

    private void validateInvoice(
            Patient patient,
            DentalRecord dentalRecord,
            double subtotal,
            double discountPercentage,
            InvoiceStatus invoiceStatus,
            LocalDate dueDate) {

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

    @Override
    // Calculates the discount amount based on the given subtotal and discount percentage
    public double calculateDiscount(double subtotal, double discountPercentage) {

        // Ensure the subtotal is a valid, non-negative finite number
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Invalid subtotal.");
        }

        // Ensure the discount percentage is a valid number between 0 and 100.
        if (!Double.isFinite(discountPercentage)
                || discountPercentage < 0
                || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
        }

        return subtotal * (discountPercentage / 100);
    }
}