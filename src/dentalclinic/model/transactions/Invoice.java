package dentalclinic.model.transactions;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.enums.PaymentStatus;
import dentalclinic.model.interfaces.Billable;
import dentalclinic.model.interfaces.Discountable;

import java.time.LocalDate;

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

        validateInvoice(patient, dentalRecord, subtotal, discountPercentage, invoiceStatus);
        if (dueDate != null && invoiceDate != null && dueDate.isBefore(invoiceDate)) {
            throw new IllegalArgumentException("The due date cannot be before the invoice date.");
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

    public void validatePayment(double amount, PaymentStatus status, double alreadyPaid) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("The payment amount must be more than 0.");
        }
        if (status != PaymentStatus.REFUNDED) {
            if (this.invoiceStatus == InvoiceStatus.CANCELLED) {
                throw new IllegalStateException("This invoice is cancelled, so it cannot accept payments.");
            }
            if (isOverpayment(amount, alreadyPaid)) {
                throw new IllegalArgumentException(String.format(
                        "This payment is more than the remaining balance of %.2f.",
                        computeBalance(alreadyPaid)
                ));
            }
        }
    }

    public void applyPayment(Payment payment, double alreadyPaid) {
        validatePayment(payment.getAmount(), payment.getPaymentStatus(), alreadyPaid);
        if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
            double newTotalPaid = alreadyPaid + payment.getAmount();
            this.invoiceStatus = (newTotalPaid >= this.totalAmount - 0.005)
                    ? InvoiceStatus.PAID
                    : InvoiceStatus.PARTIALLY_PAID;
        }
    }

    @Override
    public double getAmount() {
        return totalAmount;
    }

    @Override
    public String getDescription() {
        return "Invoice #" + getTransactionID() + " for " +
                patient.getFirstName() + " " + patient.getLastName() +
                " (" + invoiceStatus + ")";
    }

    @Override
    public double getCost() {
        return totalAmount;
    }

    @Override
    public String getBillLabel() {
        return "Invoice #" + getTransactionID();
    }

    public double computeBalance(double totalPaid) {
        if (!Double.isFinite(totalPaid) || totalPaid < 0) {
            throw new IllegalArgumentException("Total paid must be a valid non-negative amount.");
        }
        return Math.max(0, totalAmount - totalPaid);
    }

    public boolean isOverpayment(double newPayment, double totalPaid) {
        return newPayment > computeBalance(totalPaid) + 0.005;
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
        validateInvoice(patient, dentalRecord, subtotal, discountPercentage, invoiceStatus);
        this.subtotal = subtotal;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
    }

    public void setDiscountPercentage(double discountPercentage) {
        validateInvoice(patient, dentalRecord, subtotal, discountPercentage, invoiceStatus);
        this.discountPercentage = discountPercentage;
        this.discountAmount = calculateDiscount(subtotal, discountPercentage);
        this.totalAmount = subtotal - this.discountAmount;
    }

    public void setInvoiceStatus(InvoiceStatus invoiceStatus) {
        validateInvoice(patient, dentalRecord, subtotal, discountPercentage, invoiceStatus);
        this.invoiceStatus = invoiceStatus;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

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
        if (!Double.isFinite(discountPercentage) || discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
        }
        if (invoiceStatus == null) {
            throw new IllegalArgumentException("Invoice status is required.");
        }
    }

    @Override
    public double calculateDiscount(double subtotal, double discountPercentage) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Invalid subtotal.");
        }
        if (!Double.isFinite(discountPercentage) || discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
        }
        return subtotal * (discountPercentage / 100);
    }
}