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
        targetTooth.setToothCondition(ToothCondition.FILLED);
        setTreatmentStatus(TreatmentStatus.COMPLETED);
    }

    @Override
    public double computeCost() {
        double base = switch (restorationClass) {
            case CLASS_I, CLASS_V -> 800.0;
            case CLASS_II -> 1200.0;
            case CLASS_III -> 1000.0;
            case CLASS_IV -> 1500.0;
            case TEMPORARY -> 500.0;
            case GLASS_IONOMER -> 700.0;
        };
        return base + (withBase ? 200.0 : 0.0);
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