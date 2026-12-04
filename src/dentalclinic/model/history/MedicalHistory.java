package dentalclinic.model.history;

import java.time.LocalDate;
import java.util.ArrayList;

public class MedicalHistory {

    private ArrayList<MedicalCondition> conditions;
    private ArrayList<Allergy> allergies;
    private ArrayList<Medication> medications;
    private ArrayList<PatientPastSurgery> surgeries;

    private final int medicalHistoryID;
    private String familyMedicalHistory;
    private boolean isSmoking;
    private boolean isDrinkingAlcohol;
    private boolean isNursing;
    private boolean isTakingBirthControl;
    private boolean isPregnant;
    private String additionalNotes;

    // Constructor with notes
    public MedicalHistory(int medicalHistoryID, String familyMedicalHistory, boolean isSmoking,
                          boolean isDrinkingAlcohol, boolean isPregnant, boolean isNursing,
                          boolean isTakingBirthControl, String additionalNotes) {
        this.medicalHistoryID = medicalHistoryID;
        this.familyMedicalHistory = (familyMedicalHistory == null) ? "" : familyMedicalHistory;
        this.isSmoking = isSmoking;
        this.isDrinkingAlcohol = isDrinkingAlcohol;
        this.isPregnant = isPregnant;
        this.isNursing = isNursing;
        this.isTakingBirthControl = isTakingBirthControl;
        this.additionalNotes = (additionalNotes == null) ? "" : additionalNotes;

        this.conditions = new ArrayList<>();
        this.allergies = new ArrayList<>();
        this.medications = new ArrayList<>();
        this.surgeries = new ArrayList<>();
    }

    // Constructor without notes
    public MedicalHistory(int medicalHistoryID, String familyMedicalHistory, boolean isSmoking,
                          boolean isDrinkingAlcohol, boolean isPregnant, boolean isNursing,
                          boolean isTakingBirthControl) {
        this.medicalHistoryID = medicalHistoryID;
        this.familyMedicalHistory = familyMedicalHistory;
        this.isSmoking = isSmoking;
        this.isDrinkingAlcohol = isDrinkingAlcohol;
        this.isPregnant = isPregnant;
        this.isNursing = isNursing;
        this.isTakingBirthControl = isTakingBirthControl;
        this.additionalNotes = "";

        this.conditions = new ArrayList<>();
        this.allergies = new ArrayList<>();
        this.medications = new ArrayList<>();
        this.surgeries = new ArrayList<>();
    }


    // --- Adding and Removing ---
    public void addCondition(MedicalCondition condition){

        if (condition == null){
            throw new IllegalArgumentException("Condition is required.");
        }
        conditions.add(condition);
    }

    public void removeCondition(MedicalCondition condition){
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
    public String getFamilyMedicalHistory() {
        return familyMedicalHistory;
    }

    public boolean getIsPregnant(){
        return isPregnant;
    }

    public boolean getSmokingStatus() {
        return isSmoking;
    }

    public boolean getAlcoholUse() {
        return isDrinkingAlcohol;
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

    public boolean getIsNursing() {
        return isNursing;
    }

    public boolean getIsTakingBirthControl() {
        return isTakingBirthControl;
    }

    // --- SETTERS ---

    public void setFamilyMedicalHistory(String familyMedicalHistory) {
        this.familyMedicalHistory = familyMedicalHistory;
    }

    public void setSmokingStatus(boolean isSmoking) {
        this.isSmoking = isSmoking;
    }

    public void setAlcoholUse(boolean isDrinkingAlcohol) {
        this.isDrinkingAlcohol = isDrinkingAlcohol;
    }

    public void setPregnant(boolean isPregnant) {
        this.isPregnant = isPregnant;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }

    public void setNursing(boolean isNursing) {
        this.isNursing = isNursing;
    }

    public void setTakingBirthControl(boolean isTakingBirthControl) {
        this.isTakingBirthControl = isTakingBirthControl;
    }
}
