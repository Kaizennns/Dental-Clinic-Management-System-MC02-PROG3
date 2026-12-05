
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

// Keeps the clinic's objects in memory while the program runs
// The DAOs load and save the objects from the database
// The repository also handles relationships between objects and notifies screens when data changes
public class ClinicRepository {

    // Stores all people in the clinic, including patients, dentists, and staff
    private final ArrayList<Person> people = new ArrayList<>();

    // Stores the different types of clinic data
    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Dentist> dentists = new ArrayList<>();
    private final ArrayList<ClinicStaff> staff = new ArrayList<>();
    private final ArrayList<Appointment> appointments = new ArrayList<>();
    private final ArrayList<DentalRecord> dentalRecords = new ArrayList<>();
    private final ArrayList<Invoice> invoices = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    // DAOs handle communication between the repository and the database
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

    // Stores the screens or objects that need to be notified when repository data changes
    private final List<Runnable> changeListeners = new ArrayList<>();

    // --- CHANGE LISTENERS ---

    // Used to add a listener that will be notified when repository data changes
    public void addChangeListener(Runnable listener) {
        if (listener != null && !changeListeners.contains(listener)) {
            changeListeners.add(listener);
        }
    }

    // Used to remove a listener so it no longer receives notifications
    public void removeChangeListener(Runnable listener) {
        changeListeners.remove(listener);
    }

    // Notifies all registered listeners that repository data has changed
    public void notifyDataChanged() {
        // Uses a copy to avoid problems if the listener list changes while notifying
        for (Runnable listener : new ArrayList<>(changeListeners)) {
            listener.run();
        }
    }

    // --- DATABASE LOADING ---

    // Loads all clinic data from the database when the program starts
    public void loadAllFromDatabase() throws SQLException {
        loadPatients(patientDAO.getAllPatients());
        loadDentists(dentistDAO.getAllDentists());
        loadStaff(staffDAO.getAllStaff());
        loadAppointments(appointmentDAO.getAllAppointments(patients, dentists, staff));
        loadDentalRecords(dentalRecordDAO.getAllDentalRecords());
        reloadBillingFromDatabase();

        // Updates the screens after all data has been loaded
        notifyDataChanged();
    }

    // Rebuilds the combined people list using the current patients, dentists, and staff
    private void rebuildPeopleList() {
        people.clear();
        people.addAll(patients);
        people.addAll(dentists);
        people.addAll(staff);
    }

    // Returns a copy of all people in the clinic
    public ArrayList<Person> getAllPeople() {
        return new ArrayList<>(people);
    }

    // Returns a copy of all invoices and payments
    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    // --- PATIENTS ---

    // Used to register a new patient and save their information in the database
    public Patient registerPatient(Patient draft) throws SQLException {
        if (draft == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }

        // Inserts the patient and their medical history, then gets the generated patient ID
        int generatedID = patientDAO.insertWithHistory(draft);

        if (generatedID <= 0) {
            throw new SQLException("Failed to generate patient ID.");
        }

        // Reloads the patient list so it contains the newly registered patient
        loadPatients(patientDAO.getAllPatients());
        notifyDataChanged();

        return findPatient(generatedID);
    }

    // Used to update an existing patient's information
    public void updatePatient(Patient patient) throws SQLException {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }

        // Updates the patient's information in the database
        if (!patientDAO.update(patient)) {
            throw new SQLException("Unable to update patient details.");
        }

