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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

// Keeps every object of the clinic in memory while the program runs
// The DAOs fill it at startup, and the controllers add and remove objects after each database change
// Referential integrity: an object that other objects point to cannot be removed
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

    // --- PATIENTS ---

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
            throw new IllegalStateException("This patient cannot be deleted because " + links
                    + " appointment, record or invoice entries still use it.");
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
        int links = countLinks(dentist); // Returns the number of records associated with it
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

    public int countStaff() {
        return staff.size();
    }

    // ================= APPOINTMENTS =================

    public void addAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }
        if (findAppointmentById(appointment.getAppointmentID()) != null) {
            throw new IllegalArgumentException("An appointment with ID " + appointment.getAppointmentID() + " already exists.");
        }
        appointments.add(appointment);
    }

    public void removeAppointment(Appointment appointment) {
        appointments.remove(appointment);
    }

    public ArrayList<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    public Appointment findAppointmentById(int appointmentID) {
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentID() == appointmentID) {
                return appointment;
            }
        }
        return null;
    }

    // three versions of findAppointments (overloading): by date, by patient, by dentist

    public ArrayList<Appointment> findAppointments(LocalDate date) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentDate().equals(date)) {
                results.add(appointment);
            }
        }
        return results;
    }

    public ArrayList<Appointment> findAppointments(Patient patient) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getPatient().getPersonID() == patient.getPersonID()) {
                results.add(appointment);
            }
        }
        return results;
    }

    public ArrayList<Appointment> findAppointments(Dentist dentist) {
        ArrayList<Appointment> results = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getDentist().getPersonID() == dentist.getPersonID()) {
                results.add(appointment);
            }
        }
        return results;
    }

    // Business rule: a dentist cannot have two active appointments at the same time.
    // The check itself is in Dentist.isAvailable. Pass the appointment being edited
    // as appointmentToIgnore (null when creating a new one)
    public boolean isDentistAvailable(Dentist dentist, LocalDate date, LocalTime start, LocalTime end,
                                      Appointment appointmentToIgnore) {
        return dentist.isAvailable(date, start, end, appointments, appointmentToIgnore);
    }

    public int countAppointments() {
        return appointments.size();
    }

    public int countAppointments(AppointmentStatus status) {
        int count = 0;
        for (Appointment appointment : appointments) {
            if (appointment.getAppointmentStatus() == status) {
                count++;
            }
        }
        return count;
    }

    // ================= DENTAL RECORDS =================

    public void addDentalRecord(DentalRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Dental record cannot be null.");
        }
        if (findRecordById(record.getRecordID()) != null) {
            throw new IllegalArgumentException("A dental record with ID " + record.getRecordID() + " already exists.");
        }
        dentalRecords.add(record);
    }

    public void removeDentalRecord(DentalRecord record) {
        int links = countLinks(record);
        if (links > 0) {
            throw new IllegalStateException("This dental record cannot be deleted because it already has an invoice.");
        }
        dentalRecords.remove(record);
    }

    public ArrayList<DentalRecord> getDentalRecords() {
        return new ArrayList<>(dentalRecords);
    }

    public DentalRecord findRecordById(int recordID) {
        for (DentalRecord record : dentalRecords) {
            if (record.getRecordID() == recordID) {
                return record;
            }
        }
        return null;
    }

    public ArrayList<DentalRecord> findRecordsByPatient(Patient patient) {
        ArrayList<DentalRecord> results = new ArrayList<>();
        for (DentalRecord record : dentalRecords) {
            if (record.getPatient().getPersonID() == patient.getPersonID()) {
                results.add(record);
            }
        }
        return results;
    }

    // ================= INVOICES =================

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

    public void removeInvoice(Invoice invoice) {
        int links = countLinks(invoice);
        if (links > 0) {
            throw new IllegalStateException("This invoice cannot be deleted because it already has "
                    + links + " payment(s).");
        }
        invoices.remove(invoice);
        transactions.remove(invoice);
    }

    public ArrayList<Invoice> getInvoices() {
        return new ArrayList<>(invoices);
    }

    public Invoice findInvoiceById(int invoiceID) {
        for (Invoice invoice : invoices) {
            if (invoice.getTransactionID() == invoiceID) {
                return invoice;
            }
        }
        return null;
    }

    // one invoice per dental record, so this returns at most one
    public Invoice findInvoiceByRecord(DentalRecord record) {
        for (Invoice invoice : invoices) {
            if (invoice.getDentalRecord().getRecordID() == record.getRecordID()) {
                return invoice;
            }
        }
        return null;
    }

    // ================= PAYMENTS =================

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

    public void removePayment(Payment payment) {
        payments.remove(payment);
        transactions.remove(payment);
    }

    public ArrayList<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    public Payment findPaymentById(int paymentID) {
        for (Payment payment : payments) {
            if (payment.getTransactionID() == paymentID) {
                return payment;
            }
        }
        return null;
    }

    public ArrayList<Payment> findPayments(Invoice invoice) {
        ArrayList<Payment> results = new ArrayList<>();
        for (Payment payment : payments) {
            if (payment.getInvoice().getTransactionID() == invoice.getTransactionID()) {
                results.add(payment);
            }
        }
        return results;
    }

    // ================= ALL TRANSACTIONS =================

    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    // --- REFERENTIAL INTEGRITY ---
    // countLinks tells how many other objects point to the given one

    // Counts the number of records associated with the provided patient parameter object
    public int countLinks(Patient patient) {
        return findAppointments(patient).size()
                + findRecordsByPatient(patient).size()
                + countInvoicesOfPatient(patient);
    }

    // Counts the number of records (Appointment and DentalRecords) associated with the provided dentist parameter object
    public int countLinks(Dentist dentist) {
        int count = findAppointments(dentist).size(); // Returns the number of appointment associated with a dentist
        for (DentalRecord record : dentalRecords) {
            if (record.getDentist().getPersonID() == dentist.getPersonID()) {
                count++;
            }
        }
        return count;
    }

    // Counts the number of records associated with the provided clinic staff parameter object
    public int countLinks(ClinicStaff clinicstaff) {
        int count = 0;
        for (Appointment appointment : appointments) {
            // the staff member of an appointment is optional
            if (appointment.getStaff() != null && appointment.getStaff().getPersonID() == clinicstaff.getPersonID()) {
                count++;
            }
        }
        return count;
    }

    public int countLinks(DentalRecord record) {
        if (findInvoiceByRecord(record) != null) {
            return 1;
        }
        return 0;
    }

    public int countLinks(Invoice invoice) {
        return findPayments(invoice).size();
    }

    private int countInvoicesOfPatient(Patient patient) {
        int count = 0;
        for (Invoice invoice : invoices) {
            if (invoice.getPatient().getPersonID() == patient.getPersonID()) {
                count++;
            }
        }
        return count;
    }

    // ================= SUMMARY REPORT =================

    // total of all invoices that are not cancelled
    public double getTotalBilled() {
        double total = 0;
        for (Invoice invoice : invoices) {
            if (invoice.getInvoiceStatus() != InvoiceStatus.CANCELLED) {
                total += invoice.getAmount();
            }
        }
        return total;
    }

    // total of all completed payments
    public double getTotalPaid() {
        double total = 0;
        for (Payment payment : payments) {
            if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    // total of the completed payments of one invoice
    public double getTotalPaid(Invoice invoice) {
        double total = 0;
        for (Payment payment : findPayments(invoice)) {
            if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    public double getOutstandingBalance() {
        return Math.max(0, getTotalBilled() - getTotalPaid());
    }

    // total amount of all transactions of one type, for example "Invoice" or "Payment".
    // It loops over the one list of the parent type and calls getAmount() on each.
    public double getTotalByType(String type) {
        double total = 0;
        for (Transaction transaction : transactions) {
            if (transaction.getClass().getSimpleName().equals(type)) {
                total += transaction.getAmount();
            }
        }
        return total;
    }

    // total of every transaction, whatever its type
    public double getOverallTotal() {
        double total = 0;
        for (Transaction transaction : transactions) {
            total += transaction.getAmount();
        }
        return total;
    }


    // ================= LOADING AT STARTUP =================
    // Main reads each list from its DAO and hands it over here.

    // Fills the repository's patient list with the patients that
    // were just read from the database
    public void loadPatients(ArrayList<Patient> loaded) {
        patients.clear();
        patients.addAll(loaded);
    }

    // Fills the repository's dentist list with the dentists that
    // were just read from the database
    public void loadDentists(ArrayList<Dentist> loaded) {
        dentists.clear();
        dentists.addAll(loaded);
    }


    // Fills the repository's staff list with the staffs that
    // were just read from the database
    public void loadStaff(ArrayList<ClinicStaff> loaded) {
        staff.clear();
        staff.addAll(loaded);
    }

    // Fills the repository's appointment list with the appointments that
    // were just read from the database
    public void loadAppointments(ArrayList<Appointment> loaded) {
        appointments.clear();
        appointments.addAll(loaded);
    }

    // Fills the repository's dental record list with the dental records that
    // were just read from the database
    public void loadDentalRecords(ArrayList<DentalRecord> loaded) {
        dentalRecords.clear();
        dentalRecords.addAll(loaded);
    }

    // invoices and payments also have to be kept in the combined transactions list
    public void loadInvoices(ArrayList<Invoice> loaded) {
        transactions.removeAll(invoices);
        invoices.clear();
        invoices.addAll(loaded);
        transactions.addAll(loaded);
    }

    public void loadPayments(ArrayList<Payment> loaded) {
        transactions.removeAll(payments);
        payments.clear();
        payments.addAll(loaded);
        transactions.addAll(loaded);
    }

    // ================= HELPER =================

    // true if the keyword is empty, or is found in the name, email or phone number.
    // It takes the parent type Person, so the same code works for patients, dentists and staff.
    // Checks if a person fits what the user typed in the search box
    private boolean matches(Person person, String keyword) {
        if (keyword == null || keyword.isBlank()) { // Return true if the user hasn't entered a search keyword, hence, show everyone
            return true;
        }
        String key = keyword.trim().toLowerCase();

        return person.getFullName().toLowerCase().contains(key) || person.getEmail().toLowerCase().contains(key)
                || person.getContactNumber().toLowerCase().contains(key);
    }
}