-- =====================================================================
-- Dental Clinic Management System - database schema (MySQL)
-- Tables are listed so that every table is created BEFORE any table
-- that points to it with a FOREIGN KEY.
-- =====================================================================


-- ---------------------------------------------------------------------
-- 1. Tables with no foreign keys
-- ---------------------------------------------------------------------

CREATE TABLE Patient (
     patientID               INT AUTO_INCREMENT PRIMARY KEY,
     first_name              VARCHAR(50)  NOT NULL,
     middle_name             VARCHAR(50),
     last_name               VARCHAR(50)  NOT NULL,
     sex                     VARCHAR(10),
     contact_number          VARCHAR(20),
     email                   VARCHAR(100),
     dateOfBirth             DATE         NOT NULL,
     occupation              VARCHAR(100),
     address                 VARCHAR(255),
     city                    VARCHAR(100),
     province                VARCHAR(100),
     zip_code                VARCHAR(10),
     bloodType               VARCHAR(5),
     isTakingBirthControl    BOOLEAN,
     isNursing               BOOLEAN,
     guardianName            VARCHAR(100),
     emergencyContactName    VARCHAR(100),
     emergencyContactNumber  VARCHAR(20)
);

CREATE TABLE Dentist (
     dentistID       INT AUTO_INCREMENT PRIMARY KEY,
     first_name      VARCHAR(50)  NOT NULL,
     middle_name     VARCHAR(50),
     last_name       VARCHAR(50)  NOT NULL,
     license_number  VARCHAR(30)  NOT NULL UNIQUE,
     specialization  VARCHAR(100),
     contact_number  VARCHAR(20),
     email           VARCHAR(100) UNIQUE
);

CREATE TABLE ClinicStaff (
     staff_ID        INT AUTO_INCREMENT PRIMARY KEY,
     first_name      VARCHAR(50)  NOT NULL,
     middle_name     VARCHAR(50),
     last_name       VARCHAR(50)  NOT NULL,
     role            VARCHAR(50)  NOT NULL,
     contractNumber  VARCHAR(20),
     email           VARCHAR(100)
);

CREATE TABLE Tooth (
       toothID         INT AUTO_INCREMENT PRIMARY KEY,
       toothNumber     VARCHAR(5)   NOT NULL UNIQUE,   -- 1-32
       toothCondition  VARCHAR(100),
       toothType       VARCHAR(50),                    -- incisor, canine, premolar, molar
       notes           TEXT
);

CREATE TABLE Appointment (
        appointmentID      INT AUTO_INCREMENT PRIMARY KEY,
        patientID          INT          NOT NULL,
        dentistID          INT          NOT NULL,
        staff_ID           INT,
        appointmentTime    DATETIME     NOT NULL,
        startTime          TIME,
        endTime            TIME,
        appointmentStatus  VARCHAR(30)  NOT NULL,
        reasonForVisit     VARCHAR(255),
        notes              TEXT,
        createdAt          DATETIME     DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT fk_appointment_patient FOREIGN KEY (patientID) REFERENCES Patient (patientID),
        CONSTRAINT fk_appointment_dentist FOREIGN KEY (dentistID) REFERENCES Dentist (dentistID),
        CONSTRAINT fk_appointment_staff   FOREIGN KEY (staff_ID)  REFERENCES ClinicStaff (staff_ID)
);

CREATE TABLE DentalRecord (
      dentalRecordID  INT AUTO_INCREMENT PRIMARY KEY,
      patientID       INT NOT NULL,
      dentistID       INT NOT NULL,
      appointmentID   INT NOT NULL UNIQUE,
      bloodPressure   VARCHAR(15),
      visitType       VARCHAR(30),
      notes           TEXT,

      CONSTRAINT fk_record_patient     FOREIGN KEY (patientID)     REFERENCES Patient (patientID),
      CONSTRAINT fk_record_dentist     FOREIGN KEY (dentistID)     REFERENCES Dentist (dentistID),
      CONSTRAINT fk_record_appointment FOREIGN KEY (appointmentID) REFERENCES Appointment (appointmentID)
);


