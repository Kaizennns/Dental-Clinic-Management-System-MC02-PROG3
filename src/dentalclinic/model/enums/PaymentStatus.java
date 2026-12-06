package dentalclinic.model.enums;

public enum PaymentStatus {
    PENDING, COMPLETED, FAILED, REFUNDED;

    // Converts the String received from MySQL to PaymentStatus enum value
    public static PaymentStatus fromDatabase(String value) {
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