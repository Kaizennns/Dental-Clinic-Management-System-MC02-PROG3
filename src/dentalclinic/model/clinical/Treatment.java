package dentalclinic.model.clinical;

import dentalclinic.model.interfaces.Billable;
import dentalclinic.model.enums.TreatmentStatus;

import java.time.LocalDate;
import java.util.ArrayList;

public abstract class Treatment implements Billable {

    public static final int SUBTYPE_COLUMN_COUNT = 7;

    private final int treatmentID;
    private String treatmentName;
    private TreatmentStatus treatmentStatus;
    private LocalDate treatmentDate;
    private String treatmentDescription;
    private String notes;

    private ArrayList<Tooth> treatedTeeth = new ArrayList<>();

    protected Treatment(int treatmentID, String treatmentName, LocalDate treatmentDate,
                        String treatmentDescription) {
        this(treatmentID, treatmentName, treatmentDate, treatmentDescription, "");
    }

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
        this.treatmentStatus = TreatmentStatus.PLANNED;
    }

    public abstract double computeCost();
    public abstract String getTypeName();
    public abstract Object[] getSubtypeColumnValues();

    // Polymorphic hook overridden by Filling and Extraction without needing instanceof checks
    public void applyToTooth(Tooth targetTooth) {
        // Default: treatments like Cleaning do not alter a single tooth's structural condition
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

    @Override
    public double getCost() {
        return computeCost();
    }

    @Override
    public String getBillLabel() {
        return treatmentName;
    }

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
        return new ArrayList<>(treatedTeeth);
    }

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