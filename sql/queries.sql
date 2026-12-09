-- Dental Clinic Management System (MC02 PROG3)
-- All SQL queries used by the Java DAO classes (83 statements, collected from src/dentalclinic/database/)
-- '?' marks a PreparedStatement parameter bound in Java.
-- Table definitions are in sql/schema.sql and are not repeated here.

-- ==========================================================================
-- AllergyDAO
-- ==========================================================================

-- [1] insert()  — AllergyDAO.java
INSERT INTO allergy (medicalHistoryID, allergen, severity, reaction, notes)
VALUES (?, ?, ?, ?, ?);

-- [2] getAllergiesByMedicalHistoryId()  — AllergyDAO.java
SELECT *
FROM allergy
WHERE medicalHistoryID = ?
ORDER BY allergen;

-- [3] update()  — AllergyDAO.java
UPDATE allergy
SET allergen = ?, severity = ?, reaction = ?, notes = ?
WHERE allergyID = ?;

-- [4] delete()  — AllergyDAO.java
DELETE
FROM allergy
WHERE allergyID = ?;


-- ==========================================================================
-- AppointmentDAO
-- ==========================================================================

-- [5] getAllAppointments()  — AppointmentDAO.java
SELECT appointmentID, patientID, dentistID, staffID, appointmentDate, startTime, endTime,
       reasonForVisit, notes, appointmentStatus
FROM appointment;

-- [6] insert()  — AppointmentDAO.java
INSERT INTO appointment (patientID, dentistID, staffID, appointmentDate, startTime, endTime,
                         reasonForVisit, notes, appointmentStatus)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- [7] delete()  — AppointmentDAO.java
DELETE
FROM appointment
WHERE appointmentID = ?;

-- [8] reschedule()  — AppointmentDAO.java
UPDATE appointment
SET dentistID = ?, staffID = ?, appointmentDate = ?, startTime = ?, endTime = ?, notes = ?,
    appointmentStatus = ?
WHERE appointmentID = ?;


-- ==========================================================================
-- ClinicStaffDAO
-- ==========================================================================

-- [9] insert()  — ClinicStaffDAO.java
INSERT INTO clinicstaff (first_name, middle_name, last_name, contact_number, email,
                         dateOfBirth, sex, hireDate, role)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- [10] getAllStaff()  — ClinicStaffDAO.java
SELECT *
FROM clinicstaff
ORDER BY last_name, first_name;

-- [11] getStaffById()  — ClinicStaffDAO.java
SELECT *
FROM clinicstaff
WHERE staffID = ?;

-- [12] update()  — ClinicStaffDAO.java
UPDATE clinicstaff
SET first_name = ?, middle_name = ?, last_name = ?, contact_number = ?, email = ?, dateOfBirth
               = ?, sex = ?, hireDate = ?, role = ?
WHERE staffID = ?;

-- [13] delete()  — ClinicStaffDAO.java
DELETE
FROM clinicstaff
WHERE staffID = ?;


-- ==========================================================================
-- DentalDiagnosisDAO
-- ==========================================================================

-- [14] insert()  — DentalDiagnosisDAO.java
INSERT INTO dentaldiagnosis (recordID, conditionName, diagnosisDate, severity, diagnosisStatus,
                             diagnosisNotes)
VALUES (?, ?, ?, ?, ?, ?);

-- [15] getDiagnosesByRecordId()  — DentalDiagnosisDAO.java
SELECT *
FROM dentaldiagnosis
WHERE recordID = ?
ORDER BY diagnosisDate DESC;

-- [16] update()  — DentalDiagnosisDAO.java
UPDATE dentaldiagnosis
SET conditionName = ?, diagnosisDate = ?, severity = ?, diagnosisStatus = ?, diagnosisNotes = ?
WHERE diagnosisID = ?;

-- [17] delete()  — DentalDiagnosisDAO.java
DELETE
FROM dentaldiagnosis
WHERE diagnosisID = ?;


-- ==========================================================================
-- DentalRecordDAO
-- ==========================================================================

-- [18] insert()  — DentalRecordDAO.java
INSERT INTO dentalrecord (patientID, dentistID, recordDate, bloodPressure, visitType,
                          clinicalNotes)
VALUES (?, ?, ?, ?, ?, ?);

