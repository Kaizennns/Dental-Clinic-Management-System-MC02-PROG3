package dentalclinic.model.transactions;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.interfaces.Discountable;

import java.time.LocalDate;

public class Invoice extends Transaction implements Discountable {

    private final Patient patient;
    private final DentalRecord dentalRecord;

    private double subtotal;
    private double discountPercentage;
    private double discountAmount;
    private double totalAmount;
    private String invoiceStatus;
    private LocalDate dueDate;

    public Invoice(
            int invoiceID,
            Patient patient,
            DentalRecord dentalRecord,
            LocalDate invoiceDate,
            double subtotal,
            double discountPercentage,
            String invoiceStatus,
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

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getInvoiceStatus() {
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

    public void setInvoiceStatus(String invoiceStatus) {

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
            String invoiceStatus,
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

        if (invoiceStatus == null || invoiceStatus.isBlank()) {
            throw new IllegalArgumentException("Invoice status cannot be empty.");
        }

        if (dueDate == null) {
            throw new IllegalArgumentException("Due date cannot be null.");
        }
    }

    @Override
    public double calculateDiscount(double subtotal, double discountPercentage) {

        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Invalid subtotal.");
        }

        if (!Double.isFinite(discountPercentage)
                || discountPercentage < 0
                || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
        }

        return subtotal * (discountPercentage / 100);
    }
}