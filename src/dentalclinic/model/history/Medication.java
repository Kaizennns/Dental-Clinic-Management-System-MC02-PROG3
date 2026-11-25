package dentalclinic.model.history;

import java.time.LocalDate;

public class Medication {

    private final int medicationID;
    private String medicationName;
    private String dosage;
    private String frequency;
    private LocalDate startDate;
    private String notes;

    public Medication(int medicationID, String medicationName, String dosage, String frequency, LocalDate startDate,
            String notes) {
        validateMedication(medicationID, medicationName, dosage, frequency, startDate);

        this.medicationID = medicationID;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.startDate = startDate;
        this.notes = notes;
    }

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

    public void setMedicationName(String medicationName) {
        validateMedication(medicationID, medicationName, dosage, frequency, startDate);
        this.medicationName = medicationName;
    }

    public void setDosage(String dosage) {
        validateMedication(medicationID, medicationName, dosage, frequency, startDate);
        this.dosage = dosage;
    }

    public void setFrequency(String frequency) {
        validateMedication(medicationID, medicationName, dosage, frequency, startDate);
        this.frequency = frequency;
    }

    public void setStartDate(LocalDate startDate) {
        validateMedication(medicationID, medicationName, dosage, frequency, startDate);
        this.startDate = startDate;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    private void validateMedication(
            int medicationID,
            String medicationName,
            String dosage,
            String frequency,
            LocalDate startDate) {
        if (medicationID <= 0) {
            throw new IllegalArgumentException("Medication ID must be positive.");
        }
        if (medicationName == null || medicationName.isBlank()) {
            throw new IllegalArgumentException("Medication name cannot be empty.");
        }
        if (dosage == null || dosage.isBlank()) {
            throw new IllegalArgumentException("Dosage cannot be empty.");
        }
        if (frequency == null || frequency.isBlank()) {
            throw new IllegalArgumentException("Frequency cannot be empty.");
        }

        if (startDate == null) {
            throw new IllegalArgumentException("Start date cannot be null.");
        }

        if (startDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the future.");
        }
    }
}