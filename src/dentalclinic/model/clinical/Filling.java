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

    // Association with Tooth via method parameter
    public void applyFilling(Tooth targetTooth) {
        if (targetTooth == null) {
            throw new IllegalArgumentException("Target tooth is required for filling.");
        }

        // Value is valid but request is not
        if (getTreatmentStatus() == TreatmentStatus.COMPLETED) {
            throw new IllegalStateException("This treatment has already been completed.");
        }

        // Value is valid but request is not
        if (getTreatmentStatus() == TreatmentStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled treatment cannot be performed.");
        }

        if (targetTooth.getToothCondition() == ToothCondition.MISSING){
            throw new IllegalArgumentException("Cannot apply a filling to a missing tooth");
        }

        targetTooth.setToothCondition(ToothCondition.FILLED);
        setTreatmentStatus(TreatmentStatus.COMPLETED);
    }

    @Override
    public void perform(Tooth tooth){
        applyFilling(tooth);
    }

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

        // A base layer adds a fixed fee
        if (withBase) {
            base += 200.0;
        }
        return base;
    }

    @Override
    public String getTypeName() {
        return "Filling";
    }

    @Override
    // Provides the filling specific attribute values in their corresponding database column positions
    public Object[] getSubtypeColumnValues() {
        Object[] values = new Object[SUBTYPE_COLUMN_COUNT];
        values[0] = restorationClass.name();
        values[1] = withBase;
        return values;
    }

    // --- Getters & Setters ---
    public RestorationClass getRestorationClass() {
        return restorationClass;
    }

    public void setRestorationClass(RestorationClass restorationClass) {
        if (restorationClass == null) {
            throw new IllegalArgumentException("Restoration class is required.");
        }
        this.restorationClass = restorationClass;
    }

    public boolean isWithBase() {
        return withBase;
    }

    public void setWithBase(boolean withBase) {
        this.withBase = withBase;
    }
}