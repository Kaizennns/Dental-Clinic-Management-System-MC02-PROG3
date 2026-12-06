package dentalclinic.model.clinical;

import dentalclinic.model.interfaces.Billable;
import dentalclinic.model.enums.TreatmentStatus;

import java.time.LocalDate;
import java.util.ArrayList;

// This is Abstract which means you cannot instantiate objects from it directly
// or call its constructor directly
public abstract class Treatment implements Billable {

    // Positions of the type-specific columns in the treatment table:
    // 0 restorationClass, 1 withBase, 2 cleaningType, 3 hasNicotineStains,
    // 4 extractionCategory, 5 extraAnesthesiaCount, 6 requiresSuturing
    public static final int SUBTYPE_COLUMN_COUNT = 7;

    private final int treatmentID;
    private String treatmentName;
    private TreatmentStatus treatmentStatus;
    private LocalDate treatmentDate;
    private String treatmentDescription;
    private String notes;

    private ArrayList<Tooth> treatedTeeth = new ArrayList<>();


    // Protected because we have an abstract parent
    // Constructor 1: without notes
    protected Treatment(int treatmentID, String treatmentName, LocalDate treatmentDate,
                        String treatmentDescription) {
        this(treatmentID, treatmentName, treatmentDate, treatmentDescription, "");
    }

    // Constructor 2: with notes
    protected Treatment(int treatmentID, String treatmentName, LocalDate treatmentDate,
                        String treatmentDescription, String notes) {

        if (treatmentName == null || treatmentName.isBlank()) {
            throw new IllegalArgumentException("Treatment name is required.");
        }

        this.treatmentID = treatmentID;
        this.treatmentName = treatmentName;
        this.treatmentDate = treatmentDate;
        this.treatmentDescription = treatmentDescription;
        this.notes = notes;
        this.treatmentStatus = TreatmentStatus.PLANNED; // Default
    }

    public abstract double computeCost();
    public abstract String getTypeName();

    // To collect the specific attributes of a treatment subclass into an array so they can be saved into the database
    // and are placed in their corresponding database column positions
    // Unused positions are left null
    public abstract Object[] getSubtypeColumnValues();

    // Performs the procedure and marks it COMPLETED
    public void perform(Tooth tooth) {
        if (treatmentStatus == TreatmentStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled treatment cannot be performed.");
        }
        setTreatmentStatus(TreatmentStatus.COMPLETED);
    }


    public void addTooth(Tooth tooth) {
        if (tooth == null) {
            throw new IllegalArgumentException("Tooth is required.");
        }
        if (treatedTeeth.contains(tooth)) {
            throw new IllegalArgumentException("This tooth is already part of this treatment.");
        }
        treatedTeeth.add(tooth);
    }

    // --- Billable ---
    @Override
    public double getCost() {
        return computeCost();
    }

    @Override
    public String getBillLabel() {
        return treatmentName;
    }

    // --- GETTERS ---
    public int getTreatmentID() {
        return treatmentID;
    }

    public String getTreatmentName() {
        return treatmentName;
    }

    public TreatmentStatus getTreatmentStatus() {
        return treatmentStatus;
    }

    public LocalDate getTreatmentDate() {
        return treatmentDate;
    }

    public String getTreatmentDescription() {
        return treatmentDescription;
    }

    public String getNotes() {
        return notes;
    }

    public ArrayList<Tooth> getTreatedTeeth() {
        return new ArrayList<>(treatedTeeth);   // a copy, never the original list
    }

    // ---- Setters --- (with validation)

    public void setTreatmentName(String treatmentName) {
        if (treatmentName == null || treatmentName.isBlank()) {
            throw new IllegalArgumentException("Treatment name is required.");
        }
        this.treatmentName = treatmentName;
    }

    public void setTreatmentStatus(TreatmentStatus treatmentStatus) {
        if (treatmentStatus == null) {
            throw new IllegalArgumentException("Treatment status is required.");
        }
        this.treatmentStatus = treatmentStatus;
    }

    public void setTreatmentDate(LocalDate treatmentDate) {
        if (treatmentDate != null && treatmentDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Treatment date cannot be in the future.");
        }

        this.treatmentDate = treatmentDate;
    }

    public void setTreatmentDescription(String treatmentDescription) {
        this.treatmentDescription = treatmentDescription;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}