        notifyDataChanged();
    }

    // Used to delete a patient if no other clinic records are associated with them
    public void deletePatient(Patient patient) throws SQLException {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }

        // Counts how many appointments, dental records, and invoices are associated with the patient
        int links = countLinks(patient);

        // Prevents deletion if other records still refer to this patient
        if (links > 0) {
            throw new IllegalStateException("This patient cannot be deleted because " + links
                    + " appointment, record or invoice entries still use it.");
        }

        // Deletes the patient from the database
        if (!patientDAO.delete(patient.getPersonID())) {
            throw new SQLException("The patient could not be deleted from the database.");
        }

        // Removes the patient from the repository after successful deletion
        patients.remove(patient);
        people.remove(patient);
        notifyDataChanged();
    }

    // Loads the patients retrieved from the database into the repository
    public void loadPatients(List<Patient> loaded) {
        patients.clear();

        if (loaded != null) {
            patients.addAll(loaded);
        }

        // Updates the combined people list after loading patients
        rebuildPeopleList();
    }

    // Returns a copy of all patients
    public ArrayList<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    // Finds a patient using their person ID
    public Patient findPatient(int patientID) {
        for (Patient patient : patients) {
            if (patient.getPersonID() == patientID) {
                return patient;
            }
        }

        return null;
    }

    // Finds a patient using their full name
    public Patient findPatient(String fullName) {
        if (fullName == null) {
            return null;
        }

        for (Patient patient : patients) {
            if (patient.getFullName().equals(fullName)
                    || (patient.getFirstName() + " " + patient.getLastName()).equals(fullName)) {
                return patient;
            }
        }

        return null;
    }

    // Finds a patient using their ID
    // This method serves as an alternative name for findPatient(int)
    public Patient findPatientById(int patientID) {
        return findPatient(patientID);
    }

    // Finds a patient using their full name
    // This method serves as an alternative name for findPatient(String)
    public Patient findPatientByName(String fullName) {
        return findPatient(fullName);
    }

    // Searches patients using their name, email, or contact number
    public ArrayList<Patient> searchPatients(String keyword) {
        ArrayList<Patient> results = new ArrayList<>();

        for (Patient patient : patients) {
            if (matches(patient, keyword)) {
                results.add(patient);
            }
        }

        return results;
    }

    // Searches patients using their name, email, or contact number, with an optional sex filter
    public ArrayList<Patient> searchPatients(String keyword, String sexFilter) {
        ArrayList<Patient> results = new ArrayList<>();

        for (Patient patient : patients) {
            // Checks whether the patient matches the selected sex
            boolean matchesSex = (sexFilter == null || sexFilter.isBlank())
                    || (patient.getSex() != null && patient.getSex().equalsIgnoreCase(sexFilter.trim()));

            if (matches(patient, keyword) && matchesSex) {
                results.add(patient);
            }
        }

        return results;
    }

    // --- MEDICAL HISTORY ---

    // Loads a patient's allergies, medical conditions, medications, and past surgeries from the database
    public void loadPatientMedicalHistory(Patient patient) throws SQLException {
        if (patient == null || patient.getMedicalHistory() == null) {
            return;
        }

        MedicalHistory history = patient.getMedicalHistory();
        int mhId = history.getMedicalHistoryID();

        // Stops loading if the patient does not have a valid medical history ID
        if (mhId <= 0) {
            return;
        }

        history.setAllergies(allergyDAO.getAllergiesByMedicalHistoryId(mhId));
        history.setConditions(conditionDAO.getConditionsByMedicalHistoryId(mhId));
        history.setMedications(medicationDAO.getMedicationsByMedicalHistoryId(mhId));
        history.setSurgeries(surgeryDAO.getSurgeriesByMedicalHistoryId(mhId));
    }

    // Used to add an allergy to a patient's medical history
    public void addAllergy(Patient patient, Allergy draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Saves the allergy and gets its generated ID
        int id = allergyDAO.insert(history.getMedicalHistoryID(), draft);

        if (id <= 0) {
            throw new SQLException("Failed to save allergy.");
        }

        // Creates the saved allergy using the ID generated by the database
        Allergy saved = new Allergy(
                id, draft.getAllergen(), draft.getSeverity(), draft.getReaction(), draft.getNotes()
        );

        history.addAllergy(saved);
        notifyDataChanged();
    }

    // Used to delete an allergy from a patient's medical history
    public void deleteAllergy(Patient patient, Allergy allergy) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Removes the allergy from memory only if it was successfully deleted from the database
        if (allergyDAO.delete(allergy.getAllergyID())) {
            history.removeAllergy(allergy);
            notifyDataChanged();
        }
    }

    // Used to add a medical condition to a patient's medical history
    public void addMedicalCondition(Patient patient, MedicalCondition draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Saves the medical condition and gets its generated ID
        int id = conditionDAO.insert(history.getMedicalHistoryID(), draft);

        if (id <= 0) {
            throw new SQLException("Failed to save medical condition.");
        }

        // Creates the saved condition using the ID generated by the database
        MedicalCondition saved = new MedicalCondition(
                id, draft.getConditionName(), draft.getDiagnosisDate(),
                draft.getSeverity(), draft.getNotes()
        );

        history.addCondition(saved);
        notifyDataChanged();
    }

    // Used to delete a medical condition from a patient's medical history
    public void deleteMedicalCondition(Patient patient, MedicalCondition condition) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Removes the condition from memory only if it was successfully deleted from the database
        if (conditionDAO.delete(condition.getMedicalConditionID())) {
            history.removeCondition(condition);
            notifyDataChanged();
        }
    }

    // Used to add a medication to a patient's medical history
    public void addMedication(Patient patient, Medication draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Saves the medication and gets its generated ID
        int id = medicationDAO.insert(history.getMedicalHistoryID(), draft);

        if (id <= 0) {
            throw new SQLException("Failed to save medication.");
        }

        // Creates the saved medication using the ID generated by the database
        Medication saved = new Medication(
                id, draft.getMedicationName(), draft.getDosage(),
                draft.getFrequency(), draft.getStartDate(), draft.getNotes()
        );

        history.addMedication(saved);
        notifyDataChanged();
    }

    // Used to delete a medication from a patient's medical history
    public void deleteMedication(Patient patient, Medication medication) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Removes the medication from memory only if it was successfully deleted from the database
        if (medicationDAO.delete(medication.getMedicationID())) {
            history.removeMedication(medication);
            notifyDataChanged();
        }
    }

    // Used to add a past surgery to a patient's medical history
    public void addSurgery(Patient patient, PatientPastSurgery draft) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Saves the surgery and gets its generated ID
        int id = surgeryDAO.insert(history.getMedicalHistoryID(), draft);

        if (id <= 0) {
            throw new SQLException("Failed to save surgery.");
        }

        // Creates the saved surgery using the ID generated by the database
        PatientPastSurgery saved = new PatientPastSurgery(
                id, draft.getSurgeryName(), draft.getSurgeryDate(),
                draft.getHospitalName(), draft.getNotes()
        );

        history.addSurgery(saved);
        notifyDataChanged();
    }

    // Used to delete a past surgery from a patient's medical history
    public void deleteSurgery(Patient patient, PatientPastSurgery surgery) throws SQLException {
        MedicalHistory history = requireMedicalHistory(patient);

        // Removes the surgery from memory only if it was successfully deleted from the database
        if (surgeryDAO.delete(surgery.getSurgeryID())) {
            history.removeSurgery(surgery);
            notifyDataChanged();
        }
    }

    // Checks whether a patient has a valid medical history before changing its contents
    private MedicalHistory requireMedicalHistory(Patient patient) {
        if (patient == null || patient.getMedicalHistory() == null
                || patient.getMedicalHistory().getMedicalHistoryID() <= 0) {
            throw new IllegalStateException("This patient has no medical history record yet.");
        }

        return patient.getMedicalHistory();
    }

    // --- DENTISTS ---

    // Used to register a new dentist and save their information in the database
    public Dentist registerDentist(Dentist draft) throws SQLException {
        if (draft == null) {
            throw new IllegalArgumentException("Dentist cannot be null.");
        }

        // Saves the dentist and gets the generated person ID
        int generatedID = dentistDAO.insert(draft);

        if (generatedID <= 0) {
            throw new SQLException("Unable to save the dentist.");
        }

        // Creates the saved dentist using the ID generated by the database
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

    // Used to update an existing dentist's information
    public void updateDentist(Dentist existing, Dentist updatedValues) throws SQLException {
        if (existing == null || updatedValues == null) {
            throw new IllegalArgumentException("Dentist data is required.");
        }

        // Saves the updated information in the database
        if (!dentistDAO.update(updatedValues)) {
            throw new SQLException("Unable to update the dentist.");
        }

        // Copies the updated information into the existing dentist object
        existing.updateFrom(updatedValues);
        notifyDataChanged();
    }

    // Used to delete a dentist if no appointments or dental records are associated with them
    public void deleteDentist(Dentist dentist) throws SQLException {
        if (dentist == null) {
            throw new IllegalArgumentException("Dentist cannot be null.");
        }

        // Counts how many appointments and dental records are associated with the dentist
        int links = countLinks(dentist);

        // Prevents deletion if other records still refer to this dentist
        if (links > 0) {
            throw new IllegalStateException("This dentist cannot be deleted because " + links
                    + " appointment or record entries still use it.");
        }

        // Deletes the dentist from the database
        if (!dentistDAO.delete(dentist.getPersonID())) {
            throw new SQLException("The dentist could not be deleted.");
        }

        // Removes the dentist from the repository after successful deletion
        dentists.remove(dentist);
        people.remove(dentist);
        notifyDataChanged();
    }

    // Loads the dentists retrieved from the database into the repository
    public void loadDentists(List<Dentist> loaded) {
        dentists.clear();

        if (loaded != null) {
            dentists.addAll(loaded);
        }

        rebuildPeopleList();
    }

    // Returns a copy of all dentists
    public ArrayList<Dentist> getDentists() {
        return new ArrayList<>(dentists);
    }

    // Finds a dentist using their person ID
    public Dentist findDentistById(int dentistID) {
        for (Dentist dentist : dentists) {
            if (dentist.getPersonID() == dentistID) {
                return dentist;
            }
        }

        return null;
    }

    // Searches dentists using their name, email, or contact number
    public ArrayList<Dentist> searchDentists(String keyword) {
        ArrayList<Dentist> results = new ArrayList<>();

        for (Dentist dentist : dentists) {
            if (matches(dentist, keyword)) {
                results.add(dentist);
            }
        }

        return results;
    }

    // --- CLINIC STAFF ---

    // Used to register a new staff member and save their information in the database
    public ClinicStaff registerStaff(ClinicStaff draft) throws SQLException {
        if (draft == null) {
            throw new IllegalArgumentException("Staff member cannot be null.");
        }

        // Saves the staff member and gets the generated person ID
        int generatedID = staffDAO.insert(draft);

        if (generatedID <= 0) {
            throw new SQLException("Unable to save the staff member.");
        }

        // Creates the saved staff member using the ID generated by the database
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

    // Used to update an existing staff member's information
    public void updateStaff(ClinicStaff existing, ClinicStaff updatedValues) throws SQLException {
        if (existing == null || updatedValues == null) {
            throw new IllegalArgumentException("Staff data is required.");
        }

        // Saves the updated information in the database
        if (!staffDAO.update(updatedValues)) {
            throw new SQLException("Unable to update the staff member.");
        }

        // Copies the updated information into the existing staff object
        existing.updateFrom(updatedValues);
        notifyDataChanged();
    }

    // Used to delete a staff member if no appointments are assigned to them
    public void deleteStaff(ClinicStaff member) throws SQLException {
        if (member == null) {
            throw new IllegalArgumentException("Staff member cannot be null.");
        }

        // Counts how many appointments are assigned to this staff member
        int links = countLinks(member);

        // Prevents deletion if appointments still refer to this staff member
        if (links > 0) {
            throw new IllegalStateException("This staff member cannot be deleted because " + links
                    + " appointment entries still use them.");
        }

        // Deletes the staff member from the database
        if (!staffDAO.delete(member.getPersonID())) {
            throw new SQLException("The staff member could not be deleted.");
        }

        // Removes the staff member from the repository after successful deletion
        staff.remove(member);
        people.remove(member);
        notifyDataChanged();
    }

    // Loads the staff members retrieved from the database into the repository
    public void loadStaff(List<ClinicStaff> loaded) {
        staff.clear();

        if (loaded != null) {
            staff.addAll(loaded);
        }

        rebuildPeopleList();
    }

    // Returns a copy of all staff members
    public ArrayList<ClinicStaff> getStaff() {
        return new ArrayList<>(staff);
    }

    // Finds a staff member using their person ID
    public ClinicStaff findStaffById(int staffID) {
        for (ClinicStaff member : staff) {
            if (member.getPersonID() == staffID) {
                return member;
            }
        }

        return null;
    }

    // Searches staff members using their name, email, or contact number
    public ArrayList<ClinicStaff> searchStaff(String keyword) {
        ArrayList<ClinicStaff> results = new ArrayList<>();

        for (ClinicStaff member : staff) {
            if (matches(member, keyword)) {
                results.add(member);
            }
        }

        return results;
    }

    // --- APPOINTMENTS ---

    // Used to schedule a new appointment and save it in the database
    public Appointment scheduleAppointment(Patient patient, Dentist dentist, ClinicStaff assignedStaff,
                                           LocalDate date, LocalTime startTime, LocalTime endTime,
                                           AppointmentStatus status, String reason, String notes) throws SQLException {

        // Creates an appointment with ID 0 because the database will generate the actual ID
        Appointment draft = new Appointment(
                0, patient, dentist, assignedStaff, date, startTime, endTime, status, reason, notes
        );

        // Checks whether the dentist is available, except when the appointment is cancelled
        if (status != AppointmentStatus.CANCELLED
                && !dentist.isAvailable(date, startTime, endTime, appointments, null)) {
            throw new IllegalArgumentException("Dr. " + dentist.getLastName()
                    + " already has an appointment that overlaps this time.");
        }

        // Saves the appointment and gets the generated appointment ID
        int generatedID = appointmentDAO.insert(draft);

        if (generatedID <= 0) {
            throw new SQLException("Unable to save the appointment.");
        }

        // Creates the saved appointment using the ID generated by the database
        Appointment saved = new Appointment(
                generatedID, patient, dentist, assignedStaff, date, startTime, endTime, status, reason, notes
        );

        appointments.add(saved);
        notifyDataChanged();

        return saved;
    }

    // Used to reschedule an existing appointment or assign it to another dentist or staff member
    public void rescheduleAppointment(Appointment existing, Dentist newDentist, ClinicStaff newStaff,
                                      LocalDate newDate, LocalTime newStart, LocalTime newEnd,
                                      String newNotes) throws SQLException {
        if (existing == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        // Checks the new dentist's availability while ignoring the appointment being rescheduled
        if (existing.getAppointmentStatus() != AppointmentStatus.CANCELLED
                && !newDentist.isAvailable(newDate, newStart, newEnd, appointments, existing)) {
            throw new IllegalArgumentException("Dr. " + newDentist.getLastName()
                    + " already has an appointment that overlaps this time.");
        }

        // Creates an updated appointment while keeping its original ID, patient, status, and reason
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

        // Updates the appointment in the database
        appointmentDAO.reschedule(updated);

        // Reloads appointments so the repository contains the latest information
        loadAppointments(appointmentDAO.getAllAppointments(patients, dentists, staff));
        notifyDataChanged();
    }

    // Used to delete an appointment using its appointment ID
    public void deleteAppointment(int appointmentID) throws SQLException {
        Appointment appointment = findAppointmentById(appointmentID);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        // Deletes the appointment from the database and removes it from memory
        appointmentDAO.delete(appointmentID);
        appointments.remove(appointment);
        notifyDataChanged();
    }

    // Loads the appointments retrieved from the database into the repository
    public void loadAppointments(List<Appointment> loaded) {
        appointments.clear();

        if (loaded != null) {
            appointments.addAll(loaded);
        }
    }

    // Returns a copy of all appointments
    public ArrayList<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    // Finds an appointment using its appointment ID
    public Appointment findAppointmentById(int appointmentID) {
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentID() == appointmentID) {
                return appointment;
            }
        }

        return null;
    }

    // --- DENTAL RECORDS, TEETH & TREATMENTS ---

    // Used to create a dental record for a patient and save it in the database
    public DentalRecord createDentalRecord(Patient patient, Dentist dentist, String bloodPressure,
                                           VisitType visitType, String clinicalNotes) throws SQLException {

        // Creates a dental record with ID 0 because the database will generate the actual ID
        DentalRecord draft = new DentalRecord(0, patient, dentist, bloodPressure, visitType, clinicalNotes);

        int generatedID = dentalRecordDAO.insert(draft);

        if (generatedID <= 0) {
            throw new SQLException("Unable to save dental record.");
        }

        // Reloads dental records so the new record and its related data are included
        loadDentalRecords(dentalRecordDAO.getAllDentalRecords());
        notifyDataChanged();

        return findRecordById(generatedID);
    }

    // Used to delete a dental record if it does not have an associated invoice
    public void deleteDentalRecord(int recordID) throws SQLException {
        DentalRecord record = findRecordById(recordID);

        if (record == null) {
            throw new IllegalArgumentException("Dental record could not be found.");
        }

        // Prevents deletion if an invoice is associated with this dental record
        if (countLinks(record) > 0) {
            throw new IllegalStateException("This dental record cannot be deleted because it already has an invoice.");
        }

        // Deletes the dental record from the database
        if (!dentalRecordDAO.delete(recordID)) {
            throw new SQLException("Dental record could not be deleted.");
        }

        dentalRecords.remove(record);
        notifyDataChanged();
    }

    // Returns all teeth belonging to a patient from the database
    public ArrayList<Tooth> getPatientTeeth(int patientID) throws SQLException {
        return toothDAO.getTeethByPatientId(patientID);
    }

    // Returns a short summary of the diagnoses recorded for a dental record
    public String getRecordDiagnosisSummary(int recordID) {
        try {
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);

            if (list.isEmpty()) {
                return "Pending diagnosis";
            }

            // Uses the first diagnosis as the main diagnosis in the summary
            DentalDiagnosis latest = list.get(0);
            String text = latest.getConditionName().replace("|", "/")
                    + " (" + latest.getSeverity() + ", " + latest.getDiagnosisStatus() + ")";

            // Shows how many additional diagnoses are recorded
            if (list.size() > 1) {
                text += " +" + (list.size() - 1) + " more";
            }

            return text;
        } catch (SQLException e) {
            return "Pending diagnosis";
        }
    }

    // Returns the name of the first diagnosis recorded for a dental record
    public String getRecordPrimaryDiagnosisName(int recordID) {
        try {
            ArrayList<DentalDiagnosis> list = diagnosisDAO.getDiagnosesByRecordId(recordID);

            if (list.isEmpty()) {
                return "No diagnosis";
            }

            return list.get(0).getConditionName().replace("|", "/");
        } catch (SQLException e) {
            return "No diagnosis";
        }
    }

    // Returns all diagnoses associated with a dental record
    public ArrayList<DentalDiagnosis> getDiagnosesForRecord(int recordID) throws SQLException {
        return diagnosisDAO.getDiagnosesByRecordId(recordID);
    }

    // Returns the tooth numbers associated with a specific diagnosis
    public ArrayList<Integer> getToothNumbersForDiagnosis(int diagnosisID) throws SQLException {
        return toothChartDAO.getToothNumbersForDiagnosis(diagnosisID);
    }

    // Returns the tooth numbers associated with a specific treatment
    public String getToothNumbersForTreatment(int treatmentID) throws SQLException {
        return toothChartDAO.getToothNumbersForTreatment(treatmentID);
    }

    // Returns the diagnosis history of a specific tooth
    public ArrayList<String[]> getToothDiagnosesHistory(int toothID) throws SQLException {
        return toothChartDAO.getDiagnosesForTooth(toothID);
    }

    // Returns the treatment history of a specific tooth
    public ArrayList<String[]> getToothTreatmentsHistory(int toothID) throws SQLException {
        return toothChartDAO.getTreatmentsForTooth(toothID);
    }

    // Used to record a diagnosis or finding for a specific tooth
    public void logToothFinding(int recordID, int toothNumber, String conditionName, LocalDate date,
                                Severity severity, DiagnosisStatus status, String diagnosisNotes,
                                ToothCondition newCondition, String toothNotes) throws SQLException {
        DentalRecord record = findRecordById(recordID);

        if (record == null) {
            throw new IllegalArgumentException("The dental record could not be found.");
        }

        // Validates the diagnosis using DentalDiagnosis
        // A placeholder ID of 1 is used because its constructor requires an ID greater than 0
        DentalDiagnosis validated = new DentalDiagnosis(1, conditionName, date, severity, diagnosisNotes);
        validated.setDiagnosisStatus(status);

        Patient patient = record.getPatient();

        // Loads the patient's teeth from the database before finding the selected tooth
        patient.setTeeth(toothDAO.getTeethByPatientId(patient.getPersonID()));
        Tooth tooth = patient.getTooth(toothNumber);

        if (tooth == null) {
            throw new IllegalArgumentException("Tooth " + toothNumber + " was not found for this patient.");
        }

        // Updates the tooth's condition if a new condition was provided
        if (newCondition != null) {
            tooth.setToothCondition(newCondition);
        }

        // Updates the tooth's notes if new notes were provided
        if (toothNotes != null && !toothNotes.isBlank()) {
            tooth.setNotes(toothNotes.trim());
        }

        // Saves the diagnosis and the tooth's updated information through the tooth chart DAO
        int diagnosisID = toothChartDAO.logFinding(
                recordID, tooth.getToothID(), validated.getConditionName(), validated.getDiagnosisDate(),
                validated.getSeverity().name(), validated.getDiagnosisStatus().name(),
                validated.getDiagnosisNotes(), tooth.getToothCondition().name(), tooth.getNotes()
        );

        if (diagnosisID <= 0) {
            throw new SQLException("Unable to save the finding.");
        }

        // Creates the saved diagnosis using the ID generated by the database
        DentalDiagnosis saved = new DentalDiagnosis(
                diagnosisID, validated.getConditionName(), validated.getDiagnosisDate(),
                validated.getSeverity(), validated.getDiagnosisNotes()
        );

        saved.setDiagnosisStatus(validated.getDiagnosisStatus());
        saved.addAffectedTooth(tooth);
        record.addDiagnosis(saved);
        notifyDataChanged();
    }

    // Used to add a treatment to a dental record, optionally linking it to a specific tooth
    public void addTreatmentToRecord(int patientID, int recordID, Integer toothNumber,
                                     Treatment treatment) throws SQLException {
        DentalRecord selectedRecord = findRecordById(recordID);

        // Checks whether the selected record exists and belongs to the selected patient
        if (selectedRecord == null || selectedRecord.getPatient().getPersonID() != patientID) {
            throw new IllegalArgumentException("The selected dental record does not belong to this patient.");
        }

        Tooth targetTooth = null;

        // Finds the selected tooth if a tooth number was provided
        if (toothNumber != null) {
            Patient patient = selectedRecord.getPatient();
            patient.setTeeth(toothDAO.getTeethByPatientId(patientID));
            targetTooth = patient.getTooth(toothNumber);

            if (targetTooth == null) {
                throw new IllegalArgumentException("Tooth " + toothNumber + " was not found for this patient.");
            }
        }

        // Applies the treatment's effect to the tooth if the treatment has been completed
        if (targetTooth != null && treatment.getTreatmentStatus() == TreatmentStatus.COMPLETED) {
            treatment.applyToTooth(targetTooth);
            toothDAO.update(targetTooth);
        }

        // Saves the treatment and gets its generated ID
        int generatedID = treatmentDAO.insert(recordID, treatment);

        if (generatedID <= 0) {
            throw new SQLException("Failed to save treatment.");
        }

        // Links the saved treatment to the selected tooth, if one was provided
        if (targetTooth != null) {
            toothChartDAO.linkTreatmentToTooth(targetTooth.getToothID(), generatedID);
        }

        // Reloads the treatments associated with the selected dental record
        selectedRecord.setTreatments(treatmentDAO.getTreatmentsByRecordId(recordID));
        notifyDataChanged();
    }

    // Used to delete a treatment from the database
    public void deleteTreatment(int treatmentID) throws SQLException {
        if (!treatmentDAO.delete(treatmentID)) {
            throw new SQLException("Treatment could not be deleted.");
        }

        // Reloads the treatments for every dental record after deletion
        for (DentalRecord record : dentalRecords) {
            record.setTreatments(treatmentDAO.getTreatmentsByRecordId(record.getRecordID()));
        }

        notifyDataChanged();
    }

    // Loads dental records from the database along with their associated treatments
    public void loadDentalRecords(List<DentalRecord> loaded) throws SQLException {
        dentalRecords.clear();

        if (loaded != null) {
            for (DentalRecord r : loaded) {
                // Loads the treatments belonging to each dental record
                r.setTreatments(treatmentDAO.getTreatmentsByRecordId(r.getRecordID()));
                dentalRecords.add(r);
            }
        }
    }

    // Returns a copy of all dental records
    public ArrayList<DentalRecord> getDentalRecords() {
        return new ArrayList<>(dentalRecords);
    }

    // Finds a dental record using its record ID
    public DentalRecord findRecordById(int recordID) {
        for (DentalRecord record : dentalRecords) {
            if (record.getRecordID() == recordID) {
                return record;
            }
        }

        return null;
    }

    // --- BILLING (INVOICES & PAYMENTS) ---

    // Used to create an invoice for a dental record
    public Invoice createInvoice(DentalRecord selectedRecord, LocalDate invoiceDate,
                                 LocalDate dueDate, double discountAmount,
                                 InvoiceStatus status) throws SQLException {
        if (selectedRecord == null) {
            throw new IllegalArgumentException("Please select a valid dental record.");
        }

        // Prevents creating another invoice for a dental record that already has one
        if (findInvoiceByRecord(selectedRecord) != null) {
            throw new IllegalStateException("This dental record already has an invoice.");
        }

        // Prevents creating an invoice if the dental record has no billable treatments
        if (!selectedRecord.hasBillableTreatments()) {
            throw new IllegalStateException("This dental record has no treatments to bill.");
        }

        // Checks that the due date is not earlier than the invoice date
        if (dueDate != null && invoiceDate != null && dueDate.isBefore(invoiceDate)) {
            throw new IllegalArgumentException("The due date cannot be before the invoice date.");
        }

        double subtotalAmount = selectedRecord.computeTotalCost();

        // Checks that the discount is within the allowed amount
        if (discountAmount < 0 || discountAmount > subtotalAmount) {
            throw new IllegalArgumentException("The discount cannot be negative or more than the subtotal.");
        }

        // Converts the discount amount into a percentage because the Invoice constructor uses a percentage
        double discountPercentage = (subtotalAmount > 0)
                ? (discountAmount / subtotalAmount) * 100.0
                : 0.0;

        // Creates an invoice with ID 0 because the database will generate the actual ID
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

        // Saves the invoice and gets its generated ID
        int generatedID = invoiceDAO.insert(newInvoice);

        if (generatedID <= 0) {
            throw new SQLException("Failed to create invoice.");
        }

        // Reloads invoices and payments so the new invoice is included in the repository
        reloadBillingFromDatabase();
        notifyDataChanged();

        return findInvoiceById(generatedID);
    }

    // Used to record a payment for an existing invoice
    public Payment recordPayment(int invoiceID, LocalDate paymentDate, double amount,
                                 String method, PaymentStatus status, String referenceNumber) throws SQLException {
        Invoice selectedInvoice = findInvoiceById(invoiceID);

        if (selectedInvoice == null) {
            throw new IllegalArgumentException("The selected invoice could not be found.");
        }

        // Gets the total amount already paid for this invoice
        double alreadyPaid = getTotalPaid(selectedInvoice);

        // Checks whether the new payment is valid
        selectedInvoice.validatePayment(amount, status, alreadyPaid);

        // Removes unnecessary spaces from the reference number
        // Stores null if no reference number was provided
        String cleanRef = (referenceNumber == null || referenceNumber.isBlank())
                ? null
                : referenceNumber.trim();

        // Creates a payment with ID 0 because the database will generate the actual ID
        Payment newPayment = new Payment(0, selectedInvoice, paymentDate, amount, method, status, cleanRef);
        selectedInvoice.applyPayment(newPayment, alreadyPaid);

        // Saves the payment and gets its generated ID
        int generatedID = paymentDAO.recordPayment(newPayment);

        if (generatedID <= 0) {
            throw new SQLException("Failed to record payment.");
        }

        // Reloads invoices and payments so the new payment is included in the repository
        reloadBillingFromDatabase();
        notifyDataChanged();

        return findPaymentById(generatedID);
    }

    // Used to delete an invoice if it does not have any associated payments
    public void deleteInvoice(int invoiceID) throws SQLException {
        Invoice invoice = findInvoiceById(invoiceID);

        if (invoice == null) {
            throw new IllegalArgumentException("Invoice could not be found.");
        }

        // Counts how many payments are associated with this invoice
        int linkedPayments = countLinks(invoice);

        // Prevents deletion if payments still refer to this invoice
        if (linkedPayments > 0) {
            throw new IllegalStateException("This invoice cannot be deleted because it already has "
                    + linkedPayments + " payment(s).");
        }

        // Deletes the invoice from the database
        if (!invoiceDAO.delete(invoiceID)) {
            throw new SQLException("Invoice could not be deleted.");
        }

        // Removes the invoice from both the invoice list and combined transaction list
        invoices.remove(invoice);
        transactions.remove(invoice);
        notifyDataChanged();
    }

    // Used to delete a payment from the database
    public void deletePayment(int paymentID) throws SQLException {
        if (!paymentDAO.delete(paymentID)) {
            throw new SQLException("Payment could not be deleted.");
        }

        // Reloads billing data to update the invoice and payment lists
        reloadBillingFromDatabase();
        notifyDataChanged();
    }

    // Reloads all invoices and their associated payments from the database
    public void reloadBillingFromDatabase() throws SQLException {
        ArrayList<Invoice> loadedInvoices = invoiceDAO.getAllInvoices();
        ArrayList<Payment> loadedPayments = new ArrayList<>();

        // Loads the payments belonging to each invoice
        for (Invoice invoice : loadedInvoices) {
            loadedPayments.addAll(paymentDAO.getPaymentsByInvoice(invoice));
        }

        loadInvoices(loadedInvoices);
        loadPayments(loadedPayments);
    }

    // Loads invoices into the repository and updates the combined transaction list
    public void loadInvoices(List<Invoice> loaded) {
        invoices.clear();

        // Removes old invoices from the combined transaction list
        transactions.removeIf(t -> t instanceof Invoice);

        if (loaded != null) {
            invoices.addAll(loaded);
            transactions.addAll(loaded);
        }
    }

    // Loads payments into the repository and updates the combined transaction list
    public void loadPayments(List<Payment> loaded) {
        payments.clear();

        // Removes old payments from the combined transaction list
        transactions.removeIf(t -> t instanceof Payment);

        if (loaded != null) {
            payments.addAll(loaded);
            transactions.addAll(loaded);
        }
    }

    // Returns a copy of all invoices
    public ArrayList<Invoice> getInvoices() {
        return new ArrayList<>(invoices);
    }

    // Returns a copy of all payments
    public ArrayList<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    // Finds an invoice using its transaction ID
    public Invoice findInvoiceById(int invoiceID) {
        for (Invoice invoice : invoices) {
            if (invoice.getTransactionID() == invoiceID) {
                return invoice;
            }
        }

        return null;
    }

    // Finds a payment using its transaction ID
    public Payment findPaymentById(int paymentID) {
        for (Payment payment : payments) {
            if (payment.getTransactionID() == paymentID) {
                return payment;
            }
        }

        return null;
    }

    // Finds the invoice associated with a specific dental record
    public Invoice findInvoiceByRecord(DentalRecord record) {
        if (record == null) {
            return null;
        }

        for (Invoice invoice : invoices) {
            if (invoice.getDentalRecord().getRecordID() == record.getRecordID()) {
                return invoice;
            }
        }

        return null;
    }

    // Calculates the total amount paid for an invoice
    // Only payments with a COMPLETED status are included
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

    // --- REFERENTIAL INTEGRITY & SEARCH HELPERS ---

    // Counts how many appointments, dental records, and invoices are associated with a patient
    public int countLinks(Patient patient) {
        int count = 0;

        for (Appointment a : appointments) {
            if (a.getPatient().getPersonID() == patient.getPersonID()) {
                count++;
            }
        }

        for (DentalRecord r : dentalRecords) {
            if (r.getPatient().getPersonID() == patient.getPersonID()) {
                count++;
            }
        }

        for (Invoice i : invoices) {
            if (i.getPatient().getPersonID() == patient.getPersonID()) {
                count++;
            }
        }

        return count;
    }

    // Counts how many appointments and dental records are associated with a dentist
    public int countLinks(Dentist dentist) {
        int count = 0;

        for (Appointment a : appointments) {
            if (a.getDentist().getPersonID() == dentist.getPersonID()) {
                count++;
            }
        }

        for (DentalRecord r : dentalRecords) {
            if (r.getDentist().getPersonID() == dentist.getPersonID()) {
                count++;
            }
        }

        return count;
    }

    // Counts how many appointments are assigned to a staff member
    public int countLinks(ClinicStaff member) {
        int count = 0;

        for (Appointment a : appointments) {
            if (a.getStaff() != null && a.getStaff().getPersonID() == member.getPersonID()) {
                count++;
            }
        }

        return count;
    }

    // Checks whether a dental record has an associated invoice
    public int countLinks(DentalRecord record) {
        return findInvoiceByRecord(record) != null ? 1 : 0;
    }

    // Counts how many payments are associated with an invoice
    public int countLinks(Invoice invoice) {
        int count = 0;

        for (Payment p : payments) {
            if (p.getInvoice().getTransactionID() == invoice.getTransactionID()) {
                count++;
            }
        }

        return count;
    }

    // Checks whether a person's name, email, or contact number contains the search keyword
    private boolean matches(Person person, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String search = keyword.toLowerCase().trim();

        return person.getFullName().toLowerCase().contains(search)
                || person.getEmail().toLowerCase().contains(search)
                || person.getContactNumber().toLowerCase().contains(search);
    }

    // Returns the total number of patients in the repository
    public int countPatients() {
        return patients.size();
    }

    // Removes an appointment from the repository and database using its appointment object
    public void removeAppointment(Appointment appointment) throws SQLException {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        // Uses the appointment ID to delete the appointment
        deleteAppointment(appointment.getAppointmentID());
    }

    // Finds all appointments scheduled on a specific date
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