-- [19] getAllDentalRecords()  — DentalRecordDAO.java
SELECT r.*, p.first_name AS p_first, p.middle_name AS p_mid, p.last_name AS p_last,
       p.contact_number AS p_contact, p.email AS p_email, p.dateOfBirth AS p_dob, p.sex AS p_sex,
       p.address, p.city, p.province, p.zip_code, p.occupation, p.bloodType,
       p.emergencyContactName, p.emergencyContactNumber, d.first_name AS d_first, d.middle_name AS
           d_mid, d.last_name AS d_last, d.contact_number AS d_contact, d.email AS d_email,
       d.dateOfBirth AS d_dob, d.sex AS d_sex, d.licenseNumber, d.specialization
FROM dentalrecord r
         JOIN patient p
              ON r.patientID = p.patientID
         JOIN dentist d
              ON r.dentistID = d.dentistID
ORDER BY r.recordDate DESC, r.recordID DESC;

-- [20] update()  — DentalRecordDAO.java
UPDATE dentalrecord
SET dentistID = ?, bloodPressure = ?, visitType = ?, clinicalNotes = ?
WHERE recordID = ?;

-- [21] delete()  — DentalRecordDAO.java
DELETE
FROM dentalrecord
WHERE recordID = ?;


-- ==========================================================================
-- DentistDAO
-- ==========================================================================

-- [22] insert()  — DentistDAO.java
INSERT INTO dentist (first_name, middle_name, last_name, contact_number, email, dateOfBirth,
                     sex, licenseNumber, specialization)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- [23] getAllDentists()  — DentistDAO.java
SELECT *
FROM dentist
ORDER BY last_name, first_name;

-- [24] getDentistById()  — DentistDAO.java
SELECT *
FROM dentist
WHERE dentistID = ?;

-- [25] update()  — DentistDAO.java
UPDATE dentist
SET first_name = ?, middle_name = ?, last_name = ?, contact_number = ?, email = ?, dateOfBirth
               = ?, sex = ?, licenseNumber = ?, specialization = ?
WHERE dentistID = ?;

-- [26] delete()  — DentistDAO.java
DELETE
FROM dentist
WHERE dentistID = ?;


-- ==========================================================================
-- InvoiceDAO
-- ==========================================================================

-- [27] insert()  — InvoiceDAO.java
INSERT INTO invoice (patientID, recordID, invoiceDate, subtotal, discountPercentage,
                     discountAmount, totalAmount, invoiceStatus, dueDate)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- [28] getAllInvoices()  — InvoiceDAO.java
SELECT i.*, p.first_name AS p_first, p.middle_name AS p_mid, p.last_name AS p_last, p.sex AS
                            p_sex, p.contact_number AS p_contact, p.email AS p_email, p.dateOfBirth AS p_dob,
       p.occupation AS p_occ, p.address AS p_addr, p.city AS p_city, p.province AS p_prov,
       p.zip_code AS p_zip, p.bloodType AS p_blood, p.emergencyContactName AS p_ec_name,
       p.emergencyContactNumber AS p_ec_num, r.bloodPressure, r.visitType, r.clinicalNotes,
       d.dentistID, d.first_name AS d_first, d.middle_name AS d_mid, d.last_name AS d_last,
       d.contact_number AS d_contact, d.email AS d_email, d.dateOfBirth AS d_dob, d.sex AS d_sex,
       d.licenseNumber, d.specialization
FROM invoice i
         JOIN patient p
              ON i.patientID = p.patientID
         JOIN dentalrecord r
              ON i.recordID = r.recordID
         JOIN dentist d
              ON r.dentistID = d.dentistID
ORDER BY i.invoiceDate DESC, i.invoiceID DESC;

-- [29] update()  — InvoiceDAO.java
UPDATE invoice
SET invoiceDate = ?, subtotal = ?, discountPercentage = ?, discountAmount = ?, totalAmount = ?,
    invoiceStatus = ?, dueDate = ?
WHERE invoiceID = ?;

-- [30] delete()  — InvoiceDAO.java
DELETE
FROM invoice
WHERE invoiceID = ?;


-- ==========================================================================
-- MedicalConditionDAO
-- ==========================================================================

-- [31] insert()  — MedicalConditionDAO.java
INSERT INTO medicalcondition (medicalHistoryID, conditionName, diagnosisDate, severity, notes)
VALUES (?, ?, ?, ?, ?);

-- [32] getConditionsByMedicalHistoryId()  — MedicalConditionDAO.java
SELECT *
FROM medicalcondition
WHERE medicalHistoryID = ?
ORDER BY conditionName;

-- [33] update()  — MedicalConditionDAO.java
UPDATE medicalcondition
SET conditionName = ?, diagnosisDate = ?, severity = ?, notes = ?
WHERE medicalConditionID = ?;

-- [34] delete()  — MedicalConditionDAO.java
DELETE
FROM medicalcondition
WHERE medicalConditionID = ?;


