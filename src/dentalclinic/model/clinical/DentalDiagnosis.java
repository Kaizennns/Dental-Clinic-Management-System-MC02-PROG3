package dentalclinic.model.clinical;

import java.time.LocalDate;
import java.util.ArrayList;

import dentalclinic.model.enums.DiagnosisStatus;
import dentalclinic.model.enums.Severity;

public class DentalDiagnosis {

    private final int dentalDiagnosisID;
    private String conditionName;
    private LocalDate diagnosisDate;
    private Severity severity;
    private String notes;
    private DiagnosisStatus diagnosisStatus;

    // A single dental diagnosis can affect multiple teeth and have multiple treatments associated with it
    private ArrayList <Tooth> affectedTeeth = new ArrayList<>();
    private ArrayList<Treatment> resolvingTreatments = new ArrayList<>();

    // Constructor 1: without notes
    public DentalDiagnosis(int dentalDiagnosisID, String conditionName,
                           LocalDate diagnosisDate, Severity severity) {

        this(dentalDiagnosisID, conditionName, diagnosisDate, severity, "");
    }

    // Constructor 2: with notes
    public DentalDiagnosis(int dentalDiagnosisID, String conditionName,
                           LocalDate diagnosisDate, Severity severity,
                           String diagnosisNotes) {

        if (dentalDiagnosisID <= 0) {
            throw new IllegalArgumentException("Diagnosis ID must be greater than zero.");
        }

        if (conditionName == null || conditionName.isBlank()) {
            throw new IllegalArgumentException("Condition name is required.");
        }

        if (diagnosisDate == null) {
            throw new IllegalArgumentException("Diagnosis date is required.");
        }

        if (diagnosisDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Diagnosis date cannot be in the future.");
        }

        if (severity == null) {
            throw new IllegalArgumentException("Severity is required.");
        }

        this.dentalDiagnosisID = dentalDiagnosisID;
        this.conditionName = conditionName.trim();
        this.diagnosisDate = diagnosisDate;
        this.severity = severity;
        this.notes = diagnosisNotes == null ? "" : diagnosisNotes.trim();
        this.diagnosisStatus = DiagnosisStatus.ACTIVE;
    }

    // Used to associate a specific tooth with a dental diagnosis
    public void addAffectedTooth(Tooth tooth){
        if (tooth == null){
            throw new IllegalArgumentException("Tooth is required.");
        }

        for (Tooth existingTooth : affectedTeeth){
            if (existingTooth.getToothNumber() == tooth.getToothNumber()){
                throw new IllegalArgumentException("This tooth is already listed for this diagnosis");
            }
        }

        affectedTeeth.add(tooth);
    }

    // Used to associate a treatment procedure with a dental diagnosis
    public void addTreatment(Treatment treatment) {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment is required.");
        }

        for (Treatment existingTreatment : resolvingTreatments){
            if (existingTreatment.getTreatmentID() == treatment.getTreatmentID()){
                throw new IllegalArgumentException("This treatment is already linked with this diagnosis");
            }
        }

        resolvingTreatments.add(treatment);
    }

    // GETTERS
    public int getDiagnosisID() {
        return dentalDiagnosisID;
    }

    public String getConditionName() {
        return conditionName;
    }

    public LocalDate getDiagnosisDate() {
        return diagnosisDate;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getDiagnosisNotes() {
        return notes;
    }

    public DiagnosisStatus getDiagnosisStatus() {
        return diagnosisStatus;
    }

    public ArrayList <Tooth> getAffectedTeeth(){
        // Make a new list that contains everything in affectedTeeth and return that new list instead of the original
        return new ArrayList<>(affectedTeeth);
    }

    public ArrayList<Treatment> getTreatments() {
        return new ArrayList<>(resolvingTreatments);     // returns a copy, never the original list
    }

    // SETTERS WITH VALIDATION
    public void setConditionName(String conditionName) {
        if (conditionName == null || conditionName.isBlank()) {
            throw new IllegalArgumentException("Condition name is required.");
        }
        this.conditionName = conditionName;
    }

    public void setDiagnosisDate(LocalDate diagnosisDate) {
        if (diagnosisDate == null) {
            throw new IllegalArgumentException("Diagnosis date is required.");
        }
        if (diagnosisDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Diagnosis date cannot be in the future.");
        }
        this.diagnosisDate = diagnosisDate;
    }

    public void setSeverity(Severity severity) {
        if (severity == null) {
            throw new IllegalArgumentException("Severity is required.");
        }
        this.severity = severity;
    }

    public void setDiagnosisStatus(DiagnosisStatus diagnosisStatus) {
        if (diagnosisStatus == null) {
            throw new IllegalArgumentException("Diagnosis status is required.");
        }
        this.diagnosisStatus = diagnosisStatus;
    }

    public void setDiagnosisNotes(String diagnosisNotes) {
        this.notes = diagnosisNotes == null ? "" : diagnosisNotes.trim();
    }
}
