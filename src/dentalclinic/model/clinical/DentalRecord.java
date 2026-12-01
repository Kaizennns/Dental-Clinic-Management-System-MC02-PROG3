package dentalclinic.model.clinical;

import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.TreatmentStatus;
import dentalclinic.model.enums.VisitType;

import java.time.LocalDate;
import java.util.ArrayList;

public class DentalRecord {

    private final int dentalRecordID;
    private LocalDate recordDate;
    private String bloodPressure;
    private VisitType visitType;
    private String clinicalNotes;
    private Patient patient;
    private Dentist dentist;
    private ArrayList<DentalDiagnosis> dentalDiagnoses;
    private ArrayList<Treatment> treatments;

    // Constructor
    public DentalRecord(int dentalRecordID, Patient patient, Dentist dentist, String bloodPressure,
                        VisitType visitType, String clinicalNotes) {

        if (patient == null) {
            throw new IllegalArgumentException("Patient is required.");
        }
        if (dentist == null) {
            throw new IllegalArgumentException("Dentist is required.");
        }
        if (visitType == null) {
            throw new IllegalArgumentException("Visit type is required.");
        }

        this.dentalRecordID = dentalRecordID;
        this.patient = patient;
        this.dentist = dentist;
        this.bloodPressure = bloodPressure;
        this.visitType = visitType;
        this.clinicalNotes = clinicalNotes;

        this.recordDate = LocalDate.now();
        this.dentalDiagnoses = new ArrayList<>();
        this.treatments = new ArrayList<>();
    }

    // ADDING DIAGNOSES AND TREATMENTS
    public void addDiagnosis(DentalDiagnosis diagnosis) {
        if (diagnosis == null) {
            throw new IllegalArgumentException("Diagnosis is required");
        }

        if (dentalDiagnoses.contains(diagnosis)) {
            throw new IllegalArgumentException("This diagnosis is already in the record");
        }

        dentalDiagnoses.add(diagnosis);
    }

    public void addTreatment(Treatment treatment) {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment is required");
        }

        if (treatments.contains(treatment)) {
            throw new IllegalArgumentException("This treatment is already in the record");
        }

        treatments.add(treatment);
    }

    // Calculates the total cost of all treatments that have not been cancelled
    // Invoice can use this as its subtotal
    public double computeTotalCost() {
        double total = 0;
        for (Treatment treatment : treatments) {
            if (treatment.getTreatmentStatus() != TreatmentStatus.CANCELLED) {
                total += treatment.getCost();
            }
        }
        return total;
    }

    // ---- GETTERS ----

    public int getRecordID() {
        return dentalRecordID;
    }

    public Patient getPatient() {
        return patient;
    }

    public Dentist getDentist() {
        return dentist;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public VisitType getVisitType() {
        return visitType;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public ArrayList<DentalDiagnosis> getDiagnoses() {
        return new ArrayList<>(dentalDiagnoses);      // a copy, never the original list
    }

    public ArrayList<Treatment> getTreatments() {
        return new ArrayList<>(treatments);           // a copy, never the original list
    }

    // ---- SETTERS ----

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure;
    }

    public void setVisitType(VisitType visitType) {

        if (visitType == null) {
            throw new IllegalArgumentException("Visit type is required.");
        }

        this.visitType = visitType;
    }

    public void setClinicalNotes(String clinicalNotes) {
        this.clinicalNotes = clinicalNotes;
    }

    public void setDentist(Dentist dentist) {

        if (dentist == null) {
            throw new IllegalArgumentException("Dentist is required.");
        }

        this.dentist = dentist;
    }
}