-- ==========================================================================
-- MedicationDAO
-- ==========================================================================

-- [35] insert()  — MedicationDAO.java
INSERT INTO medication (medicalHistoryID, medicationName, dosage, frequency, startDate, notes)
VALUES (?, ?, ?, ?, ?, ?);

-- [36] getMedicationsByMedicalHistoryId()  — MedicationDAO.java
SELECT *
FROM medication
WHERE medicalHistoryID = ?
ORDER BY startDate DESC;

-- [37] update()  — MedicationDAO.java
UPDATE medication
SET medicationName = ?, dosage = ?, frequency = ?, startDate = ?, notes = ?
WHERE medicationID = ?;

-- [38] delete()  — MedicationDAO.java
DELETE
FROM medication
WHERE medicationID = ?;


-- ==========================================================================
-- PatientDAO
-- ==========================================================================

-- [39] getAllPatients()  — PatientDAO.java
SELECT p.*, m.medicalHistoryID, m.familyMedicalHistory, m.isSmoking, m.isDrinkingAlcohol,
       m.isPregnant, m.isNursing, m.isTakingBirthControl, m.additionalNotes
FROM patient p
         LEFT JOIN medicalhistory m
                   ON p.patientID = m.patientID;

-- [40] insert()  — PatientDAO.java
INSERT INTO patient (first_name, middle_name, last_name, sex, contact_number, email,
                     dateOfBirth, occupation, address, city, province, zip_code, bloodType,
                     emergencyContactName, emergencyContactNumber, discountRate)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- [41] insertMedicalHistory()  — PatientDAO.java
INSERT INTO medicalhistory (patientID, familyMedicalHistory, isSmoking, isDrinkingAlcohol,
                            isPregnant, isNursing, isTakingBirthControl, additionalNotes)
VALUES (?, ?, ?, ?, ?, ?, ?, ?);

-- [42] update()  — PatientDAO.java
UPDATE patient
SET first_name = ?, middle_name = ?, last_name = ?, sex = ?, contact_number = ?, email = ?,
    dateOfBirth = ?, occupation = ?, address = ?, city = ?, province = ?, zip_code = ?,
    bloodType = ?, emergencyContactName = ?, emergencyContactNumber = ?, discountRate = ?
WHERE patientID = ?;

-- [43] update()  — PatientDAO.java
UPDATE medicalhistory
SET familyMedicalHistory = ?, isSmoking = ?, isDrinkingAlcohol = ?, isPregnant = ?, isNursing =
    ?, isTakingBirthControl = ?, additionalNotes = ?
WHERE patientID = ?;

-- [44] insertWithHistory()  — PatientDAO.java
INSERT INTO patient (first_name, middle_name, last_name, sex, contact_number, email,
                     dateOfBirth, occupation, address, city, province, zip_code, bloodType,
                     emergencyContactName, emergencyContactNumber, discountRate)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- [45] insertWithHistory()  — PatientDAO.java
INSERT INTO medicalhistory (patientID, familyMedicalHistory, isSmoking, isDrinkingAlcohol,
                            isPregnant, isNursing, isTakingBirthControl, additionalNotes)
VALUES (?, ?, ?, ?, ?, ?, ?, ?);

-- [46] insertWithHistory()  — PatientDAO.java
INSERT INTO tooth (patientID, toothNumber, toothType, toothCondition, notes)
VALUES (?, ?, ?, ?, ?);

-- [47] hasLinkedRecords()  — PatientDAO.java
SELECT (SELECT COUNT(*) FROM appointment  WHERE patientID = ?)
           + (SELECT COUNT(*) FROM dentalrecord WHERE patientID = ?)
           + (SELECT COUNT(*) FROM invoice      WHERE patientID = ?) AS total;

-- [48] delete()  — PatientDAO.java
DELETE
FROM patient
WHERE patientID = ?;


-- ==========================================================================
-- PatientPastSurgeryDAO
-- ==========================================================================

-- [49] insert()  — PatientPastSurgeryDAO.java
INSERT INTO patientpastsurgeries (medicalHistoryID, surgeryName, surgeryDate, hospitalName,
                                  notes)
VALUES (?, ?, ?, ?, ?);

-- [50] getSurgeriesByMedicalHistoryId()  — PatientPastSurgeryDAO.java
SELECT *
FROM patientpastsurgeries
WHERE medicalHistoryID = ?
ORDER BY surgeryDate DESC;

-- [51] update()  — PatientPastSurgeryDAO.java
UPDATE patientpastsurgeries
SET surgeryName = ?, surgeryDate = ?, hospitalName = ?, notes = ?
WHERE patientPastSurgeryID = ?;

