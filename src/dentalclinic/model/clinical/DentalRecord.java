package dentalclinic.model.clinical;

import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.TreatmentStatus;
import dentalclinic.model.enums.VisitType;
import dentalclinic.model.interfaces.Billable;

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

    // A Dental Record can have multiple diagnoses and treatments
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

        // Loops through ArrayList of Dental Diagnosis and checks if the parameter dental diagnosis
        // already exists in the ArrayList to avoid duplicates
        for (DentalDiagnosis existingDiagnosis : dentalDiagnoses){
            if (existingDiagnosis.getDiagnosisID() == diagnosis.getDiagnosisID()){
                throw new IllegalArgumentException("This diagnosis is already in the record");
            }
        }

        dentalDiagnoses.add(diagnosis);
    }

    public void addTreatment(Treatment treatment) {
        if (treatment == null) {
            throw new IllegalArgumentException("Treatment is required");
        }

        // Loops through ArrayList of Treatment objects and checks if the parameter treatment
        // already exists in the ArrayList to avoid duplicates
        for (Treatment existingTreatment : treatments){
            if (existingTreatment.getTreatmentID() == treatment.getTreatmentID()){
                throw new IllegalArgumentException("This treatment is already in the record");
            }
        }

        treatments.add(treatment);
    }

    // Replaces the treatments with the ones that were just read from the database
    public void setTreatments(ArrayList<Treatment> loaded) {
        if (loaded == null) {
            throw new IllegalArgumentException("Treatments cannot be null.");
        }
        treatments.clear();
        treatments.addAll(loaded);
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

    // Builds one line per treatment (cancelled ones are skipped) for the invoice breakdown
    public String getBillBreakdown() {
        String breakdown = "";
        for (Treatment treatment : treatments) {
            if (treatment.getTreatmentStatus() == TreatmentStatus.CANCELLED) {
                continue;
            }
            Billable item = treatment;
            breakdown += String.format("%s (%s): ₱%,.2f%n",
                    item.getBillLabel(), treatment.getTypeName(), item.getCost());
        }
        return breakdown;
    }

    // This is the amount the invoice starts from. A record with nothing to bill cannot be invoiced
    public double computeInvoiceSubtotal() {
        // If the dental records has no treatment records, throw error
        if (!hasBillableTreatments()) {
            throw new IllegalArgumentException("This dental record has no treatments to bill.");
        }
        return computeTotalCost();
    }

    // Determines whether the dental record has treatments that can potentially be included in an invoice
    public boolean hasBillableTreatments() {
        for (Treatment treatment : treatments) {
            if (treatment.getTreatmentStatus() != TreatmentStatus.CANCELLED) {
                return true;
            }
        }
        return false;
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
        if (recordDate != null && recordDate.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("Record date cannot be in the future");
        }

        this.recordDate = recordDate;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure == null ? "" : bloodPressure.trim();
    }

    public void setVisitType(VisitType visitType) {

        if (visitType == null) {
            throw new IllegalArgumentException("Visit type is required.");
        }

        this.visitType = visitType;
    }

    public void setClinicalNotes(String clinicalNotes) {
        this.clinicalNotes = clinicalNotes == null ? "" : clinicalNotes.trim();
    }

    public void setDentist(Dentist dentist) {

        if (dentist == null) {
            throw new IllegalArgumentException("Dentist is required.");
        }

        this.dentist = dentist;
    }
}