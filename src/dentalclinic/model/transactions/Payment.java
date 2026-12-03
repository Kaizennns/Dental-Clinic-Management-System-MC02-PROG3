package dentalclinic.model.transactions;

import dentalclinic.model.enums.PaymentStatus;

import java.time.LocalDate;

public class Payment extends Transaction {

    private final Invoice invoice;
    private double amount;
    private String paymentMethod;
    private PaymentStatus paymentStatus;
    private String referenceNumber;

    public Payment(int paymentID, Invoice invoice, LocalDate paymentDate,
                   double amount, String paymentMethod, PaymentStatus paymentStatus, String referenceNumber) {

        super(paymentID, paymentDate);
        validatePayment(invoice, amount, paymentMethod, paymentStatus);
        this.invoice = invoice;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.referenceNumber = referenceNumber;
    }

    private void validatePayment(
            Invoice invoice,
            double amount,
            String paymentMethod,
            PaymentStatus paymentStatus) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method cannot be empty.");
        }

        if (paymentStatus == null) {
            throw new IllegalArgumentException("Payment status is required.");
        }

    }

    public Invoice getInvoice() {
        return invoice;
    }

    @Override
    public double getAmount() {
        return amount;
    }

    @Override
    public String getDescription(){
        return "Payment #" + getTransactionID() + " of " + amount
                + " by " + paymentMethod + " for Invoice #" + invoice.getTransactionID();
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setAmount(double amount) {
        validatePayment(invoice, amount, paymentMethod, paymentStatus);
        this.amount = amount;
    }

    public void setPaymentMethod(String paymentMethod) {
        validatePayment(invoice, amount, paymentMethod, paymentStatus);
        this.paymentMethod = paymentMethod;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        validatePayment(invoice, amount, paymentMethod, paymentStatus);
        this.paymentStatus = paymentStatus;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

}