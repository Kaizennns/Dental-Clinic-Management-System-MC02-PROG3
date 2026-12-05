
package dentalclinic.model.history;

import java.util.ArrayList;
import java.util.List;

public class MedicalHistory {

    private final ArrayList<MedicalCondition> conditions;
    private final ArrayList<Allergy> allergies;
    private final ArrayList<Medication> medications;
    private final ArrayList<PatientPastSurgery> surgeries;

    private final int medicalHistoryID;
    private String familyMedicalHistory;
    private boolean isSmoking;
    private boolean isDrinkingAlcohol;
    private boolean isNursing;
    private boolean isTakingBirthControl;
    private boolean isPregnant;
    private String additionalNotes;

    // Constructor with additional notes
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

        // Initializes empty lists for the patient's medical history records
        this.conditions = new ArrayList<>();
        this.allergies = new ArrayList<>();
        this.medications = new ArrayList<>();
        this.surgeries = new ArrayList<>();
    }

    // Constructor without additional notes
    public MedicalHistory(int medicalHistoryID, String familyMedicalHistory, boolean isSmoking,
                          boolean isDrinkingAlcohol, boolean isPregnant, boolean isNursing,
                          boolean isTakingBirthControl) {
        this(medicalHistoryID, familyMedicalHistory, isSmoking, isDrinkingAlcohol,
                isPregnant, isNursing, isTakingBirthControl, "");
    }

    // --- Adding, Removing & Hydrating ---

    // Adds a medical condition to the patient's medical history
    public void addCondition(MedicalCondition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Condition is required.");
        }
        conditions.add(condition);
    }

    // Removes a medical condition from the patient's medical history
    public void removeCondition(MedicalCondition condition) {
        conditions.remove(condition);
    }

    // Replaces the current medical conditions with the loaded list
    public void setConditions(List<MedicalCondition> loaded) {
        conditions.clear();
        if (loaded != null) {
            conditions.addAll(loaded);
        }
    }

    // Adds an allergy to the patient's medical history
    public void addAllergy(Allergy allergy) {
        if (allergy == null) {
            throw new IllegalArgumentException("Allergy is required.");
        }
        allergies.add(allergy);
    }

    // Removes an allergy from the patient's medical history
    public void removeAllergy(Allergy allergy) {
        allergies.remove(allergy);
    }

    // Replaces the current allergies with the loaded list
    public void setAllergies(List<Allergy> loaded) {
        allergies.clear();
        if (loaded != null) {
            allergies.addAll(loaded);
        }
    }

    // Adds a medication to the patient's medical history
    public void addMedication(Medication medication) {
        if (medication == null) {
            throw new IllegalArgumentException("Medication is required.");
        }
        medications.add(medication);
    }

    // Removes a medication from the patient's medical history
    public void removeMedication(Medication medication) {
        medications.remove(medication);
    }

    // Replaces the current medications with the loaded list
    public void setMedications(List<Medication> loaded) {
        medications.clear();
        if (loaded != null) {
            medications.addAll(loaded);
        }
    }

    // Adds a past surgery to the patient's medical history
    public void addSurgery(PatientPastSurgery surgery) {
        if (surgery == null) {
            throw new IllegalArgumentException("Surgery is required.");
        }
        surgeries.add(surgery);
    }

    // Removes a past surgery from the patient's medical history
    public void removeSurgery(PatientPastSurgery surgery) {
        surgeries.remove(surgery);
    }

    // Replaces the current surgeries with the loaded list
    public void setSurgeries(List<PatientPastSurgery> loaded) {
        surgeries.clear();
        if (loaded != null) {
            surgeries.addAll(loaded);
        }
    }

    // --- GETTERS ---

    public String getFamilyMedicalHistory() {
        return familyMedicalHistory;
    }

    public boolean getIsPregnant() {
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

    // Returns a copy of the patient's medical conditions
    public ArrayList<MedicalCondition> getConditions() {
        return new ArrayList<>(conditions);
    }

    // Returns a copy of the patient's allergies
    public ArrayList<Allergy> getAllergies() {
        return new ArrayList<>(allergies);
    }

    // Returns a copy of the patient's medications
    public ArrayList<Medication> getMedications() {
        return new ArrayList<>(medications);
    }

    // Returns a copy of the patient's past surgeries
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
