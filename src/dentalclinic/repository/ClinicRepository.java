package dentalclinic.repository;

import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.actors.Person;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.enums.InvoiceStatus;
import dentalclinic.model.enums.PaymentStatus;
import dentalclinic.model.transactions.Appointment;
import dentalclinic.model.transactions.Invoice;
import dentalclinic.model.transactions.Payment;
import dentalclinic.model.transactions.Transaction;

import dentalclinic.database.AppointmentDAO;
import dentalclinic.database.DentalRecordDAO;
import dentalclinic.database.InvoiceDAO;
import dentalclinic.database.PaymentDAO;
import dentalclinic.database.ToothChartDAO;
import dentalclinic.database.ToothDAO;
import dentalclinic.database.TreatmentDAO;
import dentalclinic.model.clinical.DentalDiagnosis;
import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.clinical.Treatment;
import dentalclinic.model.enums.DiagnosisStatus;
import dentalclinic.model.enums.Severity;
import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.TreatmentStatus;
import dentalclinic.model.enums.VisitType;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

// Keeps every object of the clinic in memory while the program runs
// The DAOs fill it at startup, and the controllers add and remove objects after each database change
public class ClinicRepository {

    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Dentist> dentists = new ArrayList<>();
    private final ArrayList<ClinicStaff> staff = new ArrayList<>();
    private final ArrayList<Appointment> appointments = new ArrayList<>();
    private final ArrayList<DentalRecord> dentalRecords = new ArrayList<>();
    private final ArrayList<Invoice> invoices = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();

    // every invoice and payment together, so reports can work on the parent type
    private final ArrayList<Transaction> transactions = new ArrayList<>();

    // The DAOs are only used here, after the model has accepted the data
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final DentalRecordDAO dentalRecordDAO = new DentalRecordDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final ToothDAO toothDAO = new ToothDAO();
    private final ToothChartDAO toothChartDAO = new ToothChartDAO();

    // The controllers that want to refresh their tables when the data changes
    private final ArrayList<Runnable> changeListeners = new ArrayList<>();

    // Allows a controller to register a method that should be called whenever data changes
    public void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    // Removes all registered listeners
    public void clearChangeListeners() {
        changeListeners.clear();
    }

    // Tells every controller that something changed, so they refresh their tables
    public void notifyDataChanged() {
        // a copy is looped, in case a listener changes the list while running
        ArrayList<Runnable> copy = new ArrayList<>(changeListeners);
        for (Runnable listener : copy) {
            listener.run();
        }
    }


    // --- PATIENTS ---

    // Appointments, dental records and invoices can each hold their own Patient object
    // Makes sure that every copy of a patient's information
    public void syncPatientCopies(Patient source) {

        // Temporary array list for the patient objects
        ArrayList<Patient> existingPatients = new ArrayList<>();
        for (Appointment appointment : appointments) {
            existingPatients.add(appointment.getPatient());
        }
        for (DentalRecord dentalRecord : dentalRecords) {
            existingPatients.add(dentalRecord.getPatient());
        }
        for (Invoice invoice : invoices) {
            existingPatients.add(invoice.getPatient());
        }

        // Loops through all patient objects in the system and
        for (Patient existingPatient : existingPatients) {
            if (existingPatient == null || existingPatient == source || existingPatient.getPersonID() != source.getPersonID()) {
                continue;
            }

            // Updates the information of each existing patient in th system by copying the updated values from the source patient object
            existingPatient.setFirstName(source.getFirstName());
            existingPatient.setMiddleName(source.getMiddleName());
            existingPatient.setLastName(source.getLastName());
            existingPatient.setContactNumber(source.getContactNumber());
            existingPatient.setEmail(source.getEmail());
            existingPatient.setDateOfBirth(source.getDateOfBirth());
            existingPatient.setSex(source.getSex());
            existingPatient.setAddress(source.getAddress());
            existingPatient.setCity(source.getCity());
            existingPatient.setProvince(source.getProvince());
            existingPatient.setZipCode(source.getZipCode());
            existingPatient.setOccupation(source.getOccupation());
            existingPatient.setBloodType(source.getBloodType());
            existingPatient.setEmergencyContactName(source.getEmergencyContactName());
            existingPatient.setEmergencyContactNumber(source.getEmergencyContactNumber());
        }
    }

