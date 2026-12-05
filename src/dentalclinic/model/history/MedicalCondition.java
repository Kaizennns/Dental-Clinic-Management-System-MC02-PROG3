
package dentalclinic.model.history;

import dentalclinic.model.enums.Severity;

import java.time.LocalDate;

public class MedicalCondition {

    private final int medicalConditionID;
    private String conditionName;
    private LocalDate diagnosisDate;
    private Severity severity;
    private String notes;

    // Constructor with notes
    public MedicalCondition(int medicalConditionID, String conditionName, LocalDate diagnosisDate,
                            Severity severity, String notes) {
        this.medicalConditionID = medicalConditionID;
        setConditionName(conditionName);
        setDiagnosisDate(diagnosisDate);
        setSeverity(severity);
        setNotes(notes);
    }

    // Constructor without notes
    public MedicalCondition(int medicalConditionID, String conditionName, LocalDate diagnosisDate,
                            Severity severity) {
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

    // --- SETTERS ---

    // Updates the condition name after checking that it is valid.
    public void setConditionName(String conditionName) {
        if (conditionName == null || conditionName.isBlank()) {
            throw new IllegalArgumentException("Condition name cannot be empty.");
        }

        if (conditionName.trim().length() > 100) {
            throw new IllegalArgumentException("Condition name cannot exceed 100 characters");
        }

        this.conditionName = conditionName.trim();
    }

    // Updates the diagnosis date after checking that it is not in the future.
    public void setDiagnosisDate(LocalDate diagnosisDate) {
        if (diagnosisDate != null && diagnosisDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Diagnosis date cannot be in the future.");
        }

        this.diagnosisDate = diagnosisDate;
    }

    // Updates the severity of the medical condition.
    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    // Updates the condition notes after checking their length.
    public void setNotes(String notes) {
        if (notes != null && notes.length() > 500) {
            throw new IllegalArgumentException("Notes cannot exceed 500 characters.");
        }

        this.notes = notes == null ? "" : notes.trim();
    }
}
