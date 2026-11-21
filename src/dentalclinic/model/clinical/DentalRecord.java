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
    private ArrayList <DentalDiagnosis> dentalDiagnoses;
    private ArrayList <Treatment> treatments;

    // Constructor
    public DentalRecord(int dentalRecordID, Patient patient, Dentist dentist, String bloodPressure,
                        VisitType visitType, String clinicalNotes){

            this.dentalRecordID = dentalRecordID;
            this.patient = patient;
            this.dentist = dentist;
            this.bloodPressure = bloodPressure;
            this.visitType = visitType;
            this.clinicalNotes = clinicalNotes;
    }

    // ADDING DIAGNOSES AND TREATMENTS
    public void addDiagnosis(DentalDiagnosis diagnosis){
        if (diagnosis == null){
            throw new IllegalArgumentException("Diagnosis is required");
        }

        if (dentalDiagnoses.contains(diagnosis)){
            throw new IllegalArgumentException("This diagnosis is already in the record");
        }
    }

    public void addTreatment(Treatment treatment){
        if (treatment == null){
            throw new IllegalArgumentException("Treatment is required");
        }

        if (treatments.contains(treatment)){
            throw new IllegalArgumentException("This treatment is already in the record");
        }
    }

    // Total of every treatment that was not cancelled. Invoice can use this as its subtotal.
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
        return new ArrayList<>(treatments);     // a copy, never the original list
    }




}
