package dentalclinic.model.history;

import java.util.ArrayList;
import java.time.LocalDate;

public class MedicalHistory {

    private ArrayList<MedicalCondition> conditions = new ArrayList<>();
    private ArrayList<Allergy> allergies = new ArrayList<>();
    private ArrayList<Medication> medications = new ArrayList<>();
    private ArrayList<PatientPastSurgery> surgeries = new ArrayList<>();

    private final int medicalHistoryID;
    private LocalDate recordDate;
    private String familyMedicalHistory;
    private String smokingStatus;
    private String alcoholUse;
    private String pregnancyStatus;
    private String additionalNotes;

    public MedicalHistory() {
        this.medicalHistoryID = 0;
        this.recordDate = LocalDate.now();
        this.familyMedicalHistory = "";
        this.smokingStatus = "";
        this.alcoholUse = "";
        this.pregnancyStatus = "";
        this.additionalNotes = "";
    }

    // CONSTRUCTOR (with notes)
    public MedicalHistory(int medicalHistoryID, LocalDate recordDate,
            String familyMedicalHistory, String smokingStatus,
            String alcoholUse, String pregnancyStatus, String additionalNotes) {
        this.medicalHistoryID = medicalHistoryID;
        this.recordDate = recordDate;
        this.familyMedicalHistory = familyMedicalHistory;
        this.smokingStatus = smokingStatus;
        this.alcoholUse = alcoholUse;
        this.pregnancyStatus = pregnancyStatus;
        this.additionalNotes = additionalNotes;

        this.conditions = new ArrayList<>();
        this.allergies = new ArrayList<>();
        this.medications = new ArrayList<>();
        this.surgeries = new ArrayList<>();
    }

    public MedicalHistory(int medicalHistoryID, String familyMedicalHistory,
            String smokingStatus, String alcoholUse, String pregnancyStatus) {
        this(medicalHistoryID, LocalDate.now(), familyMedicalHistory,
                smokingStatus, alcoholUse, pregnancyStatus, "");
    }


    // --- Adding and Removing ---
    public void addCondition(MedicalCondition condition) {

        if (condition == null) {
            throw new IllegalArgumentException("Condition is required.");
        }
        conditions.add(condition);
    }

    public void removeCondition(MedicalCondition condition) {
        conditions.remove(condition);
    }

    public void addAllergy(Allergy allergy) {
        if (allergy == null) {
            throw new IllegalArgumentException("Allergy is required.");
        }
        allergies.add(allergy);
    }

    public void removeAllergy(Allergy allergy) {
        allergies.remove(allergy);
    }

    public void addMedication(Medication medication) {
        if (medication == null) {
            throw new IllegalArgumentException("Medication is required.");
        }
        medications.add(medication);
    }

    public void removeMedication(Medication medication) {
        medications.remove(medication);
    }

    public void addSurgery(PatientPastSurgery surgery) {
        if (surgery == null) {
            throw new IllegalArgumentException("Surgery is required.");
        }
        surgeries.add(surgery);
    }

    public void removeSurgery(PatientPastSurgery surgery) {
        surgeries.remove(surgery);
    }

    // --- GETTERS ---
    public int getMedicalHistoryID() {
        return medicalHistoryID;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public String getFamilyMedicalHistory() {
        return familyMedicalHistory;
    }

    public String getPregnancyStatus() {
        return pregnancyStatus;
    }

    public String getSmokingStatus() {
        return smokingStatus;
    }

    public String getAlcoholUse() {
        return alcoholUse;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public ArrayList<MedicalCondition> getConditions() {
        return new ArrayList<>(conditions);
    }

    public ArrayList<Allergy> getAllergies() {
        return new ArrayList<>(allergies);
    }

    public ArrayList<Medication> getMedications() {
        return new ArrayList<>(medications);
    }

    public ArrayList<PatientPastSurgery> getSurgeries() {
        return new ArrayList<>(surgeries);
    }
    public int getMedicalHistoryID() {
        return medicalHistoryID;
    }

    // --- SETTERS ---

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public void setFamilyMedicalHistory(String familyMedicalHistory) {
        this.familyMedicalHistory = familyMedicalHistory;
    }

    public void setPregnancyStatus(String pregnancyStatus) {
        this.pregnancyStatus = pregnancyStatus;
    }

    public void setSmokingStatus(String smokingStatus) {
        this.smokingStatus = smokingStatus;
    }

    public void setAlcoholUse(String alcoholUse) {
        this.alcoholUse = alcoholUse;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }

}
