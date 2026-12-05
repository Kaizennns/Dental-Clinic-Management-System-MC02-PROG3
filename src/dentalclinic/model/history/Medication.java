
package dentalclinic.model.history;

import java.time.LocalDate;

public class Medication {

    private final int medicationID;
    private String medicationName;
    private String dosage;
    private String frequency;
    private LocalDate startDate;
    private String notes;

    // Constructor that initializes a medication record
    public Medication(int medicationID, String medicationName, String dosage,
                      String frequency, LocalDate startDate, String notes) {
        validateMedication(medicationID, medicationName, startDate);

        this.medicationID = medicationID;
        this.medicationName = medicationName.trim();
        this.dosage = dosage == null ? "" : dosage.trim();
        this.frequency = frequency == null ? "" : frequency.trim();
        this.startDate = startDate;
        this.notes = notes == null ? "" : notes.trim();
    }

    // --- GETTERS ---

    public int getMedicationID() {
        return medicationID;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public String getNotes() {
        return notes;
    }

    // --- SETTERS ---

    // Updates the medication name after validating the new value
    public void setMedicationName(String medicationName) {
        validateMedication(medicationID, medicationName, startDate);
        this.medicationName = medicationName.trim();
    }

    // Updates the medication dosage
    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    // Updates how frequently the medication is taken
    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    // Updates the medication start date after validating the new value
    public void setStartDate(LocalDate startDate) {
        validateMedication(medicationID, medicationName, startDate);
        this.startDate = startDate;
    }

    // Updates additional notes about the medication
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // --- VALIDATION ---

    // Checks whether the medication ID, name, and start date are valid
    private void validateMedication(int medicationID, String medicationName,
                                    LocalDate startDate) {
        if (medicationID < 0) {
            throw new IllegalArgumentException("Medication ID cannot be negative.");
        }

        if (medicationName == null || medicationName.isBlank()) {
            throw new IllegalArgumentException("Medication name cannot be empty.");
        }

        if (startDate != null && startDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the future.");
        }
    }
}
