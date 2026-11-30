package dentalclinic;

import dentalclinic.database.*;
import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.enums.Severity;
import dentalclinic.model.history.Allergy;
import dentalclinic.model.history.MedicalCondition;
import dentalclinic.model.history.Medication;
import dentalclinic.model.history.PatientPastSurgery;
import dentalclinic.model.transactions.Appointment;

import java.time.LocalDate;
import java.util.ArrayList;

// Temporary class for checking that the DAOs work with MySQL.
// It is not part of the program. Delete this file when you are done.
public class DaoSmokeTest {

    // set to true to also test insert / update / delete (it cleans up after itself)
    private static final boolean RUN_WRITE_TESTS = false;

    // one test = one block of code that may throw
    interface Check {
        void run() throws Exception;
    }

    // runs one test and prints OK or FAIL, so one failure does not stop the others
    static void test(String name, Check check) {
        try {
            check.run();
            System.out.println("OK    " + name);
        } catch (Exception e) {
            System.out.println("FAIL  " + name + " -> " + e);
        }
    }

    public static void main(String[] args) {

        PatientDAO patientDAO = new PatientDAO();
        DentistDAO dentistDAO = new DentistDAO();
        ClinicStaffDAO staffDAO = new ClinicStaffDAO();
        AppointmentDAO appointmentDAO = new AppointmentDAO();

        // these lists are used by the tests below
        ArrayList<Patient> patients = new ArrayList<>();
        ArrayList<Dentist> dentists = new ArrayList<>();
        ArrayList<ClinicStaff> staff = new ArrayList<>();

        System.out.println("=== READ TESTS ===");

        test("PatientDAO.getAllPatients", () -> {
            patients.addAll(patientDAO.getAllPatients());
            System.out.println("      patients found: " + patients.size());
            for (Patient p : patients) {
                System.out.println("      - " + p.getFullName()
                        + " | discount " + p.getDiscountRate()
                        + " | historyID " + p.getMedicalHistory().getMedicalHistoryID());
            }
        });

        test("DentistDAO.getAllDentists", () -> {
            dentists.addAll(dentistDAO.getAllDentists());
            System.out.println("      dentists found: " + dentists.size());
        });

        test("ClinicStaffDAO.getAllStaff", () -> {
            staff.addAll(staffDAO.getAllStaff());
            System.out.println("      staff found: " + staff.size());
        });

        test("AppointmentDAO.getAllAppointments", () -> {
            ArrayList<Appointment> list = appointmentDAO.getAllAppointments(patients, dentists, staff);
            System.out.println("      appointments found: " + list.size());
            for (Appointment a : list) {
                System.out.println("      - " + a.getPatient().getFullName()
                        + " with " + a.getDentist().getFullName()
                        + " | " + a.getAppointmentStatus());
            }
        });

        // teeth and the four medical history tables, once per patient
        for (Patient p : patients) {
            int patientID = p.getPersonID();
            int historyID = p.getMedicalHistory().getMedicalHistoryID();

            test("ToothDAO.getTeethByPatientId (" + p.getFullName() + ")", () -> {
                int count = new ToothDAO().getTeethByPatientId(patientID).size();
                System.out.println("      teeth found: " + count + " (should be 32)");
            });

            test("AllergyDAO load (" + p.getFullName() + ")", () -> {
                int count = new AllergyDAO().getAllergiesByMedicalHistoryId(historyID).size();
                System.out.println("      allergies found: " + count);
            });

            test("MedicalConditionDAO load (" + p.getFullName() + ")", () -> {
                int count = new MedicalConditionDAO().getConditionsByMedicalHistoryId(historyID).size();
                System.out.println("      conditions found: " + count);
            });

            test("MedicationDAO load (" + p.getFullName() + ")", () -> {
                int count = new MedicationDAO().getMedicationsByMedicalHistoryId(historyID).size();
                System.out.println("      medications found: " + count);
            });

            test("PatientPastSurgeryDAO load (" + p.getFullName() + ")", () -> {
                int count = new PatientPastSurgeryDAO().getSurgeriesByMedicalHistoryId(historyID).size();
                System.out.println("      surgeries found: " + count);
            });
        }

        // clinical records and billing (record 1 and 2 exist in the sample data)
        test("DentalRecordDAO.getAllDentalRecords", () ->
                System.out.println("      records found: " + new DentalRecordDAO().getAllDentalRecords().size()));

        test("DentalDiagnosisDAO.getDiagnosesByRecordId(1)", () ->
                System.out.println("      diagnoses found: " + new DentalDiagnosisDAO().getDiagnosesByRecordId(1).size()));

        test("TreatmentDAO.getTreatmentsByRecordId(1)", () ->
                System.out.println("      treatments found: " + new TreatmentDAO().getTreatmentsByRecordId(1).size()));

        test("InvoiceDAO.getAllInvoices", () ->
                System.out.println("      invoices found: " + new InvoiceDAO().getAllInvoices().size()));

        if (!RUN_WRITE_TESTS || patients.isEmpty()) {
            System.out.println("=== Write tests skipped (RUN_WRITE_TESTS is false) ===");
            return;
        }

        System.out.println("=== WRITE TESTS (each one adds a row, changes it, then deletes it) ===");
        int historyID = patients.get(0).getMedicalHistory().getMedicalHistoryID();

        test("AllergyDAO insert / update / delete", () -> {
            AllergyDAO dao = new AllergyDAO();
            int id = dao.insert(historyID, new Allergy(0, "TestAllergen", Severity.MILD, "test reaction", ""));
            System.out.println("      inserted, new id = " + id);
            Allergy saved = new Allergy(id, "TestAllergen", Severity.MILD, "test reaction", "");
            saved.setReaction("changed reaction");
            System.out.println("      update returned " + dao.update(saved));
            System.out.println("      delete returned " + dao.delete(id));
        });

        test("MedicalConditionDAO insert / update / delete", () -> {
            MedicalConditionDAO dao = new MedicalConditionDAO();
            int id = dao.insert(historyID, new MedicalCondition(0, "TestCondition", LocalDate.now().minusDays(5), Severity.MILD, ""));
            System.out.println("      inserted, new id = " + id);
            MedicalCondition saved = new MedicalCondition(id, "TestCondition", LocalDate.now().minusDays(5), Severity.MILD, "");
            saved.setSeverity(Severity.MODERATE);
            System.out.println("      update returned " + dao.update(saved));
            System.out.println("      delete returned " + dao.delete(id));
        });

        test("MedicationDAO insert / update / delete", () -> {
            MedicationDAO dao = new MedicationDAO();
            // Medication does not accept an id of 0, so the first one uses 1
            int id = dao.insert(historyID, new Medication(1, "TestMed", "1 mg", "Once daily", LocalDate.now().minusDays(5), ""));
            System.out.println("      inserted, new id = " + id);
            Medication saved = new Medication(id, "TestMed", "1 mg", "Once daily", LocalDate.now().minusDays(5), "");
            saved.setDosage("2 mg");
            System.out.println("      update returned " + dao.update(saved));
            System.out.println("      delete returned " + dao.delete(id));
        });

        test("PatientPastSurgeryDAO insert / update / delete", () -> {
            PatientPastSurgeryDAO dao = new PatientPastSurgeryDAO();
            int id = dao.insert(historyID, new PatientPastSurgery(1, "TestSurgery", LocalDate.now().minusDays(30), "Test Hospital", ""));
            System.out.println("      inserted, new id = " + id);
            PatientPastSurgery saved = new PatientPastSurgery(id, "TestSurgery", LocalDate.now().minusDays(30), "Test Hospital", "");
            saved.setHospitalName("Other Hospital");
            System.out.println("      update returned " + dao.update(saved));
            System.out.println("      delete returned " + dao.delete(id));
        });
    }
}