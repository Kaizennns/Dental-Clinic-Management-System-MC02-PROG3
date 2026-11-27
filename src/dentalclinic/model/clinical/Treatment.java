package dentalclinic.model.clinical;

import dentalclinic.model.interfaces.Billable;
import dentalclinic.model.enums.TreatmentStatus;

import java.time.LocalDate;

// This is Abstract which means you cannot instantiate objects from it directly
// or call its constructor directly
public abstract class Treatment implements Billable {

    private final int treatmentID;
    private String treatmentName;
    private TreatmentStatus treatmentStatus;
    private LocalDate treatmentDate;
    private String treatmentDescription;
    private String notes;


    // Protected because we have an abstract parent
    // Constructor 1: without notes
    protected Treatment(int treatmentID, String treatmentName, LocalDate treatmentDate,
                        String treatmentDescription) {
        this(treatmentID, treatmentName, treatmentDate, treatmentDescription, "");
        this.treatmentStatus = TreatmentStatus.PLANNED;
    }

    // Constructor 2: with notes
    protected Treatment(int treatmentID, String treatmentName, LocalDate treatmentDate,
                        String treatmentDescription, String notes) {
        this.treatmentID = treatmentID;
        this.treatmentName = treatmentName;
        this.treatmentDate = treatmentDate;
        this.treatmentDescription = treatmentDescription;
        this.notes = notes;
        this.treatmentStatus = TreatmentStatus.PLANNED; // Default
    }

    public abstract double computeCost();
    public abstract String getTypeName();

    // --- Billable ---
    @Override
    public double getCost(){
        return computeCost();
    }

    @Override
    public String getBillLabel() {
        return treatmentName;
    }

    // --- GETTERS ---
    public int getTreatmentID(){
        return treatmentID;
    }

    public String getTreatmentName(){
        return treatmentName;
    }

    public TreatmentStatus getTreatmentStatus(){
        return treatmentStatus;
    }

    public LocalDate getTreatmentDate(){
        return treatmentDate;
    }

    public String getTreatmentDescription(){
        return treatmentDescription;
    }

    public String getNotes(){
        return notes;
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
        if (treatmentDate == null) {
            throw new IllegalArgumentException("Treatment date is required.");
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
