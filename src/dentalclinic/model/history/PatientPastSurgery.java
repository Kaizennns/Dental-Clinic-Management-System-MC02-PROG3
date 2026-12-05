
package dentalclinic.model.history;

import java.time.LocalDate;

public class PatientPastSurgery {

    private final int surgeryID;
    private String surgeryName;
    private LocalDate surgeryDate;
    private String hospitalName;
    private String notes;

    // Constructor that initializes a patient's past surgery record
    public PatientPastSurgery(int surgeryID, String surgeryName, LocalDate surgeryDate,
                              String hospitalName, String notes) {
        validateSurgery(surgeryID, surgeryName, surgeryDate);

        this.surgeryID = surgeryID;
        this.surgeryName = surgeryName.trim();
        this.surgeryDate = surgeryDate;
        this.hospitalName = hospitalName == null ? "" : hospitalName.trim();
        this.notes = notes == null ? "" : notes.trim();
    }

    // --- GETTERS ---

    public int getSurgeryID() {
        return surgeryID;
    }

    public String getSurgeryName() {
        return surgeryName;
    }

    public LocalDate getSurgeryDate() {
        return surgeryDate;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getNotes() {
        return notes;
    }

    // --- SETTERS ---

    // Updates the surgery name after validating the new value
    public void setSurgeryName(String surgeryName) {
        validateSurgery(surgeryID, surgeryName, surgeryDate);
        this.surgeryName = surgeryName.trim();
    }

    // Updates the surgery date after validating the new value
    public void setSurgeryDate(LocalDate surgeryDate) {
        validateSurgery(surgeryID, surgeryName, surgeryDate);
        this.surgeryDate = surgeryDate;
    }

    // Updates the name of the hospital where the surgery was performed
    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    // Updates additional notes about the surgery
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // --- VALIDATION ---

    // Checks whether the surgery ID, name, and date are valid
    private void validateSurgery(int surgeryID, String surgeryName, LocalDate surgeryDate) {
        if (surgeryID < 0) {
            throw new IllegalArgumentException("Surgery ID cannot be negative.");
        }

        if (surgeryName == null || surgeryName.isBlank()) {
            throw new IllegalArgumentException("Surgery name cannot be empty.");
        }

        if (surgeryDate != null && surgeryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Surgery date cannot be in the future.");
        }
    }
}
