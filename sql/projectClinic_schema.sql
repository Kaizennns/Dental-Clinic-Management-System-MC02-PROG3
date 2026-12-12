-- ---------------------------------------------------------------------
-- 1. People
-- ---------------------------------------------------------------------

CREATE TABLE patient (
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
                         emergencyContactName    VARCHAR(100),
                         emergencyContactNumber  VARCHAR(20),
                         discountRate            DECIMAL(5,2) NOT NULL DEFAULT 0.00,
                         isArchived BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE dentist (
                         dentistID       INT AUTO_INCREMENT PRIMARY KEY,
                         first_name      VARCHAR(50)  NOT NULL,
                         middle_name     VARCHAR(50),
                         last_name       VARCHAR(50)  NOT NULL,
                         contact_number  VARCHAR(20),
                         email           VARCHAR(100) UNIQUE,
                         dateOfBirth     DATE,
                         sex             VARCHAR(10),
                         licenseNumber   VARCHAR(30)  NOT NULL UNIQUE,
                         specialization  VARCHAR(100)
);

CREATE TABLE clinicstaff (
                             staffID         INT AUTO_INCREMENT PRIMARY KEY,
                             first_name      VARCHAR(50)  NOT NULL,
                             middle_name     VARCHAR(50),
                             last_name       VARCHAR(50)  NOT NULL,
                             contact_number  VARCHAR(20),
                             email           VARCHAR(100),
                             dateOfBirth     DATE,
                             sex             VARCHAR(10),
                             hireDate        DATE,
                             role            VARCHAR(50)  NOT NULL
);


-- ---------------------------------------------------------------------
-- 2. Teeth (each patient has their own 32 rows)
-- ---------------------------------------------------------------------

CREATE TABLE tooth (
                       toothID         INT AUTO_INCREMENT PRIMARY KEY,
                       patientID       INT         NOT NULL,
                       toothNumber     INT         NOT NULL,
                       toothType       VARCHAR(50),              -- incisor, canine, premolar, molar
                       toothCondition  VARCHAR(100),
                       notes           TEXT,

                       CONSTRAINT uq_tooth_patient_number UNIQUE (patientID, toothNumber),
                       CONSTRAINT chk_tooth_number CHECK (toothNumber BETWEEN 1 AND 32),
                       CONSTRAINT fk_tooth_patient FOREIGN KEY (patientID)
                           REFERENCES patient (patientID) ON DELETE CASCADE
);


-- ---------------------------------------------------------------------
-- 3. Appointments and clinical records
-- ---------------------------------------------------------------------

CREATE TABLE appointment (
                             appointmentID      INT AUTO_INCREMENT PRIMARY KEY,
                             patientID          INT          NOT NULL,
                             dentistID          INT          NOT NULL,
                             staffID            INT,
                             appointmentDate    DATE         NOT NULL,
                             startTime          TIME         NOT NULL,
                             endTime            TIME         NOT NULL,
                             appointmentStatus  VARCHAR(30)  NOT NULL,   -- SCHEDULED, COMPLETED, CANCELLED
                             reasonForVisit     VARCHAR(255),
                             notes              TEXT,
                             isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                             CONSTRAINT fk_appointment_patient FOREIGN KEY (patientID) REFERENCES patient (patientID),
                             CONSTRAINT fk_appointment_dentist FOREIGN KEY (dentistID) REFERENCES dentist (dentistID),
                             CONSTRAINT fk_appointment_staff   FOREIGN KEY (staffID)   REFERENCES clinicstaff (staffID)
);

CREATE TABLE dentalrecord (
                              recordID       INT AUTO_INCREMENT PRIMARY KEY,
                              patientID      INT  NOT NULL,
                              dentistID      INT  NOT NULL,
                              appointmentID  INT  UNIQUE,
                              recordDate     DATE NOT NULL,
                              bloodPressure  VARCHAR(15),
                              visitType      VARCHAR(30),
                              clinicalNotes  TEXT,
                              isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                              CONSTRAINT fk_record_patient     FOREIGN KEY (patientID)     REFERENCES patient (patientID),
                              CONSTRAINT fk_record_dentist     FOREIGN KEY (dentistID)     REFERENCES dentist (dentistID),
                              CONSTRAINT fk_record_appointment FOREIGN KEY (appointmentID) REFERENCES appointment (appointmentID)
);

CREATE TABLE dentaldiagnosis (
                                 diagnosisID      INT AUTO_INCREMENT PRIMARY KEY,
                                 recordID         INT          NOT NULL,
                                 conditionName    VARCHAR(100) NOT NULL,
                                 diagnosisDate    DATE         NOT NULL,
                                 severity         VARCHAR(20),
                                 diagnosisStatus  VARCHAR(20)  NOT NULL,
                                 diagnosisNotes   TEXT,
                                 isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                                 CONSTRAINT fk_diagnosis_record FOREIGN KEY (recordID)
                                     REFERENCES dentalrecord (recordID) ON DELETE CASCADE
);

-- One table for all treatment types. The columns after "notes" are used only
-- by one subtype each (Filling / Cleaning / Extraction) and stay NULL otherwise.
CREATE TABLE treatment (
                           treatmentID           INT AUTO_INCREMENT PRIMARY KEY,
                           recordID              INT           NOT NULL,
                           treatmentName         VARCHAR(50)   NOT NULL,
                           treatmentType         VARCHAR(30)   NOT NULL,   -- Filling, Cleaning, Extraction
                           treatmentStatus       VARCHAR(20)   NOT NULL,
                           treatmentDate         DATE,
                           treatmentDescription  TEXT,
                           cost                  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                           notes                 TEXT,

                           restorationClass      VARCHAR(30),              -- Filling
                           withBase              BOOLEAN,                  -- Filling
                           cleaningType          VARCHAR(30),              -- Cleaning
                           hasNicotineStains     BOOLEAN,                  -- Cleaning
                           extractionCategory    VARCHAR(40),              -- Extraction
                           extraAnesthesiaCount  INT,                      -- Extraction
                           requiresSuturing      BOOLEAN,                  -- Extraction
                           isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                           CONSTRAINT chk_treatment_cost CHECK (cost >= 0),
                           CONSTRAINT fk_treatment_record FOREIGN KEY (recordID)
                               REFERENCES dentalrecord (recordID) ON DELETE CASCADE
);

CREATE TABLE diagnosis_affects_tooth (
                                         diagnosisID  INT NOT NULL,
                                         toothID      INT NOT NULL,

                                         PRIMARY KEY (diagnosisID, toothID),

                                         CONSTRAINT fk_diagnosis_tooth_diagnosis
                                             FOREIGN KEY (diagnosisID) REFERENCES dentaldiagnosis (diagnosisID) ON DELETE CASCADE,
                                         CONSTRAINT fk_diagnosis_tooth_tooth
                                             FOREIGN KEY (toothID) REFERENCES tooth (toothID) ON DELETE CASCADE
);

CREATE TABLE tooth_receives_treatment (
                                          toothID      INT NOT NULL,
                                          treatmentID  INT NOT NULL,

                                          PRIMARY KEY (toothID, treatmentID),

                                          CONSTRAINT fk_tooth_treatment_tooth
                                              FOREIGN KEY (toothID) REFERENCES tooth (toothID) ON DELETE CASCADE,
                                          CONSTRAINT fk_tooth_treatment_treatment
                                              FOREIGN KEY (treatmentID) REFERENCES treatment (treatmentID) ON DELETE CASCADE
);


-- ---------------------------------------------------------------------
-- 4. Billing
-- ---------------------------------------------------------------------

CREATE TABLE invoice (
                         invoiceID           INT AUTO_INCREMENT PRIMARY KEY,
                         patientID           INT            NOT NULL,
                         recordID            INT            NOT NULL UNIQUE,
                         invoiceDate         DATE           NOT NULL,
                         subtotal            DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
                         discountPercentage  DECIMAL(5,2)   NOT NULL DEFAULT 0.00,
                         discountAmount      DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
                         totalAmount         DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
                         invoiceStatus       VARCHAR(20)    NOT NULL DEFAULT 'UNPAID',
                         dueDate             DATE,
                         isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                         CONSTRAINT fk_invoice_patient FOREIGN KEY (patientID) REFERENCES patient (patientID),
                         CONSTRAINT fk_invoice_record  FOREIGN KEY (recordID)  REFERENCES dentalrecord (recordID),
                         CONSTRAINT chk_invoice_amounts CHECK (
                             subtotal >= 0 AND discountAmount >= 0
                                 AND discountPercentage BETWEEN 0 AND 100 AND totalAmount >= 0)
);

CREATE TABLE payment (
                         paymentID        INT AUTO_INCREMENT PRIMARY KEY,
                         invoiceID        INT            NOT NULL,
                         paymentDate      DATE           NOT NULL,
                         amount           DECIMAL(10,2)  NOT NULL,
                         paymentMethod    VARCHAR(30)    NOT NULL,
                         paymentStatus    VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED',
                         referenceNumber  VARCHAR(50),
                         isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                         CONSTRAINT fk_payment_invoice FOREIGN KEY (invoiceID) REFERENCES invoice (invoiceID),
                         CONSTRAINT chk_payment_amount CHECK (amount > 0)
);


-- ---------------------------------------------------------------------
-- 5. Medical history (owns ALL the health flags of a patient)
-- ---------------------------------------------------------------------

CREATE TABLE medicalhistory (
                                medicalHistoryID      INT AUTO_INCREMENT PRIMARY KEY,
                                patientID             INT     NOT NULL UNIQUE,   -- one history per patient
                                familyMedicalHistory  TEXT,
                                isSmoking             BOOLEAN NOT NULL DEFAULT FALSE,
                                isDrinkingAlcohol     BOOLEAN NOT NULL DEFAULT FALSE,
                                isPregnant            BOOLEAN NOT NULL DEFAULT FALSE,
                                isNursing             BOOLEAN NOT NULL DEFAULT FALSE,
                                isTakingBirthControl  BOOLEAN NOT NULL DEFAULT FALSE,
                                additionalNotes       TEXT,

                                CONSTRAINT fk_history_patient FOREIGN KEY (patientID)
                                    REFERENCES patient (patientID) ON DELETE CASCADE
);

CREATE TABLE allergy (
                         allergyID         INT AUTO_INCREMENT PRIMARY KEY,
                         medicalHistoryID  INT          NOT NULL,
                         allergen          VARCHAR(100) NOT NULL,
                         severity          VARCHAR(30),
                         reaction          VARCHAR(225),
                         notes             TEXT,
                         isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                         CONSTRAINT fk_allergy_history FOREIGN KEY (medicalHistoryID)
                             REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);

CREATE TABLE medicalcondition (
                                  medicalConditionID  INT AUTO_INCREMENT PRIMARY KEY,
                                  medicalHistoryID    INT          NOT NULL,
                                  conditionName       VARCHAR(100) NOT NULL,
                                  severity            VARCHAR(30),
                                  diagnosisDate       DATE,
                                  notes               TEXT,
                                  isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                                  CONSTRAINT fk_condition_history FOREIGN KEY (medicalHistoryID)
                                      REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);

CREATE TABLE medication (
                            medicationID      INT AUTO_INCREMENT PRIMARY KEY,
                            medicalHistoryID  INT          NOT NULL,
                            medicationName    VARCHAR(100) NOT NULL,
                            dosage            VARCHAR(50),
                            frequency         VARCHAR(100),
                            startDate         DATE,
                            notes             TEXT,
                            isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                            CONSTRAINT fk_medication_history FOREIGN KEY (medicalHistoryID)
                                REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);

CREATE TABLE patientpastsurgeries (
                                      patientPastSurgeryID  INT AUTO_INCREMENT PRIMARY KEY,
                                      medicalHistoryID      INT          NOT NULL,
                                      surgeryName           VARCHAR(150) NOT NULL,
                                      surgeryDate           DATE,
                                      hospitalName          VARCHAR(150),
                                      notes                 TEXT,
                                      isArchived BOOLEAN NOT NULL DEFAULT FALSE,

                                      CONSTRAINT fk_surgery_history FOREIGN KEY (medicalHistoryID)
                                          REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);