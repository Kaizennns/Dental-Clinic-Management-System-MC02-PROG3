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
    private ArrayList <Tooth> affectedTeeth = new ArrayList<>();
    private ArrayList<Treatment> resolvingTreatments = new ArrayList<>();

    // Constructor 1: without notes
    public DentalDiagnosis(int dentalDiagnosisID, String conditionName,
                           LocalDate diagnosisDate, Severity severity) {

        if (conditionName == null || conditionName.isBlank()) {
            throw new IllegalArgumentException("Condition name is required.");
        }
        if (diagnosisDate == null) {
            throw new IllegalArgumentException("Diagnosis date is required.");
        }

        this.dentalDiagnosisID = dentalDiagnosisID;
        this.conditionName = conditionName;
        this.diagnosisDate = diagnosisDate;
        this.severity = severity;
        this.notes = "";
        this.diagnosisStatus = DiagnosisStatus.ACTIVE;
    }

    // Constructor 2: with notes
    public DentalDiagnosis(int dentalDiagnosisID, String conditionName,
                           LocalDate diagnosisDate, Severity severity, String diagnosisNotes) {

        if (conditionName == null || conditionName.isBlank()) {
            throw new IllegalArgumentException("Condition name is required.");
        }
        if (diagnosisDate == null) {
            throw new IllegalArgumentException("Diagnosis date is required.");
        }

        this.dentalDiagnosisID = dentalDiagnosisID;
        this.conditionName = conditionName;
        this.diagnosisDate = diagnosisDate;
        this.severity = severity;
        this.notes = diagnosisNotes;
        this.diagnosisStatus = DiagnosisStatus.ACTIVE;
    }

    public void addAffectedTooth(Tooth tooth){
        if (tooth == null){
            throw new IllegalArgumentException("Tooth is required.");
        }

        if (affectedTeeth.contains(tooth)){
            throw new IllegalArgumentException("This tooth is already listed for this diagnosis.");
        }

        affectedTeeth.add(tooth);
    }

    public void addTreatment(Treatment treatment) {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment is required.");
        }
        if (resolvingTreatments.contains(treatment)) {
            throw new IllegalArgumentException("This treatment is already linked to this diagnosis.");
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
        this.notes = diagnosisNotes;
    }
}
