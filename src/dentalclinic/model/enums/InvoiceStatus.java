package dentalclinic.model.enums;

public enum InvoiceStatus {
    UNPAID, PARTIALLY_PAID, PAID, CANCELLED;

    // Reads old rows ("Unpaid", "Partially Paid") and new rows ("UNPAID") the same way
    public static InvoiceStatus fromDb(String value) {
        if (value == null || value.isBlank()) {
            return UNPAID;
        }
        try {
            return valueOf(value.trim().toUpperCase().replace(' ', '_'));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown invoice status: " + value);
        }
    }
}