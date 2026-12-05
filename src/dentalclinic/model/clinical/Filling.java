
package dentalclinic.model.clinical;

import dentalclinic.model.enums.RestorationClass;
import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.TreatmentStatus;
import java.time.LocalDate;

public class Filling extends Treatment {

    private RestorationClass restorationClass;
    private boolean withBase;


    // Constructor 1: without notes
    public Filling(int treatmentID, String treatmentName, LocalDate treatmentDate,
                   String treatmentDescription, RestorationClass restorationClass,
                   boolean withBase) {
        this(treatmentID, treatmentName, treatmentDate, treatmentDescription, "",
                restorationClass, withBase);
    }

    // Constructor 2: with notes
    public Filling(int treatmentID, String treatmentName, LocalDate treatmentDate,
                   String treatmentDescription, String notes,
                   RestorationClass restorationClass, boolean withBase) {
        super(treatmentID, treatmentName, treatmentDate, treatmentDescription, notes);

        if (restorationClass == null) {
            throw new IllegalArgumentException("Restoration class is required.");
        }

        this.restorationClass = restorationClass;
        this.withBase = withBase;
    }

    // Overrides the parent method so a Filling can apply its effects to a tooth
    // when called through a Treatment reference.
    @Override
    public void applyToTooth(Tooth targetTooth) {
        applyFilling(targetTooth);
    }

    // Applies the filling to the specified tooth and updates its condition.
    public void applyFilling(Tooth targetTooth) {
        if (targetTooth == null) {
            throw new IllegalArgumentException("Target tooth is required for filling.");
        }

        // Prevents a filling from being performed more than once.
        if (getTreatmentStatus() == TreatmentStatus.COMPLETED) {
            throw new IllegalStateException("This treatment has already been completed.");
        }

        // Prevents a cancelled treatment from being performed.
        if (getTreatmentStatus() == TreatmentStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled treatment cannot be performed.");
        }

        // A missing tooth cannot receive a filling.
        if (targetTooth.getToothCondition() == ToothCondition.MISSING) {
            throw new IllegalArgumentException("Cannot apply a filling to a missing tooth");
        }

        // Updates the tooth condition and marks the treatment as completed.
        targetTooth.setToothCondition(ToothCondition.FILLED);
        setTreatmentStatus(TreatmentStatus.COMPLETED);
    }

    // --- Billable Cost Calculation ---

    // Computes the cost based on the restoration class and whether a base is used.
    @Override
    public double computeCost() {
        double base = 0;

        switch (restorationClass) {
            case CLASS_I:
            case CLASS_V:
                base = 800.0;
                break;
            case CLASS_II:
                base = 1200.0;
                break;
            case CLASS_III:
                base = 1000.0;
                break;
            case CLASS_IV:
                base = 1500.0;
                break;
            case TEMPORARY:
                base = 500.0;
                break;
            case GLASS_IONOMER:
                base = 700.0;
                break;
            default:
                throw new IllegalArgumentException("Unknown restoration class");
        }

        // A base layer adds a fixed fee.
        if (withBase) {
            base += 200.0;
        }

        return base;
    }

    // Returns the name of this treatment type.
    @Override
    public String getTypeName() {
        return "Filling";
    }

    // Provides the filling-specific attribute values in their corresponding database column positions.
    // Unused positions are left null.
    @Override
    public Object[] getSubtypeColumnValues() {
        Object[] values = new Object[SUBTYPE_COLUMN_COUNT];
        values[0] = restorationClass.name();
        values[1] = withBase;
        return values;
    }

    // --- GETTERS & SETTERS ---

    public RestorationClass getRestorationClass() {
        return restorationClass;
    }

    // Updates the restoration class.
    // A valid restoration class is required.
    public void setRestorationClass(RestorationClass restorationClass) {
        if (restorationClass == null) {
            throw new IllegalArgumentException("Restoration class is required.");
        }
        this.restorationClass = restorationClass;
    }

    public boolean isWithBase() {
        return withBase;
    }

    // Updates whether a base layer is used for the filling.
    public void setWithBase(boolean withBase) {
        this.withBase = withBase;
    }
}
