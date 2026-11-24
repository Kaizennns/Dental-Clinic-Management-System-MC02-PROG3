package dentalclinic.model.transactions;

import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;

import java.time.LocalDate;

public class Invoice extends Transaction {

    private final Patient patient;
    private final DentalRecord dentalRecord;

    private double subtotal;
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
        double discountAmount,
        String invoiceStatus,
        LocalDate dueDate) {

    super(invoiceID, invoiceDate);

    if (patient == null) {
    throw new IllegalArgumentException("Patient cannot be null.");
}

if (dentalRecord == null) {
    throw new IllegalArgumentException("Dental record cannot be null.");
}

    this.patient = patient;
    this.dentalRecord = dentalRecord;
   
if (subtotal < 0) {
    throw new IllegalArgumentException("Subtotal cannot be negative.");
}

if (discountAmount < 0 || discountAmount > subtotal) {
    throw new IllegalArgumentException("Invalid discount amount.");
}

    this.subtotal = subtotal;
    this.discountAmount = discountAmount;
    this.totalAmount = subtotal - discountAmount;

    if (invoiceStatus == null || invoiceStatus.isBlank()) {
    throw new IllegalArgumentException("Invoice status cannot be empty.");
}

if (dueDate == null) {
    throw new IllegalArgumentException("Due date cannot be null.");
}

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
    if (subtotal < 0) {
        throw new IllegalArgumentException("Subtotal cannot be negative.");
    }

    if (subtotal < discountAmount) {
        throw new IllegalArgumentException("Subtotal cannot be less than discount amount.");
    }

    this.subtotal = subtotal;
    this.totalAmount = subtotal - discountAmount;
}

public void setDiscountAmount(double discountAmount) {
    if (discountAmount < 0 || discountAmount > subtotal) {
        throw new IllegalArgumentException("Invalid discount amount.");
    }

    this.discountAmount = discountAmount;
    this.totalAmount = subtotal - discountAmount;
}

public void setInvoiceStatus(String invoiceStatus) {
    if (invoiceStatus == null || invoiceStatus.isBlank()) {
        throw new IllegalArgumentException("Invoice status cannot be empty.");
    }

    this.invoiceStatus = invoiceStatus;
}

public void setDueDate(LocalDate dueDate) {
    if (dueDate == null) {
        throw new IllegalArgumentException("Due date cannot be null.");
    }

    this.dueDate = dueDate;
}
}