CREATE TABLE DentalDiagnosis (
     dentalDiagnosisID  INT AUTO_INCREMENT PRIMARY KEY,
     dentalRecordID     INT          NOT NULL,
     conditionName      VARCHAR(100) NOT NULL,
     diagnosisDate      DATE         NOT NULL,
     severity           VARCHAR(20),
     dianosisNotes      TEXT,
     diagnosisStatus    VARCHAR(20)  NOT NULL DEFAULT 'Active',

     CONSTRAINT fk_diagnosis_record FOREIGN KEY (dentalRecordID) REFERENCES DentalRecord (dentalRecordID)
);

CREATE TABLE Treatment (
   treatmentID           INT AUTO_INCREMENT PRIMARY KEY,
   dentalRecordID        INT         NOT NULL,
   treatmentName         VARCHAR(50) NOT NULL,
   treatmentStatus       VARCHAR(20) NOT NULL DEFAULT 'Planned',
   actualCost            DECIMAL(10, 2),
   treatmentDate         DATE,
   treatmentDescription  TEXT,
   plannedCost           DECIMAL(10, 2),
   notes                 TEXT,

   CONSTRAINT fk_treatment_record FOREIGN KEY (dentalRecordID) REFERENCES DentalRecord (dentalRecordID)
);

CREATE TABLE diagnosis_affects_tooth (
     dentalDiagnosisID  INT NOT NULL,
     toothID            INT NOT NULL,

     PRIMARY KEY (dentalDiagnosisID, toothID),

     CONSTRAINT fk_diagnosis_tooth_diagnosis
         FOREIGN KEY (dentalDiagnosisID) REFERENCES DentalDiagnosis (dentalDiagnosisID),
     CONSTRAINT fk_diagnosis_tooth_tooth
         FOREIGN KEY (toothID) REFERENCES Tooth (toothID)
);

CREATE TABLE Tooth_Receives_Treatment (
      toothID      INT NOT NULL,
      treatmentID  INT NOT NULL,

      PRIMARY KEY (toothID, treatmentID),

                                          CONSTRAINT fk_tooth_treatment_tooth
                                              FOREIGN KEY (toothID) REFERENCES Tooth (toothID),
                                          CONSTRAINT fk_tooth_treatment_treatment
                                              FOREIGN KEY (treatmentID) REFERENCES Treatment (treatmentID)
);


CREATE TABLE Invoice (
                         invoiceID       INT AUTO_INCREMENT PRIMARY KEY,
                         patientID       INT            NOT NULL,
                         dentalRecordID  INT            NOT NULL UNIQUE,
                         invoiceDate     DATE           NOT NULL,
                         subtotal        DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                         discountPercentage DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
                         totalAmount     DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                         invoiceStatus   VARCHAR(20)    NOT NULL DEFAULT 'Unpaid',
                         dueDate         DATE,

                         CONSTRAINT fk_invoice_patient      FOREIGN KEY (patientID)      REFERENCES Patient (patientID),
                         CONSTRAINT fk_invoice_dentalRecord FOREIGN KEY (dentalRecordID) REFERENCES DentalRecord (dentalRecordID),
                         CONSTRAINT chk_invoice_amounts CHECK ( subtotal >= 0 AND discountPercentage BETWEEN 0 AND 100 AND totalAmount >= 0)
);

CREATE TABLE Payment (
     paymentID        INT AUTO_INCREMENT PRIMARY KEY,
     invoiceID        INT            NOT NULL,
     paymentDate      DATE           NOT NULL,
     amount           DECIMAL(10, 2) NOT NULL,
     paymentMethod    VARCHAR(30)    NOT NULL,
     paymentStatus    VARCHAR(20)    NOT NULL DEFAULT 'Completed',
     referenceNumber  VARCHAR(50),

     CONSTRAINT fk_payment_invoice FOREIGN KEY (invoiceID) REFERENCES Invoice (invoiceID),
     CONSTRAINT chk_payment_amount CHECK (amount >= 0)
);


