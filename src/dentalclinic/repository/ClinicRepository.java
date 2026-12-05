package dentalclinic.repository;

import dentalclinic.database.*;
import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.actors.Person;
import dentalclinic.model.clinical.*;
import dentalclinic.model.enums.*;
import dentalclinic.model.history.*;
import dentalclinic.model.transactions.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ClinicRepository {

    private final ArrayList<Person> people = new ArrayList<>();
    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Dentist> dentists = new ArrayList<>();
    private final ArrayList<ClinicStaff> staff = new ArrayList<>();
    private final ArrayList<Appointment> appointments = new ArrayList<>();
    private final ArrayList<DentalRecord> dentalRecords = new ArrayList<>();
    private final ArrayList<Invoice> invoices = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    private final PatientDAO patientDAO = new PatientDAO();
    private final DentistDAO dentistDAO = new DentistDAO();
    private final ClinicStaffDAO staffDAO = new ClinicStaffDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();
    private final DentalDiagnosisDAO diagnosisDAO = new DentalDiagnosisDAO();
    private final ToothDAO toothDAO = new ToothDAO();
    private final ToothChartDAO toothChartDAO = new ToothChartDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final AllergyDAO allergyDAO = new AllergyDAO();
    private final MedicalConditionDAO conditionDAO = new MedicalConditionDAO();
    private final MedicationDAO medicationDAO = new MedicationDAO();
    private final PatientPastSurgeryDAO surgeryDAO = new PatientPastSurgeryDAO();

    private final List<Runnable> changeListeners = new ArrayList<>();

    public void addChangeListener(Runnable listener) {
        if (listener != null && !changeListeners.contains(listener)) {
            changeListeners.add(listener);
        }
    }

    public void removeChangeListener(Runnable listener) {
        changeListeners.remove(listener);
    }

    public void notifyDataChanged() {
        for (Runnable listener : new ArrayList<>(changeListeners)) {
            listener.run();
        }
    }

    public void loadAllFromDatabase() throws SQLException {
        loadPatients(patientDAO.getAllPatients());
        loadDentists(dentistDAO.getAllDentists());
        loadStaff(staffDAO.getAllStaff());
        loadAppointments(appointmentDAO.getAllAppointments(patients, dentists, staff));
        loadDentalRecords(dentalRecordDAO.getAllDentalRecords());
        reloadBillingFromDatabase();
        notifyDataChanged();
    }

    private void rebuildPeopleList() {
        people.clear();
        people.addAll(patients);
        people.addAll(dentists);
        people.addAll(staff);
    }

    public ArrayList<Person> getAllPeople() {
        return new ArrayList<>(people);
    }

    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    // ================= PATIENTS =================

    public Patient registerPatient(Patient draft) throws SQLException {
        if (draft == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        int generatedID = patientDAO.insertWithHistory(draft);
        if (generatedID <= 0) {
            throw new SQLException("Failed to generate patient ID.");
        }
        loadPatients(patientDAO.getAllPatients());
        notifyDataChanged();
        return findPatient(generatedID);
    }

    public void updatePatient(Patient patient) throws SQLException {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        if (!patientDAO.update(patient)) {
            throw new SQLException("Unable to update patient details.");
        }
        notifyDataChanged();
    }

    public void deletePatient(Patient patient) throws SQLException {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        int links = countLinks(patient);
        if (links > 0) {
            throw new IllegalStateException("This patient cannot be deleted because " + links
                    + " appointment, record or invoice entries still use it.");
        }
        if (!patientDAO.delete(patient.getPersonID())) {
            throw new SQLException("The patient could not be deleted from the database.");
        }
        patients.remove(patient);
        people.remove(patient);
        notifyDataChanged();
    }

    public void loadPatients(List<Patient> loaded) {
        patients.clear();
        if (loaded != null) {
            patients.addAll(loaded);
        }
        rebuildPeopleList();
    }

    public ArrayList<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    public Patient findPatient(int patientID) {
        for (Patient patient : patients) {
            if (patient.getPersonID() == patientID) {
                return patient;
            }
        }
        return null;
    }

    public Patient findPatient(String fullName) {
        if (fullName == null) return null;
        for (Patient patient : patients) {
            if (patient.getFullName().equals(fullName)
                    || (patient.getFirstName() + " " + patient.getLastName()).equals(fullName)) {
                return patient;
            }
        }
        return null;
    }

    public Patient findPatientById(int patientID) {
        return findPatient(patientID);
    }

    public Patient findPatientByName(String fullName) {
        return findPatient(fullName);
    }

    public ArrayList<Patient> searchPatients(String keyword) {
        ArrayList<Patient> results = new ArrayList<>();
        for (Patient patient : patients) {
            if (matches(patient, keyword)) {
                results.add(patient);
            }
        }
        return results;
    }

    public ArrayList<Patient> searchPatients(String keyword, String sexFilter) {
        ArrayList<Patient> results = new ArrayList<>();
        for (Patient patient : patients) {
            boolean matchesSex = (sexFilter == null || sexFilter.isBlank())
                    || (patient.getSex() != null && patient.getSex().equalsIgnoreCase(sexFilter.trim()));
            if (matches(patient, keyword) && matchesSex) {
                results.add(patient);
            }
        }
        return results;
    }

    // ================= MEDICAL HISTORY =================

    public void loadPatientMedicalHistory(Patient patient) throws SQLException {
        if (patient == null || patient.getMedicalHistory() == null) return;
        MedicalHistory history = patient.getMedicalHistory();
        int mhId = history.getMedicalHistoryID();
        if (mhId <= 0) return;

        history.setAllergies(allergyDAO.getAllergiesByMedicalHistoryId(mhId));
        history.setConditions(conditionDAO.getConditionsByMedicalHistoryId(mhId));
        history.setMedications(medicationDAO.getMedicationsByMedicalHistoryId(mhId));
        history.setSurgeries(surgeryDAO.getSurgeriesByMedicalHistoryId(mhId));
    }

    public void addAllergy(Patient patient, Allergy draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        int id = allergyDAO.insert(history.getMedicalHistoryID(), draft);
        if (id <= 0) throw new SQLException("Failed to save allergy.");

        Allergy saved = new Allergy(id, draft.getAllergen(), draft.getSeverity(), draft.getReaction(), draft.getNotes());
        history.addAllergy(saved);
        notifyDataChanged();
    }

    public void deleteAllergy(Patient patient, Allergy allergy) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        if (allergyDAO.delete(allergy.getAllergyID())) {
            history.removeAllergy(allergy);
            notifyDataChanged();
        }
    }

    public void addMedicalCondition(Patient patient, MedicalCondition draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        int id = conditionDAO.insert(history.getMedicalHistoryID(), draft);
        if (id <= 0) throw new SQLException("Failed to save medical condition.");

        MedicalCondition saved = new MedicalCondition(
                id, draft.getConditionName(), draft.getDiagnosisDate(),
                draft.getSeverity(), draft.getNotes()
        );
        history.addCondition(saved);
        notifyDataChanged();
    }

    public void deleteMedicalCondition(Patient patient, MedicalCondition condition) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        if (conditionDAO.delete(condition.getMedicalConditionID())) {
            history.removeCondition(condition);
            notifyDataChanged();
        }
    }

    public void addMedication(Patient patient, Medication draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        int id = medicationDAO.insert(history.getMedicalHistoryID(), draft);
        if (id <= 0) throw new SQLException("Failed to save medication.");

        Medication saved = new Medication(
                id, draft.getMedicationName(), draft.getDosage(),
                draft.getFrequency(), draft.getStartDate(), draft.getNotes()
        );
        history.addMedication(saved);
        notifyDataChanged();
    }

    public void deleteMedication(Patient patient, Medication medication) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        if (medicationDAO.delete(medication.getMedicationID())) {
            history.removeMedication(medication);
            notifyDataChanged();
        }
    }

    public void addSurgery(Patient patient, PatientPastSurgery draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        int id = surgeryDAO.insert(history.getMedicalHistoryID(), draft);
        if (id <= 0) throw new SQLException("Failed to save surgery.");

        PatientPastSurgery saved = new PatientPastSurgery(
                id, draft.getSurgeryName(), draft.getSurgeryDate(),
                draft.getHospitalName(), draft.getNotes()
        );
        history.addSurgery(saved);
        notifyDataChanged();
    }

    public void deleteSurgery(Patient patient, PatientPastSurgery surgery) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);
        if (surgeryDAO.delete(surgery.getSurgeryID())) {
            history.removeSurgery(surgery);
            notifyDataChanged();
        }
    }

    private MedicalHistory requireMedicalHistory(Patient patient) {
        if (patient == null || patient.getMedicalHistory() == null
                || patient.getMedicalHistory().getMedicalHistoryID() <= 0) {
            throw new IllegalStateException("This patient has no medical history record yet.");
        }
        return patient.getMedicalHistory();
    }

    // ================= DENTISTS =================

    public Dentist registerDentist(Dentist draft) throws SQLException {
        if (draft == null) throw new IllegalArgumentException("Dentist cannot be null.");
        int generatedID = dentistDAO.insert(draft);
        if (generatedID <= 0) throw new SQLException("Unable to save the dentist.");

        Dentist saved = new Dentist(
                generatedID, draft.getFirstName(), draft.getMiddleName(), draft.getLastName(),
                draft.getContactNumber(), draft.getEmail(), draft.getDateOfBirth(),
                draft.getSex(), draft.getLicenseNumber(), draft.getSpecialization()
        );
        dentists.add(saved);
        rebuildPeopleList();
        notifyDataChanged();
        return saved;
    }

    public void updateDentist(Dentist existing, Dentist updatedValues) throws SQLException {
        if (existing == null || updatedValues == null) {
            throw new IllegalArgumentException("Dentist data is required.");
        }
        if (!dentistDAO.update(updatedValues)) {
            throw new SQLException("Unable to update the dentist.");
        }
        existing.updateFrom(updatedValues);
        notifyDataChanged();
    }

    public void deleteDentist(Dentist dentist) throws SQLException {
        if (dentist == null) throw new IllegalArgumentException("Dentist cannot be null.");
        int links = countLinks(dentist);
        if (links > 0) {
            throw new IllegalStateException("This dentist cannot be deleted because " + links
                    + " appointment or record entries still use it.");
        }
        if (!dentistDAO.delete(dentist.getPersonID())) {
            throw new SQLException("The dentist could not be deleted.");
        }
        dentists.remove(dentist);
        people.remove(dentist);
        notifyDataChanged();
    }

    public void loadDentists(List<Dentist> loaded) {
        dentists.clear();
        if (loaded != null) dentists.addAll(loaded);
        rebuildPeopleList();
    }

    public ArrayList<Dentist> getDentists() {
        return new ArrayList<>(dentists);
    }

    public Dentist findDentistById(int dentistID) {
        for (Dentist dentist : dentists) {
            if (dentist.getPersonID() == dentistID) return dentist;
        }
        return null;
    }

    public ArrayList<Dentist> searchDentists(String keyword) {
        ArrayList<Dentist> results = new ArrayList<>();
        for (Dentist dentist : dentists) {
            if (matches(dentist, keyword)) results.add(dentist);
        }
        return results;
    }

    // ================= CLINIC STAFF =================

    public ClinicStaff registerStaff(ClinicStaff draft) throws SQLException {
        if (draft == null) throw new IllegalArgumentException("Staff member cannot be null.");
        int generatedID = staffDAO.insert(draft);
        if (generatedID <= 0) throw new SQLException("Unable to save the staff member.");

        ClinicStaff saved = new ClinicStaff(
                generatedID, draft.getFirstName(), draft.getMiddleName(), draft.getLastName(),
                draft.getContactNumber(), draft.getEmail(), draft.getDateOfBirth(),
                draft.getSex(), draft.getHiredate(), draft.getRole()
        );
        staff.add(saved);
        rebuildPeopleList();
        notifyDataChanged();
        return saved;
    }

    public void updateStaff(ClinicStaff existing, ClinicStaff updatedValues) throws SQLException {
        if (existing == null || updatedValues == null) {
            throw new IllegalArgumentException("Staff data is required.");
        }
        if (!staffDAO.update(updatedValues)) {
            throw new SQLException("Unable to update the staff member.");
        }
        existing.updateFrom(updatedValues);
        notifyDataChanged();
    }

    public void deleteStaff(ClinicStaff member) throws SQLException {
        if (member == null) throw new IllegalArgumentException("Staff member cannot be null.");
        int links = countLinks(member);
        if (links > 0) {
            throw new IllegalStateException("This staff member cannot be deleted because " + links
                    + " appointment entries still use them.");
        }
        if (!staffDAO.delete(member.getPersonID())) {
            throw new SQLException("The staff member could not be deleted.");
        }
        staff.remove(member);
        people.remove(member);
        notifyDataChanged();
    }

    public void loadStaff(List<ClinicStaff> loaded) {
        staff.clear();
        if (loaded != null) staff.addAll(loaded);
        rebuildPeopleList();
    }

    public ArrayList<ClinicStaff> getStaff() {
        return new ArrayList<>(staff);
    }

    public ClinicStaff findStaffById(int staffID) {
        for (ClinicStaff member : staff) {
            if (member.getPersonID() == staffID) return member;
        }
        return null;
    }

    public ArrayList<ClinicStaff> searchStaff(String keyword) {
        ArrayList<ClinicStaff> results = new ArrayList<>();
        for (ClinicStaff member : staff) {
            if (matches(member, keyword)) results.add(member);
        }
        return results;
    }

    // ================= APPOINTMENTS =================

    public Appointment scheduleAppointment(Patient patient, Dentist dentist, ClinicStaff assignedStaff,
                                           LocalDate date, LocalTime startTime, LocalTime endTime,
                                           AppointmentStatus status, String reason, String notes) throws SQLException {
        Appointment draft = new Appointment(
                0, patient, dentist, assignedStaff, date, startTime, endTime, status, reason, notes
        );

        if (status != AppointmentStatus.CANCELLED
                && !dentist.isAvailable(date, startTime, endTime, appointments, null)) {
            throw new IllegalArgumentException("Dr. " + dentist.getLastName()
                    + " already has an appointment that overlaps this time.");
        }

        int generatedID = appointmentDAO.insert(draft);
        if (generatedID <= 0) {
            throw new SQLException("Unable to save the appointment.");
        }

        Appointment saved = new Appointment(
                generatedID, patient, dentist, assignedStaff, date, startTime, endTime, status, reason, notes
        );
        appointments.add(saved);
        notifyDataChanged();
        return saved;
    }

    public void rescheduleAppointment(Appointment existing, Dentist newDentist, ClinicStaff newStaff,
                                      LocalDate newDate, LocalTime newStart, LocalTime newEnd,
                                      String newNotes) throws SQLException {
        if (existing == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }
        if (existing.getAppointmentStatus() != AppointmentStatus.CANCELLED
                && !newDentist.isAvailable(newDate, newStart, newEnd, appointments, existing)) {
            throw new IllegalArgumentException("Dr. " + newDentist.getLastName()
                    + " already has an appointment that overlaps this time.");
        }

        Appointment updated = new Appointment(
                existing.getAppointmentID(),
                existing.getPatient(),
                newDentist,
                newStaff,
                newDate,
                newStart,
                newEnd,
                existing.getAppointmentStatus(),
                existing.getReasonForVisit(),
                newNotes
        );

        appointmentDAO.reschedule(updated);
        loadAppointments(appointmentDAO.getAllAppointments(patients, dentists, staff));
        notifyDataChanged();
    }

    public void deleteAppointment(int appointmentID) throws SQLException {
        Appointment appointment = findAppointmentById(appointmentID);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }
        appointmentDAO.delete(appointmentID);
        appointments.remove(appointment);
        notifyDataChanged();
    }

    public void loadAppointments(List<Appointment> loaded) {
        appointments.clear();
        if (loaded != null) {
            appointments.addAll(loaded);
        }
    }

    public ArrayList<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    public Appointment findAppointmentById(int appointmentID) {
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentID() == appointmentID) return appointment;
        }
        return null;
    }

    // ================= DENTAL RECORDS, TEETH & TREATMENTS =================

    public DentalRecord createDentalRecord(Patient patient, Dentist dentist, String bloodPressure,
                                           VisitType visitType, String clinicalNotes) throws SQLException {
        DentalRecord draft = new DentalRecord(0, patient, dentist, bloodPressure, visitType, clinicalNotes);
        int generatedID = dentalRecordDAO.insert(draft);
        if (generatedID <= 0) {
            throw new SQLException("Unable to save dental record.");
        }
        loadDentalRecords(dentalRecordDAO.getAllDentalRecords());
        notifyDataChanged();
        return findRecordById(generatedID);
    }

    public void deleteDentalRecord(int recordID) throws SQLException {
        DentalRecord record = findRecordById(recordID);
        if (record == null) {
            throw new IllegalArgumentException("Dental record could not be found.");
        }
        if (countLinks(record) > 0) {
            throw new IllegalStateException("This dental record cannot be deleted because it already has an invoice.");
        }
        if (!dentalRecordDAO.delete(recordID)) {
            throw new SQLException("Dental record could not be deleted.");
        }
        dentalRecords.remove(record);
        notifyDataChanged();
    }

    public ArrayList<Tooth> getPatientTeeth(int patientID) throws SQLException {
        return toothDAO.getTeethByPatientId(patientID);
    }

    public String getRecordDiagnosisSummary(int recordID) {
        try {
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);
            if (list.isEmpty()) return "Pending diagnosis";

            DentalDiagnosis latest = list.get(0);
            String text = latest.getConditionName().replace("|", "/")
                    + " (" + latest.getSeverity() + ", " + latest.getDiagnosisStatus() + ")";
            if (list.size() > 1) {
                text += " +" + (list.size() - 1) + " more";
            }
            return text;
        } catch (SQLException e) {
            return "Pending diagnosis";
        }
    }

    public String getRecordPrimaryDiagnosisName(int recordID) {
        try {
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);
            if (list.isEmpty()) return "No diagnosis";
            return list.get(0).getConditionName().replace("|", "/");
        } catch (SQLException e) {
            return "No diagnosis";
        }
    }

    public ArrayList<DentalDiagnosis> getDiagnosesForRecord(int recordID) throws SQLException {
        return diagnosisDAO.getDiagnosesByRecordId(recordID);
    }

    public ArrayList<Integer> getToothNumbersForDiagnosis(int diagnosisID) throws SQLException {
        return toothChartDAO.getToothNumbersForDiagnosis(diagnosisID);
    }

    public String getToothNumbersForTreatment(int treatmentID) throws SQLException {
        return toothChartDAO.getToothNumbersForTreatment(treatmentID);
    }

    public ArrayList<String[]> getToothDiagnosesHistory(int toothID) throws SQLException {
        return toothChartDAO.getDiagnosesForTooth(toothID);
    }

    public ArrayList<String[]> getToothTreatmentsHistory(int toothID) throws SQLException {
        return toothChartDAO.getTreatmentsForTooth(toothID);
    }

    public void logToothFinding(int recordID, int toothNumber, String conditionName, LocalDate date,
                                Severity severity, DiagnosisStatus status, String diagnosisNotes,
                                ToothCondition newCondition, String toothNotes) throws SQLException {
        DentalRecord record = findRecordById(recordID);
        if (record == null) {
            throw new IllegalArgumentException("The dental record could not be found.");
        }

        // Validate domain rules via DentalDiagnosis (uses placeholder ID 1 since constructor requires > 0)
        DentalDiagnosis validated = new DentalDiagnosis(1, conditionName, date, severity, diagnosisNotes);
        validated.setDiagnosisStatus(status);

        Patient patient = record.getPatient();
        patient.setTeeth(toothDAO.getTeethByPatientId(patient.getPersonID()));
        Tooth tooth = patient.getTooth(toothNumber);
        if (tooth == null) {
            throw new IllegalArgumentException("Tooth " + toothNumber + " was not found for this patient.");
        }

        if (newCondition != null) {
            tooth.setToothCondition(newCondition);
        }
        if (toothNotes != null && !toothNotes.isBlank()) {
            tooth.setNotes(toothNotes.trim());
        }

        int diagnosisID = toothChartDAO.logFinding(
                recordID, tooth.getToothID(), validated.getConditionName(), validated.getDiagnosisDate(),
                validated.getSeverity().name(), validated.getDiagnosisStatus().name(),
                validated.getDiagnosisNotes(), tooth.getToothCondition().name(), tooth.getNotes()
        );
        if (diagnosisID <= 0) {
            throw new SQLException("Unable to save the finding.");
        }

        DentalDiagnosis saved = new DentalDiagnosis(
                diagnosisID, validated.getConditionName(), validated.getDiagnosisDate(),
                validated.getSeverity(), validated.getDiagnosisNotes()
        );
        saved.setDiagnosisStatus(validated.getDiagnosisStatus());
        saved.addAffectedTooth(tooth);
        record.addDiagnosis(saved);
        notifyDataChanged();
    }

    public void addTreatmentToRecord(int patientID, int recordID, Integer toothNumber,
                                     Treatment treatment) throws SQLException {
        DentalRecord selectedRecord = findRecordById(recordID);
        if (selectedRecord == null || selectedRecord.getPatient().getPersonID() != patientID) {
            throw new IllegalArgumentException("The selected dental record does not belong to this patient.");
        }

        Tooth targetTooth = null;
        if (toothNumber != null) {
            Patient patient = selectedRecord.getPatient();
            patient.setTeeth(toothDAO.getTeethByPatientId(patientID));
            targetTooth = patient.getTooth(toothNumber);
            if (targetTooth == null) {
                throw new IllegalArgumentException("Tooth " + toothNumber + " was not found for this patient.");
            }
        }

        if (targetTooth != null && treatment.getTreatmentStatus() == TreatmentStatus.COMPLETED) {
            treatment.applyToTooth(targetTooth);
            toothDAO.update(targetTooth);
        }

        int generatedID = treatmentDAO.insert(recordID, treatment);
        if (generatedID <= 0) {
            throw new SQLException("Failed to save treatment.");
        }

        if (targetTooth != null) {
            toothChartDAO.linkTreatmentToTooth(targetTooth.getToothID(), generatedID);
        }

        selectedRecord.setTreatments(treatmentDAO.getTreatmentsByRecordId(recordID));
        notifyDataChanged();
    }

    public void deleteTreatment(int treatmentID) throws SQLException {
        if (!treatmentDAO.delete(treatmentID)) {
            throw new SQLException("Treatment could not be deleted.");
        }
        for (DentalRecord record : dentalRecords) {
            record.setTreatments(treatmentDAO.getTreatmentsByRecordId(record.getRecordID()));
        }
        notifyDataChanged();
    }

    public void loadDentalRecords(List<DentalRecord> loaded) throws SQLException {
        dentalRecords.clear();
        if (loaded != null) {
            for (DentalRecord r : loaded) {
                r.setTreatments(treatmentDAO.getTreatmentsByRecordId(r.getRecordID()));
                dentalRecords.add(r);
            }
        }
    }

    public ArrayList<DentalRecord> getDentalRecords() {
        return new ArrayList<>(dentalRecords);
    }

    public DentalRecord findRecordById(int recordID) {
        for (DentalRecord record : dentalRecords) {
            if (record.getRecordID() == recordID) return record;
        }
        return null;
    }

    // ================= BILLING (INVOICES & PAYMENTS) =================

    public Invoice createInvoice(DentalRecord selectedRecord, LocalDate invoiceDate,
                                 LocalDate dueDate, double discountAmount,
                                 InvoiceStatus status) throws SQLException {
        if (selectedRecord == null) {
            throw new IllegalArgumentException("Please select a valid dental record.");
        }
        if (findInvoiceByRecord(selectedRecord) != null) {
            throw new IllegalStateException("This dental record already has an invoice.");
        }
        if (!selectedRecord.hasBillableTreatments()) {
            throw new IllegalStateException("This dental record has no treatments to bill.");
        }
        if (dueDate != null && invoiceDate != null && dueDate.isBefore(invoiceDate)) {
            throw new IllegalArgumentException("The due date cannot be before the invoice date.");
        }

        double subtotalAmount = selectedRecord.computeTotalCost();
        if (discountAmount < 0 || discountAmount > subtotalAmount) {
            throw new IllegalArgumentException("The discount cannot be negative or more than the subtotal.");
        }

        double discountPercentage = (subtotalAmount > 0) ? (discountAmount / subtotalAmount) * 100.0 : 0.0;

        Invoice newInvoice = new Invoice(
                0,
                selectedRecord.getPatient(),
                selectedRecord,
                invoiceDate,
                subtotalAmount,
                discountPercentage,
                status,
                dueDate
        );

        int generatedID = invoiceDAO.insert(newInvoice);
        if (generatedID <= 0) {
            throw new SQLException("Failed to create invoice.");
        }

        reloadBillingFromDatabase();
        notifyDataChanged();
        return findInvoiceById(generatedID);
    }

    public Payment recordPayment(int invoiceID, LocalDate paymentDate, double amount,
                                 String method, PaymentStatus status, String referenceNumber) throws SQLException {
        Invoice selectedInvoice = findInvoiceById(invoiceID);
        if (selectedInvoice == null) {
            throw new IllegalArgumentException("The selected invoice could not be found.");
        }

        double alreadyPaid = getTotalPaid(selectedInvoice);
        selectedInvoice.validatePayment(amount, status, alreadyPaid);

        String cleanRef = (referenceNumber == null || referenceNumber.isBlank()) ? null : referenceNumber.trim();
        Payment newPayment = new Payment(0, selectedInvoice, paymentDate, amount, method, status, cleanRef);
        selectedInvoice.applyPayment(newPayment, alreadyPaid);

        int generatedID = paymentDAO.recordPayment(newPayment);
        if (generatedID <= 0) {
            throw new SQLException("Failed to record payment.");
        }

        reloadBillingFromDatabase();
        notifyDataChanged();
        return findPaymentById(generatedID);
    }

    public void deleteInvoice(int invoiceID) throws SQLException {
        Invoice invoice = findInvoiceById(invoiceID);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice could not be found.");
        }
        int linkedPayments = countLinks(invoice);
        if (linkedPayments > 0) {
            throw new IllegalStateException("This invoice cannot be deleted because it already has "
                    + linkedPayments + " payment(s).");
        }
        if (!invoiceDAO.delete(invoiceID)) {
            throw new SQLException("Invoice could not be deleted.");
        }
        invoices.remove(invoice);
        transactions.remove(invoice);
        notifyDataChanged();
    }

    public void deletePayment(int paymentID) throws SQLException {
        if (!paymentDAO.delete(paymentID)) {
            throw new SQLException("Payment could not be deleted.");
        }
        reloadBillingFromDatabase();
        notifyDataChanged();
    }

    public void reloadBillingFromDatabase() throws SQLException {
        ArrayList<Invoice> loadedInvoices = invoiceDAO.getAllInvoices();
        ArrayList<Payment> loadedPayments = new ArrayList<>();
        for (Invoice invoice : loadedInvoices) {
            loadedPayments.addAll(paymentDAO.getPaymentsByInvoice(invoice));
        }
        loadInvoices(loadedInvoices);
        loadPayments(loadedPayments);
    }

    public void loadInvoices(List<Invoice> loaded) {
        invoices.clear();
        transactions.removeIf(t -> t instanceof Invoice);
        if (loaded != null) {
            invoices.addAll(loaded);
            transactions.addAll(loaded);
        }
    }

    public void loadPayments(List<Payment> loaded) {
        payments.clear();
        transactions.removeIf(t -> t instanceof Payment);
        if (loaded != null) {
            payments.addAll(loaded);
            transactions.addAll(loaded);
        }
    }

    public ArrayList<Invoice> getInvoices() {
        return new ArrayList<>(invoices);
    }

    public ArrayList<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    public Invoice findInvoiceById(int invoiceID) {
        for (Invoice invoice : invoices) {
            if (invoice.getTransactionID() == invoiceID) return invoice;
        }
        return null;
    }

    public Payment findPaymentById(int paymentID) {
        for (Payment payment : payments) {
            if (payment.getTransactionID() == paymentID) return payment;
        }
        return null;
    }

    public Invoice findInvoiceByRecord(DentalRecord record) {
        if (record == null) return null;
        for (Invoice invoice : invoices) {
            if (invoice.getDentalRecord().getRecordID() == record.getRecordID()) return invoice;
        }
        return null;
    }

    public double getTotalPaid(Invoice invoice) {
        double total = 0;
        for (Payment p : payments) {
            if (p.getInvoice().getTransactionID() == invoice.getTransactionID()
                    && p.getPaymentStatus() == PaymentStatus.COMPLETED) {
                total += p.getAmount();
            }
        }
        return total;
    }

    // ================= REFERENTIAL INTEGRITY & SEARCH HELPERS =================

    public int countLinks(Patient patient) {
        int count = 0;
        for (Appointment a : appointments) if (a.getPatient().getPersonID() == patient.getPersonID()) count++;
        for (DentalRecord r : dentalRecords) if (r.getPatient().getPersonID() == patient.getPersonID()) count++;
        for (Invoice i : invoices) if (i.getPatient().getPersonID() == patient.getPersonID()) count++;
        return count;
    }

    public int countLinks(Dentist dentist) {
        int count = 0;
        for (Appointment a : appointments) if (a.getDentist().getPersonID() == dentist.getPersonID()) count++;
        for (DentalRecord r : dentalRecords) if (r.getDentist().getPersonID() == dentist.getPersonID()) count++;
        return count;
    }

    public int countLinks(ClinicStaff member) {
        int count = 0;
        for (Appointment a : appointments) {
            if (a.getStaff() != null && a.getStaff().getPersonID() == member.getPersonID()) count++;
        }
        return count;
    }

    public int countLinks(DentalRecord record) {
        return findInvoiceByRecord(record) != null ? 1 : 0;
    }

    public int countLinks(Invoice invoice) {
        int count = 0;
        for (Payment p : payments) {
            if (p.getInvoice().getTransactionID() == invoice.getTransactionID()) count++;
        }
        return count;
    }

    private boolean matches(Person person, String keyword) {
        if (keyword == null || keyword.isBlank()) return true;
        String search = keyword.toLowerCase().trim();
        return person.getFullName().toLowerCase().contains(search)
                || person.getEmail().toLowerCase().contains(search)
                || person.getContactNumber().toLowerCase().contains(search);
    }

    public int countPatients() {
        return patients.size();
    }

    public void removeAppointment(Appointment appointment) throws SQLException {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }
        deleteAppointment(appointment.getAppointmentID());
    }

    public ArrayList<Appointment> findAppointments(LocalDate targetDate) {
        ArrayList<Appointment> results = new ArrayList<>();
        if (targetDate == null) {
            return results;
        }
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentDate().equals(targetDate)) {
                results.add(appointment);
            }
        }
        return results;
    }
}