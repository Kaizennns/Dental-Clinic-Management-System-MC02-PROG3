package dentalclinic.model.enums;

public enum PaymentStatus {
    PENDING, COMPLETED, FAILED, REFUNDED;

    // Reads old rows ("Completed") and new rows ("COMPLETED") the same way
    public static PaymentStatus fromDb(String value) {
        if (value == null || value.isBlank()) {
            return COMPLETED;
        }
        try {
            return valueOf(value.trim().toUpperCase().replace(' ', '_'));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown payment status: " + value);
        }
    }
}