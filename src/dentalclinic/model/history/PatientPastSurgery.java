package dentalclinic.model.history;

import java.time.LocalDate;

public class PatientPastSurgery {

    private final int surgeryID;
    private String surgeryName;
    private LocalDate surgeryDate;
    private String hospitalName;
    private String notes;

    public PatientPastSurgery(int surgeryID, String surgeryName, LocalDate surgeryDate, String hospitalName, String notes) {

     if (surgeryID <= 0) {
        throw new IllegalArgumentException("Surgery ID must be positive.");
    }
    this.surgeryID = surgeryID;
    setSurgeryName(surgeryName);
    setSurgeryDate(surgeryDate);
     setHospitalName(hospitalName);
    this.notes = notes;
}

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

public void setSurgeryName(String surgeryName) {
    if (surgeryName == null || surgeryName.isBlank()) {
        throw new IllegalArgumentException("Surgery name cannot be empty.");
    }

    this.surgeryName = surgeryName;
}

public void setSurgeryDate(LocalDate surgeryDate) {
    if (surgeryDate == null) {
        throw new IllegalArgumentException("Surgery date cannot be null.");
    }

    if (surgeryDate.isAfter(LocalDate.now())) {
        throw new IllegalArgumentException("Surgery date cannot be in the future.");
    }

    this.surgeryDate = surgeryDate;
}

public void setHospitalName(String hospitalName) {
    if (hospitalName == null || hospitalName.isBlank()) {
        throw new IllegalArgumentException("Hospital name cannot be empty.");
    }

    this.hospitalName = hospitalName;
}

public void setNotes(String notes) {
    this.notes = notes;
}

}