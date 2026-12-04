package dentalclinic.model.clinical;

import dentalclinic.model.enums.CleaningType;

import java.time.LocalDate;

public class Cleaning extends Treatment {

    private CleaningType cleaningType;
    private boolean hasNicotineStains;

    // Constructor 1: without notes
    public Cleaning(int treatmentID, String treatmentName, LocalDate treatmentDate,
                    String treatmentDescription, CleaningType cleaningType, boolean hasNicotineStains) {
        this(treatmentID, treatmentName, treatmentDate, treatmentDescription, "", cleaningType, hasNicotineStains);
    }

    // Constructor 2: with notes
    public Cleaning(int treatmentID, String treatmentName, LocalDate treatmentDate,
                    String treatmentDescription, String notes,
                    CleaningType cleaningType, boolean hasNicotineStains) {
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription, notes);

        if (cleaningType == null) {
            throw new IllegalArgumentException("Cleaning type is required.");
        }

        this.cleaningType = cleaningType;
        this.hasNicotineStains = hasNicotineStains;
    }


    @Override
    // Returns the cost of cleaning procedure
    public double computeCost() {

        double base = 0;

        switch (cleaningType) {
            case LIGHT:
                base = 800.0;
                break;
            case MODERATE:
                base = 1000.0;
                break;
            case HEAVY:
                base = 1500.0;
                break;
        }

        // If tooth has nicotine stains, add a fixed fee
        if (hasNicotineStains) {
            base += 500.0;
        }

        return base;
    }

    @Override
    public String getTypeName() {
        return "Cleaning";
    }

    @Override
    // Provides the cleaning specific attribute values in their corresponding database column positions
    public Object[] getSubtypeColumnValues() {
        Object[] values = new Object[SUBTYPE_COLUMN_COUNT];
        values[2] = cleaningType.name();
        values[3] = hasNicotineStains;
        return values;
    }

    // GETTERS
    public boolean hasNicotineStains() {
        return hasNicotineStains;
    }

    public CleaningType getCleaningType() {
        return cleaningType;
    }

    // SETTERS
    public void setNicotineStains(boolean hasNicotineStains) {
        this.hasNicotineStains = hasNicotineStains;
    }

    public void setCleaningType(CleaningType cleaningType) {
        if (cleaningType == null) {
            throw new IllegalArgumentException("Cleaning type is required.");
        }
        this.cleaningType = cleaningType;
    }
}