-- [52] delete()  — PatientPastSurgeryDAO.java
DELETE
FROM patientpastsurgeries
WHERE patientPastSurgeryID = ?;


-- ==========================================================================
-- PaymentDAO
-- ==========================================================================

-- [53] insert()  — PaymentDAO.java
INSERT INTO payment (invoiceID, paymentDate, amount, paymentMethod, paymentStatus,
                     referenceNumber)
VALUES (?, ?, ?, ?, ?, ?);

-- [54] getTotalPaidForInvoice()  — PaymentDAO.java
SELECT CASE
           WHEN SUM(amount) IS NULL THEN 0
           ELSE SUM(amount)
           END AS total_paid
FROM payment
WHERE invoiceID = ?
  AND paymentStatus = 'COMPLETED';

-- [55] recordPayment()  — PaymentDAO.java
SELECT totalAmount, invoiceStatus
FROM invoice
WHERE invoiceID = ? FOR UPDATE;

-- [56] recordPayment()  — PaymentDAO.java
SELECT CASE
           WHEN SUM(amount) IS NULL THEN 0
           ELSE SUM(amount)
           END AS total_paid
FROM payment
WHERE invoiceID = ?
  AND paymentStatus = 'COMPLETED';

-- [57] recordPayment()  — PaymentDAO.java
INSERT INTO payment (invoiceID, paymentDate, amount, paymentMethod, paymentStatus,
                     referenceNumber)
VALUES (?, ?, ?, ?, ?, ?);

-- [58] recordPayment()  — PaymentDAO.java
UPDATE invoice
SET invoiceStatus = ?
WHERE invoiceID = ?;

-- [59] getPaymentsByInvoice()  — PaymentDAO.java
SELECT *
FROM payment
WHERE invoiceID = ?
ORDER BY paymentDate DESC, paymentID DESC;

-- [60] update()  — PaymentDAO.java
UPDATE payment
SET paymentDate = ?, amount = ?, paymentMethod = ?, paymentStatus = ?, referenceNumber = ?
WHERE paymentID = ?;

-- [61] delete()  — PaymentDAO.java
DELETE
FROM payment
WHERE paymentID = ?;


-- ==========================================================================
-- ReportDAO
-- ==========================================================================

-- [62] getMonthlyRevenue()  — ReportDAO.java
SELECT YEAR(paymentDate) AS pay_year, MONTH(paymentDate) AS pay_month, COUNT(*) AS
    payments_received, SUM(amount) AS total_collected, AVG(amount) AS average_payment,
    MAX(amount) AS largest_payment
FROM payment
WHERE paymentStatus = 'COMPLETED'
GROUP BY YEAR(paymentDate), MONTH(paymentDate)
ORDER BY pay_year, pay_month;

-- [63] getDentistLeaderboard()  — ReportDAO.java
SELECT d.first_name, d.last_name, d.specialization, COUNT(i.invoiceID) AS invoices_issued,
       SUM(i.totalAmount) AS revenue_billed
FROM dentist d
         LEFT JOIN dentalrecord r
                   ON r.dentistID = d.dentistID
         LEFT JOIN invoice i
                   ON i.recordID = r.recordID
                       AND i.invoiceStatus <> 'CANCELLED'
GROUP BY d.dentistID, d.first_name, d.last_name, d.specialization
ORDER BY revenue_billed DESC, d.last_name;

-- [64] getOverdueInvoices()  — ReportDAO.java
SELECT i.invoiceID,
       p.first_name,
       p.last_name,
       i.dueDate,
       DATEDIFF(?, i.dueDate) AS days_late,
       i.totalAmount,
       CASE
           WHEN SUM(pay.amount) IS NULL THEN 0
           ELSE SUM(pay.amount)
           END AS total_paid,
       i.totalAmount - CASE
                           WHEN SUM(pay.amount) IS NULL THEN 0
                           ELSE SUM(pay.amount)
           END AS balance
FROM invoice i
         JOIN patient p
              ON p.patientID = i.patientID
         LEFT JOIN payment pay
                   ON pay.invoiceID = i.invoiceID
                       AND pay.paymentStatus = 'COMPLETED'
WHERE i.invoiceStatus IN ('UNPAID', 'PARTIALLY_PAID')
  AND i.dueDate < ?
GROUP BY i.invoiceID, p.first_name, p.last_name, i.dueDate, i.totalAmount
ORDER BY days_late DESC;


-- ==========================================================================
-- ToothChartDAO
-- ==========================================================================