    // Used to add a patient to the repository
    public void addPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        if (findPatientById(patient.getPersonID()) != null) {
            throw new IllegalArgumentException("A patient with ID " + patient.getPersonID() + " already exists.");
        }
        patients.add(patient);
    }

    // Used to remove a patient from the repository but makes sure that no records are associated with it before deletion
    public void removePatient(Patient patient) {
        int links = countLinks(patient); // Counts how many records, appointments, and invoices are associated with the patient

        if (links > 0) { // If there are still records associated with the patient, don't delete the object
            throw new IllegalStateException("This patient cannot be deleted because " + links + " appointment, record or invoice entries still use it.");
        }

        patients.remove(patient);
    }

    // Retrieves our ArrayList of Patient objects
    public ArrayList<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    // Looks for a patient based on its patientID
    public Patient findPatientById(int patientID) {
        for (Patient patient : patients) {
            if (patient.getPersonID() == patientID) {
                return patient;
            }
        }
        return null;
    }

    // Returns an ArrayList of patient objects that matches the keyword
    public ArrayList<Patient> searchPatients(String keyword) {
        ArrayList<Patient> results = new ArrayList<>();
        for (Patient patient : patients) {
            if (matches(patient, keyword)) {
                results.add(patient);
            }
        }
        return results;
    }

    // Counts the # of patients in our system
    public int countPatients() {
        return patients.size();
    }

    // --- DENTISTS ---

    // Adds a patient to our repository
    public void addDentist(Dentist dentist) {
        if (dentist == null) {
            throw new IllegalArgumentException("Dentist cannot be null.");
        }
        // Throw an error if Dentist already exists in the system
        if (findDentistById(dentist.getPersonID()) != null) {
            throw new IllegalArgumentException("A dentist with ID " + dentist.getPersonID() + " already exists in the system");
        }
        dentists.add(dentist);
    }

    // Used to remove a dentist from the system as long as no records are associated with it
    public void removeDentist(Dentist dentist) {
        int links = countLinks(dentist); // Returns the number of records associated with the dentist
        if (links > 0) {
            throw new IllegalStateException("This dentist cannot be deleted because " + links
                    + " appointment or record entries still use it.");
        }
        dentists.remove(dentist);
    }

    // Retrieves our ArrayList of Dentist objects in the system
    public ArrayList<Dentist> getDentists() {
        return new ArrayList<>(dentists);
    }

    // Retrieves the Dentist object based on its DentistID
    public Dentist findDentistById(int dentistID) {
        for (Dentist dentist : dentists) {
            if (dentist.getPersonID() == dentistID) {
                return dentist;
            }
        }
        return null;
    }

    // Returns an ArrayList of dentist objects that matches the keyword
    public ArrayList<Dentist> searchDentists(String keyword) {
        ArrayList<Dentist> results = new ArrayList<>();
        for (Dentist dentist : dentists) {
            if (matches(dentist, keyword)) {
                results.add(dentist);
            }
        }
        return results;
    }

    // Returns the number of dentists in the system
    public int countDentists() {
        return dentists.size();
    }

    // --- CLINIC STAFF ---

    public void addStaff(ClinicStaff member) {
        if (member == null) {
            throw new IllegalArgumentException("Staff member cannot be null.");
        }
        if (findStaffById(member.getPersonID()) != null) {
            throw new IllegalArgumentException("A staff member with ID " + member.getPersonID() + " already exists.");
        }
        staff.add(member);
    }

    // Used to remove a clinic staff as long as no records are associated with it anymore
    public void removeStaff(ClinicStaff member) {
        int links = countLinks(member);
        if (links > 0) {
            throw new IllegalStateException("This staff member cannot be deleted because " + links
                    + " appointment entries still use it.");
        }
        staff.remove(member);
    }

    // Retrieves our ArrayList of Clinic staff objects in the system
    public ArrayList<ClinicStaff> getStaff() {
        return new ArrayList<>(staff);
    }

    // Retrieves a Clinic staff object based on its ClinicStaffID
    public ClinicStaff findStaffById(int staffID) {
        for (ClinicStaff member : staff) {
            if (member.getPersonID() == staffID) {
                return member;
            }
        }
        return null;
    }

    // Returns an ArrayList of clinic staff objects that matches the keyword
    public ArrayList<ClinicStaff> searchStaff(String keyword) {
        ArrayList<ClinicStaff> results = new ArrayList<>();
        for (ClinicStaff member : staff) {
            if (matches(member, keyword)) {
                results.add(member);
            }
        }
        return results;
    }

    // Returns the number of clinic staff in the system
    public int countStaff() {
        return staff.size();
    }

    // --- APPOINTMENTS ---

    // Adds an appointment to our repository
    public void addAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        // If the appointment we are trying to add to our repository already exists in the system, then throw an error
        if (findAppointmentById(appointment.getAppointmentID()) != null) {
            throw new IllegalArgumentException("An appointment with ID " + appointment.getAppointmentID() + " already exists.");
        }
        appointments.add(appointment);
    }

    // Removes an appointment from the repository
    public void removeAppointment(Appointment appointment) {
        appointments.remove(appointment);
    }

    // Returns our ArrayList of Appointment objects
    public ArrayList<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    // Finds an Appointment based on its appointmentID
    public Appointment findAppointmentById(int appointmentID) {
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentID() == appointmentID) {
                return appointment;
            }
        }
        return null;
    }

    // three versions of findAppointments (overloading): by date, by patient, by dentist

    // Returns an ArrayList of Appointment objects scheduled on a specific date
    public ArrayList<Appointment> findAppointments(LocalDate date) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentDate().equals(date)) {
                results.add(appointment);
            }
        }
        return results;
    }

    // Returns an ArrayList of Appointment objects associated with the provided patient parameter object
    public ArrayList<Appointment> findAppointments(Patient patient) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getPatient().getPersonID() == patient.getPersonID()) {
                results.add(appointment);
            }
        }
        return results;
    }

    // Returns an ArrayList of Appointment objects associated with the provided dentist parameter object
    public ArrayList<Appointment> findAppointments(Dentist dentist) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getDentist().getPersonID() == dentist.getPersonID()) {
                results.add(appointment);
            }
        }
        return results;
    }

    // A dentist cannot have two active appointments at the same time.
    public boolean isDentistAvailable(Dentist dentist, LocalDate date, LocalTime start, LocalTime end,
                                      Appointment appointmentToIgnore) {
        return dentist.isAvailable(date, start, end, appointments, appointmentToIgnore);
    }

    // Returns the number of appointments in our repository or system
    public int countAppointments() {
        return appointments.size();
    }

    // Returns the number of appointments that meet the provided appointment status parameter
    public int countAppointments(AppointmentStatus status) {
        int count = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentStatus() == status) {
                count++;
            }
        }
        return count;
    }

    // --- DENTAL RECORDS ---

    // Used to add a dental record to our system or repository
    public void addDentalRecord(DentalRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Dental record cannot be null.");
        }
        // Makes sure that the dental record we are trying to add doesn't exist yet in our system
        // Else, throw an error
        if (findRecordById(record.getRecordID()) != null) {
            throw new IllegalArgumentException("A dental record with ID " + record.getRecordID() + " already exists.");
        }
        dentalRecords.add(record);
    }

    // Used to remove a dental record from our repository as long as no other records is associated with it
    public void removeDentalRecord(DentalRecord record) {
        int links = countLinks(record);
        if (links > 0) {
            throw new IllegalStateException("This dental record cannot be deleted because it already has an invoice.");
        }
        dentalRecords.remove(record);
    }

    // Retrieves our ArrayList of Dental Records
    public ArrayList<DentalRecord> getDentalRecords() {
        return new ArrayList<>(dentalRecords);
    }

    // Finds a record based on its dental record ID
    public DentalRecord findRecordById(int recordID) {
        for (DentalRecord record : dentalRecords) {
            if (record.getRecordID() == recordID) {
                return record;
            }
        }
        return null;
    }

    // Returns an ArrayList of Dental Records that are associated with the parameter patient object
    public ArrayList<DentalRecord> findRecordsByPatient(Patient patient) {
        ArrayList<DentalRecord> results = new ArrayList<>();
        for (DentalRecord record : dentalRecords) {
            if (record.getPatient().getPersonID() == patient.getPersonID()) {
                results.add(record);
            }
        }
        return results;
    }


    // --- INVOICES ---

    // Adds an invoice to the repository and the combined transactions list
    public void addInvoice(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }
        if (findInvoiceById(invoice.getTransactionID()) != null) {
            throw new IllegalArgumentException("An invoice with ID " + invoice.getTransactionID() + " already exists.");
        }
        if (findInvoiceByRecord(invoice.getDentalRecord()) != null) {
            throw new IllegalArgumentException("This dental record already has an invoice.");
        }
        invoices.add(invoice);
        transactions.add(invoice);
    }

    // Removes an invoice from the repository as long as no payments are associated with it
    public void removeInvoice(Invoice invoice) {
        int links = countLinks(invoice);
        if (links > 0) {
            throw new IllegalStateException("This invoice cannot be deleted because it already has "
                    + links + " payment(s).");
        }
        invoices.remove(invoice);
        transactions.remove(invoice);
    }

    // Retrieves our ArrayList of Invoice objects
    public ArrayList<Invoice> getInvoices() {
        return new ArrayList<>(invoices);
    }

    // Finds an invoice based on its invoice ID
    public Invoice findInvoiceById(int invoiceID) {
        for (Invoice invoice : invoices) {
            if (invoice.getTransactionID() == invoiceID) {
                return invoice;
            }
        }
        return null;
    }

    // Finds the invoice associated with the provided dental record parameter object
    public Invoice findInvoiceByRecord(DentalRecord record) {
        for (Invoice invoice : invoices) {
            if (invoice.getDentalRecord().getRecordID() == record.getRecordID()) {
                return invoice;
            }
        }
        return null;
    }

    // --- PAYMENTS ---

    // Adds a payment to the repository and the combined transactions list
    public void addPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }
        if (findPaymentById(payment.getTransactionID()) != null) {
            throw new IllegalArgumentException("A payment with ID " + payment.getTransactionID() + " already exists.");
        }
        payments.add(payment);
        transactions.add(payment);
    }

    // Removes a payment from the repository and the combined transactions list
    public void removePayment(Payment payment) {
        payments.remove(payment);
        transactions.remove(payment);
    }

    // Retrieves our ArrayList of Payment objects
    public ArrayList<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    // Finds a payment based on its payment ID
    public Payment findPaymentById(int paymentID) {
        for (Payment payment : payments) {
            if (payment.getTransactionID() == paymentID) {
                return payment;
            }
        }
        return null;
    }

    // Returns an ArrayList of payments associated with the provided invoice parameter object
    public ArrayList<Payment> findPayments(Invoice invoice) {
        ArrayList<Payment> results = new ArrayList<>();
        for (Payment payment : payments) {
            if (payment.getInvoice().getTransactionID() == invoice.getTransactionID()) {
                results.add(payment);
            }
        }
        return results;
    }

    // --- ALL TRANSACTIONS ---

    // Retrieves all invoices and payments from the combined transactions list
    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    // --- REFERENTIAL INTEGRITY ---
    // countLinks tells how many other objects point to the given one

    // Counts the number of records associated with the provided patient parameter object
    public int countLinks(Patient patient) {
        return findAppointments(patient).size() + findRecordsByPatient(patient).size() + countInvoicesOfPatient(patient);
    }

    // Counts the number of records (appointments and dental records) associated with the provided dentist parameter object
    public int countLinks(Dentist dentist) {
        int count = findAppointments(dentist).size();
        for (DentalRecord record : dentalRecords) {
            if (record.getDentist().getPersonID() == dentist.getPersonID()) {
                count++;
            }
        }
        return count;
    }

    // Counts the number of appointments associated with the provided clinic staff parameter object
    public int countLinks(ClinicStaff clinicstaff) {
        int count = 0;
        for (Appointment appointment : appointments) {
            // The staff member of an appointment is optional
            if (appointment.getStaff() != null && appointment.getStaff().getPersonID() == clinicstaff.getPersonID()) {
                count++;
            }
        }
        return count;
    }

    // Checks whether the provided dental record has an associated invoice
    public int countLinks(DentalRecord record) {
        if (findInvoiceByRecord(record) != null) {
            return 1;
        }
        return 0;
    }

    // Counts the number of payments associated with the provided invoice parameter object
    public int countLinks(Invoice invoice) {
        return findPayments(invoice).size();
    }

    // Counts the number of invoices associated with the provided patient parameter object
    private int countInvoicesOfPatient(Patient patient) {
        int count = 0;
        for (Invoice invoice : invoices) {
            if (invoice.getPatient().getPersonID() == patient.getPersonID()) {
                count++;
            }
        }
        return count;
    }

    // --- SUMMARY REPORT ---

    // Calculates the total amount of invoices that are not cancelled
    public double getTotalBilled() {
        double total = 0;
        for (Invoice invoice : invoices) {
            if (invoice.getInvoiceStatus() != InvoiceStatus.CANCELLED) {
                total += invoice.getAmount();
            }
        }

        return total;
    }

    // Calculates the total amount of all completed payments
    public double getTotalPaid() {
        double total = 0;
        for (Payment payment : payments) {
            if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    // Calculates the total amount of completed payments associated with the provided invoice parameter object
    public double getTotalPaid(Invoice invoice) {
        double total = 0;
        for (Payment payment : findPayments(invoice)) {
            if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    // Calculates the total amount of transactions based on the provided transaction type
    public double getTotalByType(String type) {
        double total = 0;
        for (Transaction transaction : transactions) {
            if (transaction.getClass().getSimpleName().equals(type)) {
                total += transaction.getAmount();
            }
        }
        return total;
    }

    // Calculates the total amount of all transactions in the repository
    public double getOverallTotal() {
        double total = 0;
        for (Transaction transaction : transactions) {
            total += transaction.getAmount();
        }
        return total;
    }

    // Main reads each list from its DAO and hands it over here

    // Fills the repository's patient list with the patients that were just read from the database
    public void loadPatients(ArrayList<Patient> loaded) {
        patients.clear();
        patients.addAll(loaded);
    }

    // Fills the repository's dentist list with the dentists that were just read from the database
    public void loadDentists(ArrayList<Dentist> loaded) {
        dentists.clear();
        dentists.addAll(loaded);
    }

    // Fills the repository's staff list with the staff members that were just read from the database
    public void loadStaff(ArrayList<ClinicStaff> loaded) {
        staff.clear();
        staff.addAll(loaded);
    }

    // Fills the repository's appointment list with the appointments that were just read from the database
    public void loadAppointments(ArrayList<Appointment> loaded) {
        appointments.clear();
        appointments.addAll(loaded);
    }

    // Fills the repository's dental record list with the dental records that were just read from the database
    public void loadDentalRecords(ArrayList<DentalRecord> loaded) {
        dentalRecords.clear();
        dentalRecords.addAll(loaded);
    }

    // Fills the repository's invoice list and adds the invoices to the combined transactions list
    public void loadInvoices(ArrayList<Invoice> loaded) {
        transactions.removeAll(invoices);
        invoices.clear();
        invoices.addAll(loaded);
        transactions.addAll(loaded);
    }

    // Fills the repository's payment list and adds the payments to the combined transactions list
    public void loadPayments(ArrayList<Payment> loaded) {
        transactions.removeAll(payments);
        payments.clear();
        payments.addAll(loaded);
        transactions.addAll(loaded);
    }


    // Creates an appointment
    public Appointment scheduleAppointment(Patient patient, Dentist dentist, ClinicStaff staff, LocalDate date, LocalTime start, LocalTime end,
                                           AppointmentStatus status, String reason, String notes)
            throws SQLException {

        // ID 0 means "not saved yet"
        Appointment candidate = new Appointment(0, patient, dentist, staff, date, start, end, status, reason, notes);

        // A dentist cannot have two active appointments at the same time
        if (status != AppointmentStatus.CANCELLED && !isDentistAvailable(dentist, date, start, end, null)) {
            throw new IllegalArgumentException("Dr. " + dentist.getLastName() + " already has an appointment that overlaps this time.");
        }

        int generatedID = appointmentDAO.insert(candidate); // receives the auto generated ID produced by SQL when you insert a new role in a table

        // No ID given by SQL
        if (generatedID <= 0) {
            throw new SQLException("The appointment could not be saved.");
        }

        // Create a new appointment, but with the generated ID MySQL provided now
        Appointment saved = new Appointment(generatedID, patient, dentist, staff, date, start, end, status, reason, notes);
        addAppointment(saved);

        // tells every registered listener (controllers) that the repository data has changed
        notifyDataChanged();

        return saved;
    }

    // Moves an existing appointment to new details
    public void rescheduleAppointment(Appointment existingAppointment, Dentist dentist, ClinicStaff staff, LocalDate date, LocalTime start, LocalTime end,
                                      AppointmentStatus status, String reason, String notes)
            throws SQLException {

        // test copy with the new values
        Appointment candidate = new Appointment(existingAppointment.getAppointmentID(), existingAppointment.getPatient(), dentist, staff, date, start, end, status, reason, notes);

        // The appointment being edited is ignored so it does not clash with itself
        if (status != AppointmentStatus.CANCELLED && !isDentistAvailable(dentist, date, start, end, existingAppointment)) {
            throw new IllegalArgumentException("Dr. " + dentist.getLastName() + " already has an appointment that overlaps this time.");
        }

        // a done or cancelled appointment cannot be rescheduled
        // The real object is changed only after MySQL accepted the change
        if (existingAppointment.getAppointmentStatus() == AppointmentStatus.CANCELLED || existingAppointment.getAppointmentStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException("A cancelled or completed appointment cannot be rescheduled.");
        }

        appointmentDAO.reschedule(candidate); // Update the details on MySQL

        existingAppointment.reschedule(dentist, staff, date, start, end, status, reason, notes); // Update the details in java memory clinic repository
        notifyDataChanged();
    }

    // Deletes an appointment from MySQL and from the repository
    public void deleteAppointment(Appointment appointment) throws SQLException {

        appointmentDAO.delete(appointment.getAppointmentID()); // Deletes the appointment from the database (MySQL)
        removeAppointment(appointment); // Deletes the appointment from our repository

        notifyDataChanged(); // Notifies us that the data has changed since we deleted an appointment
    }

    // DENTAL RECORDS

    // Creates a dental record
    public void createDentalRecord(Patient patient, Dentist dentist, String bloodPressure,
                                   VisitType visitType, String notes) throws SQLException {

        DentalRecord candidate = new DentalRecord(0, patient, dentist, bloodPressure, visitType, notes);

        int generatedID = dentalRecordDAO.insert(candidate);

        if (generatedID <= 0) {
            throw new SQLException("The dental record could not be saved.");
        }

        // The database sets the record date, so the records are loaded again
        loadDentalRecords(dentalRecordDAO.getAllDentalRecords());

        notifyDataChanged();
    }

    // Retrieves the specific tooth object belonging to a particular patient based on the given tooth number
    public Tooth findTooth(Patient patient, int toothNumber) throws SQLException {
        if (toothNumber < 1 || toothNumber > 32) {
            throw new IllegalArgumentException("Please enter a valid tooth number from 1 to 32.");
        }

        // Retrieves the patient's teeth from MySQL
        ArrayList<Tooth> teeth = toothDAO.getTeethByPatientId(patient.getPersonID());

        if (teeth.size() == 32) {
            patient.setTeeth(teeth);
        }

        // Retrieves the specific tooth object based on a tooth number
        Tooth tooth = patient.getTooth(toothNumber);

        // A tooth that is not in MySQL has ID 0 and cannot be saved
        if (tooth == null || tooth.getToothID() <= 0) {
            throw new IllegalArgumentException("Tooth " + toothNumber + " was not found for this patient.");
        }
        return tooth;
    }

    // Saves a diagnosis for a tooth and changes the tooth condition
    // newCondition = null leaves the tooth as it is (Impacted)
    public void logFinding(DentalRecord record, int toothNumber, String conditionName, LocalDate date, Severity severity, DiagnosisStatus status, String diagnosisNotes,
                           ToothCondition newCondition, String toothNotes) throws SQLException {

        Tooth tooth = findTooth(record.getPatient(), toothNumber);

        DentalDiagnosis candidate = new DentalDiagnosis(1, conditionName, date, severity, diagnosisNotes);
        candidate.setDiagnosisStatus(status);
        candidate.addAffectedTooth(tooth); // add the affected tooth in the dental diagnosis record

        if (newCondition != null) {
            tooth.setToothCondition(newCondition); // set the tooth condition enum value of the tooth
        }
        if (toothNotes != null) {
            tooth.setNotes(toothNotes);
        }

        int diagnosisID = toothChartDAO.logFinding(record.getRecordID(), tooth.getToothID(),
                candidate.getConditionName(), candidate.getDiagnosisDate(),
                candidate.getSeverity().name(), candidate.getDiagnosisStatus().name(),
                candidate.getDiagnosisNotes(), newCondition == null ? null : newCondition.name(),
                tooth.getNotes());

        // If MySQL fails to return an auto generated id, then throw error
        if (diagnosisID <= 0) {
            throw new SQLException("The finding could not be saved.");
        }

        // The saved diagnosis is added to the record (with the ID generated by SQL)
        DentalDiagnosis saved = new DentalDiagnosis(diagnosisID, conditionName, date, severity, diagnosisNotes);
        saved.setDiagnosisStatus(status);
        saved.addAffectedTooth(tooth);
        record.addDiagnosis(saved);

        notifyDataChanged();
    }

    // TREATMENTS

    // Adds a treatment (Filling, Cleaning or Extraction) to a dental record
    // toothNumber = 0 means no tooth. If the status is COMPLETED, the treatment is performed on the tooth
    public void addTreatment(DentalRecord record, Treatment treatment, int toothNumber,
                             TreatmentStatus status) throws SQLException {

        Tooth tooth = null;
        if (toothNumber != 0) {
            tooth = findTooth(record.getPatient(), toothNumber);
        }

        // The treatment decides what happens to the tooth (filling -> FILLED, extraction -> MISSING)
        boolean performed = false;
        if (status == TreatmentStatus.COMPLETED) {
            treatment.perform(tooth); // marks the status as completed
            performed = true;
        } else {
            treatment.setTreatmentStatus(status);
        }

        // Check if the treatment already exists in the system
        // otherwise, add it
        record.addTreatment(treatment);

        try {
            // This will return an auto genarated id provided by MySQL when you try to insert a row to a table
            int generatedID = treatmentDAO.insert(record.getRecordID(), treatment);

            // Fails to return an auto generated ID
            if (generatedID <= 0) {
                throw new SQLException("The treatment could not be saved.");
            }

            if (tooth != null) {

                toothChartDAO.linkTreatmentToTooth(tooth.getToothID(), generatedID); // connect the treatment to the tooth it is treating

                // If treatment was performed, change status on MySQL
                if (performed) {
                    toothDAO.updateCondition(tooth.getToothID(), tooth.getToothCondition(), tooth.getNotes());
                }

            }
        } finally {
            record.setTreatments(treatmentDAO.getTreatmentsByRecordId(record.getRecordID()));
        }

        notifyDataChanged();
    }

    // Deletes a treatment from MySQL and updates the dental records in the repository
    public void deleteTreatment(int treatmentID) throws SQLException {

        // Delete the treatment from MySQL
        treatmentDAO.delete(treatmentID);

        // Reload the treatments of every dental record to keep the repository updated
        for (DentalRecord record : dentalRecords) {
            record.setTreatments(treatmentDAO.getTreatmentsByRecordId(record.getRecordID()));
        }

        notifyDataChanged();
    }

    // BILLING

    // Creates an invoice for a dental record
    public void createInvoice(DentalRecord record, LocalDate invoiceDate, double discountAmount, LocalDate dueDate, InvoiceStatus status) throws SQLException {

        // one invoice for each dental record
        if (findInvoiceByRecord(record) != null) {
            throw new IllegalArgumentException("This dental record already has an invoice.");
        }

        // The record gives the subtotal
        double subtotal = record.computeInvoiceSubtotal();

        // discount in percentage format
        double percentage = Invoice.discountToPercentage(discountAmount, subtotal);

        Invoice candidate = new Invoice(0, record.getPatient(), record, invoiceDate, subtotal, percentage, status, dueDate);

        // Tries to insert the invoice object to MySQL
        int generatedID = invoiceDAO.insert(candidate);

        if (generatedID <= 0) {
            throw new SQLException("The invoice could not be saved.");
        }

        addInvoice(new Invoice(generatedID, record.getPatient(), record, invoiceDate, subtotal, percentage, status, dueDate));

        notifyDataChanged();
    }

    // Deletes an invoice from MySQL and from the repository as long as there aren't any payments associated with it
    public void deleteInvoice(Invoice invoice) throws SQLException {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }

        // The repository checks if the invoice still has associated payments
        int links = countLinks(invoice);

        if (links > 0) {
            throw new IllegalStateException("This invoice cannot be deleted because it already has "
                    + links + " payment(s).");
        }

        // Delete the invoice from MySQL first
        invoiceDAO.delete(invoice.getTransactionID());

        // Remove the invoice from the repository and transactions list
        removeInvoice(invoice);

        notifyDataChanged();
    }

    // Records a payment for an invoice
    public void recordPayment(Invoice invoice, LocalDate paymentDate, double amount, String method, PaymentStatus status, String reference) throws SQLException {

        // Stores the total amount already paid for that invoice
        double paidBefore = getTotalPaid(invoice);

        // The invoice checks the amount against its balance
        invoice.validatePayment(amount, paidBefore, status);

        // The Payment constructor checks the rest
        Payment candidate = new Payment(0, invoice, paymentDate, amount, method, status, reference);

        // MySQL checks the balance again and changes the invoice status
        int generatedID = paymentDAO.recordPayment(candidate);

        if (generatedID <= 0) {
            throw new SQLException("The payment could not be saved.");
        }

        addPayment(new Payment(generatedID, invoice, paymentDate, amount, method, status, reference));

        // The invoice moves to PARTIALLY_PAID or PAID in memory too
        invoice.applyPayment(amount, paidBefore, status);

        notifyDataChanged();
    }

    // Deletes a payment from MySQL and from the repository
    public void deletePayment(Payment payment) throws SQLException {

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }

        // Delete the payment from MySQL first
        paymentDAO.delete(payment.getTransactionID());

        // Remove the payment from the repository and transactions list
        removePayment(payment);

        notifyDataChanged();
    }

    // --- HELPER ---

    // Checks if the keyword is found in the person's name, email or contact number
    private boolean matches(Person person, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String key = keyword.trim().toLowerCase();

        return person.getFullName().toLowerCase().contains(key) || person.getEmail().toLowerCase().contains(key)
                || person.getContactNumber().toLowerCase().contains(key);
    }
}