package dentalclinic.model.history;

import java.time.LocalDate;

public class Medication {

    private final int medicationID;
    private String medicationName;
    private String dosage;
    private String frequency;
    private LocalDate startDate;
    private String notes;


    public Medication(int medicationID, String medicationName, String dosage, String frequency, LocalDate startDate, String notes) {

    if (medicationID <= 0) {
    throw new IllegalArgumentException("Medication ID must be positive.");
}

this.medicationID = medicationID;
    setMedicationName(medicationName);
    setDosage(dosage);
    setFrequency(frequency);
    setStartDate(startDate);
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
    if (medicationName == null || medicationName.isBlank()) {
        throw new IllegalArgumentException("Medication name cannot be empty.");
    }
    this.medicationName = medicationName;
}

public void setDosage(String dosage) {
    if (dosage == null || dosage.isBlank()) {
        throw new IllegalArgumentException("Dosage cannot be empty.");
    }

    this.dosage = dosage;
}

public void setFrequency(String frequency) {
    if (frequency == null || frequency.isBlank()) {
        throw new IllegalArgumentException("Frequency cannot be empty.");
    }

    this.frequency = frequency;
}

public void setStartDate(LocalDate startDate) {
    if (startDate == null) {
        throw new IllegalArgumentException("Start date cannot be null.");
    }

    if (startDate.isAfter(LocalDate.now())) {
        throw new IllegalArgumentException("Start date cannot be in the future.");
    }

    this.startDate = startDate;
}

public void setNotes(String notes) {
    this.notes = notes;
}

}