-- [65] getDiagnosesForTooth()  — ToothChartDAO.java
SELECT d.conditionName, d.diagnosisDate, d.severity, d.diagnosisStatus, d.diagnosisNotes
FROM diagnosis_affects_tooth dat
         JOIN dentaldiagnosis d
              ON d.diagnosisID = dat.diagnosisID
WHERE dat.toothID = ?
ORDER BY d.diagnosisDate DESC, d.diagnosisID DESC;

-- [66] getTreatmentsForTooth()  — ToothChartDAO.java
SELECT t.treatmentName, t.treatmentStatus, t.treatmentDate, t.treatmentDescription
FROM tooth_receives_treatment trt
         JOIN treatment t
              ON t.treatmentID = trt.treatmentID
WHERE trt.toothID = ?
ORDER BY t.treatmentDate DESC, t.treatmentID DESC;

-- [67] logFinding()  — ToothChartDAO.java
INSERT INTO dentaldiagnosis (recordID, conditionName, diagnosisDate, severity, diagnosisStatus,
                             diagnosisNotes)
VALUES (?, ?, ?, ?, ?, ?);

-- [68] logFinding()  — ToothChartDAO.java
INSERT INTO diagnosis_affects_tooth (diagnosisID, toothID)
VALUES (?, ?);

-- [69] logFinding() (when newToothCondition == null)  — ToothChartDAO.java
UPDATE tooth
SET notes = ?
WHERE toothID = ?;

-- [70] logFinding() (otherwise)  — ToothChartDAO.java
UPDATE tooth
SET toothCondition = ?, notes = ?
WHERE toothID = ?;

-- [71] getToothNumbersForTreatment()  — ToothChartDAO.java
SELECT t.toothNumber
FROM tooth_receives_treatment trt
         JOIN tooth t
              ON t.toothID = trt.toothID
WHERE trt.treatmentID = ?
ORDER BY t.toothNumber;

-- [72] getToothNumbersForDiagnosis()  — ToothChartDAO.java
SELECT t.toothNumber
FROM diagnosis_affects_tooth dat
         JOIN tooth t
              ON t.toothID = dat.toothID
WHERE dat.diagnosisID = ?
ORDER BY t.toothNumber;

-- [73] linkTreatmentToTooth()  — ToothChartDAO.java
INSERT INTO tooth_receives_treatment (toothID, treatmentID)
VALUES (?, ?);


-- ==========================================================================
-- ToothDAO
-- ==========================================================================

-- [74] insert()  — ToothDAO.java
INSERT INTO tooth (patientID, toothNumber, toothType, toothCondition, notes)
VALUES (?, ?, ?, ?, ?);

-- [75] getTeethByPatientId()  — ToothDAO.java
SELECT *
FROM tooth
WHERE patientID = ?
ORDER BY toothNumber ASC;

-- [76] update()  — ToothDAO.java
UPDATE tooth
SET toothNumber = ?, toothType = ?, toothCondition = ?, notes = ?
WHERE toothID = ?;

-- [77] updateCondition()  — ToothDAO.java
UPDATE tooth
SET toothCondition = ?, notes = ?
WHERE toothID = ?;

-- [78] delete()  — ToothDAO.java
DELETE
FROM tooth
WHERE toothID = ?;


-- ==========================================================================
-- TreatmentDAO
-- ==========================================================================

-- [79] insert()  — TreatmentDAO.java
INSERT INTO treatment (recordID, treatmentName, treatmentType, treatmentStatus, treatmentDate,
                       treatmentDescription, cost, notes, restorationClass, withBase, cleaningType,
                       hasNicotineStains, extractionCategory, extraAnesthesiaCount, requiresSuturing)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- [80] getTreatmentsByRecordId()  — TreatmentDAO.java
SELECT *
FROM treatment
WHERE recordID = ?
ORDER BY treatmentDate DESC;

-- [81] update()  — TreatmentDAO.java
UPDATE treatment
SET treatmentName = ?, treatmentStatus = ?, treatmentDate = ?, treatmentDescription = ?, cost =
    ?, notes = ?, restorationClass = ?, withBase = ?, cleaningType = ?, hasNicotineStains = ?,
    extractionCategory = ?, extraAnesthesiaCount = ?, requiresSuturing = ?
WHERE treatmentID = ?;

-- [82] updateStatus()  — TreatmentDAO.java
UPDATE treatment
SET treatmentStatus = ?
WHERE treatmentID = ?;

-- [83] delete()  — TreatmentDAO.java
DELETE
FROM treatment
WHERE treatmentID = ?;