
package dentalclinic.model.clinical;

import dentalclinic.model.interfaces.Billable;
import dentalclinic.model.enums.TreatmentStatus;

import java.time.LocalDate;
import java.util.ArrayList;

// This is an abstract class, which means you cannot instantiate objects from it directly.
// It serves as a parent class for specific treatment types such as Filling, Cleaning, and Extraction.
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


    // Protected because this is an abstract parent class.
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
        this.treatmentStatus = TreatmentStatus.PLANNED; // Default status
    }

    // Calculates the cost of the treatment.
    // Each subclass provides its own implementation.
    public abstract double computeCost();

    // Returns the name of the specific treatment type.
    // Each subclass provides its own implementation.
    public abstract String getTypeName();

    // Collects the specific attributes of a treatment subclass into an array
    // so they can be saved into their corresponding database column positions.
    // Unused positions are left null.
    public abstract Object[] getSubtypeColumnValues();

    // Polymorphic hook that allows subclasses to apply their specific effects to a tooth.
    // Subclasses such as Filling and Extraction can override this method.
    // Treatments like Cleaning use the default implementation because they do not
    // change the structural condition of a specific tooth.
    public void applyToTooth(Tooth targetTooth) {
        // Default: no changes to the tooth's structural condition.
    }

    // Adds a tooth to the list of teeth included in this treatment.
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
    // Returns the computed treatment cost for billing.
    @Override
    public double getCost() {
        return computeCost();
    }

    // Returns the treatment name as its billing label.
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

    // Returns a copy of the list so outside code cannot directly modify the original list.
    public ArrayList<Tooth> getTreatedTeeth() {
        return new ArrayList<>(treatedTeeth);
    }

    // --- Setters (with validation) ---

    // Updates the treatment name.
    // The name cannot be null or blank.
    public void setTreatmentName(String treatmentName) {
        if (treatmentName == null || treatmentName.isBlank()) {
            throw new IllegalArgumentException("Treatment name is required.");
        }
        this.treatmentName = treatmentName;
    }

    // Updates the treatment status.
    // A treatment must have a valid status.
    public void setTreatmentStatus(TreatmentStatus treatmentStatus) {
        if (treatmentStatus == null) {
            throw new IllegalArgumentException("Treatment status is required.");
        }
        this.treatmentStatus = treatmentStatus;
    }

    // Updates the treatment date.
    // The date cannot be in the future, but null is allowed.
    public void setTreatmentDate(LocalDate treatmentDate) {
        if (treatmentDate != null && treatmentDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Treatment date cannot be in the future.");
        }
        this.treatmentDate = treatmentDate;
    }

    // Updates the treatment description.
    public void setTreatmentDescription(String treatmentDescription) {
        this.treatmentDescription = treatmentDescription;
    }

    // Updates the additional notes about the treatment.
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