CREATE TABLE MedicalHistory (
    medicalHistoryID      INT AUTO_INCREMENT PRIMARY KEY,
    patientID             INT  NOT NULL,
    recordDate            DATE NOT NULL,
    familyMedicalHistory  TEXT,
    smokingStatus         VARCHAR(30),
    alcoholUse            VARCHAR(30),
    pregnancyStatus       VARCHAR(30),
    additionalNotes       TEXT,

    CONSTRAINT fk_history_patient FOREIGN KEY (patientID) REFERENCES Patient (patientID)
);

CREATE TABLE Allergy (
     allergyID         INT AUTO_INCREMENT PRIMARY KEY,
     medicalHistoryID  INT          NOT NULL,
     allergen          VARCHAR(100) NOT NULL,
     severity          VARCHAR(30),
     reaction          VARCHAR(225),
     dateIdentified    DATE,
     notes             TEXT,

     CONSTRAINT fk_allergy_history FOREIGN KEY (medicalHistoryID) REFERENCES MedicalHistory (medicalHistoryID)
);

    CREATE TABLE MedicalCondition (
      medicalConditionID  INT AUTO_INCREMENT PRIMARY KEY,
      medicalHistoryID    INT          NOT NULL,
      conditionName       VARCHAR(100) NOT NULL,
      diagnosisDate       DATE,
      conditionStatus     VARCHAR(30),
      notes               TEXT,

      CONSTRAINT fk_condition_history FOREIGN KEY (medicalHistoryID) REFERENCES MedicalHistory (medicalHistoryID)
);

CREATE TABLE Medication (
    medicationID INT AUTO_INCREMENT,
    medicalHistoryID INT NOT NULL,
    medicationName VARCHAR(100) NOT NULL,
    dosage VARCHAR(50),
    frequency VARCHAR(100),
    startDate DATE,
    endDate DATE,
    medicationStatus VARCHAR(30),
    notes TEXT,

    PRIMARY KEY (medicationID),
    FOREIGN KEY (medicalHistoryID)
        REFERENCES MedicalHistory (medicalHistoryID)
)

CREATE TABLE invoice (
     invoiceID INT NOT NULL AUTO_INCREMENT,
     patientID INT NOT NULL,
     dentalRecordID INT NOT NULL,
     subtotal DECIMAL(10, 2) NOT NULL,
     discountPercentage DECIMAL(5, 2) DEFAULT NULL,
     totalAmount DECIMAL(10, 2) NOT NULL,
     PRIMARY KEY (invoiceID),
     KEY idx_invoice_patient (patientID),
     KEY idx_invoice_dental_record (dentalRecordID),
     CONSTRAINT fk_invoice_patient
         FOREIGN KEY (patientID) REFERENCES patient (patientID),
     CONSTRAINT fk_invoice_dentalRecord
         FOREIGN KEY (dentalRecordID) REFERENCES dentalrecord (dentalRecordID),
     CONSTRAINT chk_invoice_discount
         CHECK (discountPercentage BETWEEN 0 AND 100),
     CONSTRAINT chk_invoice_total
         CHECK (totalAmount >= 0),
     CONSTRAINT chk_invoice_amounts
         CHECK (discountPercentage >= 0 AND subtotal >= 0)
)

CREATE TABLE PatientPastSurgeries (
      patientPastSurgeryID INT NOT NULL AUTO_INCREMENT,
      medicalHistoryID INT NOT NULL,
      surgeryName VARCHAR(150) NOT NULL,
      surgeryDate DATE DEFAULT NULL,
      hospitalName VARCHAR(150) DEFAULT NULL,
      notes TEXT,
      PRIMARY KEY (patientPastSurgeryID),
      CONSTRAINT fk_patientpastsurgeries_medicalhistory
          FOREIGN KEY (medicalHistoryID) REFERENCES medicalhistory (medicalHistoryID)
);