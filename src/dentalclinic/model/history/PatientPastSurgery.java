
package dentalclinic.model.history;

import java.time.LocalDate;

public class PatientPastSurgery {

    private final int surgeryID;
    private String surgeryName;
    private LocalDate surgeryDate;
    private String hospitalName;
    private String notes;

    public PatientPastSurgery(int surgeryID, String surgeryName, LocalDate surgeryDate,
                              String hospitalName, String notes) {

        validateSurgery(surgeryID, surgeryName, surgeryDate);

        this.surgeryID = surgeryID;
        this.surgeryName = surgeryName;
        this.surgeryDate = surgeryDate;
        this.hospitalName = hospitalName;
        this.notes = notes;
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

    public void setSurgeryName(String surgeryName) {
        validateSurgery(surgeryID, surgeryName, surgeryDate);
        this.surgeryName = surgeryName;
    }

    public void setSurgeryDate(LocalDate surgeryDate) {
        validateSurgery(surgeryID, surgeryName, surgeryDate);
        this.surgeryDate = surgeryDate;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // --- VALIDATION ---

    private void validateSurgery(int surgeryID, String surgeryName, LocalDate surgeryDate) {

        if (surgeryID <= 0) {
            throw new IllegalArgumentException("Surgery ID must be positive.");
        }

        if (surgeryName == null || surgeryName.isBlank()) {
            throw new IllegalArgumentException("Surgery name cannot be empty.");
        }

        if (surgeryDate != null && surgeryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Surgery date cannot be in the future.");
        }
    }
}
