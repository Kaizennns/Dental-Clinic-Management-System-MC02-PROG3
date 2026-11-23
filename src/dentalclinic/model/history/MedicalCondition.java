package dentalclinic.model.history;

import dentalclinic.model.enums.Severity;

import java.time.LocalDate;

public class MedicalCondition {

    private final int medicalConditionID;
    private String conditionName;
    private LocalDate diagnosisDate;
    private Severity severity;
    private String notes;

    // CONSTRUCTOR (with notes)
    public MedicalCondition(int medicalConditionID, String conditionName, LocalDate diagnosisDate,
                            Severity severity, String notes){
        this.medicalConditionID = medicalConditionID;
        this.conditionName = conditionName;
        this.diagnosisDate = diagnosisDate;
        this.severity = severity;
        this.notes = notes;
    }

    // CONSTRUCTOR (without notes)
    public MedicalCondition(int medicalConditionID, String conditionName, LocalDate diagnosisDate,
                            Severity severity){
        this(medicalConditionID, conditionName, diagnosisDate, severity, "");
    }

    // --- GETTERS ---

    public int getMedicalConditionID() {
        return medicalConditionID;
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

    public String getNotes() {
        return notes;
    }

    // SET CONDITION NAME
    public void setConditionName(String conditionName) {

        if (conditionName == null || conditionName.isBlank()) {
            throw new IllegalArgumentException(
                    "Condition name cannot be empty."
            );
        }

        this.conditionName = conditionName.trim();
    }


    // SET DIAGNOSIS DATE
    public void setDiagnosisDate(LocalDate diagnosisDate) {

        if (diagnosisDate == null) {
            throw new IllegalArgumentException(
                    "Diagnosis date cannot be null."
            );
        }

        if (diagnosisDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Diagnosis date cannot be in the future."
            );
        }

        this.diagnosisDate = diagnosisDate;
    }


    // SET SEVERITY
    public void setSeverity(Severity severity) {

        if (severity == null) {
            throw new IllegalArgumentException(
                    "Severity cannot be null."
            );
        }

        this.severity = severity;
    }


    // SET NOTES
    public void setNotes(String notes) {

        if (notes != null && notes.length() > 500) {
            throw new IllegalArgumentException(
                    "Notes cannot exceed 500 characters."
            );
        }

        this.notes = notes == null ? "" : notes.trim();